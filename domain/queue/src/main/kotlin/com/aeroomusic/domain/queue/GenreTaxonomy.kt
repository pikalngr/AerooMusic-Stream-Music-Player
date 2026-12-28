package com.aeroomusic.domain.queue

data class GenreProfile(
    val mainGenre: String,
    val subGenres: List<String> = emptyList(),
) {
    fun anchorTags(): Set<String> = (listOf(mainGenre) + subGenres).toSet()
}

/**
 * Curated genre vocabulary built on top of Last.fm's crowd tags.
 * Crowd tags are noisy ("seen live", "favorites", country names), so only tags
 * listed here survive; everything else is treated as a non-genre tag.
 */
object GenreTaxonomy {
    val MAIN_GENRES: Set<String> = setOf(
        "pop", "rock", "metal", "hip-hop", "r&b", "jazz", "blues", "electronic",
        "country", "folk", "reggae", "latin", "classical", "indie", "punk", "soul",
        "funk", "disco", "house", "techno", "lo-fi", "dangdut", "campursari",
        "keroncong", "gamelan", "k-pop", "ambient", "gospel", "ska", "alternative",
    )

    private val subgenreToMain: Map<String, String> = mapOf(
        // metal
        "metalcore" to "metal", "deathcore" to "metal", "death metal" to "metal",
        "black metal" to "metal", "thrash metal" to "metal", "heavy metal" to "metal",
        "power metal" to "metal", "symphonic metal" to "metal", "nu metal" to "metal",
        "alternative metal" to "metal", "doom metal" to "metal", "sludge metal" to "metal",
        "speed metal" to "metal", "progressive metal" to "metal",
        // rock / alternative / punk
        "hard rock" to "rock", "soft rock" to "rock", "garage rock" to "rock",
        "psychedelic rock" to "rock", "progressive rock" to "rock", "classic rock" to "rock",
        "grunge" to "rock", "post rock" to "rock", "rock and roll" to "rock",
        "pop rock" to "pop", "pop punk" to "punk", "hardcore punk" to "punk", "emo" to "punk",
        "post-hardcore" to "punk", "shoegaze" to "alternative", "britpop" to "alternative",
        "post-punk" to "alternative", "new wave" to "alternative",
        // pop / indie
        "synthpop" to "pop", "dance pop" to "pop", "electropop" to "pop", "power pop" to "pop",
        "city pop" to "pop", "indie pop" to "indie", "bedroom pop" to "indie",
        "dream pop" to "indie", "indie rock" to "indie", "k-indie" to "indie",
        // electronic / house
        "edm" to "electronic", "electro" to "electronic", "dance" to "electronic",
        "trance" to "electronic", "dubstep" to "electronic", "drum and bass" to "electronic",
        "synthwave" to "electronic", "chillwave" to "electronic", "future bass" to "electronic",
        "hardstyle" to "electronic", "eurodance" to "electronic", "trip hop" to "electronic",
        "deep house" to "house", "tech house" to "house", "progressive house" to "house",
        "tropical house" to "house", "acid house" to "house",
        // latin / dangdut / regional
        "reggaeton" to "latin", "salsa" to "latin", "bachata" to "latin", "cumbia" to "latin",
        "bossa nova" to "latin", "samba" to "latin", "merengue" to "latin",
        "dangdut koplo" to "dangdut", "koplo" to "dangdut", "house dangdut" to "dangdut",
        "dangdut modern" to "dangdut", "dangdut remix" to "dangdut",
        // r&b / soul / jazz
        "contemporary r&b" to "r&b", "neo soul" to "soul", "neo-soul" to "soul", "motown" to "soul",
        "bebop" to "jazz", "swing" to "jazz", "smooth jazz" to "jazz", "vocal jazz" to "jazz",
        "jazz fusion" to "jazz",
        // country / folk / classical
        "country pop" to "country", "bluegrass" to "country", "indie folk" to "folk",
        "acoustic" to "folk", "singer-songwriter" to "folk", "americana" to "folk",
        "classical music" to "classical", "orchestral" to "classical", "baroque" to "classical",
        "opera" to "classical", "soundtrack" to "classical",
        // lo-fi / ambient
        "chillhop" to "lo-fi", "jazzhop" to "lo-fi", "lo-fi hip hop" to "lo-fi", "lo-fi beats" to "lo-fi",
        "dark ambient" to "ambient", "drone" to "ambient", "instrumental" to "ambient",
    )

