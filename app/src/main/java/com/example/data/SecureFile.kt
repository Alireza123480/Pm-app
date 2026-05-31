package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "secure_files")
data class SecureFile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileName: String,
    val fileType: String, // e.g. "PDF", "DOCX", "SQL_DUMP", "ZIP"
    val classification: String, // "CONFIDENTIAL", "SECRET", "TOP-SECRET"
    val encryptedContent: String, // Hex raw encrypted text contents
    val uploadedBy: String,
    val sha256Checksum: String,
    val sizeBytes: Long,
    val intranetGateway: String, // Gateway routing address
    val timestamp: Long = System.currentTimeMillis()
)
