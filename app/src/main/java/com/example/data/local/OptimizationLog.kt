package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "optimization_logs")
data class OptimizationLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "BOOST", "KILL_TASK", "JUNK_CLEAN", "BATTERY_MODE"
    val title: String,
    val description: String,
    val freedMemoryMb: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface OptimizationLogDao {
    @Query("SELECT * FROM optimization_logs ORDER BY timestamp DESC LIMIT 50")
    fun getAllLogs(): Flow<List<OptimizationLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: OptimizationLog)

    @Query("DELETE FROM optimization_logs")
    suspend fun clearLogs()
}

@Database(entities = [OptimizationLog::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun optimizationLogDao(): OptimizationLogDao
}
