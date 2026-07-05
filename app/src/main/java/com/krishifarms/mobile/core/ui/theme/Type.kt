package com.krishifarms.mobile.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Helvetica-style stack: prefers system Helvetica / Helvetica Neue where installed,
 * falls back to sans-serif (Roboto on Android). See docs/MATERIAL_DESIGN.md.
 */
val HelveticaFamily = FontFamily(
    Font(familyName = DeviceFontFamilyName("Helvetica")),
    Font(familyName = DeviceFontFamilyName("Helvetica Neue")),
    Font(familyName = DeviceFontFamilyName("sans-serif")),
)

private fun helveticaStyle(
    weight: FontWeight,
    size: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    letterSpacing: androidx.compose.ui.unit.TextUnit = androidx.compose.ui.unit.TextUnit.Unspecified,
) = TextStyle(
    fontFamily = HelveticaFamily,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
)

val Typography = Typography(
    displayLarge = helveticaStyle(FontWeight.Bold, 32.sp, 40.sp, (-0.5).sp),
    displayMedium = helveticaStyle(FontWeight.Bold, 28.sp, 36.sp, (-0.25).sp),
    displaySmall = helveticaStyle(FontWeight.SemiBold, 24.sp, 32.sp),
    headlineLarge = helveticaStyle(FontWeight.SemiBold, 24.sp, 32.sp),
    headlineMedium = helveticaStyle(FontWeight.SemiBold, 20.sp, 28.sp),
    headlineSmall = helveticaStyle(FontWeight.SemiBold, 18.sp, 26.sp),
    titleLarge = helveticaStyle(FontWeight.SemiBold, 20.sp, 28.sp),
    titleMedium = helveticaStyle(FontWeight.Medium, 16.sp, 24.sp),
    titleSmall = helveticaStyle(FontWeight.Medium, 14.sp, 20.sp),
    bodyLarge = helveticaStyle(FontWeight.Normal, 16.sp, 24.sp),
    bodyMedium = helveticaStyle(FontWeight.Normal, 14.sp, 20.sp),
    bodySmall = helveticaStyle(FontWeight.Normal, 12.sp, 16.sp),
    labelLarge = helveticaStyle(FontWeight.Medium, 14.sp, 20.sp, 0.1.sp),
    labelMedium = helveticaStyle(FontWeight.Medium, 12.sp, 16.sp, 0.5.sp),
    labelSmall = helveticaStyle(FontWeight.Medium, 11.sp, 16.sp, 0.5.sp),
)
