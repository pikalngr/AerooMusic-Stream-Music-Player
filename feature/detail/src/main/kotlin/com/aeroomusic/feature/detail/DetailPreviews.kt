package com.aeroomusic.feature.detail

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.aeroomusic.core.designsystem.components.AeroBackground
import com.aeroomusic.core.designsystem.theme.AeroTheme
import com.aeroomusic.core.designsystem.theme.CoverPalette
import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.MediaDetail
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.Track
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.chrome.AeroChrome
import com.aeroomusic.core.ui.chrome.BottomTab

/** Preview-only fixtures. */
object DetailPreviewData {
    private val yt = ProviderId.YOUTUBE_MUSIC
    private val sp = ProviderId.YOUTUBE_MUSIC

    private val tulusTracks = listOf(
        Track(id = "d-1", provider = yt, title = "Teh Hijau", artist = "Tulus", album = "Manusia", durationMs = 214_000),
        Track(id = "d-2", provider = yt, title = "Hati-Hati di Jalan", artist = "Tulus", album = "Manusia", durationMs = 258_000),
        Track(id = "d-3", provider = yt, title = "Monokrom", artist = "Tulus", album = "Monokrom", durationMs = 224_000),
        Track(id = "d-4", provider = yt, title = "Interaksi", artist = "Tulus", album = "Manusia", durationMs = 197_000),
        Track(id = "d-5", provider = yt, title = "Diri", artist = "Tulus", album = "Manusia", durationMs = 231_000),
    )

    val playlist = MediaDetail(
        kind = DetailKind.PLAYLIST,
        id = "preview-playlist",
        provider = yt,
        title = "Discover Your Sound",
        subtitle = "Aeroomusic · 24 songs · 1 hr 32 min",
        description = "Built from your last pick. The genre anchor stays on Indonesian pop while the queue refills itself.",
        tracks = tulusTracks,
        externalUrl = null,
    )

    val spotifyAlbum = MediaDetail(
        kind = DetailKind.ALBUM,
        id = "preview-spotify-album",
        provider = sp,
        title = "Unreal Unearth",
        subtitle = "Hozier · 2023 · 16 songs",
        description = "Third studio album. Playback stays inside the Spotify app on this device.",
        tracks = listOf(
            Track(id = "s-1", provider = sp, title = "Too Sweet", artist = "Hozier", album = "Unreal Unearth", durationMs = 205_000),
            Track(id = "s-2", provider = sp, title = "Eat Your Young", artist = "Hozier", album = "Unreal Unearth", durationMs = 217_000),
            Track(id = "s-3", provider = sp, title = "Francesca", artist = "Hozier", album = "Unreal Unearth", durationMs = 269_000),
        ),
        externalUrl = "https://open.spotify.com/album/preview",
    )

    val artist = MediaDetail(
        kind = DetailKind.ARTIST,
        id = "preview-artist-tulus",
        provider = yt,
        title = "Tulus",
        subtitle = "Artist · Indonesian singer-songwriter",
        description = "Making music since 2011, known for warm baritone vocals and storytelling pop.",
        tracks = tulusTracks,
        externalUrl = null,
    )

    val emptyTracks = playlist.copy(tracks = emptyList())
}

@Composable
private fun DetailFrame(state: UiState<MediaDetail>) {
    AeroTheme {
        AeroBackground(palette = CoverPalette.Lagoon) {
            AeroChrome(
                selectedTab = BottomTab.HOME,
                onTabSelected = {},
                modifier = Modifier.fillMaxSize(),
            ) { padding ->
                DetailScreen(
                    state = state,
                    onBack = {},
                    onTrackClick = {},
                    contentPadding = padding,
                )
            }
        }
    }
}

@Preview(name = "Detail · Playlist", widthDp = 390, heightDp = 900)
@Composable
private fun DetailPlaylistPreview() = DetailFrame(UiState.Content(DetailPreviewData.playlist))

@Preview(name = "Detail · Spotify album", widthDp = 390, heightDp = 900)
@Composable
private fun DetailSpotifyPreview() = DetailFrame(UiState.Content(DetailPreviewData.spotifyAlbum))

@Preview(name = "Detail · Artist", widthDp = 390, heightDp = 900)
@Composable
private fun DetailArtistPreview() = DetailFrame(UiState.Content(DetailPreviewData.artist))

@Preview(name = "Detail · No tracks", widthDp = 390, heightDp = 900)
@Composable
private fun DetailNoTracksPreview() = DetailFrame(UiState.Content(DetailPreviewData.emptyTracks))

@Preview(name = "Detail · Loading", widthDp = 390, heightDp = 900)
@Composable
private fun DetailLoadingPreview() = DetailFrame(UiState.Loading)

@Preview(name = "Detail · Empty", widthDp = 390, heightDp = 900)
@Composable
private fun DetailEmptyPreview() = DetailFrame(UiState.Empty)

@Preview(name = "Detail · Error", widthDp = 390, heightDp = 900)
@Composable
private fun DetailErrorPreview() = DetailFrame(UiState.Error("This playlist is not available in your library."))

@Preview(name = "Detail · Offline", widthDp = 390, heightDp = 900)
@Composable
private fun DetailOfflinePreview() = DetailFrame(UiState.Offline)

@Preview(name = "Detail · Small screen", widthDp = 320, heightDp = 568)
@Composable
private fun DetailSmallPreview() = DetailFrame(UiState.Content(DetailPreviewData.playlist))
