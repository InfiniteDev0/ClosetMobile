package com.closet.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ClosetWhite,
    onPrimary = ClosetBlack,
    secondary = ClosetGray200,
    onSecondary = ClosetBlack,
    background = ClosetBlack,
    onBackground = ClosetWhite,
    surface = ClosetGray700,
    onSurface = ClosetWhite,
    error = ClosetRed700
)

private val LightColorScheme = lightColorScheme(
    primary = ClosetBlack,
    onPrimary = ClosetWhite,
    secondary = ClosetGray200,
    onSecondary = ClosetBlack,
    background = ClosetWhite,
    onBackground = ClosetBlack,
    surface = ClosetWhite,
    onSurface = ClosetBlack,
    error = ClosetRed700
)

@Composable
fun ClosetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
