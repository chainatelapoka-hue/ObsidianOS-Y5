package com.example.data

import android.content.Context
import android.content.SharedPreferences

class PreferencesStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): LauncherPreferences {
        val batteryMode = enumValueOrDefault(
            prefs.getString(KEY_BATTERY_MODE, null),
            BatterySaverMode.AUTO
        )
        val motion = enumValueOrDefault(
            prefs.getString(KEY_MOTION_PROFILE, null),
            MotionProfile.SNAPPY
        )
        val accent = enumValueOrDefault(
            prefs.getString(KEY_ACCENT_THEME, null),
            AccentTheme.ELECTRIC_BLUE
        )
        val grid = enumValueOrDefault(
            prefs.getString(KEY_GRID_DENSITY, null),
            GridDensity.AIRY_4X3
        )
        val pureBlack = prefs.getBoolean(KEY_PURE_BLACK, true)
        val brightness = prefs.getFloat(KEY_BRIGHTNESS, -1f)

        return LauncherPreferences(
            batterySaverMode = batteryMode,
            pureBlackOled = pureBlack,
            motionProfile = motion,
            accentTheme = accent,
            gridDensity = grid,
            screenBrightnessOverride = brightness
        )
    }

    fun save(preferences: LauncherPreferences) {
        prefs.edit()
            .putString(KEY_BATTERY_MODE, preferences.batterySaverMode.name)
            .putBoolean(KEY_PURE_BLACK, preferences.pureBlackOled)
            .putString(KEY_MOTION_PROFILE, preferences.motionProfile.name)
            .putString(KEY_ACCENT_THEME, preferences.accentTheme.name)
            .putString(KEY_GRID_DENSITY, preferences.gridDensity.name)
            .putFloat(KEY_BRIGHTNESS, preferences.screenBrightnessOverride)
            .apply()
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }

    companion object {
        private const val PREFS_NAME = "obsidian_os_prefs"
        private const val KEY_BATTERY_MODE = "battery_mode"
        private const val KEY_PURE_BLACK = "pure_black_oled"
        private const val KEY_MOTION_PROFILE = "motion_profile"
        private const val KEY_ACCENT_THEME = "accent_theme"
        private const val KEY_GRID_DENSITY = "grid_density"
        private const val KEY_BRIGHTNESS = "screen_brightness"
    }
}
