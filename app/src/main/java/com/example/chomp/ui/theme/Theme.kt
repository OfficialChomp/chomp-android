package com.example.chomp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private val DarkColorScheme = darkColorScheme(
    primary = ChompMint,
    onPrimary = ChompNavy,
    secondary = ChompSalmon,
    background = ChompNavy,
    surface = ChompNavy,
    onBackground = ChompWhite,
    onSurface = ChompWhite
)

private val LightColorScheme = lightColorScheme(
    primary = ChompMintDark,
    onPrimary = ChompWhite,
    secondary = ChompSalmon,
    background = Color(0xFFF8FAFC),
    surface = ChompWhite,
    onBackground = ChompNavy,
    onSurface = ChompNavy
)

// WCAG AAA compliant — maximally legible for low vision users
private val HighContrastColorScheme = lightColorScheme(
    primary = Color(0xFF004D40),
    onPrimary = Color.White,
    secondary = Color(0xFF5D3A00),
    onSecondary = Color.White,
    background = Color.White,
    surface = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFDDDDDD),
    onSurfaceVariant = Color.Black,
    outline = Color.Black
)

// Blue/orange palette — safe for deuteranopia and protanopia (red-green color blindness)
private val ColorBlindColorScheme = lightColorScheme(
    primary = Color(0xFF0077BB),
    onPrimary = Color.White,
    secondary = Color(0xFFEE7733),
    onSecondary = Color.White,
    background = Color(0xFFF8FAFC),
    surface = ChompWhite,
    onBackground = ChompNavy,
    onSurface = ChompNavy
)

@Composable
fun ChompTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    highContrast: Boolean = false,
    colorBlindMode: Boolean = false,
    largeText: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        highContrast -> HighContrastColorScheme
        colorBlindMode -> ColorBlindColorScheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val baseDensity = LocalDensity.current
    val density = if (largeText) {
        Density(baseDensity.density, baseDensity.fontScale * 1.3f)
    } else {
        baseDensity
    }

    CompositionLocalProvider(LocalDensity provides density) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}