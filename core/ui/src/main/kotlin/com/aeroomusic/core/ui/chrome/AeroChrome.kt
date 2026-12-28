package com.aeroomusic.core.ui.chrome

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.graphics.graphicsLayer
import com.aeroomusic.core.designsystem.theme.AeroMotion
import com.aeroomusic.core.designsystem.theme.LocalAnimationsEnabled
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.components.AeroCoverArt
import com.aeroomusic.core.designsystem.components.AeroGlassSurface
import com.aeroomusic.core.designsystem.theme.AeroBrand
import com.aeroomusic.core.model.Track

data class MiniPlayerData(
    val track: Track,
    val isPlaying: Boolean,
    val progress: Float,
    val isBuffering: Boolean = false,
)

@Composable
fun AeroChrome(
    selectedTab: BottomTab,
    onTabSelected: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
    miniPlayer: MiniPlayerData? = null,
    onMiniPlayerClick: () -> Unit = {},
    onMiniPlayerToggle: () -> Unit = {},
    onMiniPlayerNext: () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val chromeHeight = 64.dp + 12.dp + (if (miniPlayer != null) 80.dp else 0.dp)
    val bottomInset = navBarBottom + chromeHeight + 12.dp

    Box(modifier.fillMaxSize()) {
        content(PaddingValues(bottom = bottomInset))

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height((if (miniPlayer != null) 196.dp else 120.dp) + navBarBottom)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            AeroBrand.Deep.copy(alpha = 0.72f),
                            AeroBrand.Deep.copy(alpha = 0.92f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = navBarBottom + 10.dp),
        ) {
            AnimatedVisibility(
                visible = miniPlayer != null,
                enter = if (animationsEnabled) {
                    fadeIn(tween(240, easing = AeroMotion.IosEasing)) +
                        slideInVertically(
                            animationSpec = spring(
                                dampingRatio = 0.9f,
                                stiffness = 320f,
                                visibilityThreshold = IntOffset(1, 1),
                            ),
                        ) { it / 2 }
                } else {
                    EnterTransition.None
                },
                exit = if (animationsEnabled) {
                    fadeOut(tween(180, easing = AeroMotion.IosEasing)) +
                        slideOutVertically(
                            animationSpec = tween(220, easing = AeroMotion.IosEasing),
                        ) { it / 2 }
                } else {
                    ExitTransition.None
                },
                label = "miniPlayer",
            ) {
                Column {
                    miniPlayer?.let { data ->
                        AeroMiniPlayer(
                            data = data,
                            onClick = onMiniPlayerClick,
                            onToggle = onMiniPlayerToggle,
                            onNext = onMiniPlayerNext,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            AeroBottomNav(
                selected = selectedTab,
                onSelected = onTabSelected,
            )
        }
    }
}

@Composable
fun AeroBottomNav(
    selected: BottomTab,
    onSelected: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    AeroGlassSurface(
        modifier = modifier.fillMaxWidth().height(64.dp),
        shape = RoundedCornerShape(32.dp),
        color = AeroBrand.Deep.copy(alpha = 0.84f),
        borderColor = AeroBrand.White.copy(alpha = 0.26f),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomTab.entries.forEach { tab ->
                NavItem(
                    tab = tab,
                    selected = tab == selected,
                    onClick = { onSelected(tab) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun RowScope.NavItem(
    tab: BottomTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animationsEnabled = LocalAnimationsEnabled.current
    val contentTarget = if (selected) AeroBrand.Teal else AeroBrand.White
    val containerTarget = if (selected) AeroBrand.Card else Color.Transparent
    val contentColor = if (animationsEnabled) {
        animateColorAsState(
            targetValue = contentTarget,
            animationSpec = tween(260, easing = AeroMotion.IosEasing),
            label = "navItemColor",
        ).value
    } else contentTarget
    val containerColor = if (animationsEnabled) {
        animateColorAsState(
            targetValue = containerTarget,
            animationSpec = tween(280, easing = AeroMotion.IosEasing),
            label = "navItemContainer",
        ).value
    } else containerTarget
    val iconScale = if (animationsEnabled) {
        animateFloatAsState(
            targetValue = if (selected) 1f else 0.92f,
            animationSpec = spring(
                dampingRatio = 0.85f,
                stiffness = 320f,
                visibilityThreshold = 0.01f,
            ),
            label = "navItemScale",
        ).value
    } else 1f
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(26.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .semantics {
                role = Role.Tab
                this.selected = selected
                contentDescription = tab.label
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                scaleX = iconScale
                scaleY = iconScale
            },
        ) {
            Icon(
                imageVector = tab.icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = tab.label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun AeroMiniPlayer(
    data: MiniPlayerData,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AeroGlassSurface(
        modifier = modifier.fillMaxWidth().height(68.dp),
        shape = RoundedCornerShape(24.dp),
        color = AeroBrand.Deep.copy(alpha = 0.86f),
        borderColor = AeroBrand.White.copy(alpha = 0.28f),
    ) {
        Box(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxSize().clickable(onClick = onClick).padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AeroCoverArt(
                    imageUrl = data.track.coverUrl,
                    title = data.track.title,
                    modifier = Modifier.size(46.dp),
                    shape = RoundedCornerShape(12.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = data.track.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = AeroBrand.White,
                        fontWeight = FontWeight.W800,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = data.track.artist,
                        style = MaterialTheme.typography.labelMedium,
                        color = AeroBrand.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onToggle),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AeroBrand.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (data.isBuffering) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = AeroBrand.Teal,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = if (data.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (data.isPlaying) "Pause" else "Play",
                                tint = AeroBrand.Teal,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onNext),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = AeroBrand.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            if (data.progress > 0f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(2.dp)
                        .background(AeroBrand.White.copy(alpha = 0.18f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(data.progress.coerceIn(0f, 1f))
                            .height(2.dp)
                            .background(AeroBrand.Blush),
                    )
                }
            }
        }
    }
}

@Suppress("unused")
private val MiniPlayerHeight: Dp = 68.dp
