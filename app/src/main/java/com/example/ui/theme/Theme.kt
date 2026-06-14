package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = TealDarkPrimary,
    secondary = TealDarkSecondary,
    tertiary = TealDarkTertiary,
    background = TealDarkBackground,
    surface = TealDarkSurface,
    onPrimary = OnTealDarkPrimary,
    onBackground = OnTealDarkBackground,
    onSurface = OnTealDarkSurface,
    surfaceVariant = Color(0xFF22302E),
    onSurfaceVariant = Color(0xFFB0BEC5)
)

private val LightColorScheme = lightColorScheme(
    primary = TealPrimary,
    secondary = TealSecondary,
    tertiary = TealTertiary,
    background = TealBackground,
    surface = TealSurface,
    onPrimary = OnTealPrimary,
    onBackground = OnTealBackground,
    onSurface = OnTealSurface,
    surfaceVariant = Color(0xFFE0F2F1),
    onSurfaceVariant = TealTertiary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
