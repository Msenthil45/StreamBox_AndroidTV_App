package com.example.cineverse.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CineverseDarkColorScheme = darkColorScheme(
    primary = PrimaryRed,
    secondary = LightBlue,
    background = CineverseBackground,
    surface = CineverseSurface,
    surfaceVariant = CineverseCardBackground,
    onPrimary = PrimaryText,
    onSecondary = PrimaryText,
    onBackground = PrimaryText,
    onSurface = PrimaryText,
    onSurfaceVariant = SecondaryText
)

@Composable
fun CINEVERSETheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CineverseDarkColorScheme,
        typography = Typography,
        content = content
    )
}
