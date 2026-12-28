package com.aeroomusic.provider.ytmusic

import com.aeroomusic.core.model.Album
import com.aeroomusic.core.model.Artist
import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.HomeFeed
import com.aeroomusic.core.model.MediaDetail
import com.aeroomusic.core.model.Playlist
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.SearchResults
import com.aeroomusic.core.model.SearchTopResult
import com.aeroomusic.core.model.Track
import org.json.JSONArray
import org.json.JSONObject

/**
 * Pure JSON parsers for the InnerTube WEB_REMIX responses.
 * Kept free of Android/network types so they can be unit tested with fixtures.
 */
object InnerTubeParsers {

    private val HEADER_KEYS = listOf(
        "musicResponsiveHeaderRenderer",
        "musicDetailHeaderRenderer",
        "musicImmersiveHeaderRenderer",
        "musicVisualHeaderRenderer",
    )
    private val DURATION_REGEX = Regex("^\\d{1,2}:\\d{2}(:\\d{2})?$")
    private val YEAR_REGEX = Regex("^(19|20)\\d{2}$")

    // ---------------------------------------------------------------- public

    fun parseSearch(root: JSONObject, query: String): SearchResults {
        val sectionList = deepCollect(root, "sectionListRenderer").firstOrNull()
        val sections = sectionList?.optJSONArray("contents") ?: return SearchResults(query = query)
        var top: SearchTopResult? = null
        val tracks = LinkedHashMap<String, Track>()
        val artists = LinkedHashMap<String, Artist>()
        val albums = LinkedHashMap<String, Album>()
        val playlists = LinkedHashMap<String, Playlist>()

        for (i in 0 until sections.length()) {
            val section = sections.optJSONObject(i) ?: continue
            if (top == null) {
                val card = deepCollect(section, "musicCardShelfRenderer").firstOrNull()
                if (card != null) {
                    top = parseTop(card)
                    continue
                }
            }
            deepCollect(section, "musicResponsiveListItemRenderer").forEach { renderer ->
                when (val item = parseResponsive(renderer)) {
                    is ParsedItem.TrackItem -> if (tracks.size < MAX_TRACKS) tracks.putIfAbsent(item.track.id, item.track)
                    is ParsedItem.ArtistItem -> if (artists.size < MAX_ARTISTS) artists.putIfAbsent(item.artist.id, item.artist)
                    is ParsedItem.AlbumItem -> if (albums.size < MAX_ALBUMS) albums.putIfAbsent(item.album.id, item.album)
                    is ParsedItem.PlaylistItem -> if (playlists.size < MAX_PLAYLISTS) playlists.putIfAbsent(item.playlist.id, item.playlist)
                    null -> Unit
                }
            }
        }
        return SearchResults(
            query = query,
            top = top,
            tracks = tracks.values.toList(),
            artists = artists.values.toList(),
            albums = albums.values.toList(),
            playlists = playlists.values.toList(),
        )
    }

    fun parseHome(root: JSONObject): HomeFeed {
        val sectionList = deepCollect(root, "sectionListRenderer").firstOrNull() ?: return HomeFeed(greetingName = "Listener")
        val sections = sectionList.optJSONArray("contents") ?: return HomeFeed(greetingName = "Listener")
        val tracks = LinkedHashMap<String, Track>()
        for (i in 0 until sections.length()) {
            val section = sections.optJSONObject(i) ?: continue
            val carousel = section.optJSONObject("musicCarouselShelfRenderer") ?: continue
            val items = carousel.optJSONArray("contents") ?: continue
            for (j in 0 until items.length()) {
                val item = items.optJSONObject(j) ?: continue
                val renderer = item.optJSONObject("musicResponsiveListItemRenderer") ?: continue
                val parsed = parseResponsive(renderer) as? ParsedItem.TrackItem ?: continue
                tracks.putIfAbsent(parsed.track.id, parsed.track)
            }
        }
        val all = tracks.values.toList()
        val recent = all.take(8)
        val trending = all.drop(8).take(8).ifEmpty { all.take(6) }
        return HomeFeed(
            greetingName = "Listener",
            heroTitle = "Discover Your Sound",
            heroSubtitle = "Today's Playlist",
            heroTrack = all.firstOrNull(),
            recentlyPlayed = recent,
            trending = trending,
        )
    }

