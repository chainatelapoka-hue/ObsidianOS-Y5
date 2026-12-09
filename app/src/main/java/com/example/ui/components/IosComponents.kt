package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DeviceTelemetry
import com.example.data.InstalledApp
import com.example.data.MotionProfile
import com.example.ui.theme.LocalObsidianColors

@Composable
fun motionSpringFloat(profile: MotionProfile) = when (profile) {
    MotionProfile.INSTANT -> snap<Float>()
    MotionProfile.SNAPPY -> spring(dampingRatio = profile.dampingRatio, stiffness = profile.stiffness)
    MotionProfile.SMOOTH -> spring(dampingRatio = profile.dampingRatio, stiffness = profile.stiffness)
}

@Composable
fun motionSpringDp(profile: MotionProfile) = when (profile) {
    MotionProfile.INSTANT -> snap<Dp>()
    MotionProfile.SNAPPY -> spring(dampingRatio = profile.dampingRatio, stiffness = profile.stiffness)
    MotionProfile.SMOOTH -> spring(dampingRatio = profile.dampingRatio, stiffness = profile.stiffness)
}

@Composable
fun DynamicStatusPill(
    telemetry: DeviceTelemetry,
    batterySaverActive: Boolean,
    expanded: Boolean,
    motionProfile: MotionProfile,
    bannerMessage: String?,
    onToggleExpand: () -> Unit,
    onToggleBatterySaver: () -> Unit,
    onTrimMemory: () -> Unit,
    onOpenControlCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalObsidianColors.current
    val pillShape = RoundedCornerShape(26.dp)
    val targetWidth by animateDpAsState(
        targetValue = if (expanded) 320.dp else if (bannerMessage != null) 256.dp else 188.dp,
        animationSpec = motionSpringDp(motionProfile),
        label = "pillWidth"
    )
    val accentTint by animateColorAsState(
        targetValue = when {
            batterySaverActive -> colors.amber
            telemetry.isCharging -> colors.emerald
            else -> colors.accent
        },
        animationSpec = tween(durationMillis = if (motionProfile == MotionProfile.INSTANT) 0 else 220),
        label = "pillAccent"
    )

    Column(
        modifier = modifier
            .width(targetWidth)
            .clip(pillShape)
            .background(Color(0xFF0B0B0E))
            .border(0.75.dp, colors.hairlineBorder, pillShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggleExpand
            )
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("dynamic_status_pill"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentTint)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = bannerMessage ?: if (batterySaverActive) {
                        stringResource(R.string.battery_saver_on)
                    } else {
                        "${telemetry.availRamMb} MB Free"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (batterySaverActive || telemetry.isCharging) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_battery_bolt),
                        contentDescription = stringResource(R.string.battery_saver_label),
                        tint = accentTint,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                }
                Text(
                    text = "${telemetry.batteryPercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accentTint
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                animationSpec = if (motionProfile == MotionProfile.INSTANT) snap() else spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(tween(if (motionProfile == MotionProfile.INSTANT) 0 else 140)),
            exit = shrinkVertically(
                animationSpec = tween(if (motionProfile == MotionProfile.INSTANT) 0 else 120)
            ) + fadeOut(tween(if (motionProfile == MotionProfile.INSTANT) 0 else 100))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PillQuickChip(
                        label = if (batterySaverActive) "Saver ON" else "Saver OFF",
                        active = batterySaverActive,
                        activeColor = colors.amber,
                        onClick = onToggleBatterySaver,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pill_saver_toggle")
                    )
                    PillQuickChip(
                        label = "Trim RAM",
                        active = false,
                        activeColor = colors.emerald,
                        onClick = onTrimMemory,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pill_trim_ram")
                    )
                    PillQuickChip(
                        label = "Controls",
                        active = false,
                        activeColor = colors.accent,
                        onClick = onOpenControlCenter,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pill_controls_btn")
                    )
                }
            }
        }
    }
}

