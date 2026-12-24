package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class HellenicExtendedColors(
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val rose: Color,
    val roseContainer: Color,
    val onRoseContainer: Color,
    val olive: Color,
    val oliveContainer: Color,
    val onOliveContainer: Color,
    val steel: Color,
    val steelContainer: Color,
    val onSteelContainer: Color,
)

private val LightExtendedColors = HellenicExtendedColors(
    gold = HoneyGold,
    goldContainer = HoneyGoldContainer,
    onGoldContainer = HoneyGoldOnContainer,
    rose = SantoriniRose,
    roseContainer = SantoriniRoseContainer,
    onRoseContainer = SantoriniOnSecondaryContainer,
    olive = OliveGreen,
    oliveContainer = OliveContainer,
    onOliveContainer = OliveOnContainer,
    steel = SteelSlate,
    steelContainer = SteelSlateContainer,
    onSteelContainer = SteelSlateOnContainer,
)

private val DarkExtendedColors = HellenicExtendedColors(
    gold = HoneyDarkGold,
    goldContainer = HoneyDarkGoldContainer,
    onGoldContainer = HoneyDarkGoldOnContainer,
    rose = SantoriniDarkRose,
    roseContainer = SantoriniDarkRoseContainer,
    onRoseContainer = SantoriniDarkOnSecondaryContainer,
    olive = OliveDarkGreen,
    oliveContainer = OliveDarkContainer,
    onOliveContainer = OliveDarkOnContainer,
    steel = SteelSlateDark,
    steelContainer = SteelSlateDarkContainer,
    onSteelContainer = SteelSlateDarkOnContainer,
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = AegeanPrimary,
    onPrimary = AegeanOnPrimary,
    primaryContainer = AegeanPrimaryContainer,
    onPrimaryContainer = AegeanOnPrimaryContainer,
    secondary = SantoriniRose,
    onSecondary = SantoriniOnSecondary,
    secondaryContainer = SantoriniRoseContainer,
    onSecondaryContainer = SantoriniOnSecondaryContainer,
    tertiary = OliveGreen,
    onTertiary = OliveOnTertiary,
    tertiaryContainer = OliveContainer,
    onTertiaryContainer = OliveOnContainer,
    background = MarbleBackground,
    onBackground = SlateOnSurface,
    surface = MarbleSurface,
    onSurface = SlateOnSurface,
    surfaceVariant = MarbleSurfaceVariant,
    onSurfaceVariant = SlateOnSurfaceVariant,
    outline = MistOutline,
    outlineVariant = MistOutlineVariant,
    error = ErrorRed,
    errorContainer = ErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = AegeanDarkPrimary,
    onPrimary = AegeanDarkOnPrimary,
    primaryContainer = AegeanDarkPrimaryContainer,
    onPrimaryContainer = AegeanDarkOnPrimaryContainer,
    secondary = SantoriniDarkRose,
    onSecondary = SantoriniDarkOnSecondary,
    secondaryContainer = SantoriniDarkRoseContainer,
    onSecondaryContainer = SantoriniDarkOnSecondaryContainer,
    tertiary = OliveDarkGreen,
    onTertiary = OliveDarkOnTertiary,
    tertiaryContainer = OliveDarkContainer,
    onTertiaryContainer = OliveDarkOnContainer,
    background = NightBackground,
    onBackground = NightOnSurface,
    surface = NightSurface,
    onSurface = NightOnSurface,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightOnSurfaceVariant,
    outline = NightOutline,
    outlineVariant = NightOutlineVariant,
    error = ErrorRedDark,
    errorContainer = ErrorContainerDark,
)

val HellenicShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

object HellenicTheme {
    val extended: HellenicExtendedColors
        @Composable get() = LocalExtendedColors.current
}

@Composable
fun HellenicLearnTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalExtendedColors provides extendedColors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = HellenicShapes,
            content = content,
        )
    }
}
