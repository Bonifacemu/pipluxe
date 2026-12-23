package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val backdropBase: Color,
    val backdropMid: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassBorderLight: Color,
    val glassBorderSecondary: Color,
    val glassBorderSubtle: Color,
    val accentBlue: Color,
    val accentBlueDeep: Color,
    val accentBlueContainer: Color,
    val accentSlate: Color,
    val accentSlateDeep: Color,
    val accentSlateContainer: Color,
    val accentEmerald: Color,
    val accentEmeraldContainer: Color,
    val accentRose: Color,
    val accentRoseContainer: Color,
    val accentAmber: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val onAccent: Color
)

/**
 * True Black OLED Liquid Glass palette with vibrant, intuitive semantic accents:
 * - Electric Sky (#38BDF8): Primary actions, Lot Calculator, active controls
 * - Luminous Violet (#A78BFA): AI Assistant, Candlestick Bible Pro, Charts
 * - Emerald Green (#34D399): Profits, Bullish setups, Completed lessons, Synced
 * - Coral Rose (#FB7185): Losses, Bearish moves, Risk warnings, Mistakes
 * - Warm Gold/Amber (#FBBF24): RealPizzofx YouTube track, Commodities, Pending/Offline
 */
val DarkGlassPalette = GlassPalette(
    isDark = true,
    backdropBase = Color(0xFF000000), // True OLED Black
    backdropMid = Color(0xFF02040A),
    glassSurface = Color(0xFF12151C), // Deep obsidian smoked glass
    glassSurfaceElevated = Color(0xFF1C212C),
    glassBorderLight = Color(0x66FFFFFF), // Crisp iOS specular glass rim
    glassBorderSecondary = Color(0x40A78BFA),
    glassBorderSubtle = Color(0x28FFFFFF),
    accentBlue = Color(0xFF38BDF8), // Electric Sky Cyan
    accentBlueDeep = Color(0xFF0284C7),
    accentBlueContainer = Color(0xFF0B253A),
    accentSlate = Color(0xFFA78BFA), // Luminous Violet
    accentSlateDeep = Color(0xFF7C3AED),
    accentSlateContainer = Color(0xFF1F1635),
    accentEmerald = Color(0xFF34D399), // Vibrant Profit Emerald
    accentEmeraldContainer = Color(0xFF092A20),
    accentRose = Color(0xFFFB7185), // Clear Coral Rose
    accentRoseContainer = Color(0xFF35131E),
    accentAmber = Color(0xFFFBBF24), // Warm Gold Amber
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFC7D0DD),
    textMuted = Color(0xFF8A95A8),
    onAccent = Color(0xFF04070B)
)

val LightGlassPalette = GlassPalette(
    isDark = false,
    backdropBase = Color(0xFFE7EFF8),
    backdropMid = Color(0xFFF4F8FC),
    glassSurface = Color(0xFFFFFFFF),
    glassSurfaceElevated = Color(0xFFF7FAFE),
    glassBorderLight = Color(0xE0FFFFFF),
    glassBorderSecondary = Color(0x386D28D9),
    glassBorderSubtle = Color(0x26132234),
    accentBlue = Color(0xFF0284C7), // Crisp Ocean Sky
    accentBlueDeep = Color(0xFF0369A1),
    accentBlueContainer = Color(0xFFD8EFFC),
    accentSlate = Color(0xFF6D28D9), // Rich Royal Violet
    accentSlateDeep = Color(0xFF5B21B6),
    accentSlateContainer = Color(0xFFEDE9FE),
    accentEmerald = Color(0xFF059669), // Clear Emerald
    accentEmeraldContainer = Color(0xFFD1FAE5),
    accentRose = Color(0xFFE11D48), // Crisp Crimson Rose
    accentRoseContainer = Color(0xFFFFE4E6),
    accentAmber = Color(0xFFD97706), // Rich Warm Amber
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF3B4F69),
    textMuted = Color(0xFF64748B),
    onAccent = Color(0xFFFFFFFF)
)

internal var activeGlassPalette: GlassPalette by mutableStateOf(DarkGlassPalette)

// Reactive palette getters so every screen updates instantly across Dark/Light/System liquid glass modes
val IsDarkGlassTheme: Boolean get() = activeGlassPalette.isDark
val ObsidianVoid: Color get() = activeGlassPalette.backdropBase
val MidnightBase: Color get() = activeGlassPalette.backdropMid
val GlassSurface: Color get() = activeGlassPalette.glassSurface
val GlassSurfaceElevated: Color get() = activeGlassPalette.glassSurfaceElevated
val GlassBorderLight: Color get() = activeGlassPalette.glassBorderLight
val GlassBorderPurple: Color get() = activeGlassPalette.glassBorderSecondary
val GlassBorderSubtle: Color get() = activeGlassPalette.glassBorderSubtle

val NeonElectricBlue: Color get() = activeGlassPalette.accentBlue
val NeonBlueDeep: Color get() = activeGlassPalette.accentBlueDeep
val NeonBlueContainer: Color get() = activeGlassPalette.accentBlueContainer

val NeonPurple: Color get() = activeGlassPalette.accentSlate
val NeonPurpleDeep: Color get() = activeGlassPalette.accentSlateDeep
val NeonPurpleContainer: Color get() = activeGlassPalette.accentSlateContainer

val NeonEmerald: Color get() = activeGlassPalette.accentEmerald
val NeonEmeraldContainer: Color get() = activeGlassPalette.accentEmeraldContainer

val NeonRose: Color get() = activeGlassPalette.accentRose
val NeonRoseContainer: Color get() = activeGlassPalette.accentRoseContainer

val NeonAmber: Color get() = activeGlassPalette.accentAmber

val TextPrimary: Color get() = activeGlassPalette.textPrimary
val TextSecondary: Color get() = activeGlassPalette.textSecondary
val TextMuted: Color get() = activeGlassPalette.textMuted
val OnNeonDark: Color get() = activeGlassPalette.onAccent
