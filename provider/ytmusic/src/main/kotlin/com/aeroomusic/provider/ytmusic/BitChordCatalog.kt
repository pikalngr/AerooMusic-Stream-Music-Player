package com.aeroomusic.provider.ytmusic

import com.aeroomusic.core.model.Album
import com.aeroomusic.core.model.Artist
import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.HomeFeed
import com.aeroomusic.core.model.MediaDetail
import com.aeroomusic.core.model.Playlist
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.SearchFilter
import com.aeroomusic.core.model.SearchResults
import com.aeroomusic.core.model.SearchTopResult
import com.aeroomusic.core.model.Track
import com.music.bitchord.data.YtMusicRepository
import com.music.bitchord.data.model.BrowseType
import com.music.bitchord.data.model.SearchFilter as BcFilter
import com.music.bitchord.data.model.SearchResult as BcResult
import com.music.bitchord.data.model.Song

/**
 * Maps BitChord's InnerTube catalog (richer parsing: durations, album/artist ids,
 * playlist headers, continuations) onto Aeroomusic's provider models.
 * Every call returns null on failure/empty so YtMusicProvider can fall back to the
 * original lightweight parsers without regressing.
 */
internal object BitChordCatalog {

    private val YT = ProviderId.YOUTUBE_MUSIC

    fun toTrack(song: Song): Track = Track(
        id = song.videoId,
        provider = YT,
        title = song.title,
        artist = song.artist,
        artistId = song.artistId,
        album = song.albumName,
        albumId = song.albumId,
        durationMs = parseDurationMs(song.durationText),
        coverUrl = song.thumbnailUrl,
        explicit = song.isExplicit == true,
    )

    private fun parseDurationMs(text: String?): Long {
        if (text.isNullOrBlank()) return 0L
        val parts = text.trim().split(':').mapNotNull { it.trim().toLongOrNull() }
        return when (parts.size) {
            1 -> parts[0] * 1000L
            2 -> (parts[0] * 60L + parts[1]) * 1000L
            3 -> (parts[0] * 3600L + parts[1] * 60L + parts[2]) * 1000L
            else -> 0L
        }
    }

    suspend fun home(): HomeFeed? {
        val feed = YtMusicRepository.home().getOrNull() ?: return null
        val preferred = feed.shelves.filter { shelf ->
            val t = shelf.title.lowercase()
            t.contains("again") || t.contains("recent") || t.contains("quick pick")
        }
        val all = LinkedHashMap<String, Track>()
        for (shelf in preferred + feed.shelves) {
            for (item in shelf.items) {
                val videoId = item.videoId ?: continue
                if (all.containsKey(videoId)) continue
                val artist = item.subtitle?.split('\u2022', '\u00B7')
                    ?.firstOrNull()?.trim().orEmpty()
                all[videoId] = Track(
                    id = videoId,
                    provider = YT,
                    title = item.title,
                    artist = artist,
                    coverUrl = item.thumbnailUrl,
                )
            }
        }
        val tracks = all.values.toList()
        val playlists = LinkedHashMap<String, Playlist>()
        heroPlaylists(feed.shelves).forEach { playlists[it.id] = it }
        if (playlists.size < 8) {
            val extra = ArrayList<com.music.bitchord.data.model.HomeShelf>()
            for (browseId in listOf("FEmusic_explore", "FEmusic_new_releases")) {
                if (playlists.size >= 8) break
                val shelves = YtMusicRepository.homeSupplement(browseId).getOrNull().orEmpty()
                extra += shelves
                heroPlaylists(feed.shelves + extra).forEach { playlists.putIfAbsent(it.id, it) }
            }
        }
        if (tracks.isEmpty() && playlists.isEmpty()) return null
        return HomeFeed(
            greetingName = "Listener",
            heroTrack = tracks.firstOrNull(),
            heroPlaylists = playlists.values.take(8),
            recentlyPlayed = tracks.take(8),
            trending = tracks.drop(8).take(8).ifEmpty { tracks.take(6) },
        )
    }

    private fun heroPlaylists(shelves: List<com.music.bitchord.data.model.HomeShelf>): List<Playlist> {
        val out = LinkedHashMap<String, Playlist>()
        for (shelf in shelves) {
            for (item in shelf.items) {
                val id = item.browseId ?: continue
                // Playlists and generated mixes only; albums (MPRE), artists (UC),
                // liked (LM) and episode lists (SE) are not playlist recommendations.
                val isPlaylist = id.startsWith("VL") || id.startsWith("PL") ||
                    id.startsWith("RD") || id.startsWith("OL")
                if (!isPlaylist || id.startsWith("OLAK")) continue
                if (out.containsKey(id)) continue
                val subtitle = item.subtitle?.trim().orEmpty()
                out[id] = Playlist(
                    id = id,
                    provider = YT,
                    title = item.title,
                    description = subtitle.takeIf { it.isNotBlank() },
                    coverUrl = item.thumbnailUrl,
                    owner = subtitle.takeIf { it.isNotBlank() },
                )
            }
        }
        return out.values.take(10)
    }

