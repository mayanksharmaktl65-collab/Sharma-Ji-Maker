package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Light Palette — Royal Blue, Imperial Gold & Crisp White (harmonized with Sharma Ji Maker Logo)
val LightBackground = Color(0xFFF6F8FC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEAF0FA)
val LightPrimary = Color(0xFF0A3485)          // Brand Royal Blue
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFDBE7FF)
val LightOnPrimaryContainer = Color(0xFF031847)
val LightSecondary = Color(0xFFC4860B)        // Brand Imperial Gold
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFFF1CC)
val LightOnSecondaryContainer = Color(0xFF3E2600)
val LightTertiary = Color(0xFF0E7A53)         // Vibrant Emerald
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFD5F7E8)
val LightOnTertiaryContainer = Color(0xFF033824)
val LightOnBackground = Color(0xFF0D1424)
val LightOnSurface = Color(0xFF0D1424)
val LightOnSurfaceVariant = Color(0xFF47546B)
val LightOutline = Color(0xFFCBD5E7)

// Dark Palette — Deep Royal Midnight & Luminous Gold
val DarkBackground = Color(0xFF070F22)
val DarkSurface = Color(0xFF101C36)
val DarkSurfaceVariant = Color(0xFF1A2A4D)
val DarkPrimary = Color(0xFFFFC940)           // Luminous Gold
val DarkOnPrimary = Color(0xFF1D1300)
val DarkPrimaryContainer = Color(0xFF3A2D0B)
val DarkOnPrimaryContainer = Color(0xFFFFE59E)
val DarkSecondary = Color(0xFF60A5FA)         // Luminous Royal Azure
val DarkOnSecondary = Color(0xFF041C3C)
val DarkSecondaryContainer = Color(0xFF123061)
val DarkOnSecondaryContainer = Color(0xFFD6E8FF)
val DarkTertiary = Color(0xFF34D399)          // Luminous Emerald
val DarkOnTertiary = Color(0xFF002919)
val DarkTertiaryContainer = Color(0xFF0B3D2B)
val DarkOnTertiaryContainer = Color(0xFFB7F7DC)
val DarkOnBackground = Color(0xFFF3F6FC)
val DarkOnSurface = Color(0xFFF3F6FC)
val DarkOnSurfaceVariant = Color(0xFFB3C0D9)
val DarkOutline = Color(0xFF2B3D63)

// 7 Rainbow Spectrum Colors (VIBGYOR) for Branded Frontend Styling
val RainbowRed = Color(0xFFE53935)
val RainbowOrange = Color(0xFFFB8C00)
val RainbowYellow = Color(0xFFFBC02D)
val RainbowGreen = Color(0xFF10B981)
val RainbowBlue = Color(0xFF1E88E5)
val RainbowIndigo = Color(0xFF3949AB)
val RainbowViolet = Color(0xFF8E24AA)

val RainbowSpectrumColors = listOf(
    RainbowRed,
    RainbowOrange,
    RainbowYellow,
    RainbowGreen,
    RainbowBlue,
    RainbowIndigo,
    RainbowViolet
)

fun rainbowHorizontalBrush(): Brush = Brush.horizontalGradient(colors = RainbowSpectrumColors)

// Brand & WhatsApp Accents
val BrandDeepBlue = Color(0xFF031847)
val BrandRoyalBlue = Color(0xFF0A3485)
val WhatsAppGreen = Color(0xFF25D366)
val WhatsAppDarkGreen = Color(0xFF075E54)
val GoldAccent = Color(0xFFF5B727)
val MaroonAccent = Color(0xFF8B1E24)
val NavyAccent = Color(0xFF1B2A4A)
val IvoryPaper = Color(0xFFFFFDF7)
