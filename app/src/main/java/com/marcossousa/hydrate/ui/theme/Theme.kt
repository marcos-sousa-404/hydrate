package com.marcossousa.hydrate.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WaterColorScheme = lightColorScheme(
    primary = WaterBlue,
    onPrimary = Color.White,
    primaryContainer = WaterLightBlue,
    onPrimaryContainer = Color(0xFF0D437E),
    secondary = WaterBlue,
    secondaryContainer = WaterLightBlue,
    onSecondaryContainer = Color(0xFF0D437E),
    background = WaterBackground,
    onBackground = WaterText,
    surface = Color.White,
    onSurface = WaterText,
    surfaceVariant = WaterLightBlue,
    onSurfaceVariant = WaterSecondaryText,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFEDF4F9),
    outline = Color(0xFF718399)
)

@Composable
fun HydrateTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = WaterColorScheme, typography = Typography, content = content)
}
