package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.OptimizationLog
import com.example.ui.screens.SystemOptimizationTab
import com.example.ui.screens.TaskManagementTab
import com.example.ui.theme.PurplePrimary
import com.example.ui.theme.PurpleSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: TaskManagerViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val historyLogs by viewModel.historyLogs.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (uiState.currentTab == 0) "Speedroid Task Manager" else "Speedroid System Optimizer",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = uiState.currentTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.currentTab == 0) Icons.Filled.Memory else Icons.Outlined.Memory,
                            contentDescription = "Task Manager",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Task Manager",
                            fontSize = 12.sp,
                            fontWeight = if (uiState.currentTab == 0) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PurplePrimary,
                        selectedTextColor = PurplePrimary,
                        indicatorColor = PurplePrimary.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.testTag("tab_task_manager")
                )

                NavigationBarItem(
                    selected = uiState.currentTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.currentTab == 1) Icons.Filled.RocketLaunch else Icons.Outlined.RocketLaunch,
                            contentDescription = "Optimization Tools",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Speed Optimizer",
                            fontSize = 12.sp,
                            fontWeight = if (uiState.currentTab == 1) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PurplePrimary,
                        selectedTextColor = PurplePrimary,
                        indicatorColor = PurplePrimary.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.testTag("tab_system_optimizer")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.currentTab) {
                0 -> TaskManagementTab(
                    uiState = uiState,
                    onSearchChange = viewModel::setSearchQuery,
                    onCategoryChange = viewModel::setFilterCategory,
                    onKillProcess = viewModel::killSingleProcess,
                    onKillAllTasks = viewModel::killAllNonProtectedTasks,
                    onProtectToggle = viewModel::toggleProtectPackage,
                    onRefresh = viewModel::refreshAllMetrics,
                    onSelectProcessDetail = viewModel::setProcessDetailModal
                )
                1 -> SystemOptimizationTab(
                    uiState = uiState,
                    historyLogs = historyLogs,
                    onBoostRam = viewModel::boostRamNow,
                    onCleanJunk = viewModel::cleanJunkStorageNow,
                    onSelectPowerMode = viewModel::setPowerSavingMode,
                    onToggleDebloat = viewModel::toggleDebloatOption,
                    onToggleFastAnimations = viewModel::toggleFastAnimationsOption,
                    onToggleDisableGraphicEffects = viewModel::toggleDisableGraphicEffectsOption,
                    onToggleGameTurbo = viewModel::toggleGameTurboOption,
                    onToggleAutoPurgeCache = viewModel::toggleAutoPurgeCacheOption,
                    onToggleStrictBackgroundLimit = viewModel::toggleStrictBackgroundLimitOption,
                    onToggleDebloatPackage = viewModel::toggleDebloatBloatwarePackage,
                    onClearHistory = viewModel::clearOptimizationHistory
                )
            }
        }
    }
}
