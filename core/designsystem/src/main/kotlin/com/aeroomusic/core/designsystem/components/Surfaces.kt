package com.aeroomusic.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aeroomusic.core.designsystem.theme.AeroBrand

/** Frosted pill/card used for bottom navigation, chips, and the mini player. */
@Composable
fun AeroGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    color: Color = Color.White.copy(alpha = 0.16f),
    borderColor: Color = Color.White.copy(alpha = 0.24f),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = AeroBrand.White,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

/** Frosted dark glass card used for hero/feature surfaces over the AeroBackground. */
@Composable
fun AeroCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    color: Color = AeroBrand.Deep.copy(alpha = 0.68f),
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = AeroBrand.White,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
        shadowElevation = 12.dp,
        tonalElevation = 0.dp,
        content = content,
    )
}

internal fun cardShape(radius: Dp = 24.dp): Shape = RoundedCornerShape(radius)
