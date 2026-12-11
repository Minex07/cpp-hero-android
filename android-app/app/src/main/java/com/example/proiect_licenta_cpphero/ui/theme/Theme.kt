package com.example.proiect_licenta_cpphero.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// State global pentru tema (dark/light)
object ThemeState {
    var isDarkTheme by mutableStateOf(true)
}

private val DarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    secondary = CyanDark,
    background = DarkBackground,
    surface = DarkSurface,
    onPrimary = DarkBackground,
    onBackground = LightBackground,
    onSurface = LightBackground
)

private val LightColorScheme = lightColorScheme(
    primary = LightNavy,
    secondary = CyanDark,
    background = LightBackground,
    surface = LightSurface,
    onPrimary = LightBackground,
    onBackground = LightNavy,
    onSurface = LightNavy
)

@Composable
fun Proiect_Licenta_CppHeroTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = if (ThemeState.isDarkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}