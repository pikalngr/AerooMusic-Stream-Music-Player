package com.aeroomusic.domain.queue

import com.aeroomusic.core.model.QueueEntry
import com.aeroomusic.core.model.QueueSource
import com.aeroomusic.core.model.SearchFilter
import com.aeroomusic.core.model.Track
import com.aeroomusic.domain.provider.MusicProvider
import kotlin.math.max

data class SimilarTrack(val title: String, val artist: String, val match: Float)
data class SimilarArtist(val name: String, val match: Float)

interface TagSource {
    suspend fun trackTags(title: String, artist: String): List<String>
    suspend fun artistTags(artist: String): List<String>
}

interface SimilaritySource {
    suspend fun similarTracks(title: String, artist: String, limit: Int): List<SimilarTrack>
    suspend fun similarArtists(artist: String, limit: Int): List<SimilarArtist>
}

data class QueueBatch(
    val entries: List<QueueEntry>,
    val stoppedReason: String? = null,
)

/**
 * Pure auto-queue generator.
 *
 * Pipeline:
 *  1. Genre profile = 1 main genre + up to 4 subgenres/moods from curated Last.fm tags.
 *  2. Candidates = Last.fm similar tracks (searched on the active provider) + provider radio.
 *  3. Hard filter: candidate's main genre must equal the anchor's; empty tags rejected.
 *  4. Score = 0.5*Jaccard(tags) + 0.3*similarity + 0.2*artist proximity - skip penalty.
 *  5. Variation: max 2 songs per artist in any 10-song window, no repeats of last 50 played,
 *     live/remix/lyric variants deduped via normalized title+artist keys.
 *  6. Fallback order: same artist, then similar artists whose main genre matches, then stop.
 */
