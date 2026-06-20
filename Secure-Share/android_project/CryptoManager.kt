package com.example.secureshare.data

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.InputStream
import java.io.OutputStream
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec

class CryptoManager {

    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply {
        load(null)
    }

    private val encryptCipher = Cipher.getInstance(TRANSFORMATION)
    private val decryptCipher = Cipher.getInstance(TRANSFORMATION)

    fun encrypt(inputStream: InputStream, outputStream: OutputStream): ByteArray {
        val key = getKey()
        encryptCipher.init(Cipher.ENCRYPT_MODE, key)
        
        // Write IV to the start of the file so we can read it later for decryption
        val iv = encryptCipher.iv
        outputStream.write(iv)

        // Encrypt the stream
        val buffer = ByteArray(1024)
        var bytesRead = inputStream.read(buffer)
        while (bytesRead != -1) {
            val encryptedBytes = encryptCipher.update(buffer, 0, bytesRead)
            outputStream.write(encryptedBytes)
            bytesRead = inputStream.read(buffer)
        }
        val finalBytes = encryptCipher.doFinal()
        outputStream.write(finalBytes)
        
        return iv
    }

    fun decrypt(inputStream: InputStream, outputStream: OutputStream) {
        val key = getKey()
        
        // Read the IV from the beginning of the file (12 bytes for GCM, or 16 for CBC - using CBC/PKCS7 here)
        // Block size for AES is 16 bytes
        val ivSize = encryptCipher.blockSize 
        val iv = ByteArray(ivSize)
        inputStream.read(iv)

        decryptCipher.init(Cipher.DECRYPT_MODE, key, IvParameterSpec(iv))

        val buffer = ByteArray(1024)
        var bytesRead = inputStream.read(buffer)
        while (bytesRead != -1) {
            val decryptedBytes = decryptCipher.update(buffer, 0, bytesRead)
            outputStream.write(decryptedBytes)
            bytesRead = inputStream.read(buffer)
        }
        val finalBytes = decryptCipher.doFinal()
        outputStream.write(finalBytes)
    }

    private fun getKey(): SecretKey {
        val existingKey = keyStore.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry
        return existingKey?.secretKey ?: createKey()
    }

    private fun createKey(): SecretKey {
        return KeyGenerator.getInstance(ALGORITHM, "AndroidKeyStore").apply {
            init(
                KeyGenParameterSpec.Builder(
                    ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(BLOCK_MODE)
                    .setEncryptionPaddings(PADDING)
                    .setUserAuthenticationRequired(false) // Set true if you want biometric prompt
                    .setRandomizedEncryptionRequired(true)
                    .build()
            )
        }.generateKey()
    }

    companion object {
        private const val ALIAS = "SecureShareKey"
        private const val ALGORITHM = KeyProperties.KEY_ALGORITHM_AES
        private const val BLOCK_MODE = KeyProperties.BLOCK_MODE_CBC
        private const val PADDING = KeyProperties.ENCRYPTION_PADDING_PKCS7
        private const val TRANSFORMATION = "$ALGORITHM/$BLOCK_MODE/$PADDING"
    }
}
