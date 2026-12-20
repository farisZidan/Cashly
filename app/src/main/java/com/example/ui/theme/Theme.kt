package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BluePrimaryDark,
    onPrimary = Color.White,
    secondary = BluePrimaryDark,
    background = DarkBg,
    onBackground = LightSlateText,
    surface = SolidDarkCard,
    onSurface = LightSlateText,
    surfaceVariant = DarkCardBorder,
    onSurfaceVariant = GrayTextDark
)

private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = Color.White,
    secondary = BluePrimary,
    background = LightBg,
    onBackground = DarkSlate,
    surface = Color.White,
    onSurface = DarkSlate,
    surfaceVariant = CardBorder,
    onSurfaceVariant = TextGray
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