@Composable
private fun PillQuickChip(
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalObsidianColors.current
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(36.dp)
            .clip(shape)
            .background(if (active) activeColor.copy(alpha = 0.22f) else Color(0xFF1D1D24))
            .border(
                width = 0.6.dp,
                color = if (active) activeColor.copy(alpha = 0.7f) else colors.hairlineBorder,
                shape = shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) activeColor else colors.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
fun IosAppTile(
    app: InstalledApp,
    motionProfile: MotionProfile,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalObsidianColors.current
    val iconBitmap by produceState<ImageBitmap?>(initialValue = null, app.packageName) {
        value = loadIcon(app)
    }

    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = motionSpringFloat(motionProfile),
        label = "appTileScale"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(app.packageName) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() }
                )
            }
            .padding(vertical = 4.dp)
            .testTag("app_tile_${app.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val squircle = RoundedCornerShape(15.dp)
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(squircle)
                .background(Color(0xFF1A1A22))
                .border(0.6.dp, colors.hairlineBorder, squircle),
            contentAlignment = Alignment.Center
        ) {
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap!!,
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                        .clip(RoundedCornerShape(11.dp))
                )
            } else {
                Text(
                    text = app.label.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.accent
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
            color = colors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun IosBatteryWidget(
    telemetry: DeviceTelemetry,
    batterySaverActive: Boolean,
    motionProfile: MotionProfile,
    onToggleSaver: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalObsidianColors.current
    val ringColor = when {
        batterySaverActive -> colors.amber
        telemetry.isCharging -> colors.emerald
        telemetry.batteryPercent <= 20 -> colors.crimson
        else -> colors.emerald
    }

    val targetSweep = (telemetry.batteryPercent / 100f) * 360f
    val animatedSweep by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = if (motionProfile == MotionProfile.INSTANT) snap() else tween(
            durationMillis = 480,
            easing = FastOutSlowInEasing
        ),
        label = "batterySweep"
    )

    val cardShape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .clip(cardShape)
            .background(colors.glassSurface)
            .border(0.75.dp, colors.hairlineBorder, cardShape)
            .clickable(onClick = onToggleSaver)
            .padding(14.dp)
            .testTag("battery_widget"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(44.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 5.dp.toPx()
                    val inset = strokeWidth / 2f
                    drawArc(
                        color = Color(0xFF282832),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - strokeWidth, size.height - strokeWidth),
                        style = Stroke(width = strokeWidth)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = animatedSweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - strokeWidth, size.height - strokeWidth),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Icon(
                    painter = painterResource(id = R.drawable.ic_battery_bolt),
                    contentDescription = stringResource(R.string.battery_saver_label),
                    tint = ringColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (batterySaverActive) colors.amber.copy(alpha = 0.2f)
                        else Color(0xFF23232D)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (batterySaverActive) "SAVER" else "DARK",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (batterySaverActive) colors.amber else colors.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "${telemetry.batteryPercent}%",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.textPrimary
        )
        Text(
            text = if (batterySaverActive) {
                stringResource(R.string.battery_saver_on)
            } else if (telemetry.isCharging) {
                "${stringResource(R.string.charging_label)} · ${telemetry.batteryTempC.toInt()}°C"
            } else {
                "Tap for Battery Saver"
            },
            style = MaterialTheme.typography.labelMedium,
            color = if (batterySaverActive) colors.amber else colors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IosMemoryWidget(
    telemetry: DeviceTelemetry,
    motionProfile: MotionProfile,
    onTrimMemory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalObsidianColors.current
    val pulseScale = remember { Animatable(1f) }
    var trimPulseCount by remember { mutableStateOf(0) }

    LaunchedEffect(trimPulseCount) {
        if (trimPulseCount > 0 && motionProfile != MotionProfile.INSTANT) {
            pulseScale.animateTo(0.95f, tween(80))
            pulseScale.animateTo(1f, spring(dampingRatio = 0.65f, stiffness = 700f))
        }
    }

    val barFraction by animateFloatAsState(
        targetValue = telemetry.ramUsageFraction,
        animationSpec = if (motionProfile == MotionProfile.INSTANT) snap() else tween(420),
        label = "ramBarFraction"
    )

    val cardShape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = pulseScale.value
                scaleY = pulseScale.value
            }
            .clip(cardShape)
            .background(colors.glassSurface)
            .border(0.75.dp, colors.hairlineBorder, cardShape)
            .clickable {
                trimPulseCount++
                onTrimMemory()
            }
            .padding(14.dp)
            .testTag("memory_widget"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ram_speed),
                    contentDescription = stringResource(R.string.ram_free_title),
                    tint = colors.accent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF23232D))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.ram_boost_action),
                    tint = colors.accent,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "TRIM",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = colors.accent
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "${telemetry.availRamMb} MB",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.textPrimary
        )

        Column {
            Text(
                text = "Free of ${telemetry.totalRamMb} MB RAM",
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF282832))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barFraction)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(colors.accent, colors.emerald)
                            )
                        )
                )
            }
        }
    }
}

@Composable
fun IosFloatingDock(
    motionProfile: MotionProfile,
    onPhoneClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onCameraClick: () -> Unit,
    onLibraryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalObsidianColors.current
    val dockShape = RoundedCornerShape(28.dp)

    Row(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .fillMaxWidth()
            .clip(dockShape)
            .background(colors.glassElevated)
            .border(0.75.dp, colors.hairlineBorder, dockShape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("ios_floating_dock"),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DockIconButton(
            bgColor = Color(0xFF1F7A38),
            contentDescription = stringResource(R.string.dock_phone),
            motionProfile = motionProfile,
            onClick = onPhoneClick,
            testTag = "dock_phone_btn"
        ) {
            Icon(
                imageVector = Icons.Rounded.Phone,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        DockIconButton(
            bgColor = Color(0xFF1C64C9),
            contentDescription = stringResource(R.string.dock_messages),
            motionProfile = motionProfile,
            onClick = onMessagesClick,
            testTag = "dock_messages_btn"
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_message),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(23.dp)
            )
        }

        DockIconButton(
            bgColor = Color(0xFF2D2D36),
            contentDescription = stringResource(R.string.dock_camera),
            motionProfile = motionProfile,
            onClick = onCameraClick,
            testTag = "dock_camera_btn"
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_camera),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(23.dp)
            )
        }

        DockIconButton(
            bgColor = Color(0xFF3A357A),
            contentDescription = stringResource(R.string.dock_library),
            motionProfile = motionProfile,
            onClick = onLibraryClick,
            testTag = "dock_library_btn"
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_apps_grid),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        DockIconButton(
            bgColor = Color(0xFF35353E),
            contentDescription = stringResource(R.string.open_theme_settings),
            motionProfile = motionProfile,
            onClick = onSettingsClick,
            testTag = "dock_settings_btn"
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun DockIconButton(
    bgColor: Color,
    contentDescription: String,
    motionProfile: MotionProfile,
    testTag: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = motionSpringFloat(motionProfile),
        label = "dockScale"
    )
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bgColor)
            .border(0.6.dp, Color(0x33FFFFFF), shape)
            .pointerInput(testTag) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        tryAwaitRelease()
                        pressed = false
                    },
                    onTap = { onClick() }
                )
            }
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        icon()
    }
}
