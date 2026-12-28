package com.aeroomusic.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.staticCompositionLocalOf

/** Toggled from Settings > Appearance; disables pulsing labels and animated color fades. */
val LocalAnimationsEnabled = staticCompositionLocalOf { true }

/**
 * Motion tokens modelled on iOS spring curves: quick start, soft settle, no hard stop.
 * Shared by navigation pushes, tab switches, bottom-nav selection and overlays.
 */
object AeroMotion {
    /**
     * iOS-style ease-in-out (cubic-bezier(0.32, 0.72, 0, 1)): gentle start, long soft settle.
     * Replaces the old expo-out curve that moved 80% in the first frames and looked jumpy.
     */
    val IosEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
    val EmphasizedEasing = CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f)
    val StandardEasing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
    val GentleEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

    val NavSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.88f,
        stiffness = 320f,
        visibilityThreshold = 0.01f,
    )
    val SheetSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.9f,
        stiffness = 300f,
        visibilityThreshold = 0.01f,
    )
}
