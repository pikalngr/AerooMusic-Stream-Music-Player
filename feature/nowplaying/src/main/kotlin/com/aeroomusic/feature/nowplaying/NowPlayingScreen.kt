package com.aeroomusic.feature.nowplaying

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.components.AeroCoverArt
import com.aeroomusic.core.designsystem.components.AeroGlassSurface
import com.aeroomusic.core.designsystem.components.AeroIconButton
import com.aeroomusic.core.designsystem.components.AeroProgressSlider
import com.aeroomusic.core.designsystem.components.AeroSkeleton
import com.aeroomusic.core.designsystem.components.AeroSkeletonLine
import com.aeroomusic.core.designsystem.components.formatDuration
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.model.PlayerState
import com.aeroomusic.core.model.RepeatMode
import com.aeroomusic.core.model.UiState
import com.aeroomusic.core.ui.components.AeroTopBar
import com.aeroomusic.core.ui.state.EmptyState
import com.aeroomusic.core.ui.state.ErrorState
import com.aeroomusic.core.ui.state.OfflineState

@Composable
fun NowPlayingScreen(
    state: UiState<PlayerState>,
    onBack: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    modifier: Modifier = Modifier,
    sourceLabel: String = "YouTube Music",
    isLiked: Boolean = false,
    onToggleLike: () -> Unit = {},
    onOpenQueue: () -> Unit = {},
    queueCount: Int = 0,
    onOpenLyrics: () -> Unit = {},
    sleepTimerMinutes: Int? = null,
    onCycleTimer: () -> Unit = {},
    isDownloaded: Boolean = false,
    isDownloading: Boolean = false,
    onToggleDownload: () -> Unit = {},
    onRetry: () -> Unit = onTogglePlay,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        when (state) {
            is UiState.Content -> NowPlayingContent(
                state = state.data,
                sourceLabel = sourceLabel,
                isLiked = isLiked,
                onBack = onBack,
                onTogglePlay = onTogglePlay,
                onNext = onNext,
                onPrevious = onPrevious,
                onSeek = onSeek,
                onToggleShuffle = onToggleShuffle,
                onCycleRepeat = onCycleRepeat,
                onToggleLike = onToggleLike,
                onOpenQueue = onOpenQueue,
                queueCount = queueCount,
                onOpenLyrics = onOpenLyrics,
                sleepTimerMinutes = sleepTimerMinutes,
                onCycleTimer = onCycleTimer,
                isDownloaded = isDownloaded,
                isDownloading = isDownloading,
                onToggleDownload = onToggleDownload,
                bottomPadding = contentPadding.calculateBottomPadding(),
            )
            is UiState.Loading -> NowPlayingLoading(onBack = onBack, sourceLabel = sourceLabel)
            is UiState.Empty -> Column(Modifier.fillMaxSize()) {
                AeroTopBar(title = "Now Playing", subtitle = "Playing from $sourceLabel", onBack = onBack)
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    EmptyState(
                        title = "Nothing playing",
                        message = "Pick a song from Home or Search and Aeroomusic builds the queue around its genre.",
                        icon = Icons.Rounded.PlayArrow,
                    )
                }
            }
            is UiState.Offline -> Column(Modifier.fillMaxSize()) {
                AeroTopBar(title = "Now Playing", subtitle = "Playing from $sourceLabel", onBack = onBack)
                OfflineState(onRetry = onRetry)
            }
            is UiState.Error -> Column(Modifier.fillMaxSize()) {
                AeroTopBar(title = "Now Playing", subtitle = "Playing from $sourceLabel", onBack = onBack)
                ErrorState(message = state.message, onRetry = onRetry)
            }
        }
    }
}

