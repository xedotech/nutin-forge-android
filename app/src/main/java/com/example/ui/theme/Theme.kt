package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldGreen,
    onPrimary = Color(0xFF021B0B),
    secondary = CardIndigo,
    onSecondary = OnSurfaceText,
    tertiary = LightAccent,
    background = DeepIndigo,
    onBackground = OnBackgroundText,
    surface = CardIndigo,
    onSurface = OnSurfaceText,
    surfaceVariant = AccentIndigo,
    onSurfaceVariant = OnBackgroundText,
    error = CoralAlert,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme for NUTIN Forge
    dynamicColor: Boolean = false, // Keep consistent custom theme
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}

