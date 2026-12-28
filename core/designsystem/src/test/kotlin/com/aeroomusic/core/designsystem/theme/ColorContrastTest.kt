package com.aeroomusic.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorContrastTest {

    private fun luminance(color: Color): Double {
        fun channel(v: Float): Double {
            val c = v.toDouble()
            return if (c <= 0.03928) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)
    }

    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        val lighter = maxOf(la, lb)
        val darker = minOf(la, lb)
        return (lighter + 0.05) / (darker + 0.05)
    }

    @Test
    fun whiteTextMeetsWcagAAOnAllBrandGradientStops() {
        val stops = listOf(AeroBrand.Mist, AeroBrand.Sage, AeroBrand.Teal, AeroBrand.Deep)
        stops.forEach { stop ->
            val ratio = contrast(AeroBrand.White, stop)
            assertTrue("white on $stop is $ratio", ratio >= 4.5)
        }
    }

    @Test
    fun whiteTextMeetsWcagAAOnAllFixedCoverPalettes() {
        val palettes = listOf(
            CoverPalette.Sage, CoverPalette.Rose, CoverPalette.Lagoon, CoverPalette.Moss,
            CoverPalette.Dusk, CoverPalette.Ember, CoverPalette.Plum, CoverPalette.Slate,
        )
        palettes.forEach { palette ->
            val ratio = contrast(AeroBrand.White, palette.top)
            assertTrue("white on palette top ${palette.top} is $ratio", ratio >= 4.5)
            val mutedRatio = contrast(AeroBrand.OnDarkMuted, palette.mid)
            assertTrue("muted on palette mid ${palette.mid} is $mutedRatio", mutedRatio >= 4.5)
        }
    }

    @Test
    fun inkTextMeetsWcagOnCardSurfaces() {
        assertTrue(contrast(AeroBrand.Ink, AeroBrand.Card) >= 7.0)
        assertTrue(contrast(AeroBrand.InkMuted, AeroBrand.Card) >= 4.5)
        assertTrue(contrast(AeroBrand.Ink, AeroBrand.CardMuted) >= 7.0)
    }

    @Test
    fun derivedCoverPalettesKeepWhiteReadableForEveryHue() {
        // Sample the RGB cube coarsely: every possible cover swatch maps into
        // the fixed lightness range, so white must pass on the top stop.
        val steps = listOf(0, 64, 128, 192, 255)
        var worst = Double.MAX_VALUE
        var worstRgb = 0
        steps.forEach { r ->
            steps.forEach { g ->
                steps.forEach { b ->
                    val rgb = (r shl 16) or (g shl 8) or b
                    val palette = paletteFromRgb(rgb)
                    val ratio = contrast(AeroBrand.White, palette.top)
                    if (ratio < worst) {
                        worst = ratio
                        worstRgb = rgb
                    }
                    assertTrue("white on palette top for #${Integer.toHexString(rgb)} is $ratio", ratio >= 4.5)
                }
            }
        }
        assertTrue("worst contrast $worst for #${Integer.toHexString(worstRgb)}", worst >= 4.5)
    }
}
