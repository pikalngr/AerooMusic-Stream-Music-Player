package com.aeroomusic.core.ui.state

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.components.AeroGhostButton
import com.aeroomusic.core.designsystem.components.AeroPrimaryButton
import com.aeroomusic.core.designsystem.components.AeroSkeleton
import com.aeroomusic.core.designsystem.components.AeroSkeletonLine
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.model.UiState

@Composable
fun AeroStatePanel(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    accent: Color = AeroBrand.White,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(CircleShape)
                .background(AeroBrand.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(34.dp),
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = AeroBrand.White,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = AeroBrand.OnDarkMuted,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(22.dp))
            AeroPrimaryButton(
                text = actionLabel,
                onClick = onAction,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            Spacer(Modifier.height(10.dp))
            AeroGhostButton(
                text = secondaryActionLabel,
                onClick = onSecondaryAction,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun EmptyState(
    title: String = "Nothing here yet",
    message: String = "When there is something to show, it will land here.",
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.Refresh,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    AeroStatePanel(
        icon = icon,
        title = title,
        message = message,
        modifier = modifier,
        actionLabel = actionLabel,
        onAction = onAction,
    )
}

@Composable
fun ErrorState(
    message: String = "We could not load this right now. Check your connection and try again.",
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    AeroStatePanel(
        icon = Icons.Rounded.ErrorOutline,
        title = "Something went wrong",
        message = message,
        modifier = modifier,
        accent = AeroBrand.Blush,
        actionLabel = if (onRetry != null) "Try again" else null,
        onAction = onRetry,
    )
}

@Composable
fun OfflineState(
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    AeroStatePanel(
        icon = Icons.Rounded.WifiOff,
        title = "You are offline",
        message = "Reconnect to keep the music going. Downloaded items stay available.",
        modifier = modifier,
        accent = AeroBrand.Amber,
        actionLabel = if (onRetry != null) "Retry" else null,
        onAction = onRetry,
    )
}

@Composable
fun DefaultLoadingSkeleton(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
        AeroSkeleton(modifier = Modifier.fillMaxWidth().height(150.dp), shape = RoundedCornerShape(28.dp))
        Spacer(Modifier.height(22.dp))
        AeroSkeletonLine(widthFraction = 0.4f, height = 18.dp)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) {
                Column(Modifier.weight(1f)) {
                    AeroSkeleton(modifier = Modifier.fillMaxWidth().height(92.dp), shape = RoundedCornerShape(18.dp))
                    Spacer(Modifier.height(8.dp))
                    AeroSkeletonLine(widthFraction = 0.8f, height = 12.dp)
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        AeroSkeletonLine(widthFraction = 0.35f, height = 18.dp)
        Spacer(Modifier.height(12.dp))
        repeat(4) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AeroSkeleton(modifier = Modifier.size(48.dp), shape = RoundedCornerShape(12.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    AeroSkeletonLine(widthFraction = 0.7f, height = 13.dp)
                    Spacer(Modifier.height(6.dp))
                    AeroSkeletonLine(widthFraction = 0.45f, height = 11.dp)
                }
            }
        }
    }
}

/**
 * Single place that maps [UiState] to the shared loading / empty / error / offline presentations.
 * Screens pass their own content; everything else stays visually consistent across features.
 */
@Composable
fun <T> StateHost(
    state: UiState<T>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    loading: @Composable () -> Unit = { DefaultLoadingSkeleton() },
    emptyTitle: String = "Nothing here yet",
    emptyMessage: String = "When there is something to show, it will land here.",
    emptyIcon: ImageVector = Icons.Rounded.Refresh,
    emptyActionLabel: String? = null,
    onEmptyAction: (() -> Unit)? = null,
    content: @Composable (T) -> Unit,
) {
    when (state) {
        UiState.Loading -> loading()
        UiState.Empty -> EmptyState(
            title = emptyTitle,
            message = emptyMessage,
            icon = emptyIcon,
            actionLabel = emptyActionLabel,
            onAction = onEmptyAction,
            modifier = modifier,
        )
        UiState.Offline -> OfflineState(modifier = modifier, onRetry = onRetry)
        is UiState.Error -> ErrorState(message = state.message, modifier = modifier, onRetry = onRetry)
        is UiState.Content -> content(state.data)
    }
}
