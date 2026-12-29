package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val CinzelFontFamily = FontFamily(
    Font(R.font.cinzel, FontWeight.Normal),
    Font(R.font.cinzel, FontWeight.SemiBold),
    Font(R.font.cinzel, FontWeight.Bold)
)

val CormorantFontFamily = FontFamily(
    Font(R.font.cormorant_garamond, FontWeight.Normal),
    Font(R.font.cormorant_garamond, FontWeight.Medium)
)

val JakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

fun createScaledTypography(scale: Float = 1.0f): Typography {
    val s = scale.coerceIn(0.80f, 1.35f)
    return Typography(
        displayLarge = TextStyle(
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (26f * s).sp,
            lineHeight = (31f * s).sp,
            letterSpacing = (2.2f * s).sp
        ),
        displaySmall = TextStyle(
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (20f * s).sp,
            lineHeight = (25f * s).sp,
            letterSpacing = (1.4f * s).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (17f * s).sp,
            lineHeight = (22f * s).sp,
            letterSpacing = (1.0f * s).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (14.5f * s).sp,
            lineHeight = (19f * s).sp,
            letterSpacing = (0.7f * s).sp
        ),
        titleLarge = TextStyle(
            fontFamily = CormorantFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (15.5f * s).sp,
            lineHeight = (20f * s).sp,
            letterSpacing = (0.3f * s).sp
        ),
        titleMedium = TextStyle(
            fontFamily = JakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (13.5f * s).sp,
            lineHeight = (18f * s).sp,
            letterSpacing = (0.2f * s).sp
        ),
        titleSmall = TextStyle(
            fontFamily = JakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (12f * s).sp,
            lineHeight = (16f * s).sp,
            letterSpacing = (0.4f * s).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = JakartaSansFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (13f * s).sp,
            lineHeight = (18.5f * s).sp,
            letterSpacing = (0.15f * s).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = JakartaSansFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (12f * s).sp,
            lineHeight = (17f * s).sp,
            letterSpacing = (0.15f * s).sp
        ),
        bodySmall = TextStyle(
            fontFamily = JakartaSansFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = (11f * s).sp,
            lineHeight = (15f * s).sp,
            letterSpacing = (0.2f * s).sp
        ),
        labelLarge = TextStyle(
            fontFamily = CinzelFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (12f * s).sp,
            lineHeight = (15f * s).sp,
            letterSpacing = (1.0f * s).sp
        ),
        labelMedium = TextStyle(
            fontFamily = JakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (11f * s).sp,
            lineHeight = (14f * s).sp,
            letterSpacing = (0.4f * s).sp
        ),
        labelSmall = TextStyle(
            fontFamily = JakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (10f * s).sp,
            lineHeight = (13f * s).sp,
            letterSpacing = (0.4f * s).sp
        )
    )
}

val AethermarkTypography = createScaledTypography(1.0f)
