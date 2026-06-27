package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SoftForestGreen,
    onPrimary = Color.White,
    primaryContainer = DarkForestGreen,
    onPrimaryContainer = EarthCream,
    secondary = LightSlateGrey,
    onSecondary = Color.Black,
    background = Charcoal,
    surface = Color(0xFF252A25),
    onBackground = EarthCream,
    onSurface = EarthCream
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = EarthCream,
    onPrimaryContainer = DarkForestGreen,
    secondary = SlateGrey,
    onSecondary = Color.White,
    background = SoftCream,
    surface = Color.White,
    onBackground = Charcoal,
    onSurface = Charcoal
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
