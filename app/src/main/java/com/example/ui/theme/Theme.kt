package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KidSparkLightColors = lightColorScheme(
    primary = SparkPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEBE7FF),
    onPrimaryContainer = SparkPurpleDark,
    secondary = BerryPink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE5EE),
    onSecondaryContainer = BerryPinkDark,
    tertiary = MintGreen,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD6F9EE),
    onTertiaryContainer = MintGreenDark,
    background = LightBackground,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMuted,
    outline = LightOutline,
    error = CoralRed,
    onError = Color.White
)

private val KidSparkDarkColors = darkColorScheme(
    primary = SparkPurpleLight,
    onPrimary = Color(0xFF14103B),
    primaryContainer = Color(0xFF332978),
    onPrimaryContainer = Color(0xFFECE8FF),
    secondary = BerryPink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF5A1E3A),
    onSecondaryContainer = Color(0xFFFFD9E7),
    tertiary = MintGreen,
    onTertiary = Color(0xFF003828),
    tertiaryContainer = Color(0xFF0E4B3A),
    onTertiaryContainer = Color(0xFFBDF7E5),
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkOutline,
    error = CoralRed,
    onError = Color.White
)

val KidSparkShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun KidSparkTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KidSparkDarkColors else KidSparkLightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = KidSparkShapes,
        content = content
    )
}
