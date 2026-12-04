package com.thusharkh.ultraludo.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Background & Surface Palettes (Deep Obsidian & Cyber Luxury)
val BackgroundDark = Color(0xFF070B14)
val BackgroundGradientTop = Color(0xFF0F172A)
val BackgroundGradientBottom = Color(0xFF050811)
val SurfaceDark = Color(0xFF131D31)
val SurfaceDarkElevated = Color(0xFF1E2A44)
val SurfaceGlass = Color(0x731E2A47)
val BorderGlass = Color(0x33A0B3D6)
val BorderGold = Color(0x80FFD700)

// Royal Gold Accents
val GoldLight = Color(0xFFFFE57F)
val GoldPrimary = Color(0xFFFFD700)
val GoldDark = Color(0xFFB8860B)
val GoldGlow = Color(0x66FFD700)

// 4 Classic Ludo Quadrant Colors (High Saturation & Luminous Tones)
val LudoRed = Color(0xFFFF2A42)
val LudoRedDark = Color(0xFFB30C22)
val LudoRedLight = Color(0xFFFF6E80)
val LudoRedGlow = Color(0x66FF2A42)

val LudoGreen = Color(0xFF00D166)
val LudoGreenDark = Color(0xFF007A3B)
val LudoGreenLight = Color(0xFF5CFF9E)
val LudoGreenGlow = Color(0x6600D166)

val LudoYellow = Color(0xFFFFB800)
val LudoYellowDark = Color(0xFFB87800)
val LudoYellowLight = Color(0xFFFFDA66)
val LudoYellowGlow = Color(0x66FFB800)

val LudoBlue = Color(0xFF0080FF)
val LudoBlueDark = Color(0xFF004CB3)
val LudoBlueLight = Color(0xFF66B2FF)
val LudoBlueGlow = Color(0x660080FF)

// Neutral & Text Colors
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)
val TextGold = Color(0xFFFFE082)

// Board specific colors
val BoardPathCell = Color(0xFF182236)
val BoardCellBorder = Color(0xFF283854)
val BoardCenterColor = Color(0xFF0E1626)
val SafeCellStar = Color(0xFFFFD700)

// Luxury Gradients
val GoldGradient = Brush.linearGradient(
    colors = listOf(GoldLight, GoldPrimary, GoldDark)
)

val BackgroundRadialGradient = Brush.radialGradient(
    colors = listOf(Color(0xFF1E2A4A), BackgroundDark)
)

val RedTokenGradient = Brush.verticalGradient(
    colors = listOf(LudoRedLight, LudoRed, LudoRedDark)
)

val GreenTokenGradient = Brush.verticalGradient(
    colors = listOf(LudoGreenLight, LudoGreen, LudoGreenDark)
)

val YellowTokenGradient = Brush.verticalGradient(
    colors = listOf(LudoYellowLight, LudoYellow, LudoYellowDark)
)

val BlueTokenGradient = Brush.verticalGradient(
    colors = listOf(LudoBlueLight, LudoBlue, LudoBlueDark)
)
