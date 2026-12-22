package com.example.sakanak.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

object SakanakColors {
    // Primary
    val Primary = Color(0xFF173B57)
    val PrimaryDark = Color(0xFF102B40)
    val PrimaryLight = Color(0xFFEAF0F4)

    // Secondary
    val Secondary = Color(0xFF2D8C83)
    val SecondaryLight = Color(0xFFE8F4F2)

    // Backgrounds & Surfaces
    val BackgroundMain = Color(0xFFF7F8FA)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceSecondary = Color(0xFFF0F2F5)

    // Text
    val TextPrimary = Color(0xFF18232D)
    val TextSecondary = Color(0xFF697784)
    val TextMuted = Color(0xFF98A2AC)

    // Borders & Dividers
    val Border = Color(0xFFE5E9ED)
    val Divider = Color(0xFFEDF0F2)

    // Semantic
    val Success = Color(0xFF24865B)
    val SuccessLight = Color(0xFFE8F5EE)      // [Estimate] Badge background
    val Warning = Color(0xFFD99532)
    val WarningLight = Color(0xFFFDF3E3)      // [Estimate] Badge background
    val Error = Color(0xFFD94C4C)
    val ErrorLight = Color(0xFFFDECEC)        // [Estimate] Badge & destructive button background
    val Info = Color(0xFF397BB5)
    val InfoLight = Color(0xFFEBF3FA)         // [Estimate] Info banner background

    // Overlays
    val Scrim = Color(0x66000000)             // [Estimate] 40% black modal/bottom sheet backdrop
    val ImageCounterOverlay = Color(0x99000000) // [Estimate] 60% black gallery counter pill
}

@Immutable
data class SakanakSemanticColors(
    val primaryDark: Color = SakanakColors.PrimaryDark,
    val surfaceSecondary: Color = SakanakColors.SurfaceSecondary,
    val textMuted: Color = SakanakColors.TextMuted,
    val divider: Color = SakanakColors.Divider,
    val success: Color = SakanakColors.Success,
    val successLight: Color = SakanakColors.SuccessLight,
    val warning: Color = SakanakColors.Warning,
    val warningLight: Color = SakanakColors.WarningLight,
    val info: Color = SakanakColors.Info,
    val infoLight: Color = SakanakColors.InfoLight,
    val scrim: Color = SakanakColors.Scrim,
    val imageCounterOverlay: Color = SakanakColors.ImageCounterOverlay
)

val LocalSakanakSemanticColors = staticCompositionLocalOf { SakanakSemanticColors() }
