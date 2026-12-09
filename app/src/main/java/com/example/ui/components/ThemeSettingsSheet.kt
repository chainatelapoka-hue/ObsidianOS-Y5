package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccentTheme
import com.example.data.BatterySaverMode
import com.example.data.GridDensity
import com.example.data.LauncherUiState
import com.example.data.MotionProfile
import com.example.ui.theme.LocalObsidianColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSettingsSheet(
    visible: Boolean,
    state: LauncherUiState,
    onDismiss: () -> Unit,
    onSelectBatteryMode: (BatterySaverMode) -> Unit,
    onTogglePureOled: (Boolean) -> Unit,
    onSelectMotion: (MotionProfile) -> Unit,
    onSelectAccent: (AccentTheme) -> Unit,
    onSelectGridDensity: (GridDensity) -> Unit,
    onSetDefaultLauncher: () -> Unit
) {
    if (!visible) return
    val colors = LocalObsidianColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF121216),
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("theme_settings_sheet"),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.theme_settings_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "${state.telemetry.availRamMb} MB free / ${state.telemetry.totalRamMb} MB RAM",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.emerald
                    )
                }
            }

            // Battery Saver Mode
            SettingSection(title = stringResource(R.string.battery_mode_title)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChoiceChip(
                        label = stringResource(R.string.battery_mode_auto),
                        selected = state.preferences.batterySaverMode == BatterySaverMode.AUTO,
                        accent = colors.amber,
                        onClick = { onSelectBatteryMode(BatterySaverMode.AUTO) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("setting_battery_auto")
                    )
                    ChoiceChip(
                        label = stringResource(R.string.battery_mode_always),
                        selected = state.preferences.batterySaverMode == BatterySaverMode.ALWAYS_ON,
                        accent = colors.amber,
                        onClick = { onSelectBatteryMode(BatterySaverMode.ALWAYS_ON) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("setting_battery_always")
                    )
                    ChoiceChip(
                        label = stringResource(R.string.battery_mode_off),
                        selected = state.preferences.batterySaverMode == BatterySaverMode.OFF,
                        accent = colors.accent,
                        onClick = { onSelectBatteryMode(BatterySaverMode.OFF) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("setting_battery_off")
                    )
                }
            }

            // Pure Pitch Black Toggle
            val rowShape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(rowShape)
                    .background(Color(0xFF1A1A22))
                    .border(0.6.dp, colors.hairlineBorder, rowShape)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.oled_black_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = stringResource(R.string.oled_black_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = state.preferences.pureBlackOled,
                    onCheckedChange = onTogglePureOled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = colors.accent
                    ),
                    modifier = Modifier.testTag("setting_pure_oled_switch")
                )
            }

            // Animation Speed Profile
            SettingSection(title = stringResource(R.string.motion_speed_title)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChoiceChip(
                        label = stringResource(R.string.motion_snappy),
                        selected = state.preferences.motionProfile == MotionProfile.SNAPPY,
                        accent = colors.accent,
                        onClick = { onSelectMotion(MotionProfile.SNAPPY) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("setting_motion_snappy")
                    )
                    ChoiceChip(
                        label = stringResource(R.string.motion_smooth),
                        selected = state.preferences.motionProfile == MotionProfile.SMOOTH,
                        accent = colors.accent,
                        onClick = { onSelectMotion(MotionProfile.SMOOTH) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("setting_motion_smooth")
                    )
                    ChoiceChip(
                        label = stringResource(R.string.motion_instant),
                        selected = state.preferences.motionProfile == MotionProfile.INSTANT,
                        accent = colors.emerald,
                        onClick = { onSelectMotion(MotionProfile.INSTANT) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("setting_motion_instant")
                    )
                }
            }

            // Grid Density
            SettingSection(title = stringResource(R.string.grid_density_title)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChoiceChip(
                        label = stringResource(R.string.grid_4x4),
                        selected = state.preferences.gridDensity == GridDensity.AIRY_4X3,
                        accent = colors.accent,
                        onClick = { onSelectGridDensity(GridDensity.AIRY_4X3) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("setting_grid_airy")
                    )
                    ChoiceChip(
                        label = stringResource(R.string.grid_4x5),
                        selected = state.preferences.gridDensity == GridDensity.COMPACT_4X4,
                        accent = colors.accent,
                        onClick = { onSelectGridDensity(GridDensity.COMPACT_4X4) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("setting_grid_compact")
                    )
                }
            }

            // Accent Color Selector
            SettingSection(title = stringResource(R.string.accent_color_title)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AccentTheme.entries.forEach { theme ->
                        val selected = state.preferences.accentTheme == theme
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(theme.previewHex))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else Color(0x33FFFFFF),
                                    shape = CircleShape
                                )
                                .clickable { onSelectAccent(theme) }
                                .testTag("setting_accent_${theme.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = theme.label,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onSetDefaultLauncher,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("set_default_launcher_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.set_default_launcher),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingSection(
    title: String,
    content: @Composable () -> Unit
) {
    val colors = LocalObsidianColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = colors.textSecondary
        )
        content()
    }
}

@Composable
private fun ChoiceChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalObsidianColors.current
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(44.dp)
            .clip(shape)
            .background(if (selected) accent.copy(alpha = 0.2f) else Color(0xFF1A1A22))
            .border(
                width = if (selected) 1.dp else 0.6.dp,
                color = if (selected) accent else colors.hairlineBorder,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) accent else colors.textPrimary,
            maxLines = 1
        )
    }
}