    fun parseDetail(root: JSONObject, kind: DetailKind, id: String): MediaDetail {
        val header = HEADER_KEYS.firstNotNullOfOrNull { key -> deepCollect(root, key).firstOrNull() }
        val title = header?.let { runsText(it.optJSONObject("title")) }.orEmpty().trim()
        var subtitle = header?.let { runsText(it.optJSONObject("subtitle")) }.orEmpty().trim()
        if (subtitle.isEmpty()) {
            subtitle = header?.let { runsText(it.optJSONObject("secondSubtitle")) }.orEmpty().trim()
        }
        val cover = header?.let { lastThumbnail(it) }
        val description = header?.let { runsText(it.optJSONObject("description")).trim() }
            ?.takeIf { it.isNotEmpty() }
        val tracks = LinkedHashMap<String, Track>()
        deepCollect(root, "musicResponsiveListItemRenderer").forEach { renderer ->
            val parsed = parseResponsive(renderer) as? ParsedItem.TrackItem ?: return@forEach
            tracks.putIfAbsent(parsed.track.id, parsed.track)
        }
        val typeLabel = when (kind) {
            DetailKind.PLAYLIST -> "Playlist"
            DetailKind.ALBUM -> "Album"
            DetailKind.ARTIST -> "Artist"
        }
        return MediaDetail(
            kind = kind,
            id = id,
            provider = ProviderId.YOUTUBE_MUSIC,
            title = title.ifBlank { typeLabel },
            subtitle = subtitle.ifBlank { typeLabel },
            coverUrl = cover,
            description = description,
            tracks = tracks.values.toList(),
            externalUrl = null,
        )
    }

    fun parseRadio(root: JSONObject, anchorId: String): List<Track> {
        val panel = deepCollect(root, "playlistPanelRenderer").firstOrNull() ?: return emptyList()
        val contents = panel.optJSONArray("contents") ?: return emptyList()
        val result = LinkedHashMap<String, Track>()
        for (i in 0 until contents.length()) {
            val entry = contents.optJSONObject(i) ?: continue
            val r = entry.optJSONObject("playlistPanelVideoRenderer") ?: continue
            val videoId = r.optString("videoId").trim()
            if (videoId.isEmpty() || videoId == anchorId) continue
            val title = runsText(r.optJSONObject("title")).trim()
            if (title.isEmpty()) continue
            val bylineRuns = collectRuns(r.optJSONObject("longBylineText")?.optJSONArray("runs"))
            val parts = bylineRuns.map { it.text.trim() }.filter { it.isNotEmpty() && !isSeparator(it) }
            val artist = parts.firstOrNull().orEmpty().ifEmpty { "Unknown artist" }
            val artistId = bylineRuns.firstOrNull { it.pageType?.contains("ARTIST") == true }?.browseId
            val album = parts.getOrNull(1)
            val durationMs = parseDurationMs(runsText(r.optJSONObject("lengthText")))
            val thumbnails = r.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
            val cover = thumbnails?.let { arr ->
                (0 until arr.length()).mapNotNull { idx -> arr.optJSONObject(idx)?.optString("url")?.takeIf { it.isNotBlank() } }.lastOrNull()
            } ?: lastThumbnail(r)
            result.putIfAbsent(
                videoId,
                Track(
                    id = videoId,
                    provider = ProviderId.YOUTUBE_MUSIC,
                    title = title,
                    artist = artist,
                    artistId = artistId,
                    album = album,
                    durationMs = durationMs,
                    coverUrl = cover,
                ),
            )
        }
        return result.values.toList()
    }

    fun parseDurationMs(text: String): Long {
        val parts = text.trim().split(":").mapNotNull { it.trim().toLongOrNull() }
        return when (parts.size) {
            3 -> parts[0] * 3_600_000L + parts[1] * 60_000L + parts[2] * 1_000L
            2 -> parts[0] * 60_000L + parts[1] * 1_000L
            1 -> parts[0] * 1_000L
            else -> 0L
        }
    }

    // --------------------------------------------------------------- parsed

    private sealed interface ParsedItem {
        data class TrackItem(val track: Track) : ParsedItem
        data class ArtistItem(val artist: Artist) : ParsedItem
        data class AlbumItem(val album: Album) : ParsedItem
        data class PlaylistItem(val playlist: Playlist) : ParsedItem
    }

