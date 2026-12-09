package com.example.ui.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.AppCategory
import com.example.data.InstalledApp
import com.example.data.LauncherUiState
import com.example.data.MotionProfile
import com.example.ui.components.DynamicStatusPill
import com.example.ui.components.IosAppTile
import com.example.ui.components.IosBatteryWidget
import com.example.ui.components.IosFloatingDock
import com.example.ui.components.IosMemoryWidget
import com.example.ui.theme.LocalObsidianColors
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.PitchBlack
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ObsidianHomeScreen(
    state: LauncherUiState,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    onAppClick: (InstalledApp) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleDynamicPill: () -> Unit,
    onToggleBatterySaver: () -> Unit,
    onTrimMemory: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenThemeSettings: () -> Unit,
    onPhoneClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onCameraClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalObsidianColors.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val scope = rememberCoroutineScope()

    val pureBlack = state.preferences.pureBlackOled || state.isBatterySaverEffective

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                if (pureBlack) {
                    drawRect(PitchBlack)
                } else {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                MidnightSlate,
                                Color(0xFF06070B),
                                PitchBlack
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.22f),
                            radius = size.height * 0.85f
                        )
                    )
                }
            }
            .pointerInput(Unit) {
                var totalDrag = 0f
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        totalDrag += dragAmount
                        if (totalDrag > 90f) {
                            totalDrag = 0f
                            onOpenControlCenter()
                        }
                    },
                    onDragEnd = { totalDrag = 0f },
                    onDragCancel = { totalDrag = 0f }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Status Row: Dynamic Pill + Control Center button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                DynamicStatusPill(
                    telemetry = state.telemetry,
                    batterySaverActive = state.isBatterySaverEffective,
                    expanded = state.isDynamicPillExpanded,
                    motionProfile = state.effectiveMotion,
                    bannerMessage = state.statusBannerMessage,
                    onToggleExpand = onToggleDynamicPill,
                    onToggleBatterySaver = onToggleBatterySaver,
                    onTrimMemory = onTrimMemory,
                    onOpenControlCenter = onOpenControlCenter,
                    modifier = Modifier.align(Alignment.Center)
                )

                IconButton(
                    onClick = onOpenControlCenter,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF17171E))
                        .border(0.6.dp, colors.hairlineBorder, CircleShape)
                        .testTag("open_control_center_btn")
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_tune),
                        contentDescription = stringResource(R.string.open_control_center),
                        tint = colors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Main Horizontal Pager (Home <-> App Library)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("launcher_pager")
            ) { page ->
                if (page == 0) {
                    HomeDashboardPage(
                        state = state,
                        loadIcon = loadIcon,
                        onAppClick = onAppClick,
                        onToggleBatterySaver = onToggleBatterySaver,
                        onTrimMemory = onTrimMemory,
                        onOpenLibrary = {
                            scope.launch {
                                if (state.effectiveMotion == MotionProfile.INSTANT) {
                                    pagerState.scrollToPage(1)
                                } else {
                                    pagerState.animateScrollToPage(1)
                                }
                            }
                        }
                    )
                } else {
                    AppLibraryPage(
                        state = state,
                        loadIcon = loadIcon,
                        onSearchQueryChange = onSearchQueryChange,
                        onAppClick = onAppClick
                    )
                }
            }

            // Subtle Page Dots Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(2) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(width = if (active) 18.dp else 6.dp, height = 6.dp)
                            .clip(CircleShape)
                            .background(if (active) colors.accent else Color(0xFF3A3A46))
                            .clickable {
                                scope.launch {
                                    if (state.effectiveMotion == MotionProfile.INSTANT) {
                                        pagerState.scrollToPage(index)
                                    } else {
                                        pagerState.animateScrollToPage(index)
                                    }
                                }
                            }
                    )
                }
            }

            // Bottom Floating iOS Glass Dock
            IosFloatingDock(
                motionProfile = state.effectiveMotion,
                onPhoneClick = onPhoneClick,
                onMessagesClick = onMessagesClick,
                onCameraClick = onCameraClick,
                onLibraryClick = {
                    scope.launch {
                        val target = if (pagerState.currentPage == 0) 1 else 0
                        if (state.effectiveMotion == MotionProfile.INSTANT) {
                            pagerState.scrollToPage(target)
                        } else {
                            pagerState.animateScrollToPage(target)
                        }
                    }
                },
                onSettingsClick = onOpenThemeSettings
            )
        }
    }
}

