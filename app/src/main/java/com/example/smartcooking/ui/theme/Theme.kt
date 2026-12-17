package com.example.smartcooking.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Deep-green surface for the editorial "figure" blocks (BMI, daily target,
// total calories, daily plan). Cream text reads on it in both themes.
val LocalEnergySurface = staticCompositionLocalOf { Forest }

private val LightColorScheme = lightColorScheme(
    primary = Forest,
    onPrimary = PaperWhite,
    primaryContainer = ForestTint,
    onPrimaryContainer = Forest,
    secondary = Ochre,
    onSecondary = PaperWhite,
    secondaryContainer = Color(0xFFF1E6D2),
    onSecondaryContainer = Color(0xFF5C3F17),
    tertiary = ForestSoft,
    onTertiary = PaperWhite,
    tertiaryContainer = ForestTint,
    onTertiaryContainer = Forest,
    error = Terracotta,
    onError = PaperWhite,
    errorContainer = Color(0xFFF5DDD6),
    onErrorContainer = Color(0xFF6E2819),
    background = Paper,
    onBackground = Ink,
    surface = PaperWhite,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF6F2E9),
    onSurfaceVariant = InkSoft,
    outline = Color(0xFFB8AF9B),
    outlineVariant = Rule,
    surfaceContainerLowest = PaperWhite,
    surfaceContainerLow = Color(0xFFF8F4EA),
    surfaceContainer = Paper,
    surfaceContainerHigh = Color(0xFFEAE4D6),
    surfaceContainerHighest = Color(0xFFE4DDCC),
    inverseSurface = Ink,
    inverseOnSurface = Paper,
    inversePrimary = NightForest
)

private val DarkColorScheme = darkColorScheme(
    primary = NightForest,
    onPrimary = NightForestOn,
    primaryContainer = NightForestTint,
    onPrimaryContainer = NightForest,
    secondary = NightOchre,
    onSecondary = Color(0xFF2B1D09),
    secondaryContainer = Color(0xFF3B2E1A),
    onSecondaryContainer = Color(0xFFE8C997),
    tertiary = Color(0xFFA9C2B8),
    onTertiary = Color(0xFF12231D),
    tertiaryContainer = Color(0xFF263A33),
    onTertiaryContainer = Color(0xFFC6DDD4),
    error = NightTerracotta,
    onError = Color(0xFF3A1208),
    errorContainer = Color(0xFF4A2118),
    onErrorContainer = Color(0xFFF5C7B9),
    background = Night,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceDeep,
    onSurfaceVariant = NightInkSoft,
    outline = Color(0xFF4C564D),
    outlineVariant = NightRule,
    surfaceContainerLowest = Color(0xFF0C0F0C),
    surfaceContainerLow = Color(0xFF161B17),
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceDeep,
    surfaceContainerHighest = Color(0xFF2B332C),
    inverseSurface = NightInk,
    inverseOnSurface = Night,
    inversePrimary = Forest
)

@Composable
fun SmartCookingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalEnergySurface provides if (darkTheme) NightForestBlock else Forest
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