    suspend fun search(query: String, filter: SearchFilter): SearchResults? {
        val bcFilter = when (filter) {
            SearchFilter.ALL -> BcFilter.ALL
            SearchFilter.SONGS -> BcFilter.SONGS
            SearchFilter.ARTISTS -> BcFilter.ARTISTS
            SearchFilter.ALBUMS -> BcFilter.ALBUMS
            SearchFilter.PLAYLISTS -> BcFilter.PLAYLISTS
        }
        val rows = YtMusicRepository.search(query, bcFilter).getOrNull() ?: return null
        val tracks = ArrayList<Track>()
        val artists = ArrayList<Artist>()
        val albums = ArrayList<Album>()
        val playlists = ArrayList<Playlist>()
        var top: SearchTopResult? = null

        for (row in rows) {
            when (row) {
                is BcResult.TopTrack -> {
                    val song = row.song
                    tracks += toTrack(song)
                    if (top == null && (filter == SearchFilter.ALL || filter == SearchFilter.SONGS)) {
                        val artistId = song.artistId
                        if (!artistId.isNullOrBlank()) {
                            top = SearchTopResult(
                                kind = DetailKind.ARTIST,
                                id = artistId,
                                title = song.title,
                                subtitle = song.artist,
                                provider = YT,
                                coverUrl = song.thumbnailUrl,
                            )
                        }
                    }
                }
                is BcResult.Track -> tracks += toTrack(row.song)
                is BcResult.Browse -> {
                    val item = row.item
                    when (item.type) {
                        BrowseType.ARTIST -> {
                            artists += Artist(
                                id = item.browseId,
                                provider = YT,
                                name = item.title,
                                imageUrl = item.thumbnailUrl,
                                subtitle = item.subtitle,
                            )
                            if (top == null && filter == SearchFilter.ALL) {
                                top = SearchTopResult(
                                    kind = DetailKind.ARTIST,
                                    id = item.browseId,
                                    title = item.title,
                                    subtitle = item.subtitle,
                                    provider = YT,
                                    coverUrl = item.thumbnailUrl,
                                )
                            }
                        }
                        BrowseType.ALBUM -> {
                            albums += Album(
                                id = item.browseId,
                                provider = YT,
                                title = item.title,
                                artist = item.subtitle,
                                coverUrl = item.thumbnailUrl,
                            )
                            if (top == null && filter == SearchFilter.ALL) {
                                top = SearchTopResult(
                                    kind = DetailKind.ALBUM,
                                    id = item.browseId,
                                    title = item.title,
                                    subtitle = item.subtitle,
                                    provider = YT,
                                    coverUrl = item.thumbnailUrl,
                                )
                            }
                        }
                        BrowseType.PLAYLIST -> {
                            playlists += Playlist(
                                id = item.browseId,
                                provider = YT,
                                title = item.title,
                                description = item.subtitle,
                                coverUrl = item.thumbnailUrl,
                                owner = item.subtitle,
                            )
                            if (top == null && filter == SearchFilter.ALL) {
                                top = SearchTopResult(
                                    kind = DetailKind.PLAYLIST,
                                    id = item.browseId,
                                    title = item.title,
                                    subtitle = item.subtitle,
                                    provider = YT,
                                    coverUrl = item.thumbnailUrl,
                                )
                            }
                        }
                        BrowseType.OTHER -> Unit
                    }
                }
            }
        }
        return SearchResults(
            query = query,
            top = if (filter == SearchFilter.ALL || filter == SearchFilter.SONGS) top else null,
            tracks = tracks,
            artists = artists,
            albums = albums,
            playlists = playlists,
        )
    }

    suspend fun detail(kind: DetailKind, id: String): MediaDetail? {
        return when (kind) {
            DetailKind.PLAYLIST, DetailKind.ALBUM -> browseDetail(kind, id)
            DetailKind.ARTIST -> artistDetail(id)
        }
    }

