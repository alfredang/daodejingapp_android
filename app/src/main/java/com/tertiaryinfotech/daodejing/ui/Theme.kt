package com.tertiaryinfotech.daodejing.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Brand accent — the same warm seal-ink tone as the iOS AccentColor asset.
private val SealInk = Color(0xFF8A522E)        // light-mode accent
private val SealInkDark = Color(0xFFC98655)    // dark-mode accent

private val LightColors = lightColorScheme(
    primary = SealInk,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3E3D3),
    onPrimaryContainer = Color(0xFF4A2A12),
    secondary = SealInk,
    secondaryContainer = Color(0xFFF3E3D3),    // selected nav pill
    onSecondaryContainer = Color(0xFF4A2A12),
    background = Color(0xFFF2F2F7),            // systemGroupedBackground
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFF2F2F7),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFFFFFFF),        // card surface
    onSurfaceVariant = Color(0xFF6E6A73),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF8F1EA),  // warm paper behind the original text
)

private val DarkColors = darkColorScheme(
    primary = SealInkDark,
    onPrimary = Color(0xFF3B2010),
    primaryContainer = Color(0xFF5C3A20),
    onPrimaryContainer = Color(0xFFF3E3D3),
    secondary = SealInkDark,
    secondaryContainer = Color(0xFF5C3A20),    // selected nav pill
    onSecondaryContainer = Color(0xFFF3E3D3),
    background = Color(0xFF000000),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = Color(0xFF1C1C1E),        // card surface
    onSurfaceVariant = Color(0xFF9E99A3),
    surfaceContainer = Color(0xFF1C1C1E),
    surfaceContainerHigh = Color(0xFF26201B),  // warm paper behind the original text
)

@Composable
fun DaoDeJingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}
