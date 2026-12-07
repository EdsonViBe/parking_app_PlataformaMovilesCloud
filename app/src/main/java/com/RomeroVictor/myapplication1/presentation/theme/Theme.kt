package com.RomeroVictor.myapplication1.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    inversePrimary = InversePrimary,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    error = ErrorColor,
    onError = OnError,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    background = Background,
    onBackground = OnBackground,
    surface = SurfaceColor,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceTint = SurfaceTint,
    inverseSurface = InverseSurface,
    inverseOnSurface = InverseOnSurface,
    outline = Outline,
    outlineVariant = OutlineVariant,
    surfaceBright = SurfaceBright,
    surfaceDim = SurfaceDim,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
)

private val DarkColorScheme = darkColorScheme(
    primary = InversePrimary,
    onPrimary = Color(0xFF002780),
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    inversePrimary = Primary,
    secondary = Color(0xFFBDC5E9),
    onSecondary = Color(0xFF262F4C),
    secondaryContainer = Color(0xFF3D4664),
    onSecondaryContainer = Color(0xFFDBE1FF),
    tertiary = Color(0xFFBEC5E5),
    onTertiary = Color(0xFF283048),
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = ErrorContainer,
    background = Color(0xFF0B1C30),
    onBackground = Color(0xFFD3E4FE),
    surface = Color(0xFF0B1C30),
    onSurface = Color(0xFFD3E4FE),
    surfaceVariant = Color(0xFF434656),
    onSurfaceVariant = Color(0xFFC3C5D8),
    inverseSurface = Color(0xFFD3E4FE),
    inverseOnSurface = Color(0xFF213145),
    outline = Color(0xFF8D90A1),
    outlineVariant = Color(0xFF434656),
    surfaceContainerLowest = Color(0xFF06111F),
    surfaceContainerLow = Color(0xFF132438),
    surfaceContainer = Color(0xFF17283C),
    surfaceContainerHigh = Color(0xFF213347),
    surfaceContainerHighest = Color(0xFF2C3E53),
)

/** Radios usados en Stitch: lg = 8dp, xl = 12dp, 2xl = 16dp, 3xl = 24dp. */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun Proyecto_finalTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content,
    )
}
