package com.aeroomusic.feature.queue

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.components.AeroCard
import com.aeroomusic.core.designsystem.components.AeroCoverArt
import com.aeroomusic.core.designsystem.components.AeroGlassSurface
import com.aeroomusic.core.designsystem.components.AeroSkeleton
import com.aeroomusic.core.designsystem.components.AeroSkeletonLine
import com.aeroomusic.core.designsystem.components.AeroTag
import com.aeroomusic.core.designsystem.components.formatDuration
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.model.QueueEntry
import com.aeroomusic.core.model.QueueSource
import com.aeroomusic.core.model.QueueState
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.components.AeroTopBar
import com.aeroomusic.core.ui.state.EmptyState
import com.aeroomusic.core.ui.state.ErrorState
import com.aeroomusic.core.ui.state.OfflineState

@Composable
fun QueueScreen(
    state: UiState<QueueState>,
    onBack: () -> Unit,
    onEntryClick: (QueueEntry) -> Unit,
    modifier: Modifier = Modifier,
    sourceLabel: String = "YouTube Music",
    onClearQueue: () -> Unit = {},
    onRetry: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onPlayNext: (String) -> Unit = {},
    onMove: (String, Int) -> Unit = { _, _ -> },
    onRemove: (String) -> Unit = {},
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        when (state) {
            is UiState.Content -> QueueContent(
                state = state.data,
                sourceLabel = sourceLabel,
                onBack = onBack,
                onEntryClick = onEntryClick,
                onClearQueue = onClearQueue,
                bottomPadding = contentPadding.calculateBottomPadding(),
                onPlayNext = onPlayNext,
                onMove = onMove,
                onRemove = onRemove,
            )
            UiState.Loading -> QueueLoading(sourceLabel = sourceLabel, onBack = onBack)
            UiState.Empty -> Column(Modifier.fillMaxSize()) {
                AeroTopBar(title = "Up next", subtitle = "Playing from $sourceLabel", onBack = onBack)
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    EmptyState(
                        title = "Queue is clear",
                        message = "Pick a song and AerooMusic lines up the next tracks around its genre.",
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    )
                }
            }
            UiState.Offline -> Column(Modifier.fillMaxSize()) {
                AeroTopBar(title = "Up next", subtitle = "Playing from $sourceLabel", onBack = onBack)
                OfflineState(onRetry = onRetry)
            }
            is UiState.Error -> Column(Modifier.fillMaxSize()) {
                AeroTopBar(title = "Up next", subtitle = "Playing from $sourceLabel", onBack = onBack)
                ErrorState(message = state.message, onRetry = onRetry)
            }
        }
    }
}

