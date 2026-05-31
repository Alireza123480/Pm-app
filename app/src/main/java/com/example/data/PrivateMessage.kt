package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "private_messages")
data class PrivateMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val recipientName: String,
    val hexCipherText: String,
    val securityClassification: String, // "CONFIDENTIAL", "SECRET", "TOP-SECRET"
    val timestamp: Long = System.currentTimeMillis(),
    val passphraseUsed: String,
    val sha256Digest: String
)