@Composable
private fun NowPlayingContent(
    state: PlayerState,
    sourceLabel: String,
    isLiked: Boolean,
    onBack: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenQueue: () -> Unit,
    queueCount: Int,
    onOpenLyrics: () -> Unit,
    sleepTimerMinutes: Int?,
    onCycleTimer: () -> Unit,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    onToggleDownload: () -> Unit,
    bottomPadding: androidx.compose.ui.unit.Dp,
) {
    val track = state.current
    if (track == null) {
        Column(Modifier.fillMaxSize()) {
            AeroTopBar(title = "Now Playing", subtitle = "Playing from $sourceLabel", onBack = onBack)
            EmptyState(
                title = "Nothing playing",
                message = "Pick a song from Home or Search and Aeroomusic builds the queue around its genre.",
                icon = Icons.Rounded.PlayArrow,
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
        }
        return
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxHeight < 600.dp
        val coverSize = minOf(maxWidth - 72.dp, maxHeight * 0.34f, 320.dp)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = bottomPadding + 8.dp),
        ) {
            AeroTopBar(
                title = "Now Playing",
                subtitle = "Playing from $sourceLabel",
                onBack = onBack,
                actions = {
                    if (isDownloading) {
                        Box(
                            modifier = Modifier.size(44.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                color = AeroBrand.Blush,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    } else {
                        AeroIconButton(
                            icon = if (isDownloaded) Icons.Rounded.DownloadDone else Icons.Rounded.Download,
                            contentDescription = if (isDownloaded) "Remove download" else "Download",
                            onClick = onToggleDownload,
                            tint = if (isDownloaded) AeroBrand.Blush else AeroBrand.White,
                        )
                    }
                    AeroIconButton(
                        icon = Icons.Rounded.Lyrics,
                        contentDescription = "Lyrics",
                        onClick = onOpenLyrics,
                    )
                    AeroIconButton(
                        icon = Icons.Rounded.Timer,
                        contentDescription = sleepTimerMinutes?.let { "Sleep timer $it minutes" } ?: "Set sleep timer",
                        onClick = onCycleTimer,
                        tint = if (sleepTimerMinutes != null) AeroBrand.Blush else AeroBrand.White,
                    )
                    if (queueCount > 0) {
                        AeroIconButton(
                            icon = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = "Open queue, $queueCount songs",
                            onClick = onOpenQueue,
                        )
                    }
                },
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                AeroCoverArt(
                    imageUrl = track.coverUrl,
                    title = track.title,
                    modifier = Modifier
                        .size(coverSize)
                        .shadow(24.dp, RoundedCornerShape(30.dp), ambientColor = Color.Black.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(30.dp),
                    seed = track.album ?: track.title,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = AeroBrand.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            append(track.artist)
                            track.album?.let { append(" · $it") }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = AeroBrand.OnDarkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                AeroIconButton(
                    icon = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isLiked) "Remove from liked songs" else "Like this song",
                    onClick = onToggleLike,
                    tint = if (isLiked) AeroBrand.Blush else AeroBrand.White,
                )
            }

            Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
            val duration = if (state.durationMs > 0) state.durationMs else track.durationMs
            val progress = if (duration > 0) {
                (state.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            Column(Modifier.padding(horizontal = 24.dp)) {
                AeroProgressSlider(
                    progress = progress,
                    onSeek = onSeek,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = duration > 0,
                )
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatDuration(state.positionMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = AeroBrand.OnDarkMuted,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = formatDuration(duration),
                        style = MaterialTheme.typography.labelMedium,
                        color = AeroBrand.OnDarkMuted,
                    )
                }
            }

            Spacer(Modifier.height(if (compact) 2.dp else 6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AeroIconButton(
                    icon = Icons.Rounded.Shuffle,
                    contentDescription = if (state.shuffle) "Shuffle on" else "Shuffle off",
                    onClick = onToggleShuffle,
                    tint = if (state.shuffle) AeroBrand.Blush else AeroBrand.White,
                )
                AeroIconButton(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous",
                    onClick = onPrevious,
                    modifier = Modifier.size(56.dp),
                    iconSize = 34.dp,
                )
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .shadow(14.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.35f))
                        .clip(CircleShape)
                        .background(AeroBrand.White)
                        .clickable(role = Role.Button, onClick = onTogglePlay),
                    contentAlignment = Alignment.Center,
                ) {
                    if (state.isBuffering) {
                        CircularProgressIndicator(
                            color = AeroBrand.Ink,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(28.dp),
                        )
                    } else {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (state.isPlaying) "Pause" else "Play",
                            tint = AeroBrand.Ink,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                }
                AeroIconButton(
                    icon = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    onClick = onNext,
                    modifier = Modifier.size(56.dp),
                    iconSize = 34.dp,
                )
                val repeatOn = state.repeatMode != RepeatMode.OFF
                AeroIconButton(
                    icon = if (state.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = when (state.repeatMode) {
                        RepeatMode.OFF -> "Repeat off"
                        RepeatMode.ONE -> "Repeat one"
                        RepeatMode.ALL -> "Repeat all"
                    },
                    onClick = onCycleRepeat,
                    tint = if (repeatOn) AeroBrand.Blush else AeroBrand.White,
                )
            }

            Spacer(Modifier.height(if (compact) 12.dp else 18.dp))
            AeroGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .clickable(role = Role.Button, onClick = onOpenQueue),
                shape = RoundedCornerShape(26.dp),
                color = AeroBrand.White.copy(alpha = 0.12f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = null,
                        tint = AeroBrand.White,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Up next",
                        style = MaterialTheme.typography.labelLarge,
                        color = AeroBrand.White,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (queueCount > 0) "$queueCount songs" else "Queue is empty",
                        style = MaterialTheme.typography.labelMedium,
                        color = AeroBrand.OnDarkMuted,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun NowPlayingLoading(onBack: () -> Unit, sourceLabel: String) {
    Column(Modifier.fillMaxSize()) {
        AeroTopBar(title = "Now Playing", subtitle = "Playing from $sourceLabel", onBack = onBack)
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(8.dp))
            AeroSkeleton(modifier = Modifier.size(240.dp), shape = RoundedCornerShape(30.dp))
            Spacer(Modifier.height(24.dp))
            AeroSkeletonLine(widthFraction = 0.55f, height = 20.dp)
            Spacer(Modifier.height(8.dp))
            AeroSkeletonLine(widthFraction = 0.35f, height = 13.dp)
            Spacer(Modifier.height(28.dp))
            AeroSkeleton(modifier = Modifier.fillMaxWidth().height(14.dp), shape = RoundedCornerShape(7.dp))
            Spacer(Modifier.height(30.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AeroSkeleton(modifier = Modifier.size(44.dp), shape = CircleShape)
                AeroSkeleton(modifier = Modifier.size(44.dp), shape = CircleShape)
                AeroSkeleton(modifier = Modifier.size(76.dp), shape = CircleShape)
                AeroSkeleton(modifier = Modifier.size(44.dp), shape = CircleShape)
                AeroSkeleton(modifier = Modifier.size(44.dp), shape = CircleShape)
            }
        }
    }
}
