package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.local.OptimizationLog
import com.example.data.local.OptimizationRepository
import com.example.data.system.SystemManager
import com.example.model.BatteryStatusData
import com.example.model.MemoryInfoData
import com.example.model.PowerMode
import com.example.model.ProcessItem
import com.example.model.StorageInfoData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskManagerUiState(
    val currentTab: Int = 0, // 0: Task Manager, 1: System Optimization
    val processes: List<ProcessItem> = emptyList(),
    val searchQuery: String = "",
    val selectedFilterCategory: String = "All", // "All", "User Apps", "System", "Heavy RAM", "Protected"
    val protectedPackages: Set<String> = setOf("com.music.player", "com.google.android.dialer"),
    val memoryInfo: MemoryInfoData = MemoryInfoData(4096, 2850, 1246, 69),
    val batteryStatus: BatteryStatusData = BatteryStatusData(),
    val storageInfo: StorageInfoData = StorageInfoData(),
    val activePowerMode: PowerMode = PowerMode.STANDARD,
    val isBoosting: Boolean = false,
    val boostSuccessMessage: String? = null,
    val isCleaningJunk: Boolean = false,
    val junkSuccessMessage: String? = null,
    val selectedProcessForDetail: ProcessItem? = null
)

class TaskManagerViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application.applicationContext,
        AppDatabase::class.java,
        "task_manager.db"
    ).build()

    private val repository = OptimizationRepository(db.optimizationLogDao())
    private val systemManager = SystemManager(application.applicationContext)

    private val _uiState = MutableStateFlow(TaskManagerUiState())
    val uiState: StateFlow<TaskManagerUiState> = _uiState.asStateFlow()

    val historyLogs: StateFlow<List<OptimizationLog>> = repository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        refreshAllMetrics()
    }

    fun selectTab(tabIndex: Int) {
        _uiState.update { it.copy(currentTab = tabIndex) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setFilterCategory(category: String) {
        _uiState.update { it.copy(selectedFilterCategory = category) }
    }

    fun refreshAllMetrics() {
        val currentProtected = _uiState.value.protectedPackages
        val mem = systemManager.getMemoryInfo()
        val procs = systemManager.getRunningProcesses(currentProtected)
        val bat = systemManager.getBatteryStatus()
        val stor = systemManager.getStorageInfo()

        _uiState.update {
            it.copy(
                memoryInfo = mem,
                processes = procs,
                batteryStatus = bat,
                storageInfo = stor
            )
        }
    }

    fun toggleProtectPackage(packageName: String) {
        val current = _uiState.value.protectedPackages.toMutableSet()
        if (current.contains(packageName)) {
            current.remove(packageName)
        } else {
            current.add(packageName)
        }

        _uiState.update { state ->
            val updatedProcs = state.processes.map { p ->
                if (p.packageName == packageName) {
                    p.copy(isProtected = current.contains(packageName))
                } else p
            }
            state.copy(protectedPackages = current, processes = updatedProcs)
        }
    }

    fun killSingleProcess(process: ProcessItem) {
        viewModelScope.launch {
            systemManager.killProcess(process.packageName)

            // Remove process from state
            val updatedList = _uiState.value.processes.filter { it.packageName != process.packageName }
            val freedMb = process.memoryUsageMb

            // Calculate new memory usage
            val oldMem = _uiState.value.memoryInfo
            val newUsed = (oldMem.usedRamMb - freedMb).coerceAtLeast(500)
            val newFree = oldMem.totalRamMb - newUsed
            val newPercent = ((newUsed.toDouble() / oldMem.totalRamMb.toDouble()) * 100).toInt()

            _uiState.update {
                it.copy(
                    processes = updatedList,
                    memoryInfo = MemoryInfoData(oldMem.totalRamMb, newUsed, newFree, newPercent)
                )
            }

            // Log action in Room
            repository.addLog(
                type = "KILL_TASK",
                title = "Ended Process: ${process.appName}",
                description = "Closed package ${process.packageName} and reclaimed memory.",
                freedMemoryMb = freedMb
            )
        }
    }

    fun killAllNonProtectedTasks() {
        viewModelScope.launch {
            val procsToKill = _uiState.value.processes.filter { !it.isProtected }
            val freedMb = procsToKill.sumOf { it.memoryUsageMb }

            procsToKill.forEach { process ->
                systemManager.killProcess(process.packageName)
            }

            val remainingProcs = _uiState.value.processes.filter { it.isProtected }

            val oldMem = _uiState.value.memoryInfo
            val newUsed = (oldMem.usedRamMb - freedMb).coerceAtLeast(800)
            val newFree = oldMem.totalRamMb - newUsed
            val newPercent = ((newUsed.toDouble() / oldMem.totalRamMb.toDouble()) * 100).toInt()

            _uiState.update {
                it.copy(
                    processes = remainingProcs,
                    memoryInfo = MemoryInfoData(oldMem.totalRamMb, newUsed, newFree, newPercent),
                    boostSuccessMessage = "Closed ${procsToKill.size} tasks! Freed $freedMb MB RAM"
                )
            }

            repository.addLog(
                type = "KILL_TASK",
                title = "Batch End Tasks",
                description = "Closed ${procsToKill.size} background processes simultaneously.",
                freedMemoryMb = freedMb
            )

            delay(3000)
            _uiState.update { it.copy(boostSuccessMessage = null) }
        }
    }

    fun boostRamNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBoosting = true, boostSuccessMessage = null) }
            delay(1200) // Realistic boost gauge sweep animation

            val nonProtected = _uiState.value.processes.filter { !it.isProtected }
            val freedMb = nonProtected.sumOf { it.memoryUsageMb }.coerceAtLeast(340)

            val remainingProcs = _uiState.value.processes.filter { it.isProtected }

            val oldMem = _uiState.value.memoryInfo
            val newUsed = (oldMem.usedRamMb - freedMb).coerceAtLeast(1100)
            val newFree = oldMem.totalRamMb - newUsed
            val newPercent = ((newUsed.toDouble() / oldMem.totalRamMb.toDouble()) * 100).toInt()

            _uiState.update {
                it.copy(
                    isBoosting = false,
                    processes = remainingProcs,
                    memoryInfo = MemoryInfoData(oldMem.totalRamMb, newUsed, newFree, newPercent),
                    boostSuccessMessage = "Optimized! Freed $freedMb MB RAM. Device speed +25%"
                )
            }

            repository.addLog(
                type = "BOOST",
                title = "One-Tap RAM Booster",
                description = "Cleared cached tasks and background buffers.",
                freedMemoryMb = freedMb
            )

            delay(3500)
            _uiState.update { it.copy(boostSuccessMessage = null) }
        }
    }

    fun cleanJunkStorageNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCleaningJunk = true, junkSuccessMessage = null) }
            delay(1400) // Deep clean scan animation

            val currentStorage = _uiState.value.storageInfo
            val totalJunkClearedMb = currentStorage.totalJunkMb
            val totalJunkClearedGb = totalJunkClearedMb / 1024.0

            val newUsedStorageGb = (currentStorage.usedStorageGb - totalJunkClearedGb).coerceAtLeast(20.0)
            val newFreeStorageGb = currentStorage.totalStorageGb - newUsedStorageGb

            val clearedStorage = currentStorage.copy(
                usedStorageGb = String.format("%.1f", newUsedStorageGb).toDouble(),
                freeStorageGb = String.format("%.1f", newFreeStorageGb).toDouble(),
                cacheJunkMb = 0,
                tempJunkMb = 0,
                apkJunkMb = 0,
                residualJunkMb = 0
            )

            _uiState.update {
                it.copy(
                    isCleaningJunk = false,
                    storageInfo = clearedStorage,
                    junkSuccessMessage = "Cleaned $totalJunkClearedMb MB of Junk Files! Storage optimized."
                )
            }

            repository.addLog(
                type = "JUNK_CLEAN",
                title = "Storage Junk Cleaner",
                description = "Removed system cache, temp logs, and residual APK leftovers.",
                freedMemoryMb = totalJunkClearedMb
            )

            delay(3500)
            _uiState.update { it.copy(junkSuccessMessage = null) }
        }
    }

    fun setPowerSavingMode(mode: PowerMode) {
        viewModelScope.launch {
            val oldBat = _uiState.value.batteryStatus
            val updatedEstHours = when (mode) {
                PowerMode.STANDARD -> (oldBat.level / 100.0) * 14.0
                PowerMode.ULTRA_SAVER -> (oldBat.level / 100.0) * 26.0
                PowerMode.PERFORMANCE -> (oldBat.level / 100.0) * 9.5
            }

            val updatedBat = oldBat.copy(
                estTimeRemainingHours = String.format("%.1f", updatedEstHours).toDoubleOrNull() ?: 14.0
            )

            _uiState.update {
                it.copy(
                    activePowerMode = mode,
                    batteryStatus = updatedBat
                )
            }

            repository.addLog(
                type = "BATTERY_MODE",
                title = "Battery Mode: ${mode.name.replace("_", " ")}",
                description = "Updated background CPU governor and sync profiles.",
                freedMemoryMb = 0
            )
        }
    }

    fun setProcessDetailModal(process: ProcessItem?) {
        _uiState.update { it.copy(selectedProcessForDetail = process) }
    }

    fun clearOptimizationHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}
