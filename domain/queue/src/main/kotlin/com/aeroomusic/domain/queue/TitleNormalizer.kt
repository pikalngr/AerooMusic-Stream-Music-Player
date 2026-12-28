package com.aeroomusic.domain.queue

/**
 * Normalizes titles and artists so duplicate versions (live, remix, lyrics, remaster,
 * acoustic, sped up...) collapse to one key for dedupe and history checks.
 */
object TitleNormalizer {
    private val bracket = Regex("[\\(\\[\\{].*?[\\)\\]\\}]")
    private val variantWords = Regex(
        "\\b(live|remix|remixed|remixes|lyrics?|lyric video|remaster(ed)?|acoustic|instrumental|" +
            "version|edit|radio edit|extended|sped up|slowed|reverb|cover|karaoke|official|" +
            "video|audio|mv|mono|stereo|bonus|demo|session|unplugged|acapella|a cappella|nightcore)\\b",
    )
    private val suffixSplit = Regex("\\s+[-–—]\\s+")
    private val featCut = Regex("\\b(feat|ft|featuring)\\b.*$")
    private val nonAlphaNum = Regex("[^\\p{L}\\p{N}]+")
    private val spaces = Regex("\\s+")

    fun normalizeTitle(raw: String): String {
        var t = raw.lowercase().trim()
        t = t.replace(bracket, " ")
        val suffix = suffixSplit.find(t)
        if (suffix != null) {
            val tail = t.substring(suffix.range.last + 1)
            if (variantWords.containsMatchIn(tail)) t = t.substring(0, suffix.range.first)
        }
        t = t.replace(featCut, " ")
        t = variantWords.replace(t, " ")
        return t.replace(nonAlphaNum, " ").replace(spaces, " ").trim()
    }

    fun normalizeArtist(raw: String): String {
        val t = raw.lowercase().trim()
            .removePrefix("the ")
            .replace(Regex("\\s*&\\s*"), " and ")
        return t.replace(nonAlphaNum, " ").replace(spaces, " ").trim()
    }

    fun key(title: String, artist: String): String =
        normalizeTitle(title) + "|" + normalizeArtist(artist)

    fun artistKey(artist: String): String = normalizeArtist(artist)

    /** True when the raw title advertises a variant edition. */
    fun isVariantEdition(rawTitle: String): Boolean {
        val lower = rawTitle.lowercase()
        return variantWords.containsMatchIn(lower) || bracket.containsMatchIn(lower)
    }
}
