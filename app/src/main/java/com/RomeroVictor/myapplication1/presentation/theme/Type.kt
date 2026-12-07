package com.RomeroVictor.myapplication1.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.RomeroVictor.myapplication1.R

@OptIn(ExperimentalTextApi::class)
private fun jakarta(weight: FontWeight) = Font(
    resId = R.font.plus_jakarta_sans,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/** Plus Jakarta Sans (fuente variable, licencia OFL) usada en todo el diseño de Stitch. */
val PlusJakartaSans = FontFamily(
    jakarta(FontWeight.Normal),
    jakarta(FontWeight.Medium),
    jakarta(FontWeight.SemiBold),
    jakarta(FontWeight.Bold),
    jakarta(FontWeight.ExtraBold),
)

private fun style(size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = PlusJakartaSans,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = tracking.em,
)

// Escala tipográfica de Stitch mapeada a Material 3
val Typography = Typography(
    displayLarge = style(40, 48, FontWeight.Bold, -0.02),
    displayMedium = style(36, 44, FontWeight.Bold, -0.02),
    displaySmall = style(32, 40, FontWeight.Bold, -0.01),
    headlineLarge = style(32, 40, FontWeight.Bold, -0.01),
    headlineMedium = style(26, 34, FontWeight.Bold, -0.01),
    headlineSmall = style(22, 28, FontWeight.SemiBold),
    titleLarge = style(18, 24, FontWeight.SemiBold),
    titleMedium = style(16, 22, FontWeight.SemiBold, 0.01),
    titleSmall = style(14, 20, FontWeight.SemiBold, 0.01),
    bodyLarge = style(16, 24, FontWeight.Normal),
    bodyMedium = style(14, 20, FontWeight.Normal),
    bodySmall = style(12, 16, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.SemiBold, 0.01),
    labelMedium = style(12, 16, FontWeight.SemiBold, 0.02),
    labelSmall = style(10, 14, FontWeight.Bold, 0.04),
)
