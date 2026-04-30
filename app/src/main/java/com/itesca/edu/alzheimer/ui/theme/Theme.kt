package com.itesca.edu.alzheimer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Teal700,
    onPrimary = Color.White,
    primaryContainer = Teal100,
    onPrimaryContainer = Teal700,
    secondary = Amber500,
    onSecondary = Color.White,
    secondaryContainer = Amber50,
    onSecondaryContainer = Color(0xFF5A3E00),
    background = Color(0xFFF5F7F8),          // slightly warmer light background
    onBackground = LightOnBackground,
    surface = Color(0xFFFFFFFF),
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVar,
    onSurfaceVariant = Color(0xFF3E5558),
    outline = Teal200,
    outlineVariant = Color(0xFFD0E6E9),
    error = ResultRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Teal200,
    onPrimary = Color(0xFF003740),
    primaryContainer = Teal700,
    onPrimaryContainer = Teal100,
    secondary = Amber200,
    onSecondary = Color(0xFF3B2800),
    secondaryContainer = Color(0xFF533E00),
    onSecondaryContainer = Amber200,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVar,
    onSurfaceVariant = Color(0xFFAAC8CB),
    outline = Color(0xFF3E6669),
    outlineVariant = Color(0xFF2A4448),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF690005)
)

@Composable
fun AlzheimerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as android.app.Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AlzheimerTypography,
        content = content
    )
}