    private data class RunInfo(
        val text: String,
        val browseId: String? = null,
        val pageType: String? = null,
        val videoId: String? = null,
        val musicVideoType: String? = null,
    )

    private fun parseTop(card: JSONObject): SearchTopResult? {
        val title = runsText(card.optJSONObject("title")).trim()
        if (title.isEmpty()) return null
        val subtitle = runsText(card.optJSONObject("subtitle")).trim()
        val navBrowse = card.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
        val titleRuns = collectRuns(card.optJSONObject("title")?.optJSONArray("runs"))
        val navRun = titleRuns.firstOrNull { !it.browseId.isNullOrBlank() }
        val browseId = navBrowse?.optString("browseId")?.takeIf { it.isNotBlank() } ?: navRun?.browseId
        val pageType = browsePageType(navBrowse).orEmpty().ifBlank { navRun?.pageType.orEmpty() }
        val subtitleHead = subtitle.split("\u00B7", "\u2022").firstOrNull()?.trim().orEmpty()
        val kind = when {
            pageType.contains("ARTIST") || subtitleHead.equals("Artist", ignoreCase = true) -> DetailKind.ARTIST
            pageType.contains("ALBUM") || subtitleHead.equals("Album", ignoreCase = true) -> DetailKind.ALBUM
            else -> DetailKind.PLAYLIST
        }
        val modelId = when (kind) {
            DetailKind.PLAYLIST -> browseId?.removePrefix("VL").orEmpty()
            else -> browseId.orEmpty()
        }
        val cover = lastThumbnail(card.optJSONObject("thumbnail")) ?: lastThumbnail(card)
        return SearchTopResult(
            kind = kind,
            id = modelId,
            title = title,
            subtitle = subtitle,
            provider = ProviderId.YOUTUBE_MUSIC,
            coverUrl = cover,
        )
    }