class AutoQueueEngine(
    private val tags: TagSource,
    private val similarity: SimilaritySource,
) {
    suspend fun buildProfile(track: Track): GenreProfile? {
        val fromTrack = runCatching { tags.trackTags(track.title, track.artist) }.getOrDefault(emptyList())
        GenreTaxonomy.profileFrom(fromTrack)?.let { return it }
        val fromArtist = runCatching { tags.artistTags(track.artist) }.getOrDefault(emptyList())
        return GenreTaxonomy.profileFrom(fromArtist)
    }

    suspend fun generate(
        anchor: Track,
        profile: GenreProfile,
        provider: MusicProvider,
        batchSize: Int = 8,
        playedKeys: Set<String> = emptySet(),
        existingKeys: Set<String> = emptySet(),
        recentArtistWindow: List<String> = emptyList(),
        skipFeedback: Map<String, Float> = emptyMap(),
        entryIdPrefix: String = "auto",
    ): QueueBatch {
        val anchorArtistKey = TitleNormalizer.artistKey(anchor.artist)
        val anchorTags = profile.anchorTags()
        val window = ArrayDeque<String>()
        window.addAll(recentArtistWindow.map { TitleNormalizer.artistKey(it) }.filter { it.isNotEmpty() }.takeLast(9))
        val rejectedKeys = HashSet<String>().apply {
            addAll(playedKeys)
            addAll(existingKeys)
            // The anchor itself is never a candidate for its own auto queue.
            add(TitleNormalizer.key(anchor.title, anchor.artist))
        }
        val chosenKeys = HashSet<String>()
        var counter = 0

        fun isFresh(track: Track): Boolean {
            val key = TitleNormalizer.key(track.title, track.artist)
            if (key.isEmpty() || key == "|") return false
            return key !in rejectedKeys && key !in chosenKeys
        }

        fun canTakeArtist(artist: String): Boolean {
            val k = TitleNormalizer.artistKey(artist)
            return window.takeLast(9).count { it == k } < 2
        }

        suspend fun evaluate(
            track: Track,
            rawTags: List<String>,
            sim: Float,
            prox: Float,
        ): Scored? {
            if (rawTags.isEmpty()) return null
            // Hard filter: candidate must have the anchor's main genre.
            if (GenreTaxonomy.primaryMainGenre(rawTags) != profile.mainGenre) return null
            if (!isFresh(track)) return null
            val canonical = GenreTaxonomy.acceptedTags(rawTags).toSet()
            if (canonical.isEmpty()) return null
            val intersection = anchorTags.intersect(canonical).size.toFloat()
            val union = anchorTags.union(canonical).size.toFloat()
            val tagSimilarity = if (union == 0f) 0f else intersection / union
            val penalty = skipFeedback[TitleNormalizer.artistKey(track.artist)] ?: 0f
            val score = (0.5f * tagSimilarity + 0.3f * sim.coerceIn(0f, 1f) + 0.2f * prox.coerceIn(0f, 1f) - penalty)
                .coerceAtLeast(0f)
            return Scored(track, score, tagSimilarity)
        }

        fun keepTop(list: MutableList<Scored>, item: Scored, limit: Int) {
            list += item
            list.sortByDescending { it.score }
            while (list.size > limit) list.removeAt(list.size - 1)
        }

        // ---- 1. Last.fm similar tracks + Last.fm similar artists (for proximity) ----
        val similarArtists = runCatching { similarity.similarArtists(anchor.artist, 25) }.getOrDefault(emptyList())
        val similarArtistMap = similarArtists.associate {
            TitleNormalizer.artistKey(it.name) to it.match.coerceIn(0f, 1f)
        }
        val similarTracks = runCatching { similarity.similarTracks(anchor.title, anchor.artist, 40) }.getOrDefault(emptyList())

        val scoredPool = mutableListOf<Scored>()
        val evaluationBudget = max(batchSize * 4, 24)
        var evaluated = 0
        for (st in similarTracks) {
            if (evaluated >= evaluationBudget) break
            val found = searchTrack(provider, st.title, st.artist) ?: continue
            // Already-played or duplicate entries never consume the evaluation budget.
            if (!isFresh(found)) continue
            evaluated++
            val rawTags = trackTagsWithFallback(found)
            val artistKey = TitleNormalizer.artistKey(found.artist)
            val proximity = when {
                artistKey == anchorArtistKey -> 1f
                similarArtistMap.containsKey(artistKey) -> 0.35f + 0.45f * (similarArtistMap[artistKey] ?: 0f)
                else -> 0.35f
            }
            val scored = evaluate(found, rawTags, st.match, proximity) ?: continue
            keepTop(scoredPool, scored, 30)
        }

        // ---- 2. Provider radio (YouTube Music) ----
        val radio = runCatching { provider.radio(anchor) }.getOrDefault(emptyList())
        var radioChecked = 0
        for (rt in radio) {
            if (rt.id == anchor.id) continue
            if (!isFresh(rt)) continue
            if (radioChecked >= 20) break
            radioChecked++
            val rawTags = trackTagsWithFallback(rt)
            val artistKey = TitleNormalizer.artistKey(rt.artist)
            val proximity = when {
                artistKey == anchorArtistKey -> 1f
                similarArtistMap.containsKey(artistKey) -> 0.5f + 0.4f * (similarArtistMap[artistKey] ?: 0f)
                else -> 0.4f
            }
            val scored = evaluate(rt, rawTags, 0.5f, proximity) ?: continue
            keepTop(scoredPool, scored, 30)
        }

        // ---- 3. Pick with variation rules ----
        val entries = mutableListOf<QueueEntry>()

        fun takeFrom(pool: List<Scored>) {
            for (s in pool) {
                if (entries.size >= batchSize) break
                val key = TitleNormalizer.key(s.track.title, s.track.artist)
                if (key in chosenKeys) continue
                if (!canTakeArtist(s.track.artist)) continue
                chosenKeys += key
                window.addLast(TitleNormalizer.artistKey(s.track.artist))
                while (window.size > 9) window.removeFirst()
                entries += QueueEntry(
                    id = "$entryIdPrefix-${s.track.id.removePrefix("preview-")}-${counter++}",
                    track = s.track,
                    source = QueueSource.AUTO_QUEUE,
                    matchedGenre = profile.mainGenre,
                    matchScore = s.score,
                )
            }
        }
        takeFrom(scoredPool)

        // ---- 4. Fallback 1: same artist ----
        if (entries.size < batchSize) {
            val artistTags = runCatching { tags.artistTags(anchor.artist) }.getOrDefault(emptyList())
            val fallbackTags = if (GenreTaxonomy.acceptedTags(artistTags).isNotEmpty()) {
                artistTags
            } else {
                listOf(profile.mainGenre) + profile.subGenres
            }
            val found = runCatching { provider.search(anchor.artist, SearchFilter.SONGS).tracks }.getOrDefault(emptyList())
            val pool = mutableListOf<Scored>()
            for (t in found) {
                if (TitleNormalizer.artistKey(t.artist) != anchorArtistKey) continue
                val scored = evaluate(t, fallbackTags, sim = 0.45f, prox = 1f) ?: continue
                keepTop(pool, scored, 20)
            }
            takeFrom(pool)
        }

        // ---- 5. Fallback 2: similar artists whose main genre matches the anchor ----
        if (entries.size < batchSize) {
            val pool = mutableListOf<Scored>()
            for (sa in similarArtists.sortedByDescending { it.match }) {
                if (entries.size + pool.size >= batchSize * 2) break
                val saKey = TitleNormalizer.artistKey(sa.name)
                if (saKey.isEmpty() || saKey == anchorArtistKey) continue
                val artistTags = runCatching { tags.artistTags(sa.name) }.getOrDefault(emptyList())
                if (GenreTaxonomy.primaryMainGenre(artistTags) != profile.mainGenre) continue
                val found = runCatching { provider.search(sa.name, SearchFilter.SONGS).tracks }.getOrDefault(emptyList())
                val match = sa.match.coerceIn(0f, 1f)
                for (t in found) {
                    if (TitleNormalizer.artistKey(t.artist) != saKey) continue
                    val scored = evaluate(t, artistTags, sim = match * 0.85f, prox = match) ?: continue
                    keepTop(pool, scored, batchSize * 2)
                }
            }
            takeFrom(pool)
        }

        val stopped = if (entries.isEmpty()) {
            "No more ${profile.mainGenre} songs matched the genre filter on ${provider.id.displayName}."
        } else {
            null
        }
        return QueueBatch(entries = entries, stoppedReason = stopped)
    }

    /**
     * Tag-free fallback: when Last.fm has no key/tags for the anchor, build the queue from
     * the provider's own radio (plus same-artist picks) while keeping every safety rule
     * (no repeats, max 2 per artist per 9-song window, variant editions rejected).
     * Used only when the genre-locked path cannot produce a batch, so all genre tests
     * still exercise [generate].
     */
    suspend fun generateFromRadio(
        anchor: Track,
        provider: MusicProvider,
        batchSize: Int = 8,
        playedKeys: Set<String> = emptySet(),
        existingKeys: Set<String> = emptySet(),
        recentArtistWindow: List<String> = emptyList(),
        skipFeedback: Map<String, Float> = emptyMap(),
        entryIdPrefix: String = "auto",
    ): QueueBatch {
        val anchorArtistKey = TitleNormalizer.artistKey(anchor.artist)
        val anchorVariant = TitleNormalizer.isVariantEdition(anchor.title)
        val window = ArrayDeque<String>()
        window.addAll(recentArtistWindow.map { TitleNormalizer.artistKey(it) }.filter { it.isNotEmpty() }.takeLast(9))
        val rejectedKeys = HashSet<String>().apply {
            addAll(playedKeys)
            addAll(existingKeys)
            add(TitleNormalizer.key(anchor.title, anchor.artist))
        }
        val chosenKeys = HashSet<String>()
        val entries = mutableListOf<QueueEntry>()
        var counter = 0

        fun canTake(track: Track): Boolean {
            if (track.id == anchor.id) return false
            if (!anchorVariant && TitleNormalizer.isVariantEdition(track.title)) return false
            val key = TitleNormalizer.key(track.title, track.artist)
            if (key.isEmpty() || key == "|" || key in rejectedKeys || key in chosenKeys) return false
            val artistKey = TitleNormalizer.artistKey(track.artist)
            return window.takeLast(9).count { it == artistKey } < 2
        }

        fun add(track: Track, proximity: Float): Boolean {
            if (entries.size >= batchSize) return false
            if (!canTake(track)) return false
            val key = TitleNormalizer.key(track.title, track.artist)
            val artistKey = TitleNormalizer.artistKey(track.artist)
            val penalty = skipFeedback[artistKey] ?: 0f
            chosenKeys += key
            window.addLast(artistKey)
            while (window.size > 9) window.removeFirst()
            entries += QueueEntry(
                id = "$entryIdPrefix-${track.id.removePrefix("preview-")}-${counter++}",
                track = track,
                source = QueueSource.AUTO_QUEUE,
                matchedGenre = null,
                matchScore = (proximity - penalty).coerceIn(0f, 1f),
            )
            return true
        }

        val radio = runCatching { provider.radio(anchor) }.getOrDefault(emptyList())
        for (t in radio) {
            if (entries.size >= batchSize) break
            add(t, proximity = if (TitleNormalizer.artistKey(t.artist) == anchorArtistKey) 0.9f else 0.6f)
        }

        if (entries.size < batchSize && anchor.artist.isNotBlank()) {
            val sameArtist = runCatching { provider.search(anchor.artist, SearchFilter.SONGS).tracks }
                .getOrDefault(emptyList())
            for (t in sameArtist) {
                if (entries.size >= batchSize) break
                if (TitleNormalizer.artistKey(t.artist) != anchorArtistKey) continue
                add(t, proximity = 0.8f)
            }
        }

        val stopped = if (entries.isEmpty()) {
            "No more songs are available for this queue right now."
        } else {
            null
        }
        return QueueBatch(entries = entries, stoppedReason = stopped)
    }

    private suspend fun searchTrack(provider: MusicProvider, title: String, artist: String): Track? {
        val results = runCatching { provider.search("$title $artist", SearchFilter.SONGS).tracks }.getOrDefault(emptyList())
        if (results.isEmpty()) return null
        val wantTitle = TitleNormalizer.normalizeTitle(title)
        val wantArtist = TitleNormalizer.artistKey(artist)
        if (wantTitle.isEmpty()) return null
        return results.firstOrNull { track ->
            val t = TitleNormalizer.normalizeTitle(track.title)
            val a = TitleNormalizer.artistKey(track.artist)
            val titleMatches = t == wantTitle || t.contains(wantTitle) || wantTitle.contains(t)
            val artistMatches = wantArtist.isEmpty() || a == wantArtist || a.contains(wantArtist) || wantArtist.contains(a)
            titleMatches && artistMatches
        } ?: results.firstOrNull { track ->
            val t = TitleNormalizer.normalizeTitle(track.title)
            val a = TitleNormalizer.artistKey(track.artist)
            val titleMatches = t == wantTitle || t.contains(wantTitle) || wantTitle.contains(t)
            titleMatches && (wantArtist.isEmpty() || a == wantArtist)
        }
    }

    private suspend fun trackTagsWithFallback(track: Track): List<String> {
        val trackTags = runCatching { tags.trackTags(track.title, track.artist) }.getOrDefault(emptyList())
        if (GenreTaxonomy.acceptedTags(trackTags).isNotEmpty()) return trackTags
        return runCatching { tags.artistTags(track.artist) }.getOrDefault(emptyList())
    }

    private data class Scored(
        val track: Track,
        val score: Float,
        val tagSimilarity: Float,
    )
}
