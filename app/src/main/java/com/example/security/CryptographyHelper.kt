package com.example.security

import android.util.Base64
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec
import java.nio.charset.StandardCharsets

object CryptographyHelper {

    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    private val FIXED_IV = byteArrayOf(
        0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07,
        0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F
    )

    /**
     * Hashes string using SHA-256 to produce an integrity checksum.
     */
    fun sha256(input: String): String {
        return try {
            val digest = MessageDigest.getInstance("SHA-256")
            val hashBytes = digest.digest(input.toByteArray(StandardCharsets.UTF_8))
            hashBytes.joinToString("") { String.format("%02x", it) }
        } catch (e: Exception) {
            "SHA-256 Error: ${e.localizedMessage}"
        }
    }

    /**
     * Derives a 256-bit AES key from a passphrase.
     */
    private fun deriveKey(passphrase: String): SecretKeySpec {
        val hash = sha256(passphrase)
        val keyBytes = hash.take(32).toByteArray(StandardCharsets.UTF_8)
        return SecretKeySpec(keyBytes, "AES")
    }

    /**
     * Encrypts plaintext using AES-256 with the given passphrase.
     * Returns a Hexadecimal representation of the encrypted bytes.
     */
    fun encrypt(plainText: String, passphrase: String): String {
        if (plainText.isEmpty()) return ""
        return try {
            val keySpec = deriveKey(passphrase)
            val cipher = Cipher.getInstance(ALGORITHM)
            val ivSpec = IvParameterSpec(FIXED_IV)
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec)
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
            encryptedBytes.joinToString("") { String.format("%02x", it) }
        } catch (e: Exception) {
            "ENCRYPTION_FAILED: ${e.localizedMessage}"
        }
    }

    /**
     * Decrypts standard hexagonal AES ciphertext using the given passphrase.
     */
    fun decrypt(hexCipherText: String, passphrase: String): String {
        if (hexCipherText.isEmpty()) return ""
        if (hexCipherText.startsWith("ENCRYPTION_FAILED")) return "N/A"
        return try {
            val keySpec = deriveKey(passphrase)
            val cipher = Cipher.getInstance(ALGORITHM)
            val ivSpec = IvParameterSpec(FIXED_IV)
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)

            // Convert hex string back to byte array
            val length = hexCipherText.length
            val data = ByteArray(length / 2)
            for (i in 0 until length step 2) {
                data[i / 2] = ((Character.digit(hexCipherText[i], 16) shl 4) +
                        Character.digit(hexCipherText[i + 1], 16)).toByte()
            }

            val decryptedBytes = cipher.doFinal(data)
            String(decryptedBytes, StandardCharsets.UTF_8)
        } catch (e: Exception) {
            "DECRYPTION_FORBIDDEN (Invalid Code/Key)"
        }
    }

    /**
     * Generates a structural visual "fingerprint" or public key signature for display.
     */
    fun generateFingerprint(publicKey: String): String {
        val fullHash = sha256(publicKey)
        if (fullHash.length < 16) return "FINGERPRINT_NA"
        return "SHA256::" + fullHash.chunked(4).take(4).joinToString(":") { it.uppercase() }
    }
}
