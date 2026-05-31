package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SecureFileDao {
    @Query("SELECT * FROM secure_files ORDER BY timestamp DESC")
    fun getAllFiles(): Flow<List<SecureFile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(secureFile: SecureFile)

    @Query("DELETE FROM secure_files WHERE id = :id")
    suspend fun deleteFileById(id: Int)

    @Query("DELETE FROM secure_files")
    suspend fun clearFiles()
}
