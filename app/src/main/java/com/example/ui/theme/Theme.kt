package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HakimColorScheme = darkColorScheme(
    primary = HakimGold,
    onPrimary = ObsidianEmerald,
    primaryContainer = HakimGoldContainer,
    onPrimaryContainer = HakimGoldBright,
    secondary = LcdGlow,
    onSecondary = ObsidianEmerald,
    secondaryContainer = TableFelt,
    onSecondaryContainer = IvoryCream,
    tertiary = RubyCrimson,
    onTertiary = IvoryCream,
    tertiaryContainer = RubyContainer,
    onTertiaryContainer = IvoryCream,
    background = ObsidianEmerald,
    onBackground = IvoryCream,
    surface = DeepEmerald,
    onSurface = IvoryCream,
    surfaceVariant = CardEmerald,
    onSurfaceVariant = MutedSage,
    surfaceContainerLowest = ObsidianEmerald,
    surfaceContainerLow = DeepEmerald,
    surfaceContainer = CardEmerald,
    surfaceContainerHigh = ElevatedEmerald,
    surfaceContainerHighest = TableFelt,
    outline = HairlineEmerald,
    outlineVariant = HakimGoldDeep,
    error = RubyCrimson,
    onError = IvoryCream
)

val HakimShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HakimCasinoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HakimColorScheme,
        typography = HakimTypography,
        shapes = HakimShapes,
        content = content
    )
}
