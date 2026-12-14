package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalIsDarkTheme = compositionLocalOf { false }

private val NusaMartLightColorScheme = lightColorScheme(
    primary = AquaGreenDeep,
    onPrimary = Color.White,
    primaryContainer = AquaGreenSoft,
    onPrimaryContainer = Forest950,
    secondary = Forest800,
    onSecondary = Color.White,
    secondaryContainer = Botanical100,
    onSecondaryContainer = Forest900,
    tertiary = Amber400,
    onTertiary = Forest950,
    tertiaryContainer = Amber100,
    onTertiaryContainer = Amber900,
    background = Cream50,
    onBackground = Forest950,
    surface = Color.White,
    onSurface = Forest950,
    surfaceVariant = Botanical50,
    onSurfaceVariant = Slate700,
    outline = Botanical200,
    outlineVariant = AquaGreenBorder,
    error = Rose600,
    onError = Color.White,
    errorContainer = Rose100,
    onErrorContainer = Rose600
)

private val NusaMartDarkColorScheme = darkColorScheme(
    primary = AquaGreen,
    onPrimary = Forest950,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = AquaGreenSoft,
    secondary = AquaGreenBright,
    onSecondary = Forest950,
    secondaryContainer = Forest800,
    onSecondaryContainer = Botanical50,
    tertiary = Amber400,
    onTertiary = Forest950,
    background = Forest950,
    onBackground = Cream50,
    surface = DarkSurface,
    onSurface = Cream50,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Botanical200,
    outline = DarkOutline,
    outlineVariant = AquaGreenDeep,
    error = Rose600,
    onError = Color.White,
    errorContainer = Color(0xFF4C0519),
    onErrorContainer = Rose100
)

val NusaMartShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun nusaCardColor(): Color = if (LocalIsDarkTheme.current) DarkSurface else Color.White

@Composable
fun nusaCardAltColor(): Color = if (LocalIsDarkTheme.current) DarkSurfaceVariant else Botanical50

@Composable
fun nusaBorderColor(): Color = if (LocalIsDarkTheme.current) DarkOutline else Botanical200

@Composable
fun nusaTitleColor(): Color = if (LocalIsDarkTheme.current) Cream50 else Forest950

@Composable
fun nusaMutedColor(): Color = if (LocalIsDarkTheme.current) Botanical200 else Slate500

@Composable
fun NusaMartTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NusaMartDarkColorScheme else NusaMartLightColorScheme
    CompositionLocalProvider(LocalIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = NusaMartShapes,
            content = content
        )
    }
}
