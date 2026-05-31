package com.example.data

import kotlinx.coroutines.flow.Flow

class SecureIntranetRepository(
    private val privateMessageDao: PrivateMessageDao,
    private val secureFileDao: SecureFileDao,
    private val intranetLogDao: IntranetLogDao
) {
    val allMessages: Flow<List<PrivateMessage>> = privateMessageDao.getAllMessages()
    val allFiles: Flow<List<SecureFile>> = secureFileDao.getAllFiles()
    val recentLogs: Flow<List<IntranetLog>> = intranetLogDao.getRecentLogs()

    suspend fun insertMessage(message: PrivateMessage) {
        privateMessageDao.insertMessage(message)
    }

    suspend fun clearMessages() {
        privateMessageDao.clearMessages()
    }

    suspend fun insertFile(secureFile: SecureFile) {
        secureFileDao.insertFile(secureFile)
    }

    suspend fun deleteFileById(id: Int) {
        secureFileDao.deleteFileById(id)
    }

    suspend fun clearFiles() {
        secureFileDao.clearFiles()
    }

    suspend fun insertLog(log: IntranetLog) {
        intranetLogDao.insertLog(log)
    }

    suspend fun clearLogs() {
        intranetLogDao.clearLogs()
    }
}
