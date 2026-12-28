package com.aeroomusic.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.theme.AeroBrand
import kotlin.math.roundToInt

/**
 * Thin playback slider with a 48dp-tall touch lane. While dragging, the
 * thumb follows the finger and [onSeek] fires once at release.
 */
@Composable
fun AeroProgressSlider(
    progress: Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeColor: Color = AeroBrand.White,
    trackColor: Color = Color.White.copy(alpha = 0.28f),
    thumbColor: Color = AeroBrand.White,
) {
    val clamped = progress.coerceIn(0f, 1f)
    var dragValue by remember { mutableStateOf<Float?>(null) }
    val currentOnSeek by rememberUpdatedState(onSeek)
    val shown = (dragValue ?: clamped).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(shown, 0f..1f)
                if (enabled) {
                    setProgress { target ->
                        currentOnSeek(target.coerceIn(0f, 1f))
                        true
                    }
                }
            },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .then(
                    if (enabled) {
                        Modifier.pointerInput(Unit) {
                            detectTapGestures { offset ->
                                currentOnSeek((offset.x / size.width).coerceIn(0f, 1f))
                            }
                        }
                    } else {
                        Modifier
                    },
                )
                .then(
                    if (enabled) {
                        Modifier.pointerInput(Unit) {
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    dragValue = (offset.x / size.width).coerceIn(0f, 1f)
                                },
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    val next = ((dragValue ?: clamped) + dragAmount / size.width).coerceIn(0f, 1f)
                                    dragValue = next
                                },
                                onDragEnd = {
                                    dragValue?.let { currentOnSeek(it) }
                                    dragValue = null
                                },
                                onDragCancel = { dragValue = null },
                            )
                        }
                    } else {
                        Modifier
                    },
                ),
        ) {
            val trackHeight = 3.dp.toPx()
            val thumbRadius = 5.dp.toPx()
            val cy = size.height / 2f
            val trackY = cy - trackHeight / 2f
            val inset = thumbRadius
            val usable = (size.width - inset * 2f).coerceAtLeast(1f)

            drawRoundRect(
                color = trackColor,
                topLeft = Offset(inset, trackY),
                size = Size(usable, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
            )
            if (shown > 0f) {
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(inset, trackY),
                    size = Size(usable * shown, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
                )
            }
            val thumbX = inset + usable * shown
            drawCircle(color = thumbColor.copy(alpha = 0.28f), radius = thumbRadius * 1.8f, center = Offset(thumbX, cy))
            drawCircle(color = thumbColor, radius = thumbRadius, center = Offset(thumbX, cy))
        }
    }
}

/** Formats milliseconds as m:ss (or h:mm:ss for long tracks). */
fun formatDuration(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000.0).roundToInt()
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}

/** Compact duration label for lists: 3:22, or 1:02:10. */
@Composable
fun AeroDurationText(ms: Long, modifier: Modifier = Modifier, color: Color = AeroBrand.OnDarkMuted) {
    Text(
        text = formatDuration(ms),
        color = color,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier,
    )
}

