package com.example.ui

import android.app.Application
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccentTheme
import com.example.data.AppRepository
import com.example.data.BatterySaverMode
import com.example.data.DeviceTelemetryManager
import com.example.data.GridDensity
import com.example.data.InstalledApp
import com.example.data.LauncherPreferences
import com.example.data.LauncherUiState
import com.example.data.MotionProfile
import com.example.data.PreferencesStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LauncherViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsStore = PreferencesStore(application)
    private val telemetryManager = DeviceTelemetryManager(application)
    private val appRepository = AppRepository(application)

    private var torchState = false

    private val _uiState = MutableStateFlow(
        LauncherUiState(
            preferences = prefsStore.load(),
            telemetry = telemetryManager.readSnapshot(false)
        ).let { recalculateDerived(it) }
    )
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    init {
        refreshInstalledApps()
        observeSystemTelemetry()
        startLowOverheadMemoryRefresh()
    }

    private fun observeSystemTelemetry() {
        viewModelScope.launch {
            telemetryManager.observeTelemetry { torchState }.collect { snapshot ->
                _uiState.update { current ->
                    recalculateDerived(current.copy(telemetry = snapshot))
                }
            }
        }
    }

    private fun startLowOverheadMemoryRefresh() {
        viewModelScope.launch {
            while (true) {
                val intervalMs = if (_uiState.value.isBatterySaverEffective) 15_000L else 5_000L
                delay(intervalMs)
                val snapshot = telemetryManager.readSnapshot(torchState)
                _uiState.update { current ->
                    recalculateDerived(current.copy(telemetry = snapshot))
                }
            }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = appRepository.loadInstalledApps()
            _uiState.update { current ->
                val pinnedCount = current.preferences.gridDensity.columns *
                    current.preferences.gridDensity.maxHomeRows
                val pinned = selectPinnedApps(apps, pinnedCount)
                val filtered = filterApps(apps, current.searchQuery)
                current.copy(
                    isLoadingApps = false,
                    installedApps = apps,
                    pinnedApps = pinned,
                    filteredApps = filtered
                )
            }
        }
    }

    suspend fun loadIcon(app: InstalledApp): ImageBitmap? = appRepository.loadAppIcon(app)

    fun updateSearchQuery(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                filteredApps = filterApps(current.installedApps, query)
            )
        }
    }

    fun launchApp(app: InstalledApp) {
        appRepository.launchApp(app)
    }

    fun launchDialer() = appRepository.launchDialer()
    fun launchMessages() = appRepository.launchMessages()
    fun launchCamera() = appRepository.launchCamera()

    fun openWifiSettings() = appRepository.openSystemSettings(Settings.ACTION_WIFI_SETTINGS)
    fun openBluetoothSettings() = appRepository.openSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
    fun openNetworkSettings() = appRepository.openSystemSettings(Settings.ACTION_WIRELESS_SETTINGS)
    fun openBatterySettings() = appRepository.openSystemSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS)
    fun openDefaultLauncherChooser() = appRepository.openDefaultLauncherSettings()

    fun toggleControlCenter(open: Boolean? = null) {
        _uiState.update { current ->
            val target = open ?: !current.isControlCenterOpen
            current.copy(
                isControlCenterOpen = target,
                isDynamicPillExpanded = if (target) false else current.isDynamicPillExpanded
            )
        }
    }

    fun toggleDynamicPill(expanded: Boolean? = null) {
        _uiState.update { current ->
            val target = expanded ?: !current.isDynamicPillExpanded
            current.copy(
                isDynamicPillExpanded = target,
                isControlCenterOpen = if (target) false else current.isControlCenterOpen
            )
        }
    }

    fun toggleSettingsSheet(open: Boolean) {
        _uiState.update { current ->
            current.copy(
                isSettingsSheetOpen = open,
                isControlCenterOpen = if (open) false else current.isControlCenterOpen
            )
        }
    }

    fun toggleQuickBatterySaver() {
        val currentMode = _uiState.value.preferences.batterySaverMode
        val nextMode = when {
            _uiState.value.isBatterySaverEffective -> BatterySaverMode.OFF
            currentMode == BatterySaverMode.OFF -> BatterySaverMode.ALWAYS_ON
            else -> BatterySaverMode.ALWAYS_ON
        }
        setBatterySaverMode(nextMode)
    }

    fun setBatterySaverMode(mode: BatterySaverMode) {
        updatePrefs { it.copy(batterySaverMode = mode) }
    }

    fun setPureBlackOled(enabled: Boolean) {
        updatePrefs { it.copy(pureBlackOled = enabled) }
    }

    fun setMotionProfile(profile: MotionProfile) {
        updatePrefs { it.copy(motionProfile = profile) }
    }

    fun setAccentTheme(theme: AccentTheme) {
        updatePrefs { it.copy(accentTheme = theme) }
    }

    fun setGridDensity(density: GridDensity) {
        updatePrefs { it.copy(gridDensity = density) }
        _uiState.update { current ->
            val pinnedCount = density.columns * density.maxHomeRows
            current.copy(pinnedApps = selectPinnedApps(current.installedApps, pinnedCount))
        }
    }

    fun setScreenBrightness(value: Float) {
        updatePrefs { it.copy(screenBrightnessOverride = value) }
    }

    fun toggleTorch() {
        val desired = !torchState
        val success = telemetryManager.toggleTorch(desired)
        if (success) {
            torchState = desired
            val updated = telemetryManager.readSnapshot(torchState)
            _uiState.update { recalculateDerived(it.copy(telemetry = updated)) }
        } else {
            showTransientBanner("Flash hardware unavailable")
        }
    }

    fun trimMemory() {
        appRepository.clearIconCache()
        val updated = telemetryManager.trimMemorySnapshot().copy(torchOn = torchState)
        _uiState.update { recalculateDerived(it.copy(telemetry = updated)) }
        showTransientBanner("Cache trimmed · ${updated.availRamMb} MB free")
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    private fun showTransientBanner(msg: String) {
        _uiState.update { it.copy(statusBannerMessage = msg) }
        viewModelScope.launch {
            delay(2200L)
            _uiState.update { current ->
                if (current.statusBannerMessage == msg) current.copy(statusBannerMessage = null) else current
            }
        }
    }

    private fun updatePrefs(transform: (LauncherPreferences) -> LauncherPreferences) {
        _uiState.update { current ->
            val updatedPrefs = transform(current.preferences)
            prefsStore.save(updatedPrefs)
            recalculateDerived(current.copy(preferences = updatedPrefs))
        }
    }

    private fun recalculateDerived(state: LauncherUiState): LauncherUiState {
        val saverEffective = when (state.preferences.batterySaverMode) {
            BatterySaverMode.ALWAYS_ON -> true
            BatterySaverMode.OFF -> false
            BatterySaverMode.AUTO -> state.telemetry.systemPowerSaveActive || state.telemetry.batteryPercent <= 20
        }
        val effectiveMotion = if (saverEffective) {
            MotionProfile.INSTANT
        } else {
            state.preferences.motionProfile
        }
        return state.copy(
            isBatterySaverEffective = saverEffective,
            effectiveMotion = effectiveMotion
        )
    }

    private fun selectPinnedApps(apps: List<InstalledApp>, limit: Int): List<InstalledApp> {
        if (apps.isEmpty()) return emptyList()
        val priorityKeywords = listOf(
            "camera", "gallery", "photos", "chrome", "browser",
            "whatsapp", "youtube", "settings", "clock", "calculator",
            "music", "files", "calendar", "maps", "play", "store"
        )
        val prioritized = apps.sortedWith(
            compareBy<InstalledApp> { app ->
                val lower = "${app.packageName} ${app.label.lowercase()}"
                val idx = priorityKeywords.indexOfFirst { lower.contains(it) }
                if (idx >= 0) idx else Int.MAX_VALUE
            }.thenBy { it.label.lowercase() }
        )
        return prioritized.take(limit)
    }

    private fun filterApps(apps: List<InstalledApp>, query: String): List<InstalledApp> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return apps
        return apps.filter { it.label.contains(trimmed, ignoreCase = true) }
    }
}