@Composable
private fun QueueContent(
    state: QueueState,
    sourceLabel: String,
    onBack: () -> Unit,
    onEntryClick: (QueueEntry) -> Unit,
    onClearQueue: () -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onPlayNext: (String) -> Unit,
    onMove: (String, Int) -> Unit,
    onRemove: (String) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        AeroTopBar(title = "Up next", subtitle = "Playing from $sourceLabel", onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = bottomPadding + 18.dp),
        ) {
            Spacer(Modifier.height(6.dp))
            AnchorCard(state)
            Spacer(Modifier.height(14.dp))

            state.nowPlaying?.let { now ->
                NowPlayingRow(now)
                Spacer(Modifier.height(14.dp))
            }

            state.stoppedReason?.let { reason ->
                StoppedNotice(reason)
                Spacer(Modifier.height(14.dp))
            }

            val upcoming = state.upcoming
            if (upcoming.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Coming up",
                        style = MaterialTheme.typography.titleMedium,
                        color = AeroBrand.White,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(onClick = onClearQueue)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Clear",
                            style = MaterialTheme.typography.labelLarge,
                            color = AeroBrand.Blush,
                        )
                    }
                }
                upcoming.forEachIndexed { index, entry ->
                    QueueRow(
                        index = index,
                        entry = entry,
                        hasPrevious = index > 0,
                        hasNext = index < upcoming.lastIndex,
                        onClick = { onEntryClick(entry) },
                        onPlayNext = { onPlayNext(entry.id) },
                        onMoveUp = { onMove(entry.id, -1) },
                        onMoveDown = { onMove(entry.id, 1) },
                        onRemove = { onRemove(entry.id) },
                    )
                }
            } else if (state.stoppedReason == null) {
                Spacer(Modifier.height(8.dp))
                AeroGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = AeroBrand.White.copy(alpha = 0.1f),
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = null,
                            tint = AeroBrand.OnDarkMuted,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "No upcoming songs yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = AeroBrand.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "AerooMusic adds matches from the same genre as the queue plays.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AeroBrand.OnDarkMuted,
                        )
                    }
                }
            }

            if (state.anchorGenre != null && state.stoppedReason == null) {
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Autorenew,
                        contentDescription = null,
                        tint = AeroBrand.OnDarkMuted,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Refills by itself when ${state.refillThreshold} songs remain.",
                        style = MaterialTheme.typography.labelMedium,
                        color = AeroBrand.OnDarkMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun AnchorCard(state: QueueState) {
    AeroCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .then(Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    AeroTag(
                        text = "ANCHOR",
                        containerColor = AeroBrand.Ink,
                        contentColor = AeroBrand.White,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Genre anchor",
                    style = MaterialTheme.typography.labelLarge,
                    color = AeroBrand.InkMuted,
                )
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = AeroBrand.OnDarkMuted,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Locked to your pick",
                        style = MaterialTheme.typography.labelSmall,
                        color = AeroBrand.OnDarkMuted,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = state.anchorGenre ?: "Detecting genre\u2026",
                style = MaterialTheme.typography.headlineSmall,
                color = AeroBrand.White,
            )
            state.anchorTrackTitle?.let { title ->
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "From \u201C$title\u201D",
                    style = MaterialTheme.typography.bodySmall,
                    color = AeroBrand.OnDarkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (state.anchorSubGenres.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    state.anchorSubGenres.take(4).forEach { sub ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .then(Modifier)
                                .padding(vertical = 0.dp),
                        ) {
                            AeroTag(
                                text = sub,
                                containerColor = AeroBrand.White.copy(alpha = 0.14f),
                                contentColor = AeroBrand.White,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NowPlayingRow(entry: QueueEntry) {
    AeroGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = AeroBrand.White.copy(alpha = 0.18f),
        borderColor = AeroBrand.White.copy(alpha = 0.35f),
        contentPadding = PaddingValues(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AeroCoverArt(
                imageUrl = entry.track.coverUrl,
                title = entry.track.title,
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(13.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = entry.track.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = AeroBrand.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = entry.track.artist,
                    style = MaterialTheme.typography.labelMedium,
                    color = AeroBrand.OnDarkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            AeroTag(
                text = if (entry.source == QueueSource.USER_PICK) "Your pick" else "Now playing",
                containerColor = AeroBrand.White.copy(alpha = 0.16f),
                contentColor = AeroBrand.White,
            )
        }
    }
}

@Composable
private fun StoppedNotice(reason: String) {
    AeroGlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = AeroBrand.Blush.copy(alpha = 0.16f),
        borderColor = AeroBrand.Blush.copy(alpha = 0.65f),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = AeroBrand.Blush,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "Queue stopped",
                    style = MaterialTheme.typography.titleSmall,
                    color = AeroBrand.White,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = AeroBrand.OnDarkMuted,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Pick another song to start a fresh anchor.",
                    style = MaterialTheme.typography.labelMedium,
                    color = AeroBrand.Blush,
                )
            }
        }
    }
}

@Composable
private fun QueueRow(
    index: Int,
    entry: QueueEntry,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onClick: () -> Unit,
    onPlayNext: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = (index + 1).toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelMedium,
            color = AeroBrand.OnDarkMuted.copy(alpha = 0.8f),
            modifier = Modifier.width(28.dp),
        )
        AeroCoverArt(
            imageUrl = entry.track.coverUrl,
            title = entry.track.title,
            modifier = Modifier.size(46.dp),
            shape = RoundedCornerShape(13.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = entry.track.title,
                style = MaterialTheme.typography.titleSmall,
                color = AeroBrand.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = entry.track.artist,
                    style = MaterialTheme.typography.labelMedium,
                    color = AeroBrand.OnDarkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                entry.matchedGenre?.let { genre ->
                    Text(
                        text = " · $genre",
                        style = MaterialTheme.typography.labelMedium,
                        color = AeroBrand.Blush,
                        maxLines = 1,
                    )
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            entry.matchScore?.let { score ->
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = AeroBrand.Blush,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(Modifier.height(2.dp))
            }
            Text(
                text = formatDuration(entry.track.durationMs),
                style = MaterialTheme.typography.labelMedium,
                color = AeroBrand.OnDarkMuted,
            )
        }
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { menuOpen = true },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Queue actions for ${entry.track.title}",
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
                if (hasPrevious) {
                    DropdownMenuItem(
                        text = { Text("Move up") },
                        onClick = {
                            menuOpen = false
                            onMoveUp()
                        },
                    )
                }
                if (hasNext) {
                    DropdownMenuItem(
                        text = { Text("Move down") },
                        onClick = {
                            menuOpen = false
                            onMoveDown()
                        },
                    )
                }
                DropdownMenuItem(
                    text = { Text("Remove from queue") },
                    onClick = {
                        menuOpen = false
                        onRemove()
                    },
                )
            }
        }
    }
}

@Composable
private fun QueueLoading(sourceLabel: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        AeroTopBar(title = "Up next", subtitle = "Playing from $sourceLabel", onBack = onBack)
        Column(Modifier.padding(horizontal = 20.dp)) {
            AeroSkeleton(
                modifier = Modifier.fillMaxWidth().height(150.dp),
                shape = RoundedCornerShape(24.dp),
            )
            Spacer(Modifier.height(18.dp))
            repeat(5) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AeroSkeleton(modifier = Modifier.size(46.dp), shape = RoundedCornerShape(13.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        AeroSkeletonLine(widthFraction = 0.62f, height = 14.dp)
                        Spacer(Modifier.height(8.dp))
                        AeroSkeletonLine(widthFraction = 0.4f, height = 11.dp)
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }
}
