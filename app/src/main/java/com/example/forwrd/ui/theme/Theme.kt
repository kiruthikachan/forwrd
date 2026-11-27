package com.example.forwrd.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Orange,
    onPrimary = DarkGreen,

    secondary = SageGreen,
    onSecondary = DarkGreen,

    tertiary = LightBlue,
    onTertiary = DarkGreen,

    background = DarkGreen,
    onBackground = OffWhite,

    surface = MintGreen,
    onSurface = DarkGreen,

    surfaceVariant = MediumGreen,
    onSurfaceVariant = MutedGreen,

    outline = MutedGreen
)

@Composable
fun ForwrdTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}