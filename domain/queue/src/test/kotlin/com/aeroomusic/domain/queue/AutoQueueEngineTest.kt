package com.aeroomusic.domain.queue

import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.QueueEntry
import com.aeroomusic.core.model.Track
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class AutoQueueEngineTest {

    private data class Harness(
        val fixture: GenreFixture,
        val engine: AutoQueueEngine,
        val provider: FakeProvider,
        val anchor: Track,
        val profile: GenreProfile,
    )

    private suspend fun harnessFor(genre: String): Harness {
        val fx = GenreFixtures.all().getValue(genre)
        val provider = FakeProvider(fx.allTracks, fx.radio)
        val tags = FakeTagSource(fx.trackTagsByKey, fx.artistTags)
        val similarity = FakeSimilaritySource(fx.similarTracks, fx.similarArtists)
        val engine = AutoQueueEngine(tags, similarity)
        val anchor = fx.anchor.toTrack()
        val profile = engine.buildProfile(anchor) ?: error("no genre profile for anchor of $genre")
        return Harness(fx, engine, provider, anchor, profile)
    }

    // ------------------------------------------------ required genre fixtures

    @Test
    fun popQueue20PassesMainGenreAndVariationRules() = verifyGenre("pop")

    @Test
    fun metalQueue20PassesMainGenreAndVariationRules() = verifyGenre("metal")

    @Test
    fun lofiQueue20PassesMainGenreAndVariationRules() = verifyGenre("lo-fi")

    @Test
    fun dangdutQueue20PassesMainGenreAndVariationRules() = verifyGenre("dangdut")

    private fun verifyGenre(genre: String) = runBlocking {
        val h = harnessFor(genre)
        assertEquals(genre, h.profile.mainGenre)
        assertTrue("subgenres must be capped at 4", h.profile.subGenres.size <= 4)
        assertEquals("only one main genre", 0, h.profile.subGenres.count { it in GenreTaxonomy.MAIN_GENRES })

        val picked = mutableListOf<QueueEntry>()
        val played = mutableSetOf<String>()
        var stopped: String? = null
        repeat(3) { round ->
            val batch = h.engine.generate(
                anchor = h.anchor,
                profile = h.profile,
                provider = h.provider,
                batchSize = 8,
                playedKeys = played.toSet(),
                existingKeys = emptySet(),
                recentArtistWindow = picked.map { it.track.artist },
                entryIdPrefix = "r$round",
            )
            picked += batch.entries
            batch.entries.forEach { played += TitleNormalizer.key(it.track.title, it.track.artist) }
            if (batch.entries.isEmpty()) stopped = batch.stoppedReason
        }

        assertTrue("Expected at least 20 auto-queue songs for $genre, got ${picked.size} (stopped=$stopped)", picked.size >= 20)
        val queue = picked.take(20)

        // 1. 100% main genre match, no intruders, no variant editions.
        queue.forEach { entry ->
            val tags = h.fixture.tagsFor(entry.track)
                ?: fail("Track not in fixture: ${entry.track.title} — ${entry.track.artist}")
                as List<String>
            assertEquals(
                "Intruder in $genre queue: ${entry.track.title} — ${entry.track.artist}",
                genre,
                GenreTaxonomy.primaryMainGenre(tags),
            )
            assertEquals(genre, entry.matchedGenre)
            assertNotNull(entry.matchScore)
            assertFalse(
                "Variant edition leaked in: ${entry.track.title}",
                TitleNormalizer.isVariantEdition(entry.track.title),
            )
        }

        // 2. No duplicate normalized titles/artists.
        val keys = queue.map { TitleNormalizer.key(it.track.title, it.track.artist) }
        assertEquals("Duplicate tracks in $genre queue", queue.size, keys.toSet().size)

        // 3. Max 2 songs per artist in any 10-song window.
        for (start in 0..(queue.size - 10)) {
            val window = queue.subList(start, start + 10)
            val counts = window.groupingBy { TitleNormalizer.artistKey(it.track.artist) }.eachCount()
            counts.forEach { (artist, count) ->
                assertTrue(
                    "Artist $artist appears $count times in window starting at $start ($genre)",
                    count <= 2,
                )
            }
        }
    }

    // ----------------------------------------------------------- played window

    @Test
    fun tracksFromTheLastFiftyPlayedNeverReturn() = runBlocking {
        val h = harnessFor("pop")
        val blocked = h.fixture.pool.take(50).map { TitleNormalizer.key(it.title, it.artist) }.toSet()
        assertEquals(50, blocked.size)

        val batch = h.engine.generate(
            anchor = h.anchor,
            profile = h.profile,
            provider = h.provider,
            batchSize = 8,
            playedKeys = blocked,
            entryIdPrefix = "recent",
        )
        assertTrue("expected fresh tracks outside the last 50", batch.entries.isNotEmpty())
        batch.entries.forEach { entry ->
            val key = TitleNormalizer.key(entry.track.title, entry.track.artist)
            assertFalse("Repeated a recently played track: ${entry.track.title}", key in blocked)
            assertEquals("pop", GenreTaxonomy.primaryMainGenre(h.fixture.tagsFor(entry.track)!!))
        }
    }

    @Test
    fun sequentialBatchesNeverRepeatATrack() = runBlocking {
        val h = harnessFor("metal")
        val picked = mutableListOf<QueueEntry>()
        val played = mutableSetOf<String>()
        repeat(4) { round ->
            val batch = h.engine.generate(
                anchor = h.anchor,
                profile = h.profile,
                provider = h.provider,
                batchSize = 8,
                playedKeys = played.toSet(),
                recentArtistWindow = picked.map { it.track.artist },
                entryIdPrefix = "s$round",
            )
            picked += batch.entries
            batch.entries.forEach { played += TitleNormalizer.key(it.track.title, it.track.artist) }
        }
        assertTrue("expected at least 24 unique tracks, got ${picked.size}", picked.size >= 24)
        assertEquals("queue contained duplicates", picked.size, played.size)
        picked.forEach { entry ->
            assertEquals("metal", GenreTaxonomy.primaryMainGenre(h.fixture.tagsFor(entry.track)!!))
        }
    }

    // --------------------------------------------------------------- fallbacks

    @Test
    fun fallbackOrderIsSameArtistThenSimilarGenreArtistsThenStop() = runBlocking {
        val anchor = track("a1", "Lonely Road", "Nina Park")
        val catalog = listOf(
            fx("s1", "Second Wind", "Nina Park", listOf("pop", "indie pop")),
            fx("s2", "Paper Planes", "Nina Park", listOf("pop", "indie pop")),
            fx("s3", "Night Bus", "Nina Park", listOf("pop", "indie pop")),
            fx("p1", "Golden Hour", "Sunny Side", listOf("pop", "dance pop")),
            fx("w1", "Riff Storm", "Iron Fist", listOf("metal", "heavy metal")),
            fx("w2", "Steel Rain", "Iron Fist", listOf("metal", "metalcore")),
        )
        val trackTags = LinkedHashMap<String, List<String>>()
        trackTags["Lonely Road|Nina Park"] = listOf("pop", "indie pop")
        catalog.forEach { trackTags["${it.title}|${it.artist}"] = it.tags }
        val artistTags = mapOf(
            "Nina Park" to listOf("pop"),
            "Sunny Side" to listOf("pop", "dance pop"),
            "Iron Fist" to listOf("metal", "heavy metal"),
        )
        val provider = FakeProvider(catalog, emptyList())
        val engine = AutoQueueEngine(
            FakeTagSource(trackTags, artistTags),
            FakeSimilaritySource(
                emptyList(),
                // Wrong-genre artist is the *closest* similar artist on purpose.
                listOf(SimilarArtist("Iron Fist", 0.99f), SimilarArtist("Sunny Side", 0.85f)),
            ),
        )
        val profile = GenreProfile("pop", listOf("indie pop"))

        val batch = engine.generate(anchor, profile, provider, batchSize = 6, entryIdPrefix = "fb")

        // Same artist fills first (max 2 per 10-song window), then the genre-matched similar artist.
        assertEquals(
            listOf("Second Wind", "Paper Planes", "Golden Hour"),
            batch.entries.map { it.track.title },
        )
        assertTrue(batch.entries.none { it.track.artist == "Iron Fist" })
        assertTrue(batch.entries.all { it.track.title != "Lonely Road" })
    }

    @Test
    fun stopsInsteadOfFillingWithRandomPopularTracks() = runBlocking {
        val anchor = track("a1", "Lonely Road", "Nina Park")
        val catalog = (1..12).map { i ->
            fx("r$i", "Random Hit $i", "Famous Star ${i % 4}", listOf("rock", "hard rock"))
        }
        val trackTags = LinkedHashMap<String, List<String>>()
        trackTags["Lonely Road|Nina Park"] = listOf("pop", "indie pop")
        catalog.forEach { trackTags["${it.title}|${it.artist}"] = it.tags }
        val artistTags = catalog.groupBy { it.artist }.mapValues { listOf("rock", "hard rock") } + mapOf("Nina Park" to listOf("pop"))
        val provider = FakeProvider(catalog, emptyList())
        val engine = AutoQueueEngine(FakeTagSource(trackTags, artistTags), FakeSimilaritySource(emptyList(), emptyList()))
        val profile = GenreProfile("pop", listOf("indie pop"))

        val batch = engine.generate(anchor, profile, provider, batchSize = 6, entryIdPrefix = "stop")

        assertTrue("must not fill with unrelated popular songs", batch.entries.isEmpty())
        val reason = batch.stoppedReason
        assertNotNull("a stop reason must be reported to the user", reason)
        assertTrue(reason!!.contains("pop"))
    }

    @Test
    fun skipPenaltyLowersTheSkippedArtistBelowAnEqualCandidate() = runBlocking {
        val anchor = track("a1", "Lonely Road", "Nina Park")
        val alpha = fx("tA", "Track Alpha", "Artist Alpha", listOf("pop", "dance pop", "happy"))
        val beta = fx("tB", "Track Beta", "Artist Beta", listOf("pop", "dance pop", "happy"))
        val provider = FakeProvider(listOf(alpha, beta), emptyList())
        val trackTags = mapOf(
            "Lonely Road|Nina Park" to listOf("pop", "dance pop", "happy"),
            "Track Alpha|Artist Alpha" to alpha.tags,
            "Track Beta|Artist Beta" to beta.tags,
        )
        val artistTags = mapOf(
            "Nina Park" to listOf("pop"),
            "Artist Alpha" to listOf("pop", "dance pop"),
            "Artist Beta" to listOf("pop", "dance pop"),
        )
        val similarity = FakeSimilaritySource(
            listOf(
                SimilarTrack("Track Alpha", "Artist Alpha", 0.9f),
                SimilarTrack("Track Beta", "Artist Beta", 0.9f),
            ),
            listOf(SimilarArtist("Artist Alpha", 0.9f), SimilarArtist("Artist Beta", 0.9f)),
        )
        val engine = AutoQueueEngine(FakeTagSource(trackTags, artistTags), similarity)
        val profile = GenreProfile("pop", listOf("dance pop", "happy"))

        val clean = engine.generate(anchor, profile, provider, batchSize = 2, entryIdPrefix = "clean")
        val alphaClean = clean.entries.first { it.track.artist == "Artist Alpha" }.matchScore!!
        val betaClean = clean.entries.first { it.track.artist == "Artist Beta" }.matchScore!!
        assertEquals(alphaClean, betaClean, 0.0001f)

        val penalized = engine.generate(
            anchor, profile, provider,
            batchSize = 2,
            skipFeedback = mapOf(TitleNormalizer.artistKey("Artist Alpha") to 0.6f),
            entryIdPrefix = "pen",
        )
        assertEquals(listOf("Artist Beta", "Artist Alpha"), penalized.entries.map { it.track.artist })
        val alphaAfter = penalized.entries.first { it.track.artist == "Artist Alpha" }.matchScore!!
        assertTrue("skipped artist must score lower", alphaAfter < alphaClean)
    }

    @Test
    fun profileFallsBackToArtistTagsAndCapsSubgenres() = runBlocking {
        val anchor = track("a1", "Untagged Song", "Nina Park")
        val tags = FakeTagSource(
            mapOf("Untagged Song|Nina Park" to listOf("seen live", "favorites", "indonesian")),
            mapOf("Nina Park" to listOf("pop", "dance pop", "happy", "90s", "owned", "summer", "upbeat", "synthpop")),
        )
        val engine = AutoQueueEngine(tags, FakeSimilaritySource(emptyList(), emptyList()))
        val profile = engine.buildProfile(anchor)!!
        assertEquals("pop", profile.mainGenre)
        assertEquals(listOf("dance pop", "happy", "summer", "upbeat"), profile.subGenres)

        val noiseOnly = AutoQueueEngine(
            FakeTagSource(emptyMap(), mapOf("Nina Park" to listOf("seen live", "favorites", "indonesian", "90s"))),
            FakeSimilaritySource(emptyList(), emptyList()),
        )
        assertNull(noiseOnly.buildProfile(anchor))
    }

    @Test
    fun radioFallbackBuildsQueueWithoutAnyTags() = runBlocking {
        val anchor = track("anchor", "Sekian, Terima Kasih", "Lealona")
        val radio = listOf(
            anchor,
            track("r1", "Song One", "Artist A"),
            track("r2", "Song Two", "Artist A"),
            track("r3", "Song Two", "Artist A"), // duplicate normalized key
            track("r4", "Song Three", "Artist B"),
            track("r5", "Song One (Live)", "Artist C"), // variant edition rejected
            track("r6", "Song Four", "Artist A"), // 3rd from Artist A in window -> capped
            track("r7", "Song Five", "Artist D"),
        )
        val catalog = radio + listOf(track("s1", "Same Artist Pick", "Lealona"), track("s2", "Same Artist Two", "Lealona"))
        val provider = FakeProvider(catalog.map { FixtureTrack(it.id, it.title, it.artist, emptyList()) }, radio.drop(1).map { FixtureTrack(it.id, it.title, it.artist, emptyList()) })
        val engine = AutoQueueEngine(FakeTagSource(emptyMap(), emptyMap()), FakeSimilaritySource(emptyList(), emptyList()))
        assertNull(engine.buildProfile(anchor))

        val batch = engine.generateFromRadio(anchor, provider, batchSize = 8, entryIdPrefix = "radio")
        val ids = batch.entries.map { it.track.id }
        assertNull(batch.stoppedReason)
        assertFalse("anchor must never be queued", ids.contains("anchor"))
        assertEquals("duplicates must collapse", 1, batch.entries.count { it.track.title == "Song Two" })
        assertFalse("live variant must be rejected", ids.contains("r5"))
        assertFalse("artist cap must hold", ids.contains("r6"))
        assertTrue("same-artist picks top up the batch", ids.containsAll(listOf("s1", "s2")))
        assertTrue(batch.entries.all { it.matchedGenre == null && it.matchScore != null })
    }

    private fun track(id: String, title: String, artist: String): Track = Track(
        id = id,
        provider = ProviderId.YOUTUBE_MUSIC,
        title = title,
        artist = artist,
        durationMs = 200_000L,
    )

    private fun fx(id: String, title: String, artist: String, tags: List<String>): FixtureTrack =
        FixtureTrack(id, title, artist, tags)
}
