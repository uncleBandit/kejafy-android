package com.pitahmzalendo.kejafy.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = KejaGreen,
    onPrimary = Color.White,
    primaryContainer = KejaMint,
    onPrimaryContainer = KejaGreenDeep,
    secondary = KejaInk,
    onSecondary = Color.White,
    secondaryContainer = KejaMint,
    onSecondaryContainer = KejaGreenDeep,
    tertiary = KejaAmber,
    onTertiary = KejaInk,
    tertiaryContainer = Color(0xFFFFEFD3),
    onTertiaryContainer = KejaAmberDeep,
    background = KejaCloud,
    onBackground = KejaInk,
    surface = Color.White,
    onSurface = KejaInk,
    surfaceVariant = KejaMist,
    onSurfaceVariant = KejaInkSoft,
    surfaceContainerLow = KejaCloud,
    surfaceContainer = KejaMist,
    surfaceContainerHigh = Color(0xFFE3EBE8),
    outline = KejaLine,
    outlineVariant = KejaLine
)

private val DarkColorScheme = darkColorScheme(
    primary = KejaMintBright,
    onPrimary = KejaForestNight,
    primaryContainer = KejaForestLight,
    onPrimaryContainer = KejaMint,
    secondary = KejaMist,
    onSecondary = KejaInk,
    secondaryContainer = KejaForestLight,
    onSecondaryContainer = KejaMint,
    tertiary = KejaAmber,
    onTertiary = KejaInk,
    tertiaryContainer = Color(0xFF3D2A0A),
    onTertiaryContainer = KejaAmber,
    background = KejaNight,
    onBackground = Color(0xFFE6EEEC),
    surface = KejaNightSurface,
    onSurface = Color(0xFFE6EEEC),
    surfaceVariant = KejaNightRaised,
    onSurfaceVariant = Color(0xFFA3B4B1),
    surfaceContainerLow = KejaNightSurface,
    surfaceContainer = KejaNightRaised,
    surfaceContainerHigh = Color(0xFF1C3236),
    outline = KejaNightLine,
    outlineVariant = KejaNightLine
)

private val KejafyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// Brand colors always; the wallpaper-based dynamic color made the app look
// different (and generic) on every phone.
@Composable
fun KejafyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = KejafyShapes,
        content = content
    )
}
