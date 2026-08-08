package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.AppSettingsAlt
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OptimizationLog
import com.example.model.PowerMode
import com.example.ui.SystemBloatwareItem
import com.example.ui.TaskManagerUiState
import com.example.ui.components.CircularGauge
import com.example.ui.components.MetricStatRow
import com.example.ui.components.OptimizationHistorySection
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.PurpleAccent
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.RoseAccent

@Composable
fun SystemOptimizationTab(
    uiState: TaskManagerUiState,
    historyLogs: List<OptimizationLog>,
    onBoostRam: () -> Unit,
    onCleanJunk: () -> Unit,
    onSelectPowerMode: (PowerMode) -> Unit,
    onToggleDebloat: (Boolean) -> Unit,
    onToggleFastAnimations: (Boolean) -> Unit,
    onToggleDisableGraphicEffects: (Boolean) -> Unit,
    onToggleGameTurbo: (Boolean) -> Unit,
    onToggleAutoPurgeCache: (Boolean) -> Unit,
    onToggleStrictBackgroundLimit: (Boolean) -> Unit,
    onToggleDebloatPackage: (String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showBloatwareList by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        // 1. Speedroid One-Tap Speed & RAM Booster Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("speed_booster_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.RocketLaunch,
                            contentDescription = null,
                            tint = PurplePrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "RAM Booster & Speed Optimizer",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    CircularGauge(
                        percentage = uiState.memoryInfo.usagePercentage,
                        centerTitle = "${uiState.memoryInfo.usagePercentage}%",
                        centerSubtitle = "Memory Load",
                        gaugeSize = 140.dp,
                        strokeWidth = 14.dp,
                        primaryColor = PurplePrimary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Purge cached app buffers to accelerate touch response and eliminate frame drops.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onBoostRam,
                        enabled = !uiState.isBoosting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("ram_boost_now_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PurplePrimary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (uiState.isBoosting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Accelerating Speedroid...", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("BOOST DEVICE SPEED NOW", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    AnimatedVisibility(visible = uiState.boostSuccessMessage != null) {
                        uiState.boostSuccessMessage?.let { msg ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldSecondary.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = msg,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EmeraldSecondary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Interactive Speed Tweaks & Acceleration Check Options Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("speed_tweaks_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = PurpleAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Speed-up Options & Tweaks",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Enable system-level optimizations for maximum responsiveness.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Option 1: Debloat System Apps
                    SpeedTweakToggleRow(
                        icon = Icons.Default.DeleteSweep,
                        title = "Debloat Unnecessary System Apps",
                        subtitle = "Freeze OEM bloatware, analytics daemons & telemetry",
                        checked = uiState.isDebloatEnabled,
                        onCheckedChange = onToggleDebloat,
                        testTag = "toggle_debloat_system_apps"
                    )

                    if (uiState.isDebloatEnabled) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showBloatwareList = !showBloatwareList },
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val debloatedCount = uiState.bloatwareApps.count { it.isDebloated }
                                Text(
                                    text = "Debloated Packages ($debloatedCount/${uiState.bloatwareApps.size})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PurpleAccent
                                )
                                Icon(
                                    imageVector = if (showBloatwareList) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = PurpleAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = showBloatwareList,
                            enter = expandVertically(),
                            exit = shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                uiState.bloatwareApps.forEach { item ->
                                    BloatwareItemRow(
                                        item = item,
                                        onToggle = { onToggleDebloatPackage(item.packageName) }
                                    )
                                }
                            }
                        }
                    }

                    Divider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )

                    // Option 2: Faster Page Animations
                    SpeedTweakToggleRow(
                        icon = Icons.Default.Animation,
                        title = "Accelerate Animations (0.5x Scale)",
                        subtitle = "Makes window transitions & app page openings 2x faster",
                        checked = uiState.isFastAnimationEnabled,
                        onCheckedChange = onToggleFastAnimations,
                        testTag = "toggle_fast_animations"
                    )

                    Divider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )

                    // Option 3: Disable Graphic-Intense Effects
                    SpeedTweakToggleRow(
                        icon = Icons.Default.LayersClear,
                        title = "Disable Graphic-Intense Effects",
                        subtitle = "Turns off translucent blurs and shadow overlays for high FPS",
                        checked = uiState.isDisableGraphicsEffectsEnabled,
                        onCheckedChange = onToggleDisableGraphicEffects,
                        testTag = "toggle_disable_graphics"
                    )

                    Divider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )

                    // Option 4: Game Turbo Mode
                    SpeedTweakToggleRow(
                        icon = Icons.Default.SportsEsports,
                        title = "Game Turbo Overclock Mode",
                        subtitle = "Allocates full CPU clock frequency & GPU bandwidth to foreground apps",
                        checked = uiState.isGameTurboEnabled,
                        onCheckedChange = onToggleGameTurbo,
                        testTag = "toggle_game_turbo"
                    )

                    Divider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )

                    // Option 5: Strict Background Process Limit
                    SpeedTweakToggleRow(
                        icon = Icons.Default.AppSettingsAlt,
                        title = "Strict Background Limit (Max 2)",
                        subtitle = "Restricts non-critical cached processes to preserve maximum free RAM",
                        checked = uiState.isStrictBackgroundLimitEnabled,
                        onCheckedChange = onToggleStrictBackgroundLimit,
                        testTag = "toggle_strict_bg_limit"
                    )

                    Divider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )

                    // Option 6: Auto Purge Cache on Lock
                    SpeedTweakToggleRow(
                        icon = Icons.Default.FlashOn,
                        title = "Auto-Purge Cache on Screen Off",
                        subtitle = "Automatically flushes system temp RAM when device screen is turned off",
                        checked = uiState.isAutoPurgeCacheEnabled,
                        onCheckedChange = onToggleAutoPurgeCache,
                        testTag = "toggle_auto_purge_cache"
                    )
                }
            }
        }

        // 3. Storage & Junk File Cleaner Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("storage_cleaner_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FolderZip,
                                contentDescription = null,
                                tint = EmeraldSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Storage & Junk Cleaner",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = EmeraldSecondary.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "${uiState.storageInfo.totalJunkMb} MB Junk",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    MetricStatRow(
                        label = "Internal Storage (${uiState.storageInfo.usedStorageGb} GB / ${uiState.storageInfo.totalStorageGb} GB)",
                        valueText = "${((uiState.storageInfo.usedStorageGb / uiState.storageInfo.totalStorageGb) * 100).toInt()}% Used",
                        progress = (uiState.storageInfo.usedStorageGb / uiState.storageInfo.totalStorageGb).toFloat(),
                        barColor = EmeraldSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Junk breakdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        JunkCategoryBadge("System Cache", "${uiState.storageInfo.cacheJunkMb} MB", PurplePrimary)
                        JunkCategoryBadge("Temp Logs", "${uiState.storageInfo.tempJunkMb} MB", AmberAccent)
                        JunkCategoryBadge("APK Leftovers", "${uiState.storageInfo.apkJunkMb} MB", RoseAccent)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onCleanJunk,
                        enabled = !uiState.isCleaningJunk && uiState.storageInfo.totalJunkMb > 0,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("clean_junk_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldSecondary,
                            contentColor = MaterialTheme.colorScheme.background
                        )
                    ) {
                        if (uiState.isCleaningJunk) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.background,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cleaning Storage Junk...", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(
                                imageVector = Icons.Default.CleaningServices,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uiState.storageInfo.totalJunkMb > 0) "CLEAN ${uiState.storageInfo.totalJunkMb} MB JUNK FILES" else "Storage Clean & Optimized",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    AnimatedVisibility(visible = uiState.junkSuccessMessage != null) {
                        uiState.junkSuccessMessage?.let { msg ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldSecondary.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = msg,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EmeraldSecondary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Battery Doctor & Power Management Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("battery_doctor_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.BatteryChargingFull,
                                contentDescription = null,
                                tint = AmberAccent,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Battery Life & Health Doctor",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (uiState.batteryStatus.isCharging) EmeraldSecondary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = if (uiState.batteryStatus.isCharging) "Charging" else uiState.batteryStatus.pluggedType,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (uiState.batteryStatus.isCharging) EmeraldSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularGauge(
                            percentage = uiState.batteryStatus.level,
                            centerTitle = "${uiState.batteryStatus.level}%",
                            centerSubtitle = "Battery Level",
                            gaugeSize = 120.dp,
                            strokeWidth = 12.dp,
                            primaryColor = AmberAccent
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "~${uiState.batteryStatus.estTimeRemainingHours} Hours",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Estimated Remaining Time",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Column {
                                    Text(text = "Health", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(text = uiState.batteryStatus.health, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmeraldSecondary)
                                }
                                Column {
                                    Text(text = "Temp", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(text = "${uiState.batteryStatus.temperatureCelsius}°C", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Column {
                                    Text(text = "Voltage", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(text = "${uiState.batteryStatus.voltageMv} mV", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Power Mode Presets",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PowerModeChip(
                            mode = PowerMode.STANDARD,
                            selected = uiState.activePowerMode == PowerMode.STANDARD,
                            title = "Standard",
                            onClick = { onSelectPowerMode(PowerMode.STANDARD) },
                            modifier = Modifier.weight(1f)
                        )
                        PowerModeChip(
                            mode = PowerMode.ULTRA_SAVER,
                            selected = uiState.activePowerMode == PowerMode.ULTRA_SAVER,
                            title = "Ultra Saver",
                            onClick = { onSelectPowerMode(PowerMode.ULTRA_SAVER) },
                            modifier = Modifier.weight(1f)
                        )
                        PowerModeChip(
                            mode = PowerMode.PERFORMANCE,
                            selected = uiState.activePowerMode == PowerMode.PERFORMANCE,
                            title = "Gaming",
                            onClick = { onSelectPowerMode(PowerMode.PERFORMANCE) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 5. Optimization History Room DB Log Card
        item {
            OptimizationHistorySection(
                logs = historyLogs,
                onClearHistory = onClearHistory
            )
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

@Composable
fun SpeedTweakToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) PurplePrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.background,
                checkedTrackColor = PurplePrimary,
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

@Composable
fun BloatwareItemRow(
    item: SystemBloatwareItem,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onToggle() },
        shape = RoundedCornerShape(8.dp),
        color = if (item.isDebloated) PurplePrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.appName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.isDebloated) PurpleAccent else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${item.packageName} (${item.memoryUsageMb} MB)",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Checkbox(
                checked = item.isDebloated,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = PurplePrimary,
                    checkmarkColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@Composable
fun JunkCategoryBadge(label: String, sizeText: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.12f),
        modifier = Modifier.padding(horizontal = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = sizeText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun PowerModeChip(
    mode: PowerMode,
    selected: Boolean,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag("power_mode_${mode.name}"),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) PurplePrimary else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
