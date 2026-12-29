package com.example.ui.theme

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
import androidx.compose.ui.unit.dp

@Immutable
data class BiekAccentPalette(
    val isDark: Boolean = false,
    val primaryIndigo: Color = PortalIndigo,
    val primaryIndigoContainer: Color = PortalIndigoContainerLight,
    val jarvis: Color = JarvisCyanLight,
    val jarvisContainer: Color = JarvisCyanContainerLight,
    val jarvisOnContainer: Color = PortalOnIndigoContainerLight,
    val friday: Color = PortalAmber,
    val fridayContainer: Color = PortalAmberContainerLight,
    val fridayOnContainer: Color = PortalOnAmberContainerLight,
    val kitabStart: Color = PortalIndigo,
    val kitabEnd: Color = PortalEmeraldBright,
    val mastery: Color = PortalEmerald,
    val masteryContainer: Color = PortalEmeraldContainerLight,
    val danger: Color = PortalDanger,
    val dangerContainer: Color = PortalDangerContainerLight,
    val hudBorder: Color = PortalOutlineLight,
    val hudBorderSubtle: Color = PortalOutlineSubtleLight,
    val surfaceHigh: Color = PortalSurfaceHighLight,
    val textMuted: Color = PortalTextMutedLight
)

private val LightAccents = BiekAccentPalette(isDark = false)

private val DarkAccents = BiekAccentPalette(
    isDark = true,
    primaryIndigo = PortalIndigoDarkAccent,
    primaryIndigoContainer = PortalIndigoContainerDark,
    jarvis = JarvisCyanDark,
    jarvisContainer = JarvisCyanContainerDark,
    jarvisOnContainer = PortalOnIndigoContainerDark,
    friday = PortalAmberDarkAccent,
    fridayContainer = PortalAmberContainerDark,
    fridayOnContainer = PortalOnAmberContainerDark,
    kitabStart = PortalIndigo,
    kitabEnd = PortalEmerald,
    mastery = PortalEmeraldDarkAccent,
    masteryContainer = PortalEmeraldContainerDark,
    danger = PortalDangerDarkAccent,
    dangerContainer = PortalDangerContainerDark,
    hudBorder = PortalOutlineDark,
    hudBorderSubtle = PortalOutlineSubtleDark,
    surfaceHigh = PortalSurfaceHighDark,
    textMuted = PortalTextMutedDark
)

val LocalBiekAccents = staticCompositionLocalOf { LightAccents }

private val BiekLightColorScheme = lightColorScheme(
    primary = PortalIndigo,
    onPrimary = Color.White,
    primaryContainer = PortalIndigoContainerLight,
    onPrimaryContainer = PortalOnIndigoContainerLight,
    secondary = PortalEmerald,
    onSecondary = Color.White,
    secondaryContainer = PortalEmeraldContainerLight,
    onSecondaryContainer = PortalOnEmeraldContainerLight,
    tertiary = PortalAmber,
    onTertiary = Color.White,
    tertiaryContainer = PortalAmberContainerLight,
    onTertiaryContainer = PortalOnAmberContainerLight,
    background = PortalBgLight,
    onBackground = PortalTextPrimaryLight,
    surface = PortalSurfaceLight,
    onSurface = PortalTextPrimaryLight,
    surfaceVariant = PortalSurfaceVariantLight,
    onSurfaceVariant = PortalTextSecondaryLight,
    outline = PortalOutlineLight,
    outlineVariant = PortalOutlineSubtleLight,
    error = PortalDanger,
    onError = Color.White,
    errorContainer = PortalDangerContainerLight,
    onErrorContainer = PortalOnDangerContainerLight
)

private val BiekDarkColorScheme = darkColorScheme(
    primary = PortalIndigoDarkAccent,
    onPrimary = PortalBgDark,
    primaryContainer = PortalIndigoContainerDark,
    onPrimaryContainer = PortalOnIndigoContainerDark,
    secondary = PortalEmeraldDarkAccent,
    onSecondary = PortalBgDark,
    secondaryContainer = PortalEmeraldContainerDark,
    onSecondaryContainer = PortalOnEmeraldContainerDark,
    tertiary = PortalAmberDarkAccent,
    onTertiary = PortalBgDark,
    tertiaryContainer = PortalAmberContainerDark,
    onTertiaryContainer = PortalOnAmberContainerDark,
    background = PortalBgDark,
    onBackground = PortalTextPrimaryDark,
    surface = PortalSurfaceDark,
    onSurface = PortalTextPrimaryDark,
    surfaceVariant = PortalSurfaceVariantDark,
    onSurfaceVariant = PortalTextSecondaryDark,
    outline = PortalOutlineDark,
    outlineVariant = PortalOutlineSubtleDark,
    error = PortalDangerDarkAccent,
    onError = PortalBgDark,
    errorContainer = PortalDangerContainerDark,
    onErrorContainer = PortalOnDangerContainerDark
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun BiekXiTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val accents = if (darkTheme) DarkAccents else LightAccents
    val colorScheme = if (darkTheme) BiekDarkColorScheme else BiekLightColorScheme
    CompositionLocalProvider(LocalBiekAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

object BiekTheme {
    val accents: BiekAccentPalette
        @Composable get() = LocalBiekAccents.current
}
