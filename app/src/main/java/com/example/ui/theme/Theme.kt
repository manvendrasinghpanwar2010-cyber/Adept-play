package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme =
    darkColorScheme(
        primary = NeonCyan,
        onPrimary = DarkBackground,
        secondary = ElectricPurple,
        onSecondary = TextPrimary,
        tertiary = SuccessGreen,
        background = DarkBackground,
        onBackground = TextPrimary,
        surface = DarkSurface,
        onSurface = TextPrimary,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = TextSecondary,
        error = ErrorRed,
        onError = TextPrimary
    )

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark esports theme by default
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
