package com.example.model

data class ProcessItem(
    val packageName: String,
    val appName: String,
    val memoryUsageMb: Int,
    val pid: Int = 0,
    val isSystemApp: Boolean = false,
    val isProtected: Boolean = false,
    val cpuPercent: Float = 1.2f,
    val category: String = "User App"
)

data class MemoryInfoData(
    val totalRamMb: Long,
    val usedRamMb: Long,
    val freeRamMb: Long,
    val usagePercentage: Int
)

data class BatteryStatusData(
    val level: Int = 85,
    val isCharging: Boolean = false,
    val temperatureCelsius: Float = 31.5f,
    val voltageMv: Int = 3850,
    val health: String = "Good",
    val technology: String = "Li-ion",
    val pluggedType: String = "Unplugged",
    val estTimeRemainingHours: Double = 14.5
)

data class StorageInfoData(
    val totalStorageGb: Double = 128.0,
    val usedStorageGb: Double = 68.4,
    val freeStorageGb: Double = 59.6,
    val cacheJunkMb: Int = 840,
    val tempJunkMb: Int = 320,
    val apkJunkMb: Int = 180,
    val residualJunkMb: Int = 210
) {
    val totalJunkMb: Int get() = cacheJunkMb + tempJunkMb + apkJunkMb + residualJunkMb
}

enum class PowerMode {
    STANDARD,
    ULTRA_SAVER,
    PERFORMANCE
}
