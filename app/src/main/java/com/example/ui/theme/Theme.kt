package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Фиксированная тёмная цветовая схема игры HYPER WORLD
private val HyperWorldColorScheme = darkColorScheme(
    primary = NeonGold,
    onPrimary = ObsidianBg,
    primaryContainer = ObsidianSurface,
    onPrimaryContainer = NeonGoldLight,
    secondary = NeonCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = GlassCardBg,
    onSecondaryContainer = NeonCyan,
    tertiary = NeonGoldDeep,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = GlassCardBg,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderCyan,
    error = ErrorNeon,
    onError = ObsidianBg
)

// Скругление стеклянных карточек 20dp согласно дизайн-системе игры
val HyperWorldShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun HyperWorldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HyperWorldColorScheme,
        typography = HyperWorldTypography,
        shapes = HyperWorldShapes,
        content = content
    )
}
