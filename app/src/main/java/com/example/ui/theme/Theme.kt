package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BanarasColorScheme = lightColorScheme(
    primary = ForestDark,
    onPrimary = Color.White,
    primaryContainer = CreamWarm,
    onPrimaryContainer = DarkGreenText,
    secondary = GoldAmber,
    onSecondary = DarkGreenText,
    secondaryContainer = CreamSurface,
    onSecondaryContainer = CharcoalText,
    tertiary = ForestBright,
    onTertiary = Color.White,
    background = ForestDark,
    onBackground = Color.White,
    surface = CreamSurface,
    onSurface = CharcoalText,
    surfaceVariant = MintCream,
    onSurfaceVariant = SubtextOlive,
    outline = GoldBorder,
    error = DangerRed,
    onError = Color.White
)

@Composable
fun BanarasPureGoldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BanarasColorScheme,
        typography = AppTypography,
        content = content
    )
}
