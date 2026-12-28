package com.aeroomusic.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.components.AeroGhostButton
import com.aeroomusic.core.designsystem.components.AeroGlassSurface
import com.aeroomusic.core.designsystem.components.AeroLogo
import com.aeroomusic.core.designsystem.components.AeroPrimaryButton
import com.aeroomusic.core.designsystem.components.AeroSkeleton
import com.aeroomusic.core.designsystem.components.AeroSkeletonLine
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.state.EmptyState
import com.aeroomusic.core.ui.state.ErrorState
import com.aeroomusic.core.ui.state.OfflineState

data class OnboardingState(
    val selectedProvider: ProviderId? = null,
)

@Composable
fun OnboardingScreen(
    state: UiState<OnboardingState>,
    onSelectProvider: (ProviderId) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(bottom = contentPadding.calculateBottomPadding()),
    ) {
        when (state) {
            is UiState.Content -> OnboardingContent(
                selected = state.data.selectedProvider,
                onSelectProvider = onSelectProvider,
                onContinue = onContinue,
            )
            UiState.Loading -> OnboardingLoading()
            UiState.Empty -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    title = "No music source available",
                    message = "YouTube Music is not ready on this device right now.",
                )
            }
            UiState.Offline -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                OfflineState(onRetry = onRetry)
            }
            is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                ErrorState(message = state.message, onRetry = onRetry)
            }
        }
    }
}

@Composable
private fun OnboardingContent(
    selected: ProviderId?,
    onSelectProvider: (ProviderId) -> Unit,
    onContinue: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(22.dp))
        AeroLogo(markSize = 56.dp, showWordmark = false)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "AerooMusic",
            style = MaterialTheme.typography.headlineMedium,
            color = AeroBrand.White,
        )
        Spacer(Modifier.height(26.dp))
        Text(
            text = "Your music.\nOne player. Zero clutter.",
            style = MaterialTheme.typography.displaySmall,
            color = AeroBrand.White,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "AerooMusic streams straight from YouTube Music. No account, no setup.",
            style = MaterialTheme.typography.bodyMedium,
            color = AeroBrand.OnDarkMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        Spacer(Modifier.height(26.dp))

        ProviderChoiceCard(
            provider = ProviderId.YOUTUBE_MUSIC,
            description = "Search, browse, and stream straight from YouTube Music. No Google login needed.",
            chips = listOf("No login", "Background play", "Auto queue"),
            icon = Icons.Rounded.MusicNote,
            selected = selected == ProviderId.YOUTUBE_MUSIC,
            onClick = { onSelectProvider(ProviderId.YOUTUBE_MUSIC) },
        )

        Spacer(Modifier.height(16.dp))
        AeroGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = AeroBrand.White.copy(alpha = 0.1f),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = AeroBrand.OnDarkMuted,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Streamed by AerooMusic \u00B7 no account needed.",
                    style = MaterialTheme.typography.labelMedium,
                    color = AeroBrand.OnDarkMuted,
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        AeroPrimaryButton(
            text = if (selected == null) "Continue" else "Continue with ${selected.displayName}",
            onClick = onContinue,
            enabled = selected != null,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Personal build · not sold, not on the Play Store",
            style = MaterialTheme.typography.labelSmall,
            color = AeroBrand.White.copy(alpha = 0.65f),
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun ProviderChoiceCard(
    provider: ProviderId,
    description: String,
    chips: List<String>,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val container = if (selected) AeroBrand.White.copy(alpha = 0.24f) else AeroBrand.White.copy(alpha = 0.1f)
    val border = if (selected) AeroBrand.White.copy(alpha = 0.95f) else AeroBrand.White.copy(alpha = 0.22f)
    val accent = AeroBrand.YouTubeRed
    AeroGlassSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .clickable(role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        color = container,
        borderColor = border,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(AeroBrand.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = AeroBrand.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = provider.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = AeroBrand.White,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(accent),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Streamed by AerooMusic",
                            style = MaterialTheme.typography.labelSmall,
                            color = AeroBrand.OnDarkMuted,
                        )
                    }
                }
                RadioMark(selected = selected)
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = AeroBrand.OnDarkMuted,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                chips.forEach { chip ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AeroBrand.White.copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = chip,
                            style = MaterialTheme.typography.labelSmall,
                            color = AeroBrand.White,
                            fontWeight = FontWeight.W700,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RadioMark(selected: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(26.dp)
            .clip(CircleShape)
            .border(
                width = 2.dp,
                color = if (selected) AeroBrand.White else AeroBrand.White.copy(alpha = 0.5f),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Box(
                Modifier
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(AeroBrand.Blush),
            )
        }
    }
}

@Composable
private fun OnboardingLoading() {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(40.dp))
        AeroSkeleton(modifier = Modifier.size(56.dp), shape = CircleShape)
        Spacer(Modifier.height(20.dp))
        AeroSkeletonLine(widthFraction = 0.7f, height = 28.dp)
        Spacer(Modifier.height(10.dp))
        AeroSkeletonLine(widthFraction = 0.55f, height = 14.dp)
        Spacer(Modifier.height(32.dp))
        AeroSkeleton(modifier = Modifier.fillMaxWidth().height(190.dp), shape = RoundedCornerShape(28.dp))
        Spacer(Modifier.height(14.dp))
        AeroSkeleton(modifier = Modifier.fillMaxWidth().height(190.dp), shape = RoundedCornerShape(28.dp))
        Spacer(Modifier.height(24.dp))
        AeroSkeleton(modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(28.dp))
    }
}

/** Small helper used by previews and error paths where a retry is offered. */
@Composable
fun OnboardingRetryButton(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    AeroGhostButton(text = "Try again", onClick = onRetry, modifier = modifier)
}

@Suppress("unused")
private val Transparent = Color.Transparent