    private val synonyms: Map<String, String> = mapOf(
        "hip hop" to "hip-hop", "hiphop" to "hip-hop", "rap" to "hip-hop",
        "rnb" to "r&b", "r and b" to "r&b", "r n b" to "r&b", "rhythm and blues" to "r&b",
        "lofi" to "lo-fi", "lo fi" to "lo-fi", "lofi hip hop" to "lo-fi", "lo-fi hip-hop" to "lo-fi",
        "kpop" to "k-pop", "k pop" to "k-pop",
        "alt rock" to "alternative", "alt-rock" to "alternative", "alternative rock" to "alternative",
        "rock n roll" to "rock", "rock 'n' roll" to "rock",
        "d&b" to "electronic", "dnb" to "electronic", "drum n bass" to "electronic", "d n b" to "electronic",
        "synth pop" to "pop", "dance-pop" to "pop",
        "dangdut koplo" to "dangdut", "koplo" to "dangdut", "dangdut remix" to "dangdut",
        "house dangdut" to "dangdut", "dangdut modern" to "dangdut",
        "r&b soul" to "r&b", "neo soul" to "soul", "neo-soul" to "soul",
        "post hardcore" to "punk", "post punk" to "alternative",
        "lo-fi hiphop" to "lo-fi", "chill hip hop" to "lo-fi",
    )

    private val moodTags: Set<String> = setOf(
        "chill", "chillout", "relax", "relaxing", "happy", "sad", "melancholic", "melancholy",
        "romantic", "love", "heartbreak", "upbeat", "energetic", "dreamy", "party", "summer",
        "rainy", "focus", "sleep", "nostalgic", "nostalgia", "peaceful", "groovy", "dark",
        "epic", "fun", "sensual", "calm", "mellow", "uplifting", "study", "sleepy", "cozy",
    )

    /** Tags that are about the listener or the catalogue rather than the music. */
    private val blocked: Set<String> = setOf(
        "seen live", "live", "favorites", "favorite", "favourites", "favourite", "owned",
        "owned cds", "want to see", "under 2000 listeners", "female vocalists", "male vocalists",
        "indonesian", "indonesia", "malaysia", "malaysian", "british", "american", "uk", "usa",
        "english", "australian", "canadian", "german", "french", "japanese", "korean",
        "swedish", "norwegian", "danish", "dutch", "italian", "spanish", "brazilian",
        "polish", "russian", "turkish", "indian", "filipino", "thai", "vietnamese",
        "90s", "80s", "70s", "60s", "2000s", "2010s", "2020s", "2024", "2025", "2026",
        "cover", "covers", "remix", "remixes", "single", "album", "ep", "mixtape",
        "vinyl", "cd", "bootleg", "concert", "festival", "gig", "band", "artist",
    )

    fun normalizeRaw(raw: String): String =
        raw.lowercase().trim()
            .replace(Regex("[_]+"), " ")
            .replace(Regex("\\s+"), " ")

    /** Canonical tag if it is a real music tag, null for noise. */
    fun canonical(raw: String): String? {
        val n = normalizeRaw(raw)
        if (n.isEmpty() || n in blocked) return null
        synonyms[n]?.let { return it }
        if (n in MAIN_GENRES) return n
        if (n in subgenreToMain) return n
        if (n in moodTags) return n
        return null
    }

    fun mainGenreForTag(canonicalTag: String): String? = when (canonicalTag) {
        in MAIN_GENRES -> canonicalTag
        in subgenreToMain -> subgenreToMain[canonicalTag]
        else -> null
    }

    /** All accepted canonical tags (main genres, subgenres, moods) preserving order. */
    fun acceptedTags(rawTags: List<String>): List<String> =
        rawTags.mapNotNull { canonical(it) }.distinct()

    /** First tag that resolves to a main genre — this is the song's or artist's main genre. */
    fun primaryMainGenre(rawTags: List<String>): String? {
        for (raw in rawTags) {
            val c = canonical(raw) ?: continue
            val main = mainGenreForTag(c)
            if (main != null) return main
        }
        return null
    }

    /** 1 main genre + up to [maxSubgenres] subgenres/moods, or null when no genre survives filtering. */
    fun profileFrom(rawTags: List<String>, maxSubgenres: Int = 4): GenreProfile? {
        val accepted = acceptedTags(rawTags)
        if (accepted.isEmpty()) return null
        val main = accepted.firstNotNullOfOrNull { mainGenreForTag(it) } ?: return null
        val subs = accepted.filter { it != main && !(it in MAIN_GENRES && it != main) }.distinct().take(maxSubgenres)
        return GenreProfile(mainGenre = main, subGenres = subs)
    }
}
