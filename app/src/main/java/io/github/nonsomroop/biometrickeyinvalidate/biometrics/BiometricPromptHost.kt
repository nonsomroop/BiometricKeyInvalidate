package io.github.nonsomroop.biometrickeyinvalidate.biometrics

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Wraps [BiometricPrompt] creation so the Compose layer can trigger authentication.
 */
class BiometricPromptHost(
    private val activity: FragmentActivity
) {
    private val executor = ContextCompat.getMainExecutor(activity)

    fun canAuthenticate(allowedAuthenticators: Int): Int {
        return BiometricManager.from(activity).canAuthenticate(allowedAuthenticators)
    }

    fun authenticate(
        request: BiometricRequest,
        onSuccess: (BiometricPrompt.AuthenticationResult) -> Unit,
        onError: (BiometricError) -> Unit
    ) {
        val prompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onError(BiometricError(errorCode, errString.toString()))
            }

            override fun onAuthenticationFailed() {
                onError(BiometricError(AUTHENTICATION_FAILED_CODE, "Biometric authentication failed"))
            }

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess(result)
            }
        })

        val promptInfo = request.toPromptInfoBuilder().build()
        when (request) {
            is BiometricRequest.Basic -> prompt.authenticate(promptInfo)
            is BiometricRequest.WithCrypto -> prompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(request.cipher))
        }
    }
}

data class BiometricError(
    val code: Int,
    val message: String
)

sealed class BiometricRequest(
    val title: String,
    val subtitle: String?,
    val description: String?,
    val confirmationRequired: Boolean,
    val allowedAuthenticators: Int,
    val negativeButtonText: String?
) {
    class Basic(
        title: String,
        subtitle: String?,
        description: String?,
        confirmationRequired: Boolean,
        allowedAuthenticators: Int,
        negativeButtonText: String?
    ) : BiometricRequest(title, subtitle, description, confirmationRequired, allowedAuthenticators, negativeButtonText)

    class WithCrypto(
        val cipher: javax.crypto.Cipher,
        title: String,
        subtitle: String?,
        description: String?,
        confirmationRequired: Boolean,
        allowedAuthenticators: Int,
        negativeButtonText: String?
    ) : BiometricRequest(title, subtitle, description, confirmationRequired, allowedAuthenticators, negativeButtonText)

    fun toPromptInfoBuilder(): BiometricPrompt.PromptInfo.Builder {
        return BiometricPrompt.PromptInfo.Builder().apply {
            setTitle(title)
            setConfirmationRequired(confirmationRequired)
            setAllowedAuthenticators(allowedAuthenticators)
            subtitle?.let { setSubtitle(it) }
            description?.let { setDescription(it) }
            negativeButtonText?.let { setNegativeButtonText(it) }
        }
    }
}

const val AUTHENTICATION_FAILED_CODE = -100
