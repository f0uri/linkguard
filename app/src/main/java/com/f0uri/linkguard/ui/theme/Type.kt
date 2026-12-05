package com.f0uri.linkguard.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.R

/**
 * Exact GitBuild font pair:
 * - IBM Plex Sans Arabic for Arabic UI copy
 * - IBM Plex Mono for URLs, domains, codes, and percentage/score figures
 * Both bundled offline inside `res/font/`.
 */
val LinkGuardSans: FontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

val LinkGuardMono: FontFamily = FontFamily(
    Font(R.font.ibm_plex_mono_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_mono_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_mono_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_mono_bold, FontWeight.Bold),
)

private val ArabicLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    letterSpacing: Float = 0f,
    family: FontFamily = LinkGuardSans,
) = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
    lineHeightStyle = ArabicLineHeightStyle,
)

val LinkGuardTypography = Typography(
    displayLarge = style(size = 38, lineHeight = 50, weight = FontWeight.Bold, letterSpacing = -0.4f),
    displayMedium = style(size = 30, lineHeight = 40, weight = FontWeight.Bold, letterSpacing = -0.3f),
    displaySmall = style(size = 25, lineHeight = 34, weight = FontWeight.Bold),
    headlineLarge = style(size = 23, lineHeight = 32, weight = FontWeight.Bold),
    headlineMedium = style(size = 20, lineHeight = 28, weight = FontWeight.Bold),
    headlineSmall = style(size = 17, lineHeight = 25, weight = FontWeight.SemiBold),
    titleLarge = style(size = 16, lineHeight = 24, weight = FontWeight.SemiBold),
    titleMedium = style(size = 15, lineHeight = 22, weight = FontWeight.SemiBold),
    titleSmall = style(size = 14, lineHeight = 20, weight = FontWeight.Medium),
    bodyLarge = style(size = 15, lineHeight = 24, weight = FontWeight.Normal),
    bodyMedium = style(size = 13, lineHeight = 22, weight = FontWeight.Normal),
    bodySmall = style(size = 12, lineHeight = 19, weight = FontWeight.Normal),
    labelLarge = style(size = 14, lineHeight = 20, weight = FontWeight.SemiBold),
    labelMedium = style(size = 12, lineHeight = 17, weight = FontWeight.Medium),
    labelSmall = style(size = 11, lineHeight = 16, weight = FontWeight.Medium),
)
