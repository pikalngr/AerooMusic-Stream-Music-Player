package com.aeroomusic.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.aeroomusic.core.designsystem.R

private fun nunito(weight: Int) = Font(
    resId = R.font.nunito_variable,
    weight = FontWeight(weight),
    style = FontStyle.Normal,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val NunitoFamily = FontFamily(
    nunito(400),
    nunito(500),
    nunito(600),
    nunito(700),
    nunito(800),
)

private fun style(
    size: Int,
    line: Int,
    weight: Int,
    letterSpacing: Float = 0f,
) = TextStyle(
    fontFamily = NunitoFamily,
    fontWeight = FontWeight(weight),
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = letterSpacing.sp,
)

val AeroTypography = Typography(
    displayLarge = style(34, 40, 800, -0.6f),
    displayMedium = style(30, 36, 800, -0.4f),
    displaySmall = style(26, 32, 800, -0.3f),
    headlineLarge = style(26, 32, 800, -0.3f),
    headlineMedium = style(22, 28, 700, -0.2f),
    headlineSmall = style(20, 26, 700, -0.1f),
    titleLarge = style(18, 24, 700),
    titleMedium = style(16, 22, 700),
    titleSmall = style(14, 20, 600),
    bodyLarge = style(16, 24, 500),
    bodyMedium = style(14, 20, 500),
    bodySmall = style(13, 18, 500),
    labelLarge = style(15, 20, 800),
    labelMedium = style(12, 16, 700),
    labelSmall = style(11, 14, 600, 0.2f),
)
