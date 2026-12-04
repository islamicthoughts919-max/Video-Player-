package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.preferences.AuroraThemePreset

// Deep Obsidian & Midnight Glass Foundations
val ObsidianVoid = Color(0xFF050811)
val ObsidianDeep = Color(0xFF080E1E)
val ObsidianSurface = Color(0xFF0E172E)
val ObsidianElevated = Color(0xFF152240)
val GlassWhite = Color(0xFFFFFFFF)
val GlassTextPrimary = Color(0xFFF3F7FF)
val GlassTextSecondary = Color(0xFFB3C2DC)
val GlassTextMuted = Color(0xFF7B8CA8)

// Glacial Cyan Preset
val CyanPrimary = Color(0xFF5EEAD4)
val CyanAccent = Color(0xFF38BDF8)
val CyanOrbSecondary = Color(0xFF818CF8)
val CyanOrbTertiary = Color(0xFFC084FC)

// Prismatic Violet Preset
val VioletPrimary = Color(0xFFC4B5FD)
val VioletAccent = Color(0xFFA78BFA)
val VioletOrbSecondary = Color(0xFF38BDF8)
val VioletOrbTertiary = Color(0xFFF472B6)

// Emerald Aurora Preset
val EmeraldPrimary = Color(0xFF6EE7B7)
val EmeraldAccent = Color(0xFF34D399)
val EmeraldOrbSecondary = Color(0xFF22D3EE)
val EmeraldOrbTertiary = Color(0xFF818CF8)

// Warm Prism Preset
val AmberPrimary = Color(0xFFFDE68A)
val AmberAccent = Color(0xFFFB923C)
val AmberOrbSecondary = Color(0xFFF472B6)
val AmberOrbTertiary = Color(0xFF38BDF8)

data class AuroraPalette(
    val primary: Color,
    val accent: Color,
    val orbOne: Color,
    val orbTwo: Color,
    val orbThree: Color
)

fun AuroraThemePreset.toPalette(): AuroraPalette = when (this) {
    AuroraThemePreset.GLACIAL_CYAN -> AuroraPalette(
        primary = CyanPrimary,
        accent = CyanAccent,
        orbOne = CyanAccent,
        orbTwo = CyanOrbSecondary,
        orbThree = CyanOrbTertiary
    )
    AuroraThemePreset.PRISMATIC_VIOLET -> AuroraPalette(
        primary = VioletPrimary,
        accent = VioletAccent,
        orbOne = VioletAccent,
        orbTwo = VioletOrbSecondary,
        orbThree = VioletOrbTertiary
    )
    AuroraThemePreset.EMERALD_PRISM -> AuroraPalette(
        primary = EmeraldPrimary,
        accent = EmeraldAccent,
        orbOne = EmeraldAccent,
        orbTwo = EmeraldOrbSecondary,
        orbThree = EmeraldOrbTertiary
    )
    AuroraThemePreset.AMBER_SOLAR -> AuroraPalette(
        primary = AmberPrimary,
        accent = AmberAccent,
        orbOne = AmberAccent,
        orbTwo = AmberOrbSecondary,
        orbThree = AmberOrbTertiary
    )
}
