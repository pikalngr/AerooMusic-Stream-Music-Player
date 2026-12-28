package com.aeroomusic.domain.queue

import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.HomeFeed
import com.aeroomusic.core.model.LibraryContent
import com.aeroomusic.core.model.MediaDetail
import com.aeroomusic.core.model.PlayerState
import com.aeroomusic.core.model.ProviderAccount
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.RepeatMode
import com.aeroomusic.core.model.SearchFilter
import com.aeroomusic.core.model.SearchResults
import com.aeroomusic.core.model.Track
import com.aeroomusic.domain.provider.MusicProvider
import com.aeroomusic.domain.provider.QueueStrategy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class FixtureTrack(val id: String, val title: String, val artist: String, val tags: List<String>) {
    fun toTrack(): Track = Track(
        id = id,
        provider = ProviderId.YOUTUBE_MUSIC,
        title = title,
        artist = artist,
        durationMs = 210_000L,
    )
}

class GenreFixture(
    val genre: String,
    val anchor: FixtureTrack,
    val anchorArtistTags: List<String>,
    val pool: List<FixtureTrack>,
    val intruders: List<FixtureTrack>,
    val trackTagsByKey: Map<String, List<String>>,
    val artistTags: Map<String, List<String>>,
    val similarTracks: List<SimilarTrack>,
    val similarArtists: List<SimilarArtist>,
    val radio: List<FixtureTrack>,
) {
    val allTracks: List<FixtureTrack> get() = listOf(anchor) + pool + intruders

    fun tagsFor(track: Track): List<String>? = trackTagsByKey["${track.title}|${track.artist}"]

    fun hasTagKey(title: String, artist: String): Boolean = trackTagsByKey.containsKey("$title|$artist")
}

object GenreFixtures {
    private val NOISE = listOf(
        "seen live", "favorites", "indonesian", "90s", "female vocalists",
        "under 2000 listeners", "owned",
    )

    fun all(): Map<String, GenreFixture> = mapOf(
        "pop" to pop(),
        "metal" to metal(),
        "lo-fi" to lofi(),
        "dangdut" to dangdut(),
    )

    fun pop(): GenreFixture {
        val anchor = FixtureTrack(
            id = "pop-anchor",
            title = "Neon Lights",
            artist = "Kira Vale",
            tags = listOf("pop", "dance pop", "synthpop", "happy", "female vocalists", "seen live", "2010s"),
        )
        val pool = makePool(
            "Pop",
            listOf(
                listOf("pop", "dance pop", "happy"),
                listOf("pop", "synthpop", "upbeat"),
                listOf("pop", "electropop", "summer"),
                listOf("pop", "dance pop", "synthpop", "energetic"),
            ),
            artists = 14,
            perArtist = 5,
        )
        val intruders = listOf(
            makePool("Rock", listOf(listOf("rock", "classic rock", "energetic"), listOf("rock", "hard rock")), 3, 3),
            makePool("Metal", listOf(listOf("metal", "metalcore", "dark"), listOf("metal", "heavy metal")), 3, 3),
            makePool("Dangdut", listOf(listOf("dangdut", "koplo", "happy"), listOf("dangdut", "house dangdut", "party")), 3, 3),
            makePool("Jazz", listOf(listOf("jazz", "bebop", "chill"), listOf("jazz", "smooth jazz", "relaxing")), 3, 3),
        ).flatten()
        return build("pop", anchor, listOf("pop", "dance pop", "synthpop"), pool, intruders)
    }

    fun metal(): GenreFixture {
        val anchor = FixtureTrack(
            id = "metal-anchor",
            title = "Iron Throne",
            artist = "Ashen Crown",
            tags = listOf("metal", "metalcore", "death metal", "heavy metal", "energetic", "male vocalists", "seen live"),
        )
        val pool = makePool(
            "Metal",
            listOf(
                listOf("metal", "metalcore", "energetic"),
                listOf("metal", "thrash metal", "heavy metal"),
                listOf("metal", "death metal", "dark"),
                listOf("metal", "black metal", "epic"),
            ),
            artists = 14,
            perArtist = 5,
        )
        val intruders = listOf(
            makePool("Pop", listOf(listOf("pop", "dance pop", "happy"), listOf("pop", "synthpop", "upbeat")), 3, 3),
            makePool("Rock", listOf(listOf("rock", "hard rock", "energetic"), listOf("rock", "garage rock")), 3, 3),
            makePool("Electronic", listOf(listOf("electronic", "edm", "party"), listOf("electronic", "trance", "epic")), 3, 3),
            makePool("Punk", listOf(listOf("punk", "hardcore punk", "energetic"), listOf("punk", "pop punk")), 3, 3),
        ).flatten()
        return build("metal", anchor, listOf("metal", "metalcore", "death metal"), pool, intruders)
    }

