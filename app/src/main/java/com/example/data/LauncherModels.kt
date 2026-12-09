package com.example.data

import androidx.compose.runtime.Immutable

enum class BatterySaverMode {
    AUTO,
    ALWAYS_ON,
    OFF
}

enum class MotionProfile(val durationMs: Int, val dampingRatio: Float, val stiffness: Float) {
    SNAPPY(durationMs = 130, dampingRatio = 0.82f, stiffness = 900f),
    SMOOTH(durationMs = 240, dampingRatio = 0.78f, stiffness = 520f),
    INSTANT(durationMs = 0, dampingRatio = 1f, stiffness = 10_000f)
}

enum class AccentTheme(val label: String, val previewHex: Long) {
    ELECTRIC_BLUE("iOS Blue", 0xFF0A84FF),
    EMERALD("Emerald", 0xFF30D158),
    AMBER("Saver Amber", 0xFFFF9F0A),
    INDIGO("Deep Indigo", 0xFF5E5CE6),
    CRIMSON("Crimson", 0xFFFF453A)
}

enum class GridDensity(val columns: Int, val maxHomeRows: Int) {
    AIRY_4X3(columns = 4, maxHomeRows = 3),
    COMPACT_4X4(columns = 4, maxHomeRows = 4)
}

enum class AppCategory(val title: String) {
    COMMUNICATION("Social & Comms"),
    MEDIA("Media & Photo"),
    UTILITIES("Tools & System"),
    OTHER("Apps")
}

@Immutable
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory
)

@Immutable
data class DeviceTelemetry(
    val batteryPercent: Int = 85,
    val isCharging: Boolean = false,
    val batteryTempC: Float = 31.0f,
    val systemPowerSaveActive: Boolean = false,
    val availRamMb: Int = 850,
    val totalRamMb: Int = 2048,
    val lowRamDevice: Boolean = true,
    val torchAvailable: Boolean = false,
    val torchOn: Boolean = false
) {
    val usedRamMb: Int get() = (totalRamMb - availRamMb).coerceAtLeast(0)
    val ramUsageFraction: Float
        get() = if (totalRamMb > 0) (usedRamMb.toFloat() / totalRamMb.toFloat()).coerceIn(0f, 1f) else 0.5f
}

@Immutable
data class LauncherPreferences(
    val batterySaverMode: BatterySaverMode = BatterySaverMode.AUTO,
    val pureBlackOled: Boolean = true,
    val motionProfile: MotionProfile = MotionProfile.SNAPPY,
    val accentTheme: AccentTheme = AccentTheme.ELECTRIC_BLUE,
    val gridDensity: GridDensity = GridDensity.AIRY_4X3,
    val screenBrightnessOverride: Float = -1f
)

@Immutable
data class LauncherUiState(
    val isLoadingApps: Boolean = true,
    val installedApps: List<InstalledApp> = emptyList(),
    val pinnedApps: List<InstalledApp> = emptyList(),
    val filteredApps: List<InstalledApp> = emptyList(),
    val searchQuery: String = "",
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val isBatterySaverEffective: Boolean = false,
    val effectiveMotion: MotionProfile = MotionProfile.SNAPPY,
    val isControlCenterOpen: Boolean = false,
    val isDynamicPillExpanded: Boolean = false,
    val isSettingsSheetOpen: Boolean = false,
    val statusBannerMessage: String? = null
)