    private suspend fun browseDetail(kind: DetailKind, id: String): MediaDetail? {
        val browseId = if (kind == DetailKind.PLAYLIST && !id.startsWith("VL")) "VL$id" else id
        val page = YtMusicRepository.browseSongs(browseId).getOrNull()
        var songs = page?.songs.orEmpty()
        // Playlists with many entries (or albums served as a single shelf) can return
        // an empty first page; walk the continuation endpoint before giving up.
        if (songs.isEmpty()) {
            songs = runCatching { YtMusicRepository.allSongs(browseId).getOrNull() }.getOrNull().orEmpty()
        }
        if (songs.isEmpty()) songs = page?.suggested.orEmpty()
        if (songs.isEmpty()) {
            // Final safety net: search by the header title when the browse response
            // carried metadata but no playable rows.
            val headerTitle = page?.header?.title?.takeIf { it.isNotBlank() }
            if (headerTitle != null) {
                songs = searchSongs(headerTitle).filter { song ->
                    if (kind == DetailKind.ALBUM) {
                        song.albumName.equals(headerTitle, ignoreCase = true)
                    } else {
                        true
                    }
                }.take(50)
            }
        }
        if (songs.isEmpty()) return null
        val header = page?.header
        return MediaDetail(
            kind = kind,
            id = id,
            provider = YT,
            title = header?.title?.takeIf { it.isNotBlank() }
                ?: songs.firstNotNullOfOrNull { s -> s.albumName?.takeIf { it.isNotBlank() } }
                ?: if (kind == DetailKind.PLAYLIST) "Playlist" else "Album",
            subtitle = header?.subtitle.orEmpty(),
            coverUrl = header?.thumbnailUrl ?: songs.first().thumbnailUrl,
            description = page?.description,
            tracks = songs.map(::toTrack),
        )
    }

    private suspend fun artistDetail(id: String): MediaDetail? {
        val page = YtMusicRepository.artistPage(id).getOrNull()
        var songs = page?.songs.orEmpty()
        if (songs.isEmpty()) {
            page?.moreSongsBrowseId?.takeIf { it.isNotBlank() }?.let { moreId ->
                songs = runCatching { YtMusicRepository.allSongs(moreId).getOrNull() }.getOrNull().orEmpty()
                if (songs.isEmpty()) {
                    songs = runCatching { YtMusicRepository.browseSongs(moreId).getOrNull()?.songs }
                        .getOrNull().orEmpty()
                }
            }
        }
        if (songs.isEmpty()) {
            val landing = runCatching { YtMusicRepository.artistLanding(id).getOrNull() }.getOrNull()
            if (landing != null) {
                val landingSongs = landing.songs.ifEmpty {
                    landing.moreSongsBrowseId?.takeIf { it.isNotBlank() }?.let { moreId ->
                        runCatching { YtMusicRepository.allSongs(moreId).getOrNull() }.getOrNull().orEmpty()
                    }.orEmpty()
                }
                if (landingSongs.isNotEmpty()) {
                    songs = landingSongs
                    if (page == null) return buildArtistDetail(id, landing, songs)
                }
            }
        }
        val info = page ?: return null
        if (songs.isEmpty()) {
            val name = info.name?.takeIf { it.isNotBlank() } ?: return null
            songs = searchSongs(name).filter { song ->
                song.artistId == id || song.artist.equals(name, ignoreCase = true)
            }
            if (songs.isEmpty()) return null
        }
        return buildArtistDetail(id, info, songs)
    }

    private fun buildArtistDetail(
        id: String,
        page: com.music.bitchord.data.model.ArtistPage,
        songs: List<Song>,
    ): MediaDetail {
        val subtitle = listOfNotNull(page.monthlyListenerCount, page.subscriberCountText)
            .joinToString(" \u00B7 ")
            .ifBlank { "Artist" }
        return MediaDetail(
            kind = DetailKind.ARTIST,
            id = id,
            provider = YT,
            title = page.name?.takeIf { it.isNotBlank() } ?: "Artist",
            subtitle = subtitle,
            coverUrl = page.thumbnailUrl ?: songs.firstOrNull()?.thumbnailUrl,
            description = page.description,
            tracks = songs.map(::toTrack),
        )
    }

    private suspend fun searchSongs(query: String): List<Song> {
        val results = runCatching { YtMusicRepository.search(query, BcFilter.SONGS).getOrNull() }
            .getOrNull().orEmpty()
        return results.mapNotNull { result ->
            when (result) {
                is BcResult.TopTrack -> result.song
                is BcResult.Track -> result.song
                else -> null
            }
        }
    }

    suspend fun radio(videoId: String): List<Track>? {
        val songs = YtMusicRepository.radio(videoId).getOrNull() ?: return null
        val mapped = songs.map(::toTrack)
        return mapped.ifEmpty { null }
    }
}
