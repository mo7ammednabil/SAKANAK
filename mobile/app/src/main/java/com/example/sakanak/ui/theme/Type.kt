package com.example.sakanak.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.sakanak.R

// Place font files in res/font/:
// inter_regular.ttf, inter_medium.ttf, inter_semibold.ttf, inter_bold.ttf
// ibm_plex_sans_arabic_regular.ttf, ibm_plex_sans_arabic_medium.ttf,
// ibm_plex_sans_arabic_semibold.ttf, ibm_plex_sans_arabic_bold.ttf
//
// Once font files are added to res/font/, uncomment the custom FontFamily declarations below:
/*
val InterFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

val ArabicFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)
*/

val InterFontFamily = FontFamily.Default
val ArabicFontFamily = FontFamily.Default

fun sakanakTypography(isArabic: Boolean = false): Typography {
    val fontFamily = if (isArabic) ArabicFontFamily else InterFontFamily

    return Typography(
        // ScreenTitle: 24sp / SemiBold
        headlineMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 32.sp, // [Estimate]
            letterSpacing = (-0.2).sp,
            color = SakanakColors.TextPrimary
        ),
        // SectionTitle: 18sp / SemiBold
        titleLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp, // [Estimate]
            letterSpacing = 0.sp,
            color = SakanakColors.TextPrimary
        ),
        // CardTitle: 16sp / Medium
        titleMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 22.sp, // [Estimate]
            letterSpacing = 0.sp,
            color = SakanakColors.TextPrimary
        ),
        // Body: 14sp / Regular
        bodyMedium = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp, // [Estimate]
            letterSpacing = 0.sp,
            color = SakanakColors.TextPrimary
        ),
        // ButtonText: 14sp / Medium
        labelLarge = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp, // [Estimate]
            letterSpacing = 0.1.sp
        ),
        // SecondaryText: 12sp / Regular
        bodySmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp, // [Estimate]
            letterSpacing = 0.1.sp,
            color = SakanakColors.TextSecondary
        ),
        // CaptionBadge: 11sp / Medium [Estimate]
        labelSmall = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp, // [Estimate]
            lineHeight = 16.sp, // [Estimate]
            letterSpacing = 0.2.sp,
            color = SakanakColors.TextSecondary
        )
    )
}

fun importantPriceStyle(isArabic: Boolean = false): TextStyle {
    val fontFamily = if (isArabic) ArabicFontFamily else InterFontFamily
    return TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp, // [Estimate]
        letterSpacing = (-0.2).sp,
        color = SakanakColors.TextPrimary
    )
}
