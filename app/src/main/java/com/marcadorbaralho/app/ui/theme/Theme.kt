package com.marcadorbaralho.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = FeltGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC5F2DC),
    onPrimaryContainer = FeltGreenDark,
    secondary = GoldAmber,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    error = CrimsonSuit,
    onError = Color.White,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = Color(0xFF7F1D1D),
    background = LightBackground,
    onBackground = Color(0xFF121C17),
    surface = LightSurface,
    onSurface = Color(0xFF121C17),
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Color(0xFF425249)
)

private val DarkColorScheme = darkColorScheme(
    primary = FeltGreenLight,
    onPrimary = Color(0xFF003823),
    primaryContainer = FeltGreenDark,
    onPrimaryContainer = Color(0xFFC5F2DC),
    secondary = GoldAmberLight,
    onSecondary = Color(0xFF451A03),
    secondaryContainer = Color(0xFF5C3404),
    onSecondaryContainer = Color(0xFFFEF3C7),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = CrimsonContainerDark,
    onErrorContainer = Color(0xFFFECACA),
    background = DarkBackground,
    onBackground = Color(0xFFE7F0EA),
    surface = DarkSurface,
    onSurface = Color(0xFFE7F0EA),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB5C7BD)
)

@Composable
fun MarcadorBaralhoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
