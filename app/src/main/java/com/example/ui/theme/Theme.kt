package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.preferences.AuroraThemePreset
import com.example.data.preferences.GlassFrostLevel

@Immutable
data class LiquidGlassStyle(
    val frostLevel: GlassFrostLevel = GlassFrostLevel.BALANCED,
    val palette: AuroraPalette = AuroraThemePreset.GLACIAL_CYAN.toPalette(),
    val isTvMode: Boolean = false
)

val LocalLiquidGlassStyle = staticCompositionLocalOf { LiquidGlassStyle() }

@Composable
fun VitroXTheme(
    auroraPreset: AuroraThemePreset = AuroraThemePreset.GLACIAL_CYAN,
    frostLevel: GlassFrostLevel = GlassFrostLevel.BALANCED,
    isTvMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = auroraPreset.toPalette()
    val colorScheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = ObsidianVoid,
        primaryContainer = palette.accent.copy(alpha = 0.24f),
        onPrimaryContainer = GlassTextPrimary,
        secondary = palette.orbTwo,
        onSecondary = ObsidianVoid,
        secondaryContainer = palette.orbTwo.copy(alpha = 0.22f),
        onSecondaryContainer = GlassTextPrimary,
        tertiary = palette.orbThree,
        onTertiary = ObsidianVoid,
        background = ObsidianVoid,
        onBackground = GlassTextPrimary,
        surface = ObsidianDeep,
        onSurface = GlassTextPrimary,
        surfaceVariant = ObsidianSurface,
        onSurfaceVariant = GlassTextSecondary,
        outline = GlassWhite.copy(alpha = 0.22f),
        outlineVariant = GlassWhite.copy(alpha = 0.10f),
        error = Color(0xFFFF6B81),
        onError = ObsidianVoid
    )

    val glassStyle = LiquidGlassStyle(
        frostLevel = frostLevel,
        palette = palette,
        isTvMode = isTvMode
    )

    CompositionLocalProvider(LocalLiquidGlassStyle provides glassStyle) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VitroTypography,
            content = content
        )
    }
}
