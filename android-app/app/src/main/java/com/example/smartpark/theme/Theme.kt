package com.example.smartpark.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SmartParkColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = OnBrand,
    primaryContainer = BrandBlueSoft,
    onPrimaryContainer = BrandBlue,
    secondary = BrandBlueBright,
    onSecondary = OnBrand,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextMuted,
    outline = BorderStrong,
    outlineVariant = BorderColor,
    error = Danger,
    onError = OnBrand,
    errorContainer = DangerSoft,
)

@Composable
fun SmartParkTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SmartParkColorScheme,
        typography = AppTypography,
        content = content,
    )
}
