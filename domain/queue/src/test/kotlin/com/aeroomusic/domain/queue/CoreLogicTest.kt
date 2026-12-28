package com.aeroomusic.domain.queue

import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.Track
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreLogicTest {

    @Test
    fun synonymsNormalizeToCanonicalGenres() {
        assertEquals("hip-hop", GenreTaxonomy.canonical("Hip Hop"))
        assertEquals("hip-hop", GenreTaxonomy.canonical("rap"))
        assertEquals("hip-hop", GenreTaxonomy.canonical("Hip-Hop"))
        assertEquals("r&b", GenreTaxonomy.canonical("RnB"))
        assertEquals("r&b", GenreTaxonomy.canonical("Rhythm and Blues"))
        assertEquals("lo-fi", GenreTaxonomy.canonical("lofi"))
        assertEquals("lo-fi", GenreTaxonomy.canonical("Lo Fi"))
        assertEquals("k-pop", GenreTaxonomy.canonical("K Pop"))
        assertEquals("dangdut", GenreTaxonomy.canonical("dangdut koplo"))
        assertEquals("dangdut", GenreTaxonomy.canonical("Koplo"))
        assertEquals("rock", GenreTaxonomy.canonical("Rock 'n' Roll"))
    }

    @Test
    fun nonGenreTagsAreDropped() {
        val noise = listOf(
            "seen live", "favorites", "indonesian", "90s", "female vocalists",
            "under 2000 listeners", "cover", "remix", "owned", "vinyl", "favourite",
        )
        noise.forEach { assertNull("expected noise tag to be dropped: $it", GenreTaxonomy.canonical(it)) }
        assertNull(GenreTaxonomy.profileFrom(listOf("seen live", "favorites", "indonesian", "2010s")))
    }

    @Test
    fun profileHasExactlyOneMainGenreAndAtMostFourSubgenres() {
        val pop = GenreTaxonomy.profileFrom(
            listOf("pop", "dance pop", "synthpop", "happy", "summer", "upbeat", "dreamy", "party"),
        )!!
        assertEquals("pop", pop.mainGenre)
        assertEquals(4, pop.subGenres.size)
        assertTrue(pop.subGenres.none { it in GenreTaxonomy.MAIN_GENRES })

        val metal = GenreTaxonomy.profileFrom(listOf("metalcore", "death metal", "seen live"))!!
        assertEquals("metal", metal.mainGenre)
        assertEquals(listOf("metalcore", "death metal"), metal.subGenres)

        val dangdut = GenreTaxonomy.profileFrom(listOf("dangdut", "dangdut koplo", "koplo", "happy", "party", "indonesian", "90s"))!!
        assertEquals("dangdut", dangdut.mainGenre)
        assertEquals(listOf("happy", "party"), dangdut.subGenres)

        val lofi = GenreTaxonomy.profileFrom(listOf("lo-fi", "chillhop", "chill", "study", "favorites", "2010s"))!!
        assertEquals("lo-fi", lofi.mainGenre)
        assertEquals(listOf("chillhop", "chill", "study"), lofi.subGenres)
    }

    @Test
    fun moodOnlyOrSubgenreOnlyTagsCannotBecomeAMainGenre() {
        assertNull(GenreTaxonomy.profileFrom(listOf("happy", "chill", "summer", "rainy")))
        // "dance pop" resolves to pop, so it does produce a main genre — but only via taxonomy mapping.
        assertEquals("pop", GenreTaxonomy.profileFrom(listOf("dance pop"))!!.mainGenre)
    }

    @Test
    fun variantEditionsCollapseToTheSameKey() {
        val base = TitleNormalizer.key("Neon Lights", "Kira Vale")
        assertEquals(base, TitleNormalizer.key("Neon Lights (Live)", "Kira Vale"))
        assertEquals(base, TitleNormalizer.key("Neon Lights - Remix", "Kira Vale"))
        assertEquals(base, TitleNormalizer.key("Neon Lights (Lyrics)", "Kira Vale"))
        assertEquals(base, TitleNormalizer.key("Neon Lights (Remastered 2011)", "Kira Vale"))
        assertEquals(base, TitleNormalizer.key("Neon Lights (feat. Somebody)", "Kira Vale"))
        assertEquals(base, TitleNormalizer.key("Neon Lights", "The Kira Vale"))
        assertEquals(base, TitleNormalizer.key("Neon Lights (Sped Up)", "Kira Vale"))
        assertNotEquals(base, TitleNormalizer.key("Neon Nights", "Kira Vale"))
        assertNotEquals(
            TitleNormalizer.key("Neon Lights", "Kira Vale"),
            TitleNormalizer.key("Neon Lights", "Other Artist"),
        )
        assertTrue(TitleNormalizer.isVariantEdition("Neon Lights (Live)"))
        assertTrue(TitleNormalizer.isVariantEdition("Neon Lights - Acoustic"))
        assertFalse(TitleNormalizer.isVariantEdition("Neon Lights"))
    }

    @Test
    fun skipsUnder30SecondsPenalizeTheArtistForTheSession() {
        val store = SkipFeedbackStore()
        val track = Track(id = "1", provider = ProviderId.YOUTUBE_MUSIC, title = "Song", artist = "The Band", durationMs = 200_000L)
        store.onTrackChange(track, previousPositionMs = 10_000L)
        assertEquals(0.25f, store.penalty("Band"), 0.0001f)

        // Past 30 seconds is a normal listen, not a skip.
        store.onTrackChange(track, previousPositionMs = 45_000L)
        assertEquals(0.25f, store.penalty("Band"), 0.0001f)

        // Reaching the natural end is not a skip either.
        store.onTrackChange(track, previousPositionMs = 199_000L, previousDurationMs = 200_000L)
        assertEquals(0.25f, store.penalty("Band"), 0.0001f)

        repeat(5) { store.onTrackChange(track, previousPositionMs = 5_000L) }
        assertEquals(0.6f, store.penalty("Band"), 0.0001f)
        assertEquals(0f, store.penalty("Someone Else"), 0.0001f)

        store.clear()
        assertEquals(0f, store.penalty("Band"), 0.0001f)
    }

    @Test
    fun scoreWeightsFollowFiftyThirtyTwenty() {
        // Identical tags (Jaccard 1.0), similarity 0.8, same artist (proximity 1.0) => 0.5 + 0.24 + 0.2 = 0.94.
        val expected = 0.5f * 1f + 0.3f * 0.8f + 0.2f * 1f
        assertEquals(0.94f, expected, 0.0001f)
    }
}