    fun lofi(): GenreFixture {
        val anchor = FixtureTrack(
            id = "lofi-anchor",
            title = "Rainy Window",
            artist = "Kumo Beats",
            tags = listOf("lo-fi", "chillhop", "chill", "study", "favorites", "2010s"),
        )
        val pool = makePool(
            "Lofi",
            listOf(
                listOf("lo-fi", "chillhop", "chill"),
                listOf("lo-fi", "jazzhop", "relaxing"),
                listOf("lofi", "chill", "study"),
                listOf("lo-fi", "chillhop", "sleep"),
            ),
            artists = 14,
            perArtist = 5,
        )
        val intruders = listOf(
            makePool("Ambient", listOf(listOf("ambient", "dark ambient", "sleep"), listOf("ambient", "drone", "calm")), 3, 3),
            makePool("House", listOf(listOf("house", "deep house", "groovy"), listOf("electronic", "edm", "party")), 3, 3),
            makePool("Pop", listOf(listOf("pop", "dance pop", "happy"), listOf("pop", "synthpop", "upbeat")), 3, 3),
            makePool("Jazz", listOf(listOf("jazz", "bebop", "chill"), listOf("jazz", "smooth jazz")), 3, 3),
        ).flatten()
        return build("lo-fi", anchor, listOf("lo-fi", "chillhop", "chill"), pool, intruders)
    }

    fun dangdut(): GenreFixture {
        val anchor = FixtureTrack(
            id = "dangdut-anchor",
            title = "Goyang Senja",
            artist = "Siti Rara",
            tags = listOf("dangdut", "dangdut koplo", "koplo", "happy", "party", "indonesian", "90s"),
        )
        val pool = makePool(
            "Dangdut",
            listOf(
                listOf("dangdut", "koplo", "happy"),
                listOf("dangdut", "house dangdut", "party"),
                listOf("dangdut", "dangdut modern", "groovy"),
                listOf("dangdut", "dangdut remix", "fun"),
            ),
            artists = 14,
            perArtist = 5,
        )
        val intruders = listOf(
            makePool("Pop", listOf(listOf("pop", "dance pop", "happy"), listOf("pop", "synthpop", "upbeat")), 3, 3),
            makePool("Kpop", listOf(listOf("k-pop", "dance pop", "energetic"), listOf("k-pop", "synthpop", "party")), 3, 3),
            makePool("Campursari", listOf(listOf("campursari", "happy"), listOf("campursari", "romantic")), 3, 3),
            makePool("Keroncong", listOf(listOf("keroncong", "romantic"), listOf("keroncong", "nostalgic")), 3, 3),
        ).flatten()
        return build("dangdut", anchor, listOf("dangdut", "happy", "party"), pool, intruders)
    }

    fun makePool(label: String, tagSets: List<List<String>>, artists: Int, perArtist: Int): List<FixtureTrack> {
        val out = mutableListOf<FixtureTrack>()
        var n = 0
        for (a in 1..artists) {
            for (k in 1..perArtist) {
                n++
                val tags = tagSets[(n - 1) % tagSets.size] + NOISE[(n - 1) % NOISE.size]
                out += FixtureTrack(
                    id = "${label.lowercase()}-$n",
                    title = "$label Song $n",
                    artist = "$label Artist $a",
                    tags = tags,
                )
            }
        }
        return out
    }

    private fun deriveArtistTags(tracks: List<FixtureTrack>): List<String> {
        val sets = tracks.map { t -> t.tags.mapNotNull { GenreTaxonomy.canonical(it) }.toSet() }
        val common = sets.reduceOrNull { a, b -> a intersect b } ?: emptySet()
        return common.toList()
    }

