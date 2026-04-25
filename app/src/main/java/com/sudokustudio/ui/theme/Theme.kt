package com.sudokustudio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF2F6F73),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EEF0),
    onPrimaryContainer = Color(0xFF0C3D41),
    secondary = Color(0xFF87683D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF6DFB8),
    onSecondaryContainer = Color(0xFF3D2A0C),
    tertiary = Color(0xFF8F4E66),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD8E5),
    onTertiaryContainer = Color(0xFF3B1224),
    background = Color(0xFFF7F4EC),
    onBackground = Color(0xFF1E2524),
    surface = Color(0xFFFFFBF4),
    onSurface = Color(0xFF1E2524),
    surfaceVariant = Color(0xFFE7E2D7),
    onSurfaceVariant = Color(0xFF4A514F),
    outline = Color(0xFF777E7A),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9ACDD0),
    onPrimary = Color(0xFF00363A),
    primaryContainer = Color(0xFF174F53),
    onPrimaryContainer = Color(0xFFC1F1F4),
    secondary = Color(0xFFE6C999),
    onSecondary = Color(0xFF4B3510),
    secondaryContainer = Color(0xFF6B4E27),
    onSecondaryContainer = Color(0xFFFFDEA8),
    tertiary = Color(0xFFF5B8CC),
    onTertiary = Color(0xFF55263A),
    tertiaryContainer = Color(0xFF713C51),
    onTertiaryContainer = Color(0xFFFFD8E5),
    background = Color(0xFF151A1A),
    onBackground = Color(0xFFE1E4E0),
    surface = Color(0xFF1D2221),
    onSurface = Color(0xFFE1E4E0),
    surfaceVariant = Color(0xFF414846),
    onSurfaceVariant = Color(0xFFC4C9C5),
    outline = Color(0xFF8E9692),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

@Composable
fun SudokuStudioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = SudokuTypography,
        content = content,
    )
}
