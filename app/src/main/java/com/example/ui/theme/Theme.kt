package com.example.ui.theme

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
    primary = SunOrange,
    onPrimary = Color.White,
    primaryContainer = SunOrangeLight,
    onPrimaryContainer = SunOrangeDark,
    secondary = SkyBlue,
    onSecondary = Color.White,
    secondaryContainer = SkyBlueLight,
    onSecondaryContainer = SkyBlueDark,
    tertiary = MeadowGreen,
    onTertiary = Color.White,
    tertiaryContainer = MeadowGreenLight,
    onTertiaryContainer = MeadowGreenDark,
    background = CreamBackground,
    onBackground = InkDark,
    surface = SoftSurface,
    onSurface = InkDark,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = WarmOutline,
    error = ErrorCoral,
    onError = Color.White,
    errorContainer = ErrorCoralLight,
    onErrorContainer = Color(0xFF991B1B)
)

private val DarkColors = darkColorScheme(
    primary = SunOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF4A2511),
    onPrimaryContainer = SunOrangeLight,
    secondary = SkyBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF143552),
    onSecondaryContainer = SkyBlueLight,
    tertiary = MeadowGreen,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF103C24),
    onTertiaryContainer = MeadowGreenLight,
    background = TwilightBackground,
    onBackground = TwilightInk,
    surface = TwilightSurface,
    onSurface = TwilightInk,
    surfaceVariant = TwilightSurfaceVariant,
    onSurfaceVariant = TwilightMuted,
    outline = Color(0xFF3E4A6B),
    error = ErrorCoral,
    onError = Color.White
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HayaYaSaghiriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
