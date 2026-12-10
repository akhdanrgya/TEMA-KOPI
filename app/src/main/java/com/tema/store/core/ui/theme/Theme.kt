package com.tema.store.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Coffee,
    onPrimary = Color.White,
    primaryContainer = Latte,
    onPrimaryContainer = CoffeeDeep,
    secondary = CoffeeDark,
    onSecondary = Cream,
    secondaryContainer = Latte,
    onSecondaryContainer = CoffeeDeep,
    tertiary = Leaf,
    onTertiary = Color.White,
    tertiaryContainer = LeafContainer,
    onTertiaryContainer = Leaf,
    background = Cream,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Oat,
    onSurfaceVariant = InkMuted,
    surfaceContainer = Oat,
    surfaceContainerHigh = Parchment,
    outline = Ink.copy(alpha = 0.16f),
    outlineVariant = Ink.copy(alpha = 0.10f),
    error = Danger,
    errorContainer = DangerContainer,
    inverseSurface = CoffeeDark,
    inverseOnSurface = Cream,
    inversePrimary = Latte,
)

private val DarkColors = darkColorScheme(
    primary = NightPrimary,
    onPrimary = CoffeeDeep,
    primaryContainer = CoffeeDark,
    onPrimaryContainer = Latte,
    secondary = Latte,
    onSecondary = CoffeeDeep,
    secondaryContainer = CoffeeDark,
    onSecondaryContainer = Latte,
    tertiary = Color(0xFF9CCAA4),
    onTertiary = Color(0xFF12301A),
    tertiaryContainer = Color(0xFF29452F),
    onTertiaryContainer = LeafContainer,
    background = NightBackground,
    onBackground = NightOnSurface,
    surface = NightSurface,
    onSurface = NightOnSurface,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightOnSurfaceVariant,
    surfaceContainer = NightSurfaceVariant,
    surfaceContainerHigh = Color(0xFF3A2E25),
    outline = NightOnSurface.copy(alpha = 0.18f),
    outlineVariant = NightOnSurface.copy(alpha = 0.10f),
    error = Color(0xFFFFB4A6),
    errorContainer = Color(0xFF6B2117),
    inverseSurface = CoffeeDark,
    inverseOnSurface = Cream,
    inversePrimary = Latte,
)

private val TemaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun TemaTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = TemaTypography,
        shapes = TemaShapes,
        content = content,
    )
}
