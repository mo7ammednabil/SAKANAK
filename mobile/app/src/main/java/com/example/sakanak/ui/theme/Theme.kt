package com.example.sakanak.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val SakanakLightColorScheme = lightColorScheme(
    primary = SakanakColors.Primary,
    onPrimary = SakanakColors.Surface,
    primaryContainer = SakanakColors.PrimaryLight,
    onPrimaryContainer = SakanakColors.Primary,
    secondary = SakanakColors.Secondary,
    onSecondary = SakanakColors.Surface,
    secondaryContainer = SakanakColors.SecondaryLight,
    onSecondaryContainer = SakanakColors.Secondary,
    background = SakanakColors.BackgroundMain,
    onBackground = SakanakColors.TextPrimary,
    surface = SakanakColors.Surface,
    onSurface = SakanakColors.TextPrimary,
    surfaceVariant = SakanakColors.SurfaceSecondary,
    onSurfaceVariant = SakanakColors.TextSecondary,
    outline = SakanakColors.Border,
    outlineVariant = SakanakColors.Divider,
    error = SakanakColors.Error,
    onError = SakanakColors.Surface,
    errorContainer = SakanakColors.ErrorLight,
    onErrorContainer = SakanakColors.Error
)

object SakanakTheme {
    val semanticColors: SakanakSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSakanakSemanticColors.current
}

@Composable
fun SakanakTheme(
    isArabic: Boolean = false,
    content: @Composable () -> Unit
) {
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val typography = sakanakTypography(isArabic = isArabic)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalSakanakSemanticColors provides SakanakSemanticColors()
    ) {
        MaterialTheme(
            colorScheme = SakanakLightColorScheme,
            typography = typography,
            shapes = SakanakShapes,
            content = content
        )
    }
}

// Alias for backwards compatibility
@Composable
fun SAKANAKTheme(
    isArabic: Boolean = false,
    content: @Composable () -> Unit
) {
    SakanakTheme(isArabic = isArabic, content = content)
}
