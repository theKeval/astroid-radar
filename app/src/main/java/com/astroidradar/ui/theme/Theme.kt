package com.astroidradar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RadarColorScheme = darkColorScheme(
    primary = Cyan,
    onPrimary = SpaceBlack,
    secondary = Violet,
    onSecondary = SpaceBlack,
    tertiary = Mint,
    background = SpaceBlack,
    onBackground = TextPrimary,
    surface = PanelDark,
    onSurface = TextPrimary,
    surfaceVariant = PanelLight,
    onSurfaceVariant = TextSecondary,
    error = HazardRed,
    onError = SpaceBlack,
    outline = Hairline,
)

@Composable
fun AsteroidRadarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RadarColorScheme,
        typography = RadarTypography,
        content = content,
    )
}
