package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Immutable
data class LiquidGlassColors(
    val canvasBackground: Color,
    val glassFill: Color,
    val glassFillSubtle: Color,
    val glassFillElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val specularRimBrush: Brush,
    val specularFocusBrush: Brush,
    val liquidButtonGradient: Brush,
    val ambientCausticCyan: Color,
    val ambientCausticViolet: Color,
    val divider: Color
)

private val DarkLiquidGlassColors = LiquidGlassColors(
    canvasBackground = ObsidianMidnight,
    glassFill = DarkGlassFillMedium,
    glassFillSubtle = DarkGlassFillLow,
    glassFillElevated = DarkGlassFillHigh,
    textPrimary = ObsidianTextPrimary,
    textSecondary = ObsidianTextSecondary,
    textTertiary = ObsidianOutline,
    specularRimBrush = Brush.linearGradient(
        colors = listOf(
            SpecularWhite,
            SpecularCyan,
            SpecularViolet,
            SpecularDim
        )
    ),
    specularFocusBrush = Brush.linearGradient(
        colors = listOf(ElectricCyan, AuroraViolet)
    ),
    liquidButtonGradient = Brush.linearGradient(
        colors = listOf(ElectricCyan, AuroraViolet)
    ),
    ambientCausticCyan = Color(0x1F38BDF8),
    ambientCausticViolet = Color(0x2E8B5CF6),
    divider = Color(0x1AFFFFFF)
)

private val LightLiquidGlassColors = LiquidGlassColors(
    canvasBackground = PearlWhiteCanvas,
    glassFill = LightGlassFillMedium,
    glassFillSubtle = LightGlassFillLow,
    glassFillElevated = LightGlassFillHigh,
    textPrimary = PearlTextPrimary,
    textSecondary = PearlTextSecondary,
    textTertiary = PearlOutline,
    specularRimBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xE6FFFFFF),
            Color(0x6638BDF8),
            Color(0x408B5CF6),
            Color(0x1F0E1322)
        )
    ),
    specularFocusBrush = Brush.linearGradient(
        colors = listOf(ElectricCyan, AuroraViolet)
    ),
    liquidButtonGradient = Brush.linearGradient(
        colors = listOf(ElectricCyan, AuroraViolet)
    ),
    ambientCausticCyan = Color(0x1438BDF8),
    ambientCausticViolet = Color(0x1F8B5CF6),
    divider = Color(0x1A0E1322)
)

val LocalLiquidGlassColors = staticCompositionLocalOf { DarkLiquidGlassColors }

private val DarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ElectricCyanDark,
    primaryContainer = ElectricCyanDark,
    onPrimaryContainer = ElectricCyanLight,
    secondary = AuroraViolet,
    onSecondary = AuroraVioletDark,
    secondaryContainer = AuroraVioletDark,
    onSecondaryContainer = AuroraVioletLight,
    tertiary = LavenderPrismatic,
    onTertiary = LavenderPrismaticDark,
    background = ObsidianMidnight,
    onBackground = ObsidianTextPrimary,
    surface = ObsidianSurfaceDim,
    onSurface = ObsidianTextPrimary,
    surfaceVariant = ObsidianSurfaceContainer,
    onSurfaceVariant = ObsidianTextSecondary,
    outline = ObsidianOutline
)

private val LightColorScheme = lightColorScheme(
    primary = ElectricCyan,
    onPrimary = Color.White,
    primaryContainer = PolarBlue,
    onPrimaryContainer = ElectricCyanDark,
    secondary = AuroraViolet,
    onSecondary = Color.White,
    secondaryContainer = AuroraVioletLight,
    onSecondaryContainer = AuroraVioletDark,
    tertiary = LavenderPrismatic,
    onTertiary = Color.White,
    background = PearlWhiteCanvas,
    onBackground = PearlTextPrimary,
    surface = PearlSurfaceLight,
    onSurface = PearlTextPrimary,
    surfaceVariant = PearlSurfaceContainer,
    onSurfaceVariant = PearlTextSecondary,
    outline = PearlOutline
)

@Composable
fun LiquidAiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val glassColors = if (darkTheme) DarkLiquidGlassColors else LightLiquidGlassColors

    CompositionLocalProvider(LocalLiquidGlassColors provides glassColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LiquidTypography,
            content = content
        )
    }
}

object LiquidTheme {
    val glass: LiquidGlassColors
        @Composable
        get() = LocalLiquidGlassColors.current
}
