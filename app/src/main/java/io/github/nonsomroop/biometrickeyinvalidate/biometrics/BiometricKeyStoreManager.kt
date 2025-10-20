package io.github.nonsomroop.biometrickeyinvalidate.biometrics

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlin.coroutines.cancellation.CancellationException

private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
private const val KEY_ALIAS = "biometric_demo_key"
private const val ENCRYPTION_TRANSFORMATION = "${KeyProperties.KEY_ALGORITHM_AES}/${KeyProperties.BLOCK_MODE_GCM}/${KeyProperties.ENCRYPTION_PADDING_NONE}"

class BiometricKeyStoreManager {
    fun getCipherForEncryption(): Cipher {
        val secretKey = ensureSecretKey()
        return Cipher.getInstance(ENCRYPTION_TRANSFORMATION).apply {
            init(Cipher.ENCRYPT_MODE, secretKey)
        }
    }

    fun encryptDemoPayload(cipher: Cipher, payload: ByteArray = "BiometricKeyInvalidate Demo".encodeToByteArray()): EncryptionResult {
        val encrypted = cipher.doFinal(payload)
        return EncryptionResult(
            initializationVector = cipher.iv,
            ciphertext = encrypted
        )
    }

    fun decryptDemoPayload(result: EncryptionResult): ByteArray {
        return getCipherForDecryption(result).doFinal(result.ciphertext)
    }

    fun getCipherForDecryption(result: EncryptionResult): Cipher {
        return Cipher.getInstance(ENCRYPTION_TRANSFORMATION).apply {
            init(Cipher.DECRYPT_MODE, ensureSecretKey(), GCMParameterSpec(128, result.initializationVector))
        }
    }

    fun evaluateKeyStatus(): KeyStatus {
        val keyStore = loadKeyStore()
        val secretKey = keyStore.getKey(KEY_ALIAS, null) as? SecretKey ?: return KeyStatus.Missing
        return try {
            Cipher.getInstance(ENCRYPTION_TRANSFORMATION).apply {
                init(Cipher.ENCRYPT_MODE, secretKey)
            }
            KeyStatus.Protected
        } catch (ex: Throwable) {
            if (ex is CancellationException) throw ex
            when (ex) {
                is java.security.UnrecoverableKeyException -> KeyStatus.Missing
                is android.security.keystore.KeyPermanentlyInvalidatedException -> KeyStatus.Invalidated
                else -> KeyStatus.Error(ex.message ?: "Unknown error")
            }
        }
    }

    fun resetKey() {
        deleteKey()
        generateKey()
    }

    fun deleteKey() {
        val keyStore = loadKeyStore()
        if (keyStore.containsAlias(KEY_ALIAS)) {
            keyStore.deleteEntry(KEY_ALIAS)
        }
    }

    private fun ensureSecretKey(): SecretKey {
        val keyStore = loadKeyStore()
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) {
            return existing
        }
        return generateKey()
    }

    private fun generateKey(): SecretKey {
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val builder = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(true)
            .setInvalidatedByBiometricEnrollment(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            builder.setUserAuthenticationParameters(
                0,
                KeyProperties.AUTH_BIOMETRIC_STRONG
            )
        } else {
            builder.setUserAuthenticationValidityDurationSeconds(-1)
        }

        keyGenerator.init(builder.build())
        return keyGenerator.generateKey()
    }

    private fun loadKeyStore(): KeyStore {
        return KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
    }
}

data class EncryptionResult(
    val initializationVector: ByteArray,
    val ciphertext: ByteArray
)

sealed interface KeyStatus {
    data object Missing : KeyStatus
    data object Protected : KeyStatus
    data object Invalidated : KeyStatus
    data class Error(val message: String) : KeyStatus
}