@Composable
private fun HomeDashboardPage(
    state: LauncherUiState,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    onAppClick: (InstalledApp) -> Unit,
    onToggleBatterySaver: () -> Unit,
    onTrimMemory: () -> Unit,
    onOpenLibrary: () -> Unit
) {
    val colors = LocalObsidianColors.current
    val context = LocalContext.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    // Listen to OS ACTION_TIME_TICK (fires once per minute -> zero timer wakeups!)
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                nowMillis = System.currentTimeMillis()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    val is24Hour = DateFormat.is24HourFormat(context)
    val timeFormat = remember(is24Hour) {
        SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm", Locale.getDefault())
    }
    val dateFormat = remember {
        SimpleDateFormat("EEEE, d MMM", Locale.getDefault())
    }
    val dateObj = remember(nowMillis) { Date(nowMillis) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_dashboard_page"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Crisp iOS Lock/Home Clock Header
        item(key = "clock_header") {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dateFormat.format(dateObj),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textSecondary
                )
                Text(
                    text = timeFormat.format(dateObj),
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 58.sp, lineHeight = 62.sp),
                    color = colors.textPrimary
                )
            }
        }

        // Smart 2x2 iOS Widgets Row (Battery Saver + Memory Speed)
        item(key = "widgets_row") {
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IosBatteryWidget(
                    telemetry = state.telemetry,
                    batterySaverActive = state.isBatterySaverEffective,
                    motionProfile = state.effectiveMotion,
                    onToggleSaver = onToggleBatterySaver,
                    modifier = Modifier.weight(1f)
                )
                IosMemoryWidget(
                    telemetry = state.telemetry,
                    motionProfile = state.effectiveMotion,
                    onTrimMemory = onTrimMemory,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Pinned Installed Apps Grid Header
        item(key = "pinned_header") {
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.pinned_apps_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textSecondary
                )
                Text(
                    text = stringResource(R.string.library_tab_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenLibrary)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("home_to_library_link")
                )
            }
        }

        if (state.isLoadingApps) {
            item(key = "loading_apps") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = colors.accent,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        } else {
            val cols = state.preferences.gridDensity.columns
            val rows = state.pinnedApps.chunked(cols)
            items(
                items = rows,
                key = { row -> row.joinToString("_") { it.packageName } }
            ) { rowApps ->
                Row(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowApps.forEach { app ->
                        IosAppTile(
                            app = app,
                            motionProfile = state.effectiveMotion,
                            loadIcon = loadIcon,
                            onClick = { onAppClick(app) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(cols - rowApps.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AppLibraryPage(
    state: LauncherUiState,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (InstalledApp) -> Unit
) {
    val colors = LocalObsidianColors.current
    val grouped = remember(state.filteredApps, state.searchQuery) {
        if (state.searchQuery.isNotBlank()) {
            emptyMap()
        } else {
            state.filteredApps.groupBy { it.category }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("app_library_page"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // iOS Spotlight Search Pill
        val searchShape = RoundedCornerShape(18.dp)
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .height(48.dp)
                .clip(searchShape)
                .background(colors.glassSurface)
                .border(0.75.dp, colors.hairlineBorder, searchShape)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (state.searchQuery.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_apps_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_search_input")
                )
            }
            AnimatedVisibility(
                visible = state.searchQuery.isNotEmpty(),
                enter = fadeIn(if (state.effectiveMotion == MotionProfile.INSTANT) snap() else tween(120)),
                exit = fadeOut(if (state.effectiveMotion == MotionProfile.INSTANT) snap() else tween(100))
            ) {
                IconButton(
                    onClick = { onSearchQueryChange("") },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("clear_search_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Clear,
                        contentDescription = stringResource(R.string.clear_search),
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (state.filteredApps.isEmpty() && !state.isLoadingApps) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.no_apps_found),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(top = 6.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.searchQuery.isNotBlank()) {
                    val rows = state.filteredApps.chunked(4)
                    items(
                        items = rows,
                        key = { row -> "search_${row.joinToString("_") { it.packageName }}" }
                    ) { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowApps.forEach { app ->
                                IosAppTile(
                                    app = app,
                                    motionProfile = state.effectiveMotion,
                                    loadIcon = loadIcon,
                                    onClick = { onAppClick(app) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(4 - rowApps.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    AppCategory.entries.forEach { category ->
                        val categoryApps = grouped[category].orEmpty()
                        if (categoryApps.isNotEmpty()) {
                            item(key = "cat_header_${category.name}") {
                                Text(
                                    text = "${category.title} · ${categoryApps.size}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textSecondary,
                                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                                )
                            }
                            val rows = categoryApps.chunked(4)
                            items(
                                items = rows,
                                key = { row -> "${category.name}_${row.joinToString("_") { it.packageName }}" }
                            ) { rowApps ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowApps.forEach { app ->
                                        IosAppTile(
                                            app = app,
                                            motionProfile = state.effectiveMotion,
                                            loadIcon = loadIcon,
                                            onClick = { onAppClick(app) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(4 - rowApps.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
