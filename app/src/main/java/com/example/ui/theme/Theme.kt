package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ShortCutDarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = Color.White,
    primaryContainer = NeonPurpleDark,
    onPrimaryContainer = NeonPurpleBright,
    secondary = ElectricCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = ElectricCyanDark,
    onSecondaryContainer = ElectricCyanBright,
    tertiary = NeonMagenta,
    onTertiary = Color.White,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    outline = OutlineSubtle,
    outlineVariant = OutlineSubtle,
    error = ErrorRose,
    onError = Color.White
)

private val ShortCutShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShortCutAITheme(
    isArabic: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShortCutDarkColorScheme,
        typography = buildAppTypography(isArabic = isArabic),
        shapes = ShortCutShapes,
        content = content
    )
}