    private fun build(
        genre: String,
        anchor: FixtureTrack,
        anchorArtistTags: List<String>,
        pool: List<FixtureTrack>,
        intruders: List<FixtureTrack>,
    ): GenreFixture {
        // Live / remix / lyrics variants of the first pool tracks: dedupe material.
        val variants = pool.take(3).flatMap { t ->
            listOf(
                FixtureTrack("${t.id}-live", "${t.title} (Live)", t.artist, t.tags),
                FixtureTrack("${t.id}-remix", "${t.title} - Remix", t.artist, t.tags),
                FixtureTrack("${t.id}-lyrics", "${t.title} (Lyrics)", t.artist, t.tags),
            )
        }
        val fullPool = pool + variants
        val all = listOf(anchor) + fullPool + intruders
        val trackTags = LinkedHashMap<String, List<String>>()
        all.forEach { trackTags["${it.title}|${it.artist}"] = it.tags }

        val artistTags = LinkedHashMap<String, List<String>>()
        artistTags[anchor.artist] = anchorArtistTags
        (fullPool + intruders).groupBy { it.artist }.forEach { (artist, tracks) ->
            artistTags[artist] = deriveArtistTags(tracks)
        }

        val interleaved = mutableListOf<FixtureTrack>()
        for (i in 0 until maxOf(fullPool.size, intruders.size)) {
            fullPool.getOrNull(i)?.let { interleaved += it }
            if (i % 3 == 1) intruders.getOrNull(i / 3)?.let { interleaved += it }
        }
        intruders.forEach { if (it !in interleaved) interleaved += it }
        val similarTracks = interleaved.mapIndexed { i, t ->
            SimilarTrack(t.title, t.artist, (0.98f - i * 0.005f).coerceIn(0.15f, 1f))
        }

        val radio = mutableListOf<FixtureTrack>()
        val radioPool = fullPool.reversed()
        for (i in 0 until maxOf(radioPool.size, intruders.size)) {
            radioPool.getOrNull(i)?.let { radio += it }
            if (i % 2 == 0) intruders.getOrNull(i / 2)?.let { radio += it }
        }

        val similarArtists = (
            fullPool.map { it.artist }.distinct().mapIndexed { i, name -> SimilarArtist(name, 0.95f - i * 0.02f) } +
                intruders.map { it.artist }.distinct().mapIndexed { i, name -> SimilarArtist(name, 0.9f - i * 0.02f) }
            ).sortedByDescending { it.match }

        return GenreFixture(
            genre = genre,
            anchor = anchor,
            anchorArtistTags = anchorArtistTags,
            pool = fullPool,
            intruders = intruders,
            trackTagsByKey = trackTags,
            artistTags = artistTags,
            similarTracks = similarTracks,
            similarArtists = similarArtists,
            radio = radio,
        )
    }
}

/** Minimal MusicProvider for queue tests: in-memory catalog filled from a fixture. */
class FakeProvider(catalog: List<FixtureTrack>, private val radioTracks: List<FixtureTrack> = emptyList()) : MusicProvider {
    private val tracks: List<Track> = catalog.map { it.toTrack() }

    override val id: ProviderId = ProviderId.YOUTUBE_MUSIC
    override val queueStrategy: QueueStrategy = QueueStrategy.APPEND_PLAYLIST
    override val playerState: StateFlow<PlayerState> = MutableStateFlow(PlayerState())

    override suspend fun account(): ProviderAccount = ProviderAccount(id, true, "Test", null)
    override suspend fun signIn(): ProviderAccount = account()
    override suspend fun signOut() = Unit
    override suspend fun home(): HomeFeed = HomeFeed(greetingName = "Test")
    override suspend fun library(): LibraryContent = LibraryContent()
    override suspend fun detail(kind: DetailKind, id: String): MediaDetail = MediaDetail(kind, id, ProviderId.YOUTUBE_MUSIC, "t", "s")
    override suspend fun radio(track: Track): List<Track> = radioTracks.map { it.toTrack() }

    override suspend fun search(query: String, filter: SearchFilter): SearchResults {
        val tokens = query.lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return SearchResults(query)
        val matches = tracks.filter { t ->
            val hay = "${t.title} ${t.artist}".lowercase()
            tokens.all { hay.contains(it) }
        }
        return SearchResults(query = query, tracks = matches)
    }

    override suspend fun play(track: Track) = Unit
    override suspend fun pause() = Unit
    override suspend fun resume() = Unit
    override suspend fun seekTo(positionMs: Long) = Unit
    override suspend fun next() = Unit
    override suspend fun previous() = Unit
    override suspend fun appendQueue(tracks: List<Track>) = Unit
    override suspend fun enqueueNext(track: Track) = Unit
    override suspend fun clearUpcoming() = Unit
    override suspend fun stop() = Unit
    override suspend fun setShuffle(enabled: Boolean) = Unit
    override suspend fun setRepeat(mode: RepeatMode) = Unit
}

class FakeTagSource(
    private val trackTagsMap: Map<String, List<String>>,
    private val artistTagsMap: Map<String, List<String>>,
) : TagSource {
    override suspend fun trackTags(title: String, artist: String): List<String> =
        trackTagsMap["$title|$artist"] ?: emptyList()

    override suspend fun artistTags(artist: String): List<String> = artistTagsMap[artist] ?: emptyList()
}

class FakeSimilaritySource(
    private val similarTracks: List<SimilarTrack>,
    private val similarArtists: List<SimilarArtist>,
) : SimilaritySource {
    override suspend fun similarTracks(title: String, artist: String, limit: Int): List<SimilarTrack> = similarTracks
    override suspend fun similarArtists(artist: String, limit: Int): List<SimilarArtist> = similarArtists
}