    private fun parseResponsive(renderer: JSONObject): ParsedItem? {
        val title = flexText(renderer, 0).ifBlank { runsText(renderer.optJSONObject("title")) }.trim()
        if (title.isEmpty()) return null
        val flexRunList = collectRuns(flexArray(renderer, 0)) +
            collectRuns(flexArray(renderer, 1)) +
            collectRuns(flexArray(renderer, 2)) +
            fixedRuns(renderer)
        val firstType = collectRuns(flexArray(renderer, 1)).firstOrNull { it.text.isNotBlank() }?.text?.trim().orEmpty()
        val typeUpper = firstType.uppercase()

        val overlay = renderer.optJSONObject("overlay")
            ?.let { deepCollect(it, "musicPlayButtonRenderer").firstOrNull() }
            ?.optJSONObject("playNavigationEndpoint")
            ?.optJSONObject("watchEndpoint")
            ?.optString("videoId")
            ?.takeIf { it.isNotBlank() }
        val videoId = renderer.optJSONObject("playlistItemData")?.optString("videoId")?.takeIf { it.isNotBlank() }
            ?: overlay
            ?: flexRunList.firstOrNull { !it.videoId.isNullOrBlank() }?.videoId
        val navBrowse = renderer.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
        val browseIdRaw = navBrowse?.optString("browseId")?.takeIf { it.isNotBlank() }
        val pageType = browsePageType(navBrowse).orEmpty()
        val cover = lastThumbnail(renderer.optJSONObject("thumbnail")) ?: lastThumbnail(renderer)
        val artistRun = flexRunList.firstOrNull { it.pageType?.contains("ARTIST") == true && it.text.isNotBlank() }
        val albumRun = flexRunList.firstOrNull { it.pageType?.contains("ALBUM") == true && it.text.isNotBlank() }
        val yearRun = flexRunList.firstOrNull { YEAR_REGEX.matches(it.text.trim()) }

        // UGC uploads are not songs. Modern WEB_REMIX marks them with watchEndpointMusicConfig.musicVideoType.
        if (typeUpper == "VIDEO") return null
        if (flexRunList.any { it.musicVideoType?.contains("UGC") == true }) return null

        if (typeUpper == "ARTIST" || pageType.contains("ARTIST")) {
            val id = artistRun?.browseId ?: browseIdRaw ?: "artist-${title.lowercase()}"
            val subtitle = collectRuns(flexArray(renderer, 1))
                .map { it.text.trim() }
                .filter { it.isNotEmpty() && !isSeparator(it) && !it.equals("Artist", ignoreCase = true) }
                .joinToString(" \u00B7 ")
            return ParsedItem.ArtistItem(
                Artist(id = id, provider = ProviderId.YOUTUBE_MUSIC, name = title, imageUrl = cover, subtitle = subtitle.ifBlank { "Artist" }),
            )
        }

        if (typeUpper == "PLAYLIST" || pageType.contains("PLAYLIST")) {
            val rawId = browseIdRaw ?: flexRunList.firstOrNull { it.pageType?.contains("PLAYLIST") == true }?.browseId
            val id = rawId?.removePrefix("VL") ?: "playlist-${title.lowercase()}"
            val owner = collectRuns(flexArray(renderer, 1))
                .map { it.text.trim() }
                .filter { it.isNotEmpty() && !isSeparator(it) && !it.equals("Playlist", ignoreCase = true) && !it.equals("Community playlist", ignoreCase = true) }
                .firstOrNull { !it.contains("song", ignoreCase = true) && !it.contains("view", ignoreCase = true) }
            return ParsedItem.PlaylistItem(
                Playlist(id = id, provider = ProviderId.YOUTUBE_MUSIC, title = title, coverUrl = cover, owner = owner),
            )
        }

        if (typeUpper == "ALBUM" || typeUpper == "SINGLE" || typeUpper == "EP" || pageType.contains("ALBUM")) {
            val rawId = browseIdRaw ?: flexRunList.firstOrNull { it.pageType?.contains("ALBUM") == true }?.browseId
            val id = rawId ?: "album-${title.lowercase()}"
            val artist = artistRun?.text?.trim()?.takeIf { it.isNotEmpty() } ?: "Unknown artist"
            return ParsedItem.AlbumItem(
                Album(
                    id = id,
                    provider = ProviderId.YOUTUBE_MUSIC,
                    title = title,
                    artist = artist,
                    coverUrl = cover,
                    year = yearRun?.text?.trim()?.toIntOrNull(),
                ),
            )
        }

        // Songs (and anything else carrying a playable videoId).
        if (videoId != null) {
            val artist = artistRun?.text?.trim()?.takeIf { it.isNotEmpty() }
                ?: collectRuns(flexArray(renderer, 1))
                    .filter { it.text.trim().isNotEmpty() && !isSeparator(it.text.trim()) }
                    .drop(1)
                    .firstOrNull { run -> !run.pageType.orEmpty().contains("ALBUM") }
                    ?.text?.trim()
                    ?.takeIf { it.isNotEmpty() && !YEAR_REGEX.matches(it) && !DURATION_REGEX.matches(it) }
                ?: "Unknown artist"
            val album = albumRun?.text?.trim()?.takeIf { it.isNotEmpty() }
            val duration = flexRunList.firstOrNull { DURATION_REGEX.matches(it.text.trim()) }?.text?.trim().orEmpty()
            return ParsedItem.TrackItem(
                Track(
                    id = videoId,
                    provider = ProviderId.YOUTUBE_MUSIC,
                    title = title,
                    artist = artist,
                    artistId = artistRun?.browseId,
                    album = album,
                    albumId = albumRun?.browseId,
                    durationMs = parseDurationMs(duration),
                    coverUrl = cover,
                ),
            )
        }
        return null
    }

    // -------------------------------------------------------------- helpers

    /** Real WEB_REMIX rows use either the middle dot or a bullet as a column separator. */
    private fun isSeparator(text: String): Boolean = text == "\u00B7" || text == "\u2022"

    /**
     * Newer WEB_REMIX responses moved pageType into
     * browseEndpoint.browseEndpointContextSupportedConfigs.browseEndpointContextMusicConfig.pageType.
     */
    private fun browsePageType(browse: JSONObject?): String? {
        if (browse == null) return null
        val direct = browse.optString("pageType")
        if (direct.isNotBlank()) return direct
        return browse.optJSONObject("browseEndpointContextSupportedConfigs")
            ?.optJSONObject("browseEndpointContextMusicConfig")
            ?.optString("pageType")
            ?.takeIf { it.isNotBlank() }
    }

    private fun flexArray(renderer: JSONObject, index: Int): JSONArray? {
        val cols = renderer.optJSONArray("flexColumns") ?: return null
        val col = cols.optJSONObject(index) ?: return null
        val flex = col.optJSONObject("musicResponsiveListItemFlexColumnRenderer") ?: return null
        return flex.optJSONObject("text")?.optJSONArray("runs")
    }

