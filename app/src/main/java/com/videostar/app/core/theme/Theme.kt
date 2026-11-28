package com.videostar.app.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VideoStarDarkColorScheme = darkColorScheme(
    primary = VideoStarRed,
    onPrimary = VideoStarWhite,
    primaryContainer = VideoStarRedMuted,
    onPrimaryContainer = VideoStarWhite,
    secondary = VideoStarWhite,
    onSecondary = VideoStarBlack,
    background = VideoStarBlack,
    onBackground = VideoStarWhite,
    surface = VideoStarSurface,
    onSurface = VideoStarWhite,
    surfaceVariant = VideoStarSurfaceElevated,
    onSurfaceVariant = VideoStarTextSecondary,
    outline = VideoStarBorder,
    error = VideoStarRed,
    onError = VideoStarWhite
)

@Composable
fun VideoStarTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VideoStarDarkColorScheme,
        typography = VideoStarTypography,
        content = content
    )
}
