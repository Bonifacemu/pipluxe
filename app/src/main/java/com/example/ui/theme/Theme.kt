package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.data.settings.ThemeMode

val LocalGlassPalette = staticCompositionLocalOf { DarkGlassPalette }

val PipLuxeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PipLuxeTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }
    val palette = if (useDark) DarkGlassPalette else LightGlassPalette
    activeGlassPalette = palette

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = palette.accentBlue,
            onPrimary = palette.onAccent,
            primaryContainer = palette.accentBlueContainer,
            onPrimaryContainer = palette.accentBlue,
            secondary = palette.accentSlate,
            onSecondary = palette.onAccent,
            secondaryContainer = palette.accentSlateContainer,
            onSecondaryContainer = palette.accentSlate,
            tertiary = palette.accentEmerald,
            onTertiary = palette.onAccent,
            tertiaryContainer = palette.accentEmeraldContainer,
            onTertiaryContainer = palette.accentEmerald,
            error = palette.accentRose,
            onError = palette.onAccent,
            errorContainer = palette.accentRoseContainer,
            onErrorContainer = palette.accentRose,
            background = palette.backdropBase,
            onBackground = palette.textPrimary,
            surface = palette.backdropMid,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassSurface,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.glassBorderLight,
            outlineVariant = palette.glassBorderSubtle,
            surfaceContainerLowest = palette.backdropBase,
            surfaceContainerLow = palette.backdropMid,
            surfaceContainer = palette.glassSurface,
            surfaceContainerHigh = palette.glassSurfaceElevated,
            surfaceContainerHighest = palette.glassSurfaceElevated
        )
    } else {
        lightColorScheme(
            primary = palette.accentBlue,
            onPrimary = palette.onAccent,
            primaryContainer = palette.accentBlueContainer,
            onPrimaryContainer = palette.accentBlueDeep,
            secondary = palette.accentSlate,
            onSecondary = palette.onAccent,
            secondaryContainer = palette.accentSlateContainer,
            onSecondaryContainer = palette.accentSlateDeep,
            tertiary = palette.accentEmerald,
            onTertiary = palette.onAccent,
            tertiaryContainer = palette.accentEmeraldContainer,
            onTertiaryContainer = palette.accentEmerald,
            error = palette.accentRose,
            onError = palette.onAccent,
            errorContainer = palette.accentRoseContainer,
            onErrorContainer = palette.accentRose,
            background = palette.backdropBase,
            onBackground = palette.textPrimary,
            surface = palette.backdropMid,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassSurface,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.glassBorderLight,
            outlineVariant = palette.glassBorderSubtle,
            surfaceContainerLowest = palette.glassSurface,
            surfaceContainerLow = palette.glassSurfaceElevated,
            surfaceContainer = palette.glassSurface,
            surfaceContainerHigh = palette.backdropMid,
            surfaceContainerHighest = palette.backdropBase
        )
    }

    CompositionLocalProvider(LocalGlassPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = PipLuxeShapes,
            content = content
        )
    }
}
