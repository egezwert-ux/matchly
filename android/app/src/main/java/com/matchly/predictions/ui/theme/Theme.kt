package com.matchly.predictions.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF00FF9F), // Neon Green
    secondary = Color(0xFF3B82F6), // Blue
    background = Color(0xFF0B0F1A), // Dark Background
    surface = Color(0xFF121826), // Card Background
    onPrimary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    primaryContainer = Color(0xFF121826),
    secondaryContainer = Color(0xFF121826),
    surfaceVariant = Color(0xFF1B2228)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF00C853), // Slightly darker green for light mode
    secondary = Color(0xFF1E88E5),
    background = Color(0xFFF5F7FA),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onBackground = Color(0xFF121826),
    onSurface = Color(0xFF121826),
    primaryContainer = Color(0xFFE8F5E9),
    secondaryContainer = Color(0xFFE3F2FD),
    surfaceVariant = Color(0xFFECEFF1)
)

@Composable
fun MatchlyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
