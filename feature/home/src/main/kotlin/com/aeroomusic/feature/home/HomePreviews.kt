package com.aeroomusic.feature.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.aeroomusic.core.designsystem.components.AeroBackground
import com.aeroomusic.core.designsystem.theme.AeroTheme
import com.aeroomusic.core.designsystem.theme.CoverPalette
import com.aeroomusic.core.model.HomeFeed
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.Track
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.chrome.AeroChrome
import com.aeroomusic.core.ui.chrome.BottomTab
import com.aeroomusic.core.ui.chrome.MiniPlayerData

/** Preview-only fixtures. Runtime screens receive real data from the provider. */
object HomePreviewData {
    private val provider = ProviderId.YOUTUBE_MUSIC

    val tooSweet = Track(
        id = "preview-too-sweet",
        provider = provider,
        title = "Too Sweet",
        artist = "Hozier",
        album = "Unreal Unearth: Unheard",
        durationMs = 205_000,
    )
    val experience = Track(
        id = "preview-experience",
        provider = provider,
        title = "Experience",
        artist = "Ludovico Einaudi",
        album = "In a Time Lapse",
        durationMs = 315_000,
    )
    val goldenHour = Track(
        id = "preview-golden-hour",
        provider = provider,
        title = "Golden Hour",
        artist = "JVKE",
        album = "this is what ___ feels like",
        durationMs = 209_000,
    )
    val tehHijau = Track(
        id = "preview-teh-hijau",
        provider = provider,
        title = "Teh Hijau",
        artist = "Tulus",
        album = "Manusia",
        durationMs = 214_000,
    )
    val aphrodite = Track(
        id = "preview-aphrodite",
        provider = provider,
        title = "Aphrodite",
        artist = "The Ridleys",
        album = "Aphrodite",
        durationMs = 232_000,
    )
    val hatiHati = Track(
        id = "preview-hati-hati",
        provider = provider,
        title = "Hati-Hati di Jalan",
        artist = "Tulus",
        album = "Manusia",
        durationMs = 258_000,
    )
    val monokrom = Track(
        id = "preview-monokrom",
        provider = provider,
        title = "Monokrom",
        artist = "Tulus",
        album = "Monokrom",
        durationMs = 224_000,
    )
    val interaksi = Track(
        id = "preview-interaksi",
        provider = provider,
        title = "Interaksi",
        artist = "Tulus",
        album = "Manusia",
        durationMs = 197_000,
    )
    val diri = Track(
        id = "preview-diri",
        provider = provider,
        title = "Diri",
        artist = "Tulus",
        album = "Manusia",
        durationMs = 243_000,
    )

    val feed = HomeFeed(
        greetingName = "Samuel Amyan",
        heroTitle = "Discover Your Sound",
        heroSubtitle = "Today's Playlist",
        heroTrack = tooSweet,
        recentlyPlayed = listOf(experience, goldenHour, aphrodite, tehHijau),
        trending = listOf(tooSweet, experience, aphrodite, goldenHour, tehHijau, hatiHati),
    )
    val miniPlayer = MiniPlayerData(track = tooSweet, isPlaying = true, progress = 0.16f)
}

@Composable
private fun HomeFrame(
    state: UiState<HomeFeed>,
    showMiniPlayer: Boolean = state is UiState.Content,
) {
    AeroTheme {
        AeroBackground(palette = CoverPalette.Sage) {
            AeroChrome(
                selectedTab = BottomTab.HOME,
                onTabSelected = {},
                modifier = Modifier.fillMaxSize(),
                miniPlayer = if (showMiniPlayer) HomePreviewData.miniPlayer else null,
            ) { padding ->
                HomeScreen(
                    state = state,
                    onTrackClick = {},
                    contentPadding = padding,
                )
            }
        }
    }
}

@Preview(name = "Home · Content", widthDp = 390, heightDp = 900)
@Composable
private fun HomeContentPreview() = HomeFrame(UiState.Content(HomePreviewData.feed))

@Preview(name = "Home · Loading", widthDp = 390, heightDp = 900)
@Composable
private fun HomeLoadingPreview() = HomeFrame(UiState.Loading, showMiniPlayer = false)

@Preview(name = "Home · Empty", widthDp = 390, heightDp = 900)
@Composable
private fun HomeEmptyPreview() = HomeFrame(UiState.Empty, showMiniPlayer = false)

@Preview(name = "Home · Error", widthDp = 390, heightDp = 900)
@Composable
private fun HomeErrorPreview() =
    HomeFrame(UiState.Error("YouTube Music did not answer in time."), showMiniPlayer = false)

@Preview(name = "Home · Offline", widthDp = 390, heightDp = 900)
@Composable
private fun HomeOfflinePreview() = HomeFrame(UiState.Offline, showMiniPlayer = false)

@Preview(name = "Home · Small screen", widthDp = 320, heightDp = 568)
@Composable
private fun HomeSmallPreview() = HomeFrame(UiState.Content(HomePreviewData.feed))
