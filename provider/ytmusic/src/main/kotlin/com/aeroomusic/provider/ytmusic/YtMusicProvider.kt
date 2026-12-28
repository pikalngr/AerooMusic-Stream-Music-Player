package com.aeroomusic.provider.ytmusic

import com.aeroomusic.core.datastore.SettingsRepository
import com.aeroomusic.core.model.Album
import com.aeroomusic.core.model.Artist
import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.HomeFeed
import com.aeroomusic.core.model.LibraryContent
import com.aeroomusic.core.model.MediaDetail
import com.aeroomusic.core.model.PlayerState
import com.aeroomusic.core.model.Playlist
import com.aeroomusic.core.model.ProviderAccount
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.RepeatMode
import com.aeroomusic.core.model.SearchFilter
import com.aeroomusic.core.model.SearchResults
import com.aeroomusic.core.model.Track
import com.aeroomusic.domain.provider.MusicProvider
import com.aeroomusic.domain.provider.QueueStrategy
import com.aeroomusic.provider.ytmusic.playback.YtPlaybackController
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * YouTube Music provider: InnerTube for metadata, NewPipeExtractor + Media3 for playback.
 * No Google login; "Library" is the on-device play history.
 */
@Singleton
class YtMusicProvider @Inject constructor(
    private val client: InnerTubeClient,
    private val playback: YtPlaybackController,
    private val settings: SettingsRepository,
) : MusicProvider {

    override val id: ProviderId = ProviderId.YOUTUBE_MUSIC
    override val queueStrategy: QueueStrategy = QueueStrategy.APPEND_PLAYLIST
    override val playerState: StateFlow<PlayerState> = playback.state

    override suspend fun account(): ProviderAccount = ProviderAccount(
        provider = ProviderId.YOUTUBE_MUSIC,
        isSignedIn = true,
        displayName = "Local listener",
        planLabel = "No login",
    )

    override suspend fun signIn(): ProviderAccount = account()

    override suspend fun signOut() {
        // No Google account is used by design.
    }

    override suspend fun home(): HomeFeed {
        catalog { BitChordCatalog.home() }?.let { return it }
        val response = client.post("browse") { put("browseId", "FEmusic_home") }
        return InnerTubeParsers.parseHome(response)
    }

    override suspend fun search(query: String, filter: SearchFilter): SearchResults {
        if (query.isBlank()) return SearchResults(query = query)
        catalog { BitChordCatalog.search(query, filter) }?.let { return it }
        val response = client.post("search") { put("query", query) }
        return filterResults(InnerTubeParsers.parseSearch(response, query), filter)
    }

    override suspend fun library(): LibraryContent {
        val tracks = recentTracks()
        if (tracks.isEmpty()) return LibraryContent()
        val playlists = listOf(
            Playlist(
                id = LOCAL_RECENT_ID,
                provider = ProviderId.YOUTUBE_MUSIC,
                title = "Recently played",
                description = "Songs played on this device",
                coverUrl = tracks.first().coverUrl,
                trackCount = tracks.size,
                owner = "You",
            ),
        )
        val artists = tracks.distinctBy { artistKey(it.artist) }.take(12).map { t ->
            Artist(
                id = localArtistId(t.artist),
                provider = ProviderId.YOUTUBE_MUSIC,
                name = t.artist,
                imageUrl = t.coverUrl,
                subtitle = "From your history",
            )
        }
        val albums = tracks.mapNotNull { t ->
            t.album?.takeIf { it.isNotBlank() }?.let { album ->
                Album(
                    id = localAlbumId(album),
                    provider = ProviderId.YOUTUBE_MUSIC,
                    title = album,
                    artist = t.artist,
                    coverUrl = t.coverUrl,
                    trackCount = tracks.count { it.album == album },
                )
            }
        }.distinctBy { it.id }.take(12)
        return LibraryContent(playlists = playlists, artists = artists, albums = albums)
    }

    override suspend fun detail(kind: DetailKind, id: String): MediaDetail {
        val local = localDetail(kind, id)
        if (local != null) return local
        catalog { BitChordCatalog.detail(kind, id) }?.let { return it }
        val browseId = when (kind) {
            DetailKind.PLAYLIST -> if (id.startsWith("VL")) id else "VL$id"
            else -> id
        }
        val response = client.post("browse") { put("browseId", browseId) }
        return InnerTubeParsers.parseDetail(response, kind, id)
    }

    override suspend fun radio(track: Track): List<Track> {
        catalog { BitChordCatalog.radio(track.id) }?.let { return it }
        val response = client.post("next") {
            put("videoId", track.id)
            put("playlistId", "RDAMVM${track.id}")
            put("isAudioOnly", true)
            put("enablePersistentPlaylistPanel", true)
        }
        return InnerTubeParsers.parseRadio(response, track.id)
    }

    override suspend fun play(track: Track) = playback.playTrack(track)

    override suspend fun playAll(tracks: List<Track>) {
        if (tracks.isEmpty()) return
        playback.playTrack(tracks.first(), tracks.drop(1))
    }

    override suspend fun pause() = playback.pause()

    override suspend fun resume() = playback.resume()

    override suspend fun seekTo(positionMs: Long) = playback.seekTo(positionMs)

    override suspend fun next() = playback.next()

    override suspend fun previous() = playback.previous()

    override suspend fun appendQueue(tracks: List<Track>) {
        playback.appendQueue(tracks)
    }

    override suspend fun enqueueNext(track: Track) = playback.enqueueNext(track)

    override suspend fun removeQueueItem(index: Int) = playback.removeQueueItem(index)

    override suspend fun moveQueueItem(from: Int, to: Int) = playback.moveQueueItem(from, to)

    override suspend fun clearUpcoming() = playback.clearUpcoming()

    override suspend fun stop() = playback.stop()

    override suspend fun setShuffle(enabled: Boolean) = playback.setShuffle(enabled)

    override suspend fun setRepeat(mode: RepeatMode) = playback.setRepeat(mode)

    override suspend fun setPlaybackSpeed(speed: Float) = playback.setPlaybackSpeed(speed)

    override suspend fun setSkipSilence(enabled: Boolean) = playback.setSkipSilence(enabled)

    override suspend fun setEqualizerPreset(preset: String) = playback.setEqualizerPreset(preset)

    // ------------------------------------------------------------- local ops

    private suspend fun recentTracks(): List<Track> {
        val json = settings.settings.first().recentTracksJson
        return SettingsRepository.decodeTracks(json).filter { it.provider == ProviderId.YOUTUBE_MUSIC }
    }

    private suspend fun localDetail(kind: DetailKind, id: String): MediaDetail? {
        if (kind == DetailKind.PLAYLIST && id == LOCAL_LIKED_ID) {
            val liked = settings.settings.first().likedTracks.filter { it.provider == ProviderId.YOUTUBE_MUSIC }
            if (liked.isEmpty()) return null
            return MediaDetail(
                kind = DetailKind.PLAYLIST,
                id = id,
                provider = ProviderId.YOUTUBE_MUSIC,
                title = "Liked songs",
                subtitle = "Saved on this phone \u00B7 ${liked.size} songs",
                coverUrl = liked.first().coverUrl,
                description = "Every song you liked, stored offline on this device.",
                tracks = liked,
            )
        }
        val tracks = recentTracks()
        if (tracks.isEmpty()) return null
        return when {
            kind == DetailKind.PLAYLIST && id == LOCAL_RECENT_ID -> MediaDetail(
                kind = DetailKind.PLAYLIST,
                id = id,
                provider = ProviderId.YOUTUBE_MUSIC,
                title = "Recently played",
                subtitle = "Played on this phone \u00B7 ${tracks.size} songs",
                coverUrl = tracks.first().coverUrl,
                description = "On-device history. No Google account needed.",
                tracks = tracks,
            )
            kind == DetailKind.ARTIST && id.startsWith(LOCAL_ARTIST_PREFIX) -> {
                val key = id.removePrefix(LOCAL_ARTIST_PREFIX)
                val filtered = tracks.filter { artistKey(it.artist) == key }
                if (filtered.isEmpty()) null else MediaDetail(
                    kind = DetailKind.ARTIST,
                    id = id,
                    provider = ProviderId.YOUTUBE_MUSIC,
                    title = filtered.first().artist,
                    subtitle = "Artist \u00B7 from your history",
                    coverUrl = filtered.first().coverUrl,
                    tracks = filtered,
                )
            }
            kind == DetailKind.ALBUM && id.startsWith(LOCAL_ALBUM_PREFIX) -> {
                val key = id.removePrefix(LOCAL_ALBUM_PREFIX)
                val filtered = tracks.filter { it.album?.let { album -> albumKey(album) } == key }
                if (filtered.isEmpty()) null else MediaDetail(
                    kind = DetailKind.ALBUM,
                    id = id,
                    provider = ProviderId.YOUTUBE_MUSIC,
                    title = filtered.first().album ?: "Album",
                    subtitle = "${filtered.first().artist} \u00B7 from your history",
                    coverUrl = filtered.first().coverUrl,
                    tracks = filtered,
                )
            }
            else -> null
        }
    }

    private fun filterResults(results: SearchResults, filter: SearchFilter): SearchResults = when (filter) {
        SearchFilter.ALL -> results
        SearchFilter.SONGS -> results.copy(top = null, artists = emptyList(), albums = emptyList(), playlists = emptyList())
        SearchFilter.ARTISTS -> results.copy(top = null, tracks = emptyList(), albums = emptyList(), playlists = emptyList())
        SearchFilter.ALBUMS -> results.copy(top = null, tracks = emptyList(), artists = emptyList(), playlists = emptyList())
        SearchFilter.PLAYLISTS -> results.copy(top = null, tracks = emptyList(), artists = emptyList(), albums = emptyList())
    }

    private suspend fun <T> catalog(block: suspend () -> T?): T? = try {
        block()
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (_: Throwable) {
        null
    }

    private fun artistKey(name: String) = name.lowercase().trim()
    private fun albumKey(name: String) = name.lowercase().trim()
    private fun localArtistId(name: String) = "$LOCAL_ARTIST_PREFIX${artistKey(name)}"
    private fun localAlbumId(name: String) = "$LOCAL_ALBUM_PREFIX${albumKey(name)}"

    companion object {
        const val LOCAL_RECENT_ID = "local-recent"
        const val LOCAL_LIKED_ID = "local-liked"
        private const val LOCAL_ARTIST_PREFIX = "local-artist:"
        private const val LOCAL_ALBUM_PREFIX = "local-album:"
    }
}
