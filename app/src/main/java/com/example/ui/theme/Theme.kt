package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val StudioDarkColorScheme = darkColorScheme(
    primary = CoralPrimary,
    onPrimary = Color.White,
    primaryContainer = CoralContainer,
    onPrimaryContainer = Color(0xFFFFD9DF),
    secondary = CyanSecondary,
    onSecondary = Color(0xFF04201E),
    secondaryContainer = CyanContainer,
    onSecondaryContainer = Color(0xFFA8FBF3),
    tertiary = AmberHighlight,
    onTertiary = Color(0xFF261900),
    background = StudioObsidian,
    onBackground = TextPrimary,
    surface = StudioPanel,
    onSurface = TextPrimary,
    surfaceVariant = StudioCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = StudioObsidian,
    surfaceContainerLow = StudioPanel,
    surfaceContainer = StudioCard,
    surfaceContainerHigh = StudioCardElevated,
    outline = StudioBorder,
    outlineVariant = Color(0xFF232736),
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun KlipSlideTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioDarkColorScheme,
        typography = Typography,
        content = content
    )
}
