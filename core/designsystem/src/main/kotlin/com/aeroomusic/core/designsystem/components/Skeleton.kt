package com.aeroomusic.core.designsystem.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.theme.LocalAnimationsEnabled

/** Pulsing placeholder block used only inside Loading states. */
@Composable
fun AeroSkeleton(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    alpha: Float = 0.16f,
) {
    val animations = LocalAnimationsEnabled.current
    val pulseAlpha = if (animations) {
        val transition = rememberInfiniteTransition(label = "skeleton")
        val pulse by transition.animateFloat(
            initialValue = alpha * 0.55f,
            targetValue = alpha,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 1100,
                    easing = CubicBezierEasing(0.4f, 0f, 0.6f, 1f),
                ),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulse",
        )
        pulse
    } else {
        alpha
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = pulseAlpha)),
    )
}

@Composable
fun AeroSkeletonLine(
    modifier: Modifier = Modifier,
    widthFraction: Float = 0.6f,
    height: Dp = 14.dp,
) {
    AeroSkeleton(
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(height),
        shape = RoundedCornerShape(50),
    )
}
