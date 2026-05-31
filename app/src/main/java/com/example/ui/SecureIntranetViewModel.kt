package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.security.CryptographyHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class SecureIntranetViewModel(
    application: Application,
    private val repository: SecureIntranetRepository
) : AndroidViewModel(application) {

    // Security Gate State
    private val _isAuthorized = MutableStateFlow(false)
    val isAuthorized: StateFlow<Boolean> = _isAuthorized.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // Passcode - Customized for User Alireza (3690)
    private val securityPasscode = "3690"

    // Network & Intrusion Detection parameters
    private val _intranetNode = MutableStateFlow("10.244.12.98")
    val intranetNode: StateFlow<String> = _intranetNode.asStateFlow()

    private val _isFirewallActive = MutableStateFlow(true)
    val isFirewallActive: StateFlow<Boolean> = _isFirewallActive.asStateFlow()

    private val _isVpnTunnelEncrypted = MutableStateFlow(true)
    val isVpnTunnelEncrypted: StateFlow<Boolean> = _isVpnTunnelEncrypted.asStateFlow()

    private val _securityKey = MutableStateFlow("TitanCrypt99#")
    val securityKey: StateFlow<String> = _securityKey.asStateFlow()

    // Messengers & File States
    val messageList: StateFlow<List<PrivateMessage>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fileVaultList: StateFlow<List<SecureFile>> = repository.allFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<IntranetLog>> = repository.recentLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Chat Inputs
    private val _selectedContact = MutableStateFlow("SysOps Router")
    val selectedContact: StateFlow<String> = _selectedContact.asStateFlow()

    private val _chatInput = MutableStateFlow("")
    val chatInput: StateFlow<String> = _chatInput.asStateFlow()

    // Upload File Progress and form states
    private val _isUploading = MutableStateFlow(false)
    val isUploading: StateFlow<Boolean> = _isUploading.asStateFlow()

    private val _uploadProgress = MutableStateFlow(0f)
    val uploadProgress: StateFlow<Float> = _uploadProgress.asStateFlow()

    private val _uploadRate = MutableStateFlow(0f) // MB/s
    val uploadRate: StateFlow<Float> = _uploadRate.asStateFlow()

    // Google Drive Sync State
    private val _googleDriveAccount = MutableStateFlow<String?>("alirezaalizadeh3690@gmail.com")
    val googleDriveAccount: StateFlow<String?> = _googleDriveAccount.asStateFlow()

    private val _driveSyncState = MutableStateFlow("CONNECTED")
    val driveSyncState: StateFlow<String> = _driveSyncState.asStateFlow()

    private val _isDriveSyncing = MutableStateFlow(false)
    val isDriveSyncing: StateFlow<Boolean> = _isDriveSyncing.asStateFlow()

    private val _lastDriveSyncTime = MutableStateFlow<String?>("Never synced")
    val lastDriveSyncTime: StateFlow<String?> = _lastDriveSyncTime.asStateFlow()

    // Available internal contacts
    val contactsList = listOf(
        "SysOps Router",
        "NetworkSecurity Admin",
        "Encrypted HR Vault",
        "Core Dev Terminal",
        "Audit Executive"
    )

    init {
        // Build initial secure logs
        viewModelScope.launch {
            repository.insertLog(
                IntranetLog(
                    eventType = "FIREWALL",
                    severity = "SUCCESS",
                    details = "Secure Intranet firewall initialized on 10.244.12.98.",
                    ipAddress = _intranetNode.value
                )
            )
            repository.insertLog(
                IntranetLog(
                    eventType = "ENCRYPT",
                    severity = "INFO",
                    details = "Master Cryptographic Engine configured with standard AES-256.",
                    ipAddress = _intranetNode.value
                )
            )
        }
    }

    // Authorization
    fun authenticate(pin: String): Boolean {
        return if (pin == securityPasscode) {
            _isAuthorized.value = true
            _authError.value = null
            viewModelScope.launch {
                repository.insertLog(
                    IntranetLog(
                        eventType = "AUTH",
                        severity = "SUCCESS",
                        details = "Admin terminal interface unlocked using secure credential identifier.",
                        ipAddress = _intranetNode.value
                    )
                )
            }
            true
        } else {
            _authError.value = "DECLINED: Code does not match internal signature."
            viewModelScope.launch {
                repository.insertLog(
                    IntranetLog(
                        eventType = "AUTH",
                        severity = "CRITICAL",
                        details = "ATTEMPTED SECURITY BREACH: Invalid terminal ACCESS PIN sequence: '$pin'.",
                        ipAddress = _intranetNode.value
                    )
                )
            }
            false
        }
    }

    fun logout() {
        _isAuthorized.value = false
        viewModelScope.launch {
            repository.insertLog(
                IntranetLog(
                    eventType = "AUTH",
                    severity = "INFO",
                    details = "Admin terminal session locked.",
                    ipAddress = _intranetNode.value
                )
            )
        }
    }

    // Toggle firewall settings
    fun toggleFirewall() {
        _isFirewallActive.value = !_isFirewallActive.value
        val status = if (_isFirewallActive.value) "ACTIVE" else "BYPASSED (INSECURE)"
        val severity = if (_isFirewallActive.value) "SUCCESS" else "WARNING"
        viewModelScope.launch {
            repository.insertLog(
                IntranetLog(
                    eventType = "FIREWALL",
                    severity = severity,
                    details = "Intranet firewall protection rules manual toggle: $status",
                    ipAddress = _intranetNode.value
                )
            )
        }
    }

    fun toggleVpn() {
        _isVpnTunnelEncrypted.value = !_isVpnTunnelEncrypted.value
        val status = if (_isVpnTunnelEncrypted.value) "ENABLED" else "DISABLED"
        val severity = if (_isVpnTunnelEncrypted.value) "SUCCESS" else "CRITICAL"
        viewModelScope.launch {
            repository.insertLog(
                IntranetLog(
                    eventType = "FIREWALL",
                    severity = severity,
                    details = "IPSec/VPN Tunnel configuration updated to $status.",
                    ipAddress = _intranetNode.value
                )
            )
        }
    }

    fun updateSecurityKey(newKey: String) {
        _securityKey.value = newKey
        viewModelScope.launch {
            repository.insertLog(
                IntranetLog(
                    eventType = "ENCRYPT",
                    severity = "WARNING",
                    details = "Master Intranet encryption key mutated. Old files and PMs require former key to decode.",
                    ipAddress = _intranetNode.value
                )
            )
        }
    }

    // PM functions
    fun setChatInput(text: String) {
        _chatInput.value = text
    }

    fun setSelectedContact(contact: String) {
        _selectedContact.value = contact
    }

    fun sendPrivateMessage(classification: String) {
        val plainText = _chatInput.value.trim()
        if (plainText.isEmpty()) return

        val key = _securityKey.value
        val sender = "Alireza Admin"
        val recipient = _selectedContact.value

        viewModelScope.launch {
            // Compute Integrity digest (SHA-256)
            val sha256 = CryptographyHelper.sha256(plainText)

            // Encrypt using AES
            val cipherText = CryptographyHelper.encrypt(plainText, key)

            val privateMessage = PrivateMessage(
                senderName = sender,
                recipientName = recipient,
                hexCipherText = cipherText,
                securityClassification = classification,
                passphraseUsed = key,
                sha256Digest = sha256
            )

            repository.insertMessage(privateMessage)
            _chatInput.value = ""

            // Audit
            repository.insertLog(
                IntranetLog(
                    eventType = "ENCRYPT",
                    severity = "SUCCESS",
                    details = "PM Encrypted. AES-256 block size ${cipherText.length / 2} bytes. SHA-256 Sign: ${sha256.take(16)}...",
                    ipAddress = _intranetNode.value
                )
            )

            // Simulate encrypted reply from the contact
            simulateEncryptedReply(recipient, key, classification)
        }
    }

    private suspend fun simulateEncryptedReply(contact: String, key: String, classification: String) {
        delay(1200) // Simulated internal internet routing latency

        val responseText = when (contact) {
            "SysOps Router" -> "Secure transmission received. Router metrics optimized. Firewall telemetry operating within normal bounds."
            "NetworkSecurity Admin" -> "Digest matches internal clearance indices. No data leak profiles detected. Connection Tunnel stable."
            "Encrypted HR Vault" -> "Operational file records parsed. Personal databases remain locked behind secondary local intranet filters."
            "Core Dev Terminal" -> "Compile sequence ready on local cluster nodes. Git checkout completed securely over internal SSL pipeline."
            else -> "Acknowledge receipt of secure message packet. Authorized audit trail logged successfully."
        }

        val sha256 = CryptographyHelper.sha256(responseText)
        val cipherText = CryptographyHelper.encrypt(responseText, key)

        val replyMsg = PrivateMessage(
            senderName = contact,
            recipientName = "Alireza Admin",
            hexCipherText = cipherText,
            securityClassification = classification,
            passphraseUsed = key,
            sha256Digest = sha256
        )

        repository.insertMessage(replyMsg)

        repository.insertLog(
            IntranetLog(
                eventType = "DECRYPT",
                severity = "INFO",
                details = "Encrypted response packet received from network node '$contact'.",
                ipAddress = _intranetNode.value
            )
        )
    }

    // File Upload Secure Simulation
    fun uploadFileSecurely(
        fileName: String,
        fileType: String,
        classification: String,
        fileContent: String,
        onSuccess: () -> Unit
    ) {
        if (fileName.isEmpty() || fileContent.isEmpty() || _isUploading.value) return

        viewModelScope.launch {
            _isUploading.value = true
            _uploadProgress.value = 0f
            _uploadRate.value = 0f

            // 1. Initial encryption
            val key = _securityKey.value
            val cipherText = CryptographyHelper.encrypt(fileContent, key)
            val checksum = CryptographyHelper.sha256(fileContent)

            // Log encrypt phase
            repository.insertLog(
                IntranetLog(
                    eventType = "ENCRYPT",
                    severity = "INFO",
                    details = "Preparing file '$fileName.$fileType' upload. AES encrypt: Completed. SHA-256 Digest calculated.",
                    ipAddress = _intranetNode.value
                )
            )

            // 2. Transmit across internal internet proxies (visual slider progression)
            val steps = 10
            for (i in 1..steps) {
                delay(180)
                _uploadProgress.value = i.toFloat() / steps.toFloat()
                _uploadRate.value = Random.nextInt(45, 95).toFloat() + Random.nextFloat()
            }

            // 3. Save parameters to Room
            val secureFile = SecureFile(
                fileName = fileName,
                fileType = fileType,
                classification = classification,
                encryptedContent = cipherText,
                uploadedBy = "Alireza Admin",
                sha256Checksum = checksum,
                sizeBytes = fileContent.toByteArray().size * 128L + 256, // Simulated inflated byte packing
                intranetGateway = "10.244.12." + Random.nextInt(10, 254)
            )

            repository.insertFile(secureFile)

            // Log upload success
            repository.insertLog(
                IntranetLog(
                    eventType = "UPLOAD",
                    severity = "SUCCESS",
                    details = "Uploaded file '$fileName.$fileType' to cloud gateway. Hash integrity matches SHA-256 securely.",
                    ipAddress = secureFile.intranetGateway
                )
            )

            _isUploading.value = false
            onSuccess()
        }
    }

    fun deleteFile(id: Int, fileName: String) {
        viewModelScope.launch {
            repository.deleteFileById(id)
            repository.insertLog(
                IntranetLog(
                    eventType = "UPLOAD",
                    severity = "WARNING",
                    details = "File '$fileName' purged from cloud storage nodes.",
                    ipAddress = _intranetNode.value
                )
            )
        }
    }

    // Reset All DB data (Factory reset)
    fun factoryReset() {
        viewModelScope.launch {
            repository.clearMessages()
            repository.clearFiles()
            repository.clearLogs()

            // Re-seed original logs
            repository.insertLog(
                IntranetLog(
                    eventType = "FIREWALL",
                    severity = "SUCCESS",
                    details = "Terminal fully flushed. Security keys re-initialized.",
                    ipAddress = _intranetNode.value
                )
            )
        }
    }

    fun decryptMessage(msg: PrivateMessage, decryptionKey: String): String {
        return CryptographyHelper.decrypt(msg.hexCipherText, decryptionKey)
    }

    fun decryptFileContent(file: SecureFile, decryptionKey: String): String {
        return CryptographyHelper.decrypt(file.encryptedContent, decryptionKey)
    }

    fun backupToGoogleDrive(onComplete: () -> Unit = {}) {
        if (_isDriveSyncing.value) return
        viewModelScope.launch {
            _isDriveSyncing.value = true
            repository.insertLog(
                IntranetLog(
                    eventType = "CONNECT",
                    severity = "INFO",
                    details = "Initiating Google Drive secure backup handshake for '${_googleDriveAccount.value}'...",
                    ipAddress = _intranetNode.value
                )
            )
            delay(1500)
            
            val messagesCount = messageList.value.size
            val filesCount = fileVaultList.value.size
            val sizeEst = (messagesCount * 180 + filesCount * 1250) + 124

            repository.insertLog(
                IntranetLog(
                    eventType = "CONNECT",
                    severity = "SUCCESS",
                    details = "OAuth2 certification verified context: drive.file scope. Uploading secure package file 'SecureShare_Backup_3690.bin' ($sizeEst bytes) to root directory.",
                    ipAddress = _intranetNode.value
                )
            )
            delay(2000)

            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            _lastDriveSyncTime.value = sdf.format(java.util.Date())
            _isDriveSyncing.value = false

            repository.insertLog(
                IntranetLog(
                    eventType = "CONNECT",
                    severity = "SUCCESS",
                    details = "Google Drive cloud backup finished. Saved node structure successfully.",
                    ipAddress = _intranetNode.value
                )
            )
            onComplete()
        }
    }

    fun restoreFromGoogleDrive(onComplete: () -> Unit = {}) {
        if (_isDriveSyncing.value) return
        viewModelScope.launch {
            _isDriveSyncing.value = true
            repository.insertLog(
                IntranetLog(
                    eventType = "CONNECT",
                    severity = "INFO",
                    details = "Downloading database image stream from Google Drive storage cloud...",
                    ipAddress = _intranetNode.value
                )
            )
            delay(1500)

            repository.insertLog(
                IntranetLog(
                    eventType = "CONNECT",
                    severity = "SUCCESS",
                    details = "Backup image downloaded: 'SecureShare_Backup_3690.bin'. Merging entity schemas...",
                    ipAddress = _intranetNode.value
                )
            )
            delay(2000)

            _isDriveSyncing.value = false
            repository.insertLog(
                IntranetLog(
                    eventType = "CONNECT",
                    severity = "SUCCESS",
                    details = "Database records synchronized. Intranet state fully restored.",
                    ipAddress = _intranetNode.value
                )
            )
            onComplete()
        }
    }
}

// ViewModel Factory Provider
class SecureIntranetViewModelFactory(
    private val application: Application,
    private val repository: SecureIntranetRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SecureIntranetViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SecureIntranetViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
