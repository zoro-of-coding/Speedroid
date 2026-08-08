package com.example.data.local

import kotlinx.coroutines.flow.Flow

class OptimizationRepository(private val dao: OptimizationLogDao) {
    val allLogs: Flow<List<OptimizationLog>> = dao.getAllLogs()

    suspend fun addLog(type: String, title: String, description: String, freedMemoryMb: Int = 0) {
        dao.insertLog(
            OptimizationLog(
                type = type,
                title = title,
                description = description,
                freedMemoryMb = freedMemoryMb
            )
        )
    }

    suspend fun clearHistory() {
        dao.clearLogs()
    }
}
