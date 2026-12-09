package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LauncherViewModel
import com.example.ui.components.ControlCenterOverlay
import com.example.ui.components.ThemeSettingsSheet
import com.example.ui.screens.ObsidianHomeScreen
import com.example.ui.theme.ObsidianOSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        setContent {
            val viewModel: LauncherViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            // Apply brightness override cleanly to Activity window if user adjusted Control Center slider
            LaunchedEffect(state.preferences.screenBrightnessOverride) {
                val brightness = state.preferences.screenBrightnessOverride
                val lp = window.attributes
                lp.screenBrightness = if (brightness in 0.05f..1.0f) brightness else -1.0f
                window.attributes = lp
            }

            // Back button closes Control Center, Settings Sheet, or Dynamic Pill cleanly
            BackHandler(
                enabled = state.isControlCenterOpen ||
                    state.isSettingsSheetOpen ||
                    state.isDynamicPillExpanded ||
                    state.searchQuery.isNotEmpty()
            ) {
                when {
                    state.isSettingsSheetOpen -> viewModel.toggleSettingsSheet(false)
                    state.isControlCenterOpen -> viewModel.toggleControlCenter(false)
                    state.isDynamicPillExpanded -> viewModel.toggleDynamicPill(false)
                    state.searchQuery.isNotEmpty() -> viewModel.updateSearchQuery("")
                }
            }

            ObsidianOSTheme(
                accentTheme = state.preferences.accentTheme,
                batterySaverActive = state.isBatterySaverEffective,
                pureBlackBackground = state.preferences.pureBlackOled
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ObsidianHomeScreen(
                        state = state,
                        loadIcon = { app -> viewModel.loadIcon(app) },
                        onAppClick = { app -> viewModel.launchApp(app) },
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onToggleDynamicPill = { viewModel.toggleDynamicPill() },
                        onToggleBatterySaver = viewModel::toggleQuickBatterySaver,
                        onTrimMemory = viewModel::trimMemory,
                        onOpenControlCenter = { viewModel.toggleControlCenter(true) },
                        onOpenThemeSettings = { viewModel.toggleSettingsSheet(true) },
                        onPhoneClick = viewModel::launchDialer,
                        onMessagesClick = viewModel::launchMessages,
                        onCameraClick = viewModel::launchCamera
                    )

                    ControlCenterOverlay(
                        visible = state.isControlCenterOpen,
                        state = state,
                        onDismiss = { viewModel.toggleControlCenter(false) },
                        onOpenWifi = viewModel::openWifiSettings,
                        onOpenBluetooth = viewModel::openBluetoothSettings,
                        onOpenNetwork = viewModel::openNetworkSettings,
                        onToggleTorch = viewModel::toggleTorch,
                        onToggleBatterySaver = viewModel::toggleQuickBatterySaver,
                        onTogglePureOled = {
                            viewModel.setPureBlackOled(!state.preferences.pureBlackOled)
                        },
                        onBrightnessChange = viewModel::setScreenBrightness,
                        onTrimMemory = viewModel::trimMemory,
                        onOpenThemeSettings = { viewModel.toggleSettingsSheet(true) }
                    )

                    ThemeSettingsSheet(
                        visible = state.isSettingsSheetOpen,
                        state = state,
                        onDismiss = { viewModel.toggleSettingsSheet(false) },
                        onSelectBatteryMode = viewModel::setBatterySaverMode,
                        onTogglePureOled = viewModel::setPureBlackOled,
                        onSelectMotion = viewModel::setMotionProfile,
                        onSelectAccent = viewModel::setAccentTheme,
                        onSelectGridDensity = viewModel::setGridDensity,
                        onSetDefaultLauncher = viewModel::openDefaultLauncherChooser
                    )
                }
            }
        }
    }
}
