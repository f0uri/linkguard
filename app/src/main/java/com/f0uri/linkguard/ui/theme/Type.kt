package com.f0uri.linkguard.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.f0uri.linkguard.R

/** IBM Plex Sans Arabic — full Arabic coverage with a technical, luxury feel. */
val LinkGuardSans = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

/** Monospace face for URLs, domains, and technical identifiers. */
val LinkGuardMono = FontFamily.Monospace

private val defaultLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

val LinkGuardTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = LinkGuardSans,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp,
        lineHeightStyle = defaultLineHeight,
    ),
    headlineMedium = TextStyle(
        fontFamily = LinkGuardSans,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 34.sp,
        lineHeightStyle = defaultLineHeight,
    ),
    headlineSmall = TextStyle(
        fontFamily = LinkGuardSans,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 29.sp,
        lineHeightStyle = defaultLineHeight,
    ),
    titleLarge = TextStyle(
        fontFamily = LinkGuardSans,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        lineHeightStyle = defaultLineHeight,
    ),
    titleMedium = TextStyle(
        fontFamily = LinkGuardSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.5.sp,
        lineHeight = 24.sp,
        lineHeightStyle = defaultLineHeight,
    ),
    bodyLarge = TextStyle(
        fontFamily = LinkGuardSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.5.sp,
        lineHeight = 24.sp,
        lineHeightStyle = defaultLineHeight,
    ),
    bodyMedium = TextStyle(
        fontFamily = LinkGuardSans,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 22.sp,
        lineHeightStyle = defaultLineHeight,
    ),
    bodySmall = TextStyle(
        fontFamily = LinkGuardSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 19.sp,
        lineHeightStyle = defaultLineHeight,
    ),
    labelLarge = TextStyle(
        fontFamily = LinkGuardSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        lineHeightStyle = defaultLineHeight,
    ),
    labelMedium = TextStyle(
        fontFamily = LinkGuardSans,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        lineHeightStyle = defaultLineHeight,
    ),
    labelSmall = TextStyle(
        fontFamily = LinkGuardSans,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.2.sp,
        lineHeightStyle = defaultLineHeight,
    ),
)
