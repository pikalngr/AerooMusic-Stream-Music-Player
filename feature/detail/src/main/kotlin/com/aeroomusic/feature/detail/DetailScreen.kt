package com.aeroomusic.feature.detail

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.components.AeroCircleIconButton
import com.aeroomusic.core.designsystem.components.AeroCoverArt
import com.aeroomusic.core.designsystem.components.AeroGlassSurface
import com.aeroomusic.core.designsystem.components.AeroIconButton
import com.aeroomusic.core.designsystem.components.AeroPrimaryButton
import com.aeroomusic.core.designsystem.components.AeroSkeleton
import com.aeroomusic.core.designsystem.components.AeroSkeletonLine
import com.aeroomusic.core.designsystem.components.formatDuration
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.model.DetailKind
import com.aeroomusic.core.model.MediaDetail
import com.aeroomusic.core.model.ProviderId
import com.aeroomusic.core.model.Track
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.components.AeroTopBar
import com.aeroomusic.core.ui.state.EmptyState
import com.aeroomusic.core.ui.state.ErrorState
import com.aeroomusic.core.ui.state.OfflineState

@Composable
fun DetailScreen(
    state: UiState<MediaDetail>,
    onBack: () -> Unit,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier,
    onPlayAll: () -> Unit = {},
    onShuffleAll: () -> Unit = {},
    onOpenExternal: (String) -> Unit = {},
    onRetry: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp),
    downloadedIds: Set<String> = emptySet(),
    downloadingIds: Set<String> = emptySet(),
    onToggleDownload: (Track) -> Unit = {},
    onPlayNext: (Track) -> Unit = {},
    onAddToQueue: (Track) -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        when (state) {
            is UiState.Content -> DetailContent(
                detail = state.data,
                onBack = onBack,
                onTrackClick = onTrackClick,
                onPlayAll = onPlayAll,
                onShuffleAll = onShuffleAll,
                onOpenExternal = onOpenExternal,
                bottomPadding = contentPadding.calculateBottomPadding() + 20.dp,
                downloadedIds = downloadedIds,
                downloadingIds = downloadingIds,
                onToggleDownload = onToggleDownload,
                onPlayNext = onPlayNext,
                onAddToQueue = onAddToQueue,
            )
            is UiState.Loading -> DetailLoading(onBack = onBack)
            is UiState.Empty -> Column(Modifier.fillMaxSize()) {
                AeroTopBar(title = "", onBack = onBack)
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    EmptyState(
                        title = "Nothing to open",
                        message = "This page has no tracks or metadata to show right now.",
                    )
                }
            }
            is UiState.Offline -> Column(Modifier.fillMaxSize()) {
                AeroTopBar(title = "", onBack = onBack)
                OfflineState(onRetry = onRetry)
            }
            is UiState.Error -> Column(Modifier.fillMaxSize()) {
                AeroTopBar(title = "", onBack = onBack)
                ErrorState(message = state.message, onRetry = onRetry)
            }
        }
    }
}

