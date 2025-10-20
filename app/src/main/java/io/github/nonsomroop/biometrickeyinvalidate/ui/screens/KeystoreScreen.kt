package io.github.nonsomroop.biometrickeyinvalidate.ui.screens

import android.security.keystore.KeyPermanentlyInvalidatedException
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.nonsomroop.biometrickeyinvalidate.R
import io.github.nonsomroop.biometrickeyinvalidate.biometrics.BiometricKeyStoreManager
import io.github.nonsomroop.biometrickeyinvalidate.biometrics.BiometricPromptHost
import io.github.nonsomroop.biometrickeyinvalidate.biometrics.BiometricRequest
import io.github.nonsomroop.biometrickeyinvalidate.biometrics.EncryptionResult
import io.github.nonsomroop.biometrickeyinvalidate.biometrics.KeyStatus
import io.github.nonsomroop.biometrickeyinvalidate.ui.components.PinEntryDialog

private const val DEMO_PIN = "1234"

@Composable
fun KeystoreScreen(
    promptHost: BiometricPromptHost,
    keyStoreManager: BiometricKeyStoreManager,
    onShowMessage: (String) -> Unit
) {
    var keyStatus by remember { mutableStateOf<KeyStatus>(KeyStatus.Missing) }
    var lastEncryption by remember { mutableStateOf<EncryptionResult?>(null) }
    var decryptedPayload by remember { mutableStateOf<String?>(null) }
    var showPinDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        keyStatus = keyStoreManager.evaluateKeyStatus()
    }

    val context = LocalContext.current
    val promptTitle = context.getString(R.string.keystore_prompt_title)
    val promptSubtitle = context.getString(R.string.keystore_prompt_subtitle)
    val promptDescription = context.getString(R.string.keystore_prompt_description)
    val cancelText = context.getString(R.string.common_cancel)
    val promptSuccess = context.getString(R.string.keystore_prompt_success)
    val promptCancel = context.getString(R.string.common_cancelled)
    val promptLockout = context.getString(R.string.keystore_prompt_lockout)
    val promptInvalidated = context.getString(R.string.keystore_prompt_invalidated)
    val promptGenericError = context.getString(R.string.keystore_prompt_generic_error)
    val pinButtonLabel = context.getString(R.string.keystore_pin_button)
    val pinTitle = context.getString(R.string.keystore_pin_title)
    val pinMessage = context.getString(R.string.keystore_pin_message)
    val pinConfirm = context.getString(R.string.common_confirm)
    val pinCancel = cancelText
    val pinSuccess = context.getString(R.string.keystore_pin_success)
    val pinError = context.getString(R.string.keystore_pin_error)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.keystore_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = stringResource(R.string.keystore_description),
            style = MaterialTheme.typography.bodyMedium
        )

        KeyStatusCard(status = keyStatus)

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                try {
                    val cipher = keyStoreManager.getCipherForEncryption()
                    promptHost.authenticate(
                        request = BiometricRequest.WithCrypto(
                            cipher = cipher,
                            title = promptTitle,
                            subtitle = promptSubtitle,
                            description = promptDescription,
                            confirmationRequired = true,
                            allowedAuthenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG,
                            negativeButtonText = cancelText
                        ),
                        onSuccess = { result ->
                            val cryptoCipher = result.cryptoObject?.cipher
                            if (cryptoCipher == null) {
                                onShowMessage(promptGenericError)
                                return@authenticate
                            }

                            val encryption = keyStoreManager.encryptDemoPayload(cryptoCipher)
                            lastEncryption = encryption
                            decryptedPayload = null
                            keyStatus = keyStoreManager.evaluateKeyStatus()
                            onShowMessage(promptSuccess)
                        },
                        onError = { error ->
                            val message = when (error.code) {
                                BiometricPrompt.ERROR_NEGATIVE_BUTTON -> promptCancel
                                BiometricPrompt.ERROR_LOCKOUT,
                                BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> promptLockout
                                else -> error.message
                            }
                            onShowMessage(message)
                        }
                    )
                } catch (ex: KeyPermanentlyInvalidatedException) {
                    lastEncryption = null
                    decryptedPayload = null
                    keyStatus = KeyStatus.Invalidated
                    onShowMessage(promptInvalidated)
                } catch (ex: Exception) {
                    keyStatus = keyStoreManager.evaluateKeyStatus()
                    onShowMessage(ex.message ?: promptGenericError)
                }
            }
        ) {
            Text(text = stringResource(R.string.keystore_prompt_button))
        }

        lastEncryption?.let { encryption ->
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                enabled = keyStatus is KeyStatus.Protected,
                onClick = {
                    try {
                        val decryptCipher = keyStoreManager.getCipherForDecryption(encryption)
                        promptHost.authenticate(
                            request = BiometricRequest.WithCrypto(
                                cipher = decryptCipher,
                                title = promptTitle,
                                subtitle = promptSubtitle,
                                description = promptDescription,
                                confirmationRequired = true,
                                allowedAuthenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG,
                                negativeButtonText = cancelText
                            ),
                            onSuccess = { result ->
                                val cryptoCipher = result.cryptoObject?.cipher
                                if (cryptoCipher == null) {
                                    onShowMessage(promptGenericError)
                                    return@authenticate
                                }
                                decryptedPayload = cryptoCipher.doFinal(encryption.ciphertext).toString(Charsets.UTF_8)
                                keyStatus = keyStoreManager.evaluateKeyStatus()
                                onShowMessage(context.getString(R.string.keystore_decrypt_success))
                            },
                            onError = { error ->
                                val message = when (error.code) {
                                    BiometricPrompt.ERROR_NEGATIVE_BUTTON -> promptCancel
                                    BiometricPrompt.ERROR_LOCKOUT,
                                    BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> promptLockout
                                    else -> error.message
                                }
                                onShowMessage(message)
                            }
                        )
                    } catch (ex: KeyPermanentlyInvalidatedException) {
                        lastEncryption = null
                        decryptedPayload = null
                        keyStatus = KeyStatus.Invalidated
                        onShowMessage(promptInvalidated)
                    } catch (ex: Exception) {
                        keyStatus = keyStoreManager.evaluateKeyStatus()
                        onShowMessage(ex.message ?: promptGenericError)
                    }
                }
            ) {
                Text(text = stringResource(R.string.keystore_decrypt_button))
            }
        }

        if (keyStatus is KeyStatus.Invalidated) {
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { showPinDialog = true }
            ) {
                Text(text = pinButtonLabel)
            }
        }

        lastEncryption?.let { encryption ->
            EncryptionCard(encryption = encryption, decryptedPayload = decryptedPayload)
        }
    }

    if (showPinDialog) {
        PinEntryDialog(
            title = pinTitle,
            message = pinMessage,
            confirmText = pinConfirm,
            cancelText = pinCancel,
            onDismiss = { showPinDialog = false },
            onPinConfirmed = { input ->
                if (input == DEMO_PIN) {
                    keyStoreManager.resetKey()
                    lastEncryption = null
                    decryptedPayload = null
                    keyStatus = keyStoreManager.evaluateKeyStatus()
                    showPinDialog = false
                    onShowMessage(pinSuccess)
                } else {
                    onShowMessage(pinError)
                }
            }
        )
    }
}

@Composable
private fun KeyStatusCard(status: KeyStatus) {
    val (title, description) = when (status) {
        KeyStatus.Missing -> R.string.keystore_status_missing to R.string.keystore_status_missing_body
        KeyStatus.Protected -> R.string.keystore_status_ready to R.string.keystore_status_ready_body
        KeyStatus.Invalidated -> R.string.keystore_status_invalid to R.string.keystore_status_invalid_body
        is KeyStatus.Error -> R.string.keystore_status_error to null
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            description?.let {
                Text(
                    text = stringResource(it),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (status is KeyStatus.Error) {
                Text(
                    text = status.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun EncryptionCard(
    encryption: EncryptionResult,
    decryptedPayload: String?
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.keystore_encryption_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.keystore_encryption_ciphertext, encryption.ciphertext.toBase64()),
                style = MaterialTheme.typography.bodySmall
            )
            decryptedPayload?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.keystore_encryption_plaintext, it),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

private fun ByteArray.toBase64(): String {
    return Base64.encodeToString(this, Base64.NO_WRAP)
}
