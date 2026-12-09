package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LauncherUiState
import com.example.data.MotionProfile
import com.example.ui.theme.LocalObsidianColors

@Composable
fun ControlCenterOverlay(
    visible: Boolean,
    state: LauncherUiState,
    onDismiss: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenNetwork: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleBatterySaver: () -> Unit,
    onTogglePureOled: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onTrimMemory: () -> Unit,
    onOpenThemeSettings: () -> Unit
) {
    val colors = LocalObsidianColors.current
    val motion = state.effectiveMotion

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(
            if (motion == MotionProfile.INSTANT) snap() else tween(160)
        ) + slideInVertically(
            initialOffsetY = { -it / 5 },
            animationSpec = if (motion == MotionProfile.INSTANT) snap() else spring(
                dampingRatio = motion.dampingRatio,
                stiffness = motion.stiffness
            )
        ),
        exit = fadeOut(
            if (motion == MotionProfile.INSTANT) snap() else tween(130)
        ) + slideOutVertically(
            targetOffsetY = { -it / 6 },
            animationSpec = tween(if (motion == MotionProfile.INSTANT) 0 else 130)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE8000000))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .testTag("control_center_overlay"),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.control_center_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.device_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(Color(0xFF1E1E26))
                            .testTag("close_control_center_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close_panel),
                            tint = colors.textPrimary
                        )
                    }
                }

                // Connectivity 2x2 + Power Focus Tile Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val cardShape = RoundedCornerShape(24.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(cardShape)
                            .background(colors.glassSurface)
                            .border(0.75.dp, colors.hairlineBorder, cardShape)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ControlCircleButton(
                                iconRes = R.drawable.ic_wifi,
                                label = stringResource(R.string.wifi_label),
                                active = true,
                                activeColor = colors.accent,
                                onClick = onOpenWifi,
                                testTag = "cc_wifi_btn"
                            )
                            ControlCircleButton(
                                iconRes = R.drawable.ic_bluetooth,
                                label = stringResource(R.string.bluetooth_label),
                                active = false,
                                activeColor = colors.accent,
                                onClick = onOpenBluetooth,
                                testTag = "cc_bluetooth_btn"
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ControlCircleButton(
                                iconRes = R.drawable.ic_airplane,
                                label = stringResource(R.string.cellular_label),
                                active = false,
                                activeColor = colors.amber,
                                onClick = onOpenNetwork,
                                testTag = "cc_network_btn"
                            )
                            ControlCircleButton(
                                iconRes = R.drawable.ic_flashlight,
                                label = stringResource(R.string.torch_label),
                                active = state.telemetry.torchOn,
                                activeColor = Color(0xFFFFD60A),
                                onClick = onToggleTorch,
                                testTag = "cc_torch_btn"
                            )
                        }
                    }

                    // Right Power & Performance Stack
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ControlFeatureCard(
                            iconRes = R.drawable.ic_battery_bolt,
                            title = stringResource(R.string.battery_saver_label),
                            subtitle = if (state.isBatterySaverEffective) "Active · Low Draw" else "Tap to Enable",
                            active = state.isBatterySaverEffective,
                            activeColor = colors.amber,
                            onClick = onToggleBatterySaver,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cc_battery_saver_btn")
                        )
                        ControlFeatureCard(
                            iconRes = R.drawable.ic_moon,
                            title = stringResource(R.string.oled_black_title),
                            subtitle = if (state.preferences.pureBlackOled) "Pure #000000" else "Midnight Glow",
                            active = state.preferences.pureBlackOled,
                            activeColor = colors.accent,
                            onClick = onTogglePureOled,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cc_pure_oled_btn")
                        )
                    }
                }

                // Brightness Control Card
                val sliderShape = RoundedCornerShape(22.dp)
                val sliderValue = if (state.preferences.screenBrightnessOverride < 0f) {
                    0.55f
                } else {
                    state.preferences.screenBrightnessOverride
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(sliderShape)
                        .background(colors.glassSurface)
                        .border(0.75.dp, colors.hairlineBorder, sliderShape)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_brightness),
                                contentDescription = stringResource(R.string.brightness_label),
                                tint = colors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.brightness_label),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                        }
                        Text(
                            text = "${(sliderValue * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                    }
                    Slider(
                        value = sliderValue,
                        onValueChange = onBrightnessChange,
                        valueRange = 0.08f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = colors.accent,
                            inactiveTrackColor = Color(0xFF2B2B34)
                        ),
                        modifier = Modifier.testTag("cc_brightness_slider")
                    )
                }

                // Bottom Action Pills: Memory Trim & Theme Tuning
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ControlFeatureCard(
                        iconRes = R.drawable.ic_ram_speed,
                        title = stringResource(R.string.ram_boost_action),
                        subtitle = "${state.telemetry.availRamMb} MB Free",
                        active = false,
                        activeColor = colors.emerald,
                        onClick = onTrimMemory,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cc_trim_ram_btn")
                    )

                    val tuneShape = RoundedCornerShape(22.dp)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(tuneShape)
                            .background(colors.glassSurface)
                            .border(0.75.dp, colors.hairlineBorder, tuneShape)
                            .clickable(onClick = onOpenThemeSettings)
                            .padding(14.dp)
                            .testTag("cc_theme_tuning_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colors.accent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.theme_settings_title),
                                tint = colors.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Tuning",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "Theme & Speed",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlCircleButton(
    @DrawableRes iconRes: Int,
    label: String,
    active: Boolean,
    activeColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalObsidianColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(if (active) activeColor else Color(0xFF282832)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = colors.textSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun ControlFeatureCard(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalObsidianColors.current
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(if (active) activeColor.copy(alpha = 0.22f) else colors.glassSurface)
            .border(
                width = 0.75.dp,
                color = if (active) activeColor.copy(alpha = 0.7f) else colors.hairlineBorder,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (active) activeColor else Color(0xFF282832)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = title,
                tint = if (active) Color.Black else Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = if (active) activeColor else colors.textSecondary,
                maxLines = 1
            )
        }
    }
}
