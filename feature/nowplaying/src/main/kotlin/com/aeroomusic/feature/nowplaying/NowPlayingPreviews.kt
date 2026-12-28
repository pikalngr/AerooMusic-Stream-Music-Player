package com.aeroomusic.feature.nowplaying

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.aeroomusic.core.designsystem.components.AeroBackground
import com.aeroomusic.core.designsystem.theme.AeroTheme
import com.aeroomusic.core.designsystem.theme.CoverPalette
import com.aeroomusic.core.model.PlayerState
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.RepeatMode
import com.aeroomusic.core.model.Track
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.chrome.AeroChrome
import com.aeroomusic.core.ui.chrome.BottomTab

/** Preview-only fixtures. */
object NowPlayingPreviewData {
    private val provider = ProviderId.YOUTUBE_MUSIC
    val track = Track(
        id = "preview-too-sweet",
        provider = provider,
        title = "Too Sweet",
        artist = "Hozier",
        album = "Unreal Unearth",
        durationMs = 205_000,
    )
    val playing = PlayerState(
        current = track,
        isPlaying = true,
        positionMs = 62_000,
        durationMs = 205_000,
        shuffle = true,
        repeatMode = RepeatMode.ALL,
        queueSize = 12,
    )
    val paused = playing.copy(isPlaying = false, shuffle = false, repeatMode = RepeatMode.ONE)
    val buffering = playing.copy(isPlaying = false, isBuffering = true)
}

@Composable
private fun NowPlayingFrame(
    state: UiState<PlayerState>,
    palette: CoverPalette = CoverPalette.Rose,
    liked: Boolean = false,
    miniPlayer: Boolean = false,
) {
    AeroTheme {
        AeroBackground(palette = palette) {
            AeroChrome(
                selectedTab = BottomTab.HOME,
                onTabSelected = {},
                modifier = Modifier.fillMaxSize(),
            ) { padding ->
                NowPlayingScreen(
                    state = state,
                    onBack = {},
                    onTogglePlay = {},
                    onNext = {},
                    onPrevious = {},
                    onSeek = {},
                    onToggleShuffle = {},
                    onCycleRepeat = {},
                    isLiked = liked,
                    queueCount = if (state is UiState.Content) state.data.queueSize else 0,
                    contentPadding = padding,
                )
            }
        }
    }
}

@Preview(name = "Now Playing · Playing (rose cover)", widthDp = 390, heightDp = 900)
@Composable
private fun NowPlayingPlayingPreview() =
    NowPlayingFrame(UiState.Content(NowPlayingPreviewData.playing), CoverPalette.Rose, liked = true)

@Preview(name = "Now Playing · Paused (lagoon cover)", widthDp = 390, heightDp = 900)
@Composable
private fun NowPlayingPausedPreview() =
    NowPlayingFrame(UiState.Content(NowPlayingPreviewData.paused), CoverPalette.Lagoon)

@Preview(name = "Now Playing · Buffering", widthDp = 390, heightDp = 900)
@Composable
private fun NowPlayingBufferingPreview() =
    NowPlayingFrame(UiState.Content(NowPlayingPreviewData.buffering), CoverPalette.Moss)

@Preview(name = "Now Playing · Loading", widthDp = 390, heightDp = 900)
@Composable
private fun NowPlayingLoadingPreview() = NowPlayingFrame(UiState.Loading, CoverPalette.Sage)

@Preview(name = "Now Playing · Empty", widthDp = 390, heightDp = 900)
@Composable
private fun NowPlayingEmptyPreview() = NowPlayingFrame(UiState.Empty, CoverPalette.Sage)

@Preview(name = "Now Playing · Error", widthDp = 390, heightDp = 900)
@Composable
private fun NowPlayingErrorPreview() =
    NowPlayingFrame(UiState.Error("Stream link expired. Tap play to try again."), CoverPalette.Sage)

@Preview(name = "Now Playing · Offline", widthDp = 390, heightDp = 900)
@Composable
private fun NowPlayingOfflinePreview() = NowPlayingFrame(UiState.Offline, CoverPalette.Sage)

@Preview(name = "Now Playing · Small screen", widthDp = 320, heightDp = 568)
@Composable
private fun NowPlayingSmallPreview() =
    NowPlayingFrame(UiState.Content(NowPlayingPreviewData.playing), CoverPalette.Rose)
