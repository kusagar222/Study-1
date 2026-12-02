package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Deep Liquid Obsidian Canvas
val ObsidianVoid = Color(0xFF050A14)
val MidnightDepth = Color(0xFF0A1324)
val DeepSapphire = Color(0xFF0F1D36)
val SlateGlass = Color(0xFF162744)

// Luminous Refractive Accents
val LiquidCyan = Color(0xFF38BDF8)
val GlacialAqua = Color(0xFF2DD4BF)
val CobaltPulse = Color(0xFF3B82F6)
val AuroraEmerald = Color(0xFF34D399)
val SolarAmber = Color(0xFFFBBF24)
val PrismCoral = Color(0xFFFB7185)
val NebulaViolet = Color(0xFFA78BFA)

// Specular Text & Frost Neutrals
val CrystalWhite = Color(0xFFF8FAFC)
val IceMist = Color(0xFFCBD5E1)
val FrostSlate = Color(0xFF94A3B8)
val SubtleGlassOutline = Color(0x3DFFFFFF)
val BrightSpecularEdge = Color(0x73FFFFFF)

// Status Semantic Tokens
val StatusError = Color(0xFFF87171)
val StatusErrorContainer = Color(0x337F1D1D)
val StatusSuccess = Color(0xFF34D399)

object GlassAccentPalette {
    fun colorForKey(key: String): Color = when (key.lowercase()) {
        "cyan" -> LiquidCyan
        "cobalt" -> CobaltPulse
        "emerald" -> AuroraEmerald
        "amber" -> SolarAmber
        "coral" -> PrismCoral
        "violet" -> NebulaViolet
        else -> LiquidCyan
    }

    val allKeys: List<Pair<String, Color>> = listOf(
        "cyan" to LiquidCyan,
        "cobalt" to CobaltPulse,
        "emerald" to AuroraEmerald,
        "amber" to SolarAmber,
        "coral" to PrismCoral,
        "violet" to NebulaViolet,
    )
}
