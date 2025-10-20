package io.github.nonsomroop.biometrickeyinvalidate.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Blue40,
    onPrimary = ColorTokens.white,
    primaryContainer = Blue80,
    onPrimaryContainer = ColorTokens.darkText,
    secondary = Teal40,
    onSecondary = ColorTokens.white,
    secondaryContainer = Teal80,
    onSecondaryContainer = ColorTokens.darkText
)

private val DarkColorScheme = darkColorScheme(
    primary = Blue80,
    onPrimary = ColorTokens.darkText,
    primaryContainer = Blue40,
    onPrimaryContainer = ColorTokens.white,
    secondary = Teal80,
    onSecondary = ColorTokens.darkText,
    secondaryContainer = Teal40,
    onSecondaryContainer = ColorTokens.white
)

@Composable
fun BiometricKeyInvalidateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorScheme: ColorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = MaterialTheme.shapes,
        content = content
    )
}

private object ColorTokens {
    val white = androidx.compose.ui.graphics.Color(0xFFFFFFFF)
    val darkText = androidx.compose.ui.graphics.Color(0xFF001B3D)
}
