package com.aeroomusic.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Four-colour backdrop derived from album artwork. Used for the Now Playing
 * gradient and, in future phases, the whole app surface behind cover-driven UI.
 */
@Immutable
data class CoverPalette(
    val top: Color,
    val mid: Color,
    val bottom: Color,
    val accent: Color,
) {
    companion object {
        val Sage = CoverPalette(
            top = AeroBrand.Mist,
            mid = AeroBrand.Teal,
            bottom = AeroBrand.Deep,
            accent = AeroBrand.Blush,
        )

        val Rose = CoverPalette(
            top = Color(0xFF8A5A6E),
            mid = Color(0xFF5E3A4C),
            bottom = Color(0xFF2E1F2A),
            accent = AeroBrand.Blush,
        )

        val Lagoon = CoverPalette(
            top = Color(0xFF4C7C92),
            mid = Color(0xFF33586C),
            bottom = Color(0xFF1B3140),
            accent = AeroBrand.Sky,
        )

        val Moss = CoverPalette(
            top = Color(0xFF5F7D55),
            mid = Color(0xFF42603E),
            bottom = Color(0xFF22331F),
            accent = AeroBrand.Amber,
        )

        val Dusk = CoverPalette(
            top = Color(0xFF665A9A),
            mid = Color(0xFF473E70),
            bottom = Color(0xFF26203F),
            accent = AeroBrand.Violet,
        )

        val Ember = CoverPalette(
            top = Color(0xFF9A6A45),
            mid = Color(0xFF6E4A30),
            bottom = Color(0xFF3A2618),
            accent = AeroBrand.Amber,
        )

        val Plum = CoverPalette(
            top = Color(0xFF7A4E6A),
            mid = Color(0xFF55354B),
            bottom = Color(0xFF2C1B27),
            accent = AeroBrand.Rose,
        )

        val Slate = CoverPalette(
            top = Color(0xFF51636E),
            mid = Color(0xFF37464F),
            bottom = Color(0xFF1E292F),
            accent = AeroBrand.Sky,
        )

        private val all = listOf(Sage, Rose, Lagoon, Moss, Dusk, Ember, Plum, Slate)

        /** Deterministic palette for placeholder artwork and previews. */
        fun forSeed(seed: Int): CoverPalette = all[Math.floorMod(seed, all.size)]

        fun forText(text: String): CoverPalette = forSeed(text.hashCode())
    }
}

/**
 * Builds a backdrop from an artwork colour. The lightness stops are fixed
 * (0.32 / 0.24 / 0.15) so white text keeps >= 4.5:1 contrast on the top stop
 * for every hue; saturation is clamped so neon covers cannot break that.
 */
fun paletteFromRgb(rgb: Int, accent: Color = AeroBrand.Blush): CoverPalette {
    val r = ((rgb shr 16) and 0xFF) / 255f
    val g = ((rgb shr 8) and 0xFF) / 255f
    val b = (rgb and 0xFF) / 255f
    val maxC = maxOf(r, g, b)
    val minC = minOf(r, g, b)
    val lightness = (maxC + minC) / 2f
    val delta = maxC - minC
    val saturation = if (delta == 0f) 0f else delta / (1f - kotlin.math.abs(2f * lightness - 1f))
    val hue = when {
        delta == 0f -> 0f
        maxC == r -> 60f * (((g - b) / delta) % 6f)
        maxC == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }
    val sat = (saturation * 0.85f + 0.10f).coerceIn(0.18f, 0.48f)
    return CoverPalette(
        top = hslToColor(hue, sat, 0.32f),
        mid = hslToColor(hue, sat, 0.24f),
        bottom = hslToColor(hue, sat * 0.9f, 0.15f),
        accent = accent,
    )
}

fun hslToColor(hue: Float, saturation: Float, lightness: Float): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val l = lightness.coerceIn(0f, 1f)
    val c = (1f - kotlin.math.abs(2f * l - 1f)) * s
    val x = c * (1f - kotlin.math.abs((h / 60f) % 2f - 1f))
    val m = l - c / 2f
    val (r1, g1, b1) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(r1 + m, g1 + m, b1 + m, 1f)
}
