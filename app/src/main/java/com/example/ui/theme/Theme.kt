package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemePreference

private val LightSanctuaryColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmerald,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = BrassGold,
    onSecondary = OnEmerald,
    secondaryContainer = BrassGoldContainer,
    onSecondaryContainer = OnBrassGoldContainer,
    tertiary = SandstoneTertiary,
    onTertiary = OnEmerald,
    tertiaryContainer = SandstoneContainer,
    onTertiaryContainer = OnSandstoneContainer,
    background = ParchmentBackground,
    onBackground = InkOnParchment,
    surface = ParchmentSurface,
    onSurface = InkOnParchment,
    surfaceVariant = ParchmentSurfaceHigh,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = ParchmentCard,
    surfaceContainerLow = ParchmentSurfaceLow,
    surfaceContainer = ParchmentCard,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    surfaceContainerHighest = ParchmentSurfaceHighest,
    outline = HairlineOutline,
    outlineVariant = HairlineOutlineVariant,
    error = ErrorRedLight
)

private val DarkSanctuaryColors = darkColorScheme(
    primary = NightEmeraldPrimary,
    onPrimary = NightOnEmerald,
    primaryContainer = NightEmeraldContainer,
    onPrimaryContainer = NightOnEmeraldContainer,
    secondary = NightGold,
    onSecondary = NightOnEmerald,
    secondaryContainer = NightGoldContainer,
    onSecondaryContainer = NightOnGoldContainer,
    tertiary = NightTertiary,
    onTertiary = NightOnEmerald,
    tertiaryContainer = NightTertiaryContainer,
    onTertiaryContainer = NightOnTertiaryContainer,
    background = NightBackground,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = NightInkMuted,
    surfaceContainerLowest = NightBackground,
    surfaceContainerLow = NightSurfaceLow,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightSurfaceHigh,
    surfaceContainerHighest = NightSurfaceHighest,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = ErrorRedDark
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NoorQuranTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (useDark) DarkSanctuaryColors else LightSanctuaryColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