@Composable
private fun DetailContent(
    detail: MediaDetail,
    onBack: () -> Unit,
    onTrackClick: (Track) -> Unit,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
    onOpenExternal: (String) -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
    downloadedIds: Set<String>,
    downloadingIds: Set<String>,
    onToggleDownload: (Track) -> Unit,
    onPlayNext: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = bottomPadding),
    ) {
        AeroTopBar(
            title = "",
            onBack = onBack,
            actions = {
                val externalUrl = detail.externalUrl
                if (!externalUrl.isNullOrBlank()) {
                    AeroIconButton(
                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open original page",
                        onClick = { onOpenExternal(externalUrl) },
                    )
                }
            },
        )

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(4.dp))
            val coverShape = if (detail.kind == DetailKind.ARTIST) CircleShape else RoundedCornerShape(28.dp)
            AeroCoverArt(
                imageUrl = detail.coverUrl,
                title = detail.title,
                modifier = Modifier
                    .size(212.dp)
                    .shadow(18.dp, coverShape, ambientColor = Color.Black.copy(alpha = 0.35f)),
                shape = coverShape,
                placeholderIcon = if (detail.kind == DetailKind.ARTIST) Icons.Rounded.Person else null,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                text = detail.kind.label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = AeroBrand.Blush,
                fontWeight = FontWeight.W800,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = detail.title,
                style = MaterialTheme.typography.headlineMedium,
                color = AeroBrand.White,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = detail.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = AeroBrand.OnDarkMuted,
                textAlign = TextAlign.Center,
            )
            val description = detail.description
            if (!description.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AeroBrand.OnDarkMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AeroPrimaryButton(
                text = if (detail.kind == DetailKind.ARTIST) "Play artist" else "Play",
                onClick = onPlayAll,
                modifier = Modifier.weight(1f),
                enabled = detail.tracks.isNotEmpty(),
                leadingIcon = Icons.Rounded.PlayArrow,
            )
            AeroCircleIconButton(
                icon = Icons.Rounded.Shuffle,
                contentDescription = "Shuffle play",
                onClick = onShuffleAll,
                size = 56.dp,
                iconSize = 24.dp,
                containerColor = AeroBrand.Card,
                contentColor = AeroBrand.Ink,
                borderColor = Color.Transparent,
                enabled = detail.tracks.isNotEmpty(),
            )
        }

        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${detail.tracks.size} songs",
                style = MaterialTheme.typography.titleMedium,
                color = AeroBrand.White,
                modifier = Modifier.weight(1f),
            )
            val totalMs = detail.tracks.sumOf { it.durationMs }
            if (totalMs > 0) {
                Text(
                    text = formatTotalDuration(totalMs),
                    style = MaterialTheme.typography.labelMedium,
                    color = AeroBrand.OnDarkMuted,
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        if (detail.tracks.isEmpty()) {
            EmptyState(
                title = "No songs here",
                message = "This ${detail.kind.label.lowercase()} has no playable tracks listed.",
                modifier = Modifier.padding(top = 16.dp, start = 20.dp, end = 20.dp),
            )
        } else {
            detail.tracks.forEachIndexed { index, track ->
                DetailTrackRow(
                    index = index + 1,
                    track = track,
                    onClick = { onTrackClick(track) },
                    downloaded = track.id in downloadedIds,
                    downloading = track.id in downloadingIds,
                    onToggleDownload = { onToggleDownload(track) },
                    onPlayNext = { onPlayNext(track) },
                    onAddToQueue = { onAddToQueue(track) },
                )
            }
        }
    }
}

@Composable
private fun DetailTrackRow(
    index: Int,
    track: Track,
    onClick: () -> Unit,
    downloaded: Boolean,
    downloading: Boolean,
    onToggleDownload: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = index.toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelMedium,
            color = AeroBrand.OnDarkMuted,
            modifier = Modifier.width(30.dp),
        )
        AeroCoverArt(
            imageUrl = track.coverUrl,
            title = track.title,
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(12.dp),
            seed = track.album ?: track.title,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleSmall,
                color = AeroBrand.White,
                fontWeight = FontWeight.W800,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    append(track.artist)
                    if (track.explicit) append(" · E")
                },
                style = MaterialTheme.typography.labelMedium,
                color = AeroBrand.OnDarkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = formatDuration(track.durationMs),
            style = MaterialTheme.typography.labelMedium,
            color = AeroBrand.OnDarkMuted,
        )
        if (downloading) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = AeroBrand.Blush,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onToggleDownload),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (downloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                    contentDescription = if (downloaded) {
                        "Remove download of ${track.title}"
                    } else {
                        "Download ${track.title}"
                    },
                    tint = if (downloaded) AeroBrand.Blush else AeroBrand.OnDarkMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { menuOpen = true },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "More actions for ${track.title}",
                    tint = AeroBrand.OnDarkMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
            ) {
                DropdownMenuItem(
                    text = { Text("Play next") },
                    onClick = {
                        menuOpen = false
                        onPlayNext()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Add to queue") },
                    onClick = {
                        menuOpen = false
                        onAddToQueue()
                    },
                )
            }
        }
    }
}


@Composable
private fun DetailLoading(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        AeroTopBar(title = "", onBack = onBack)
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AeroSkeleton(modifier = Modifier.size(212.dp), shape = RoundedCornerShape(28.dp))
            Spacer(Modifier.height(18.dp))
            AeroSkeletonLine(widthFraction = 0.6f, height = 24.dp)
            Spacer(Modifier.height(10.dp))
            AeroSkeletonLine(widthFraction = 0.4f, height = 14.dp)
            Spacer(Modifier.height(26.dp))
            AeroSkeleton(modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(28.dp))
            Spacer(Modifier.height(24.dp))
            repeat(5) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AeroSkeleton(modifier = Modifier.size(44.dp), shape = RoundedCornerShape(12.dp))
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
}

internal fun formatTotalDuration(ms: Long): String {
    val totalMinutes = ms / 60_000L
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return when {
        hours > 0 -> "${hours} hr ${minutes} min"
        else -> "$totalMinutes min"
    }
}
