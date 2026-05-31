package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "intranet_logs")
data class IntranetLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val eventType: String, // "FIREWALL", "ENCRYPT", "DECRYPT", "UPLOAD", "INTEGRITY"
    val severity: String, // "INFO", "WARNING", "SUCCESS", "CRITICAL"
    val details: String,
    val ipAddress: String, // Router IP
    val timestamp: Long = System.currentTimeMillis()
)
