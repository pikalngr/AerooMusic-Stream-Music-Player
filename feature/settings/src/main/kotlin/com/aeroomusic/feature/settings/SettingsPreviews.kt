package com.aeroomusic.feature.settings

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.aeroomusic.core.designsystem.components.AeroBackground
import com.aeroomusic.core.designsystem.theme.AeroTheme
import com.aeroomusic.core.designsystem.theme.CoverPalette
import com.aeroomusic.core.model.ProviderAccount
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.chrome.AeroChrome
import com.aeroomusic.core.ui.chrome.BottomTab
import com.aeroomusic.core.ui.chrome.MiniPlayerData
import com.aeroomusic.core.model.Track
import com.aeroomusic.core.model.ProviderId as P

/** Preview-only fixtures. */
object SettingsPreviewData {
    val ytMusic = SettingsUiState(
        provider = ProviderId.YOUTUBE_MUSIC,
        account = ProviderAccount(provider = ProviderId.YOUTUBE_MUSIC, isSignedIn = false),
    )
    val spotify = SettingsUiState(
        provider = ProviderId.YOUTUBE_MUSIC,
        account = ProviderAccount(
            provider = ProviderId.YOUTUBE_MUSIC,
            isSignedIn = true,
            displayName = "Samuel Amyan",
            planLabel = "Premium",
        ),
        dynamicCoverColors = true,
        autoQueueEnabled = false,
    )
    val switchDialog = spotify.copy(pendingSwitch = ProviderId.YOUTUBE_MUSIC)
    val miniPlayer = MiniPlayerData(
        track = Track(
            id = "preview-too-sweet",
            provider = ProviderId.YOUTUBE_MUSIC,
            title = "Too Sweet",
            artist = "Hozier",
            durationMs = 205_000,
        ),
        isPlaying = true,
        progress = 0.4f,
    )
}

@Composable
private fun SettingsFrame(state: UiState<SettingsUiState>) {
    AeroTheme {
        AeroBackground(palette = CoverPalette.Sage) {
            AeroChrome(
                selectedTab = BottomTab.SETTINGS,
                onTabSelected = {},
                modifier = Modifier.fillMaxSize(),
                miniPlayer = if (state is UiState.Content) SettingsPreviewData.miniPlayer else null,
            ) { padding ->
                SettingsScreen(
                    state = state,
                    onDynamicColorsChange = {},
                    onAutoQueueChange = {},
                    contentPadding = padding,
                )
            }
        }
    }
}

@Preview(name = "Settings · YouTube Music active", widthDp = 390, heightDp = 900)
@Composable
private fun SettingsYtPreview() = SettingsFrame(UiState.Content(SettingsPreviewData.ytMusic))

@Preview(name = "Settings · Spotify connected", widthDp = 390, heightDp = 900)
@Composable
private fun SettingsSpotifyPreview() = SettingsFrame(UiState.Content(SettingsPreviewData.spotify))

@Preview(name = "Settings · Switch confirmation", widthDp = 390, heightDp = 900)
@Composable
private fun SettingsSwitchDialogPreview() = SettingsFrame(UiState.Content(SettingsPreviewData.switchDialog))

@Preview(name = "Settings · Loading", widthDp = 390, heightDp = 900)
@Composable
private fun SettingsLoadingPreview() = SettingsFrame(UiState.Loading)

@Preview(name = "Settings · Empty", widthDp = 390, heightDp = 900)
@Composable
private fun SettingsEmptyPreview() = SettingsFrame(UiState.Empty)

@Preview(name = "Settings · Error", widthDp = 390, heightDp = 900)
@Composable
private fun SettingsErrorPreview() = SettingsFrame(UiState.Error("Could not load settings."))

@Preview(name = "Settings · Offline", widthDp = 390, heightDp = 900)
@Composable
private fun SettingsOfflinePreview() = SettingsFrame(UiState.Offline)