    /** Some WEB_REMIX rows (e.g. songs inside a search shelf) carry the duration in fixedColumns. */
    private fun fixedRuns(renderer: JSONObject): List<RunInfo> {
        val cols = renderer.optJSONArray("fixedColumns") ?: return emptyList()
        val out = ArrayList<RunInfo>()
        for (i in 0 until cols.length()) {
            val fixed = cols.optJSONObject(i)?.optJSONObject("musicResponsiveListItemFixedColumnRenderer") ?: continue
            out += collectRuns(fixed.optJSONObject("text")?.optJSONArray("runs"))
        }
        return out
    }

    private fun flexText(renderer: JSONObject, index: Int): String {
        val cols = renderer.optJSONArray("flexColumns") ?: return ""
        val col = cols.optJSONObject(index) ?: return ""
        val flex = col.optJSONObject("musicResponsiveListItemFlexColumnRenderer") ?: return ""
        return runsText(flex.optJSONObject("text"))
    }

    private fun collectRuns(runs: JSONArray?): List<RunInfo> {
        if (runs == null) return emptyList()
        val out = ArrayList<RunInfo>(runs.length())
        for (i in 0 until runs.length()) {
            val run = runs.optJSONObject(i) ?: continue
            val text = run.optString("text")
            val nav = run.optJSONObject("navigationEndpoint")
            val browse = nav?.optJSONObject("browseEndpoint")
            val watch = nav?.optJSONObject("watchEndpoint")
            out.add(
                RunInfo(
                    text = text,
                    browseId = browse?.optString("browseId")?.takeIf { it.isNotBlank() },
                    pageType = browsePageType(browse),
                    videoId = watch?.optString("videoId")?.takeIf { it.isNotBlank() },
                    musicVideoType = watch?.optJSONObject("watchEndpointMusicSupportedConfigs")
                        ?.optJSONObject("watchEndpointMusicConfig")
                        ?.optString("musicVideoType")
                        ?.takeIf { it.isNotBlank() },
                ),
            )
        }
        return out
    }

    private fun runsText(node: JSONObject?): String {
        if (node == null) return ""
        val simple = node.optString("simpleText")
        if (simple.isNotEmpty()) return simple
        val runs = node.optJSONArray("runs")
        if (runs != null) {
            val sb = StringBuilder()
            for (i in 0 until runs.length()) {
                sb.append(runs.optJSONObject(i)?.optString("text").orEmpty())
            }
            return sb.toString()
        }
        return node.optString("text")
    }

    private fun deepCollect(root: Any?, key: String): List<JSONObject> {
        val out = ArrayList<JSONObject>()
        fun walk(node: Any?) {
            when (node) {
                is JSONObject -> {
                    val child = node.optJSONObject(key)
                    if (child != null) out.add(child)
                    for (k in node.keys()) {
                        if (k == key) continue
                        walk(node.opt(k))
                    }
                }
                is JSONArray -> {
                    for (i in 0 until node.length()) walk(node.opt(i))
                }
            }
        }
        walk(root)
        return out
    }

    private fun lastThumbnail(node: JSONObject?): String? {
        if (node == null) return null
        return firstThumbnails(node).lastOrNull()
    }

    private fun firstThumbnails(root: Any?): List<String> {
        when (root) {
            is JSONObject -> {
                val array = root.optJSONArray("thumbnails")
                if (array != null && array.length() > 0) {
                    val urls = ArrayList<String>()
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i) ?: continue
                        val url = obj.optString("url")
                        if (url.isNotEmpty()) urls.add(url)
                    }
                    if (urls.isNotEmpty()) return urls
                }
                for (key in root.keys()) {
                    val found = firstThumbnails(root.opt(key))
                    if (found.isNotEmpty()) return found
                }
            }
            is JSONArray -> {
                for (i in 0 until root.length()) {
                    val found = firstThumbnails(root.opt(i))
                    if (found.isNotEmpty()) return found
                }
            }
        }
        return emptyList()
    }

    private const val MAX_TRACKS = 20
    private const val MAX_ARTISTS = 10
    private const val MAX_ALBUMS = 10
    private const val MAX_PLAYLISTS = 10
}
