package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PrivateMessageDao {
    @Query("SELECT * FROM private_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<PrivateMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: PrivateMessage)

    @Query("DELETE FROM private_messages")
    suspend fun clearMessages()
}
