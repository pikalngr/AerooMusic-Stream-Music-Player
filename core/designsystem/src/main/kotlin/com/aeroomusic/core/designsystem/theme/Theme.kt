package com.aeroomusic.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AeroColorScheme = darkColorScheme(
    primary = AeroBrand.Blush,
    onPrimary = AeroBrand.Ink,
    secondary = AeroBrand.Sky,
    onSecondary = AeroBrand.Ink,
    tertiary = AeroBrand.Violet,
    onTertiary = AeroBrand.Ink,
    background = AeroBrand.Deep,
    onBackground = AeroBrand.White,
    surface = AeroBrand.Card,
    onSurface = AeroBrand.Ink,
    surfaceVariant = AeroBrand.CardMuted,
    onSurfaceVariant = AeroBrand.InkMuted,
    error = AeroBrand.Danger,
    onError = AeroBrand.White,
    outline = AeroBrand.InkMuted,
)

val AeroShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

/**
 * The app is designed dark-on-sage only: every screen sits on an
 * [AeroBackground] gradient with white text or an off-white [AeroCard].
 */
@Composable
fun AeroTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AeroColorScheme,
        typography = AeroTypography,
        shapes = AeroShapes,
        content = content,
    )
}
