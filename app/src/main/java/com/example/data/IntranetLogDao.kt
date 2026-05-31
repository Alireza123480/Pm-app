package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IntranetLogDao {
    @Query("SELECT * FROM intranet_logs ORDER BY timestamp DESC LIMIT 100")
    fun getRecentLogs(): Flow<List<IntranetLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: IntranetLog)

    @Query("DELETE FROM intranet_logs")
    suspend fun clearLogs()
}
