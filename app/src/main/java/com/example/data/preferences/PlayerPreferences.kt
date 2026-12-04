package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.playerDataStore by preferencesDataStore(name = "vitrox_preferences")

enum class GlassFrostLevel(val label: String, val surfaceAlpha: Float, val borderAlpha: Float) {
    SUBTLE("Crystal Clear", 0.09f, 0.28f),
    BALANCED("Liquid Frost", 0.14f, 0.40f),
    DEEP("Obsidian Glass", 0.22f, 0.52f)
}

enum class AuroraThemePreset(val label: String) {
    GLACIAL_CYAN("Glacial Cyan"),
    PRISMATIC_VIOLET("Prismatic Violet"),
    EMERALD_PRISM("Emerald Aurora"),
    AMBER_SOLAR("Warm Prism")
}

enum class VideoAspectMode(val label: String) {
    FIT("Fit"),
    CROP("Fill / Crop"),
    STRETCH("Stretch"),
    ZOOM_125("Zoom 1.25×")
}

data class PlayerSettings(
    val glassFrost: GlassFrostLevel = GlassFrostLevel.BALANCED,
    val auroraTheme: AuroraThemePreset = AuroraThemePreset.GLACIAL_CYAN,
    val seekStepSeconds: Int = 10,
    val defaultAspectMode: VideoAspectMode = VideoAspectMode.FIT,
    val autoResume: Boolean = true,
    val gesturesEnabled: Boolean = true,
    val longPressBoostEnabled: Boolean = true,
    val doubleTapSeekEnabled: Boolean = true,
    val forceTvMode: Boolean = false
)

class PlayerPreferencesRepository(private val context: Context) {

    private object Keys {
        val GLASS_FROST = stringPreferencesKey("glass_frost")
        val AURORA_THEME = stringPreferencesKey("aurora_theme")
        val SEEK_STEP_SECONDS = intPreferencesKey("seek_step_seconds")
        val DEFAULT_ASPECT_MODE = stringPreferencesKey("default_aspect_mode")
        val AUTO_RESUME = booleanPreferencesKey("auto_resume")
        val GESTURES_ENABLED = booleanPreferencesKey("gestures_enabled")
        val LONG_PRESS_BOOST = booleanPreferencesKey("long_press_boost")
        val DOUBLE_TAP_SEEK = booleanPreferencesKey("double_tap_seek")
        val FORCE_TV_MODE = booleanPreferencesKey("force_tv_mode")
    }

    val settingsFlow: Flow<PlayerSettings> = context.playerDataStore.data.map { prefs ->
        PlayerSettings(
            glassFrost = prefs[Keys.GLASS_FROST]?.let {
                runCatching { GlassFrostLevel.valueOf(it) }.getOrNull()
            } ?: GlassFrostLevel.BALANCED,
            auroraTheme = prefs[Keys.AURORA_THEME]?.let {
                runCatching { AuroraThemePreset.valueOf(it) }.getOrNull()
            } ?: AuroraThemePreset.GLACIAL_CYAN,
            seekStepSeconds = prefs[Keys.SEEK_STEP_SECONDS] ?: 10,
            defaultAspectMode = prefs[Keys.DEFAULT_ASPECT_MODE]?.let {
                runCatching { VideoAspectMode.valueOf(it) }.getOrNull()
            } ?: VideoAspectMode.FIT,
            autoResume = prefs[Keys.AUTO_RESUME] ?: true,
            gesturesEnabled = prefs[Keys.GESTURES_ENABLED] ?: true,
            longPressBoostEnabled = prefs[Keys.LONG_PRESS_BOOST] ?: true,
            doubleTapSeekEnabled = prefs[Keys.DOUBLE_TAP_SEEK] ?: true,
            forceTvMode = prefs[Keys.FORCE_TV_MODE] ?: false
        )
    }

    suspend fun setGlassFrost(level: GlassFrostLevel) {
        context.playerDataStore.edit { it[Keys.GLASS_FROST] = level.name }
    }

    suspend fun setAuroraTheme(preset: AuroraThemePreset) {
        context.playerDataStore.edit { it[Keys.AURORA_THEME] = preset.name }
    }

    suspend fun setSeekStepSeconds(seconds: Int) {
        context.playerDataStore.edit { it[Keys.SEEK_STEP_SECONDS] = seconds }
    }

    suspend fun setDefaultAspectMode(mode: VideoAspectMode) {
        context.playerDataStore.edit { it[Keys.DEFAULT_ASPECT_MODE] = mode.name }
    }

    suspend fun setAutoResume(enabled: Boolean) {
        context.playerDataStore.edit { it[Keys.AUTO_RESUME] = enabled }
    }

    suspend fun setGesturesEnabled(enabled: Boolean) {
        context.playerDataStore.edit { it[Keys.GESTURES_ENABLED] = enabled }
    }

    suspend fun setLongPressBoost(enabled: Boolean) {
        context.playerDataStore.edit { it[Keys.LONG_PRESS_BOOST] = enabled }
    }

    suspend fun setDoubleTapSeek(enabled: Boolean) {
        context.playerDataStore.edit { it[Keys.DOUBLE_TAP_SEEK] = enabled }
    }

    suspend fun setForceTvMode(enabled: Boolean) {
        context.playerDataStore.edit { it[Keys.FORCE_TV_MODE] = enabled }
    }
}
