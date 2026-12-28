package com.aeroomusic.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.aeroomusic.core.designsystem.theme.CoverPalette

/**
 * Full-bleed vertical gradient with a soft accent glow in the top-right corner.
 * Every screen sits on this so navigation swaps never flash a flat colour.
 */
@Composable
fun AeroBackground(
    palette: CoverPalette = CoverPalette.Sage,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.top, palette.mid, palette.bottom)))
            .drawBehind {
                val glow = Brush.radialGradient(
                    colors = listOf(palette.accent.copy(alpha = 0.26f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.06f),
                    radius = size.width * 0.85f,
                )
                drawRect(glow)
                val lowGlow = Brush.radialGradient(
                    colors = listOf(Color.Black.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.95f),
                    radius = size.width * 1.1f,
                )
                drawRect(lowGlow)
            },
        content = content,
    )
}
