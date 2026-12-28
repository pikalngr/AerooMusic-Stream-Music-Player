package com.aeroomusic.feature.onboarding

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.aeroomusic.core.designsystem.components.AeroBackground
import com.aeroomusic.core.designsystem.theme.AeroTheme
import com.aeroomusic.core.designsystem.theme.CoverPalette
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.UiState

@Composable
private fun OnboardingFrame(state: UiState<OnboardingState>) {
    AeroTheme {
        AeroBackground(palette = CoverPalette.Lagoon) {
            OnboardingScreen(
                state = state,
                onSelectProvider = {},
                onContinue = {},
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Preview(name = "Onboarding · YouTube Music picked", widthDp = 390, heightDp = 900)
@Composable
private fun OnboardingYtmPreview() =
    OnboardingFrame(UiState.Content(OnboardingState(selectedProvider = ProviderId.YOUTUBE_MUSIC)))

@Preview(name = "Onboarding · Spotify picked", widthDp = 390, heightDp = 900)
@Composable
private fun OnboardingSpotifyPreview() =
    OnboardingFrame(UiState.Content(OnboardingState(selectedProvider = ProviderId.YOUTUBE_MUSIC)))

@Preview(name = "Onboarding · Nothing picked", widthDp = 390, heightDp = 900)
@Composable
private fun OnboardingNonePreview() =
    OnboardingFrame(UiState.Content(OnboardingState(selectedProvider = null)))

@Preview(name = "Onboarding · Loading", widthDp = 390, heightDp = 900)
@Composable
private fun OnboardingLoadingPreview() = OnboardingFrame(UiState.Loading)

@Preview(name = "Onboarding · Empty", widthDp = 390, heightDp = 900)
@Composable
private fun OnboardingEmptyPreview() = OnboardingFrame(UiState.Empty)

@Preview(name = "Onboarding · Error", widthDp = 390, heightDp = 900)
@Composable
private fun OnboardingErrorPreview() =
    OnboardingFrame(UiState.Error("Could not reach the music sources."))

@Preview(name = "Onboarding · Offline", widthDp = 390, heightDp = 900)
@Composable
private fun OnboardingOfflinePreview() = OnboardingFrame(UiState.Offline)

@Preview(name = "Onboarding · Small screen", widthDp = 320, heightDp = 568)
@Composable
private fun OnboardingSmallPreview() =
    OnboardingFrame(UiState.Content(OnboardingState(selectedProvider = ProviderId.YOUTUBE_MUSIC)))
