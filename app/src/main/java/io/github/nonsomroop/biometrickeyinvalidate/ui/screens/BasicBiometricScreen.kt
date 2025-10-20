package io.github.nonsomroop.biometrickeyinvalidate.ui.screens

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.nonsomroop.biometrickeyinvalidate.R
import io.github.nonsomroop.biometrickeyinvalidate.biometrics.BiometricPromptHost
import io.github.nonsomroop.biometrickeyinvalidate.biometrics.BiometricRequest

@Composable
fun BasicBiometricScreen(
    promptHost: BiometricPromptHost,
    onShowMessage: (String) -> Unit
) {
    var availability by remember {
        mutableStateOf(promptHost.canAuthenticate(BIOMETRIC_STRONG_AUTHENTICATOR))
    }
    LaunchedEffect(Unit) {
        availability = promptHost.canAuthenticate(BIOMETRIC_STRONG_AUTHENTICATOR)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val context = LocalContext.current
        val promptTitle = context.getString(R.string.basic_prompt_title)
        val promptSubtitle = context.getString(R.string.basic_prompt_subtitle)
        val promptDescription = context.getString(R.string.basic_prompt_description)
        val cancelText = context.getString(R.string.common_cancel)
        val promptSuccess = context.getString(R.string.basic_prompt_success)
        val promptCancelled = context.getString(R.string.basic_prompt_cancelled)
        val promptLockout = context.getString(R.string.basic_prompt_lockout)
        val promptNoBiometrics = context.getString(R.string.basic_prompt_no_biometrics)
        val promptHardwareUnavailable = context.getString(R.string.basic_prompt_hw_unavailable)

        Text(
            text = context.getString(R.string.basic_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = context.getString(R.string.basic_description),
            style = MaterialTheme.typography.bodyMedium
        )
        AvailabilityCard(availability = availability)
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = availability == BiometricManager.BIOMETRIC_SUCCESS,
            onClick = {
                promptHost.authenticate(
                    request = BiometricRequest.Basic(
                        title = promptTitle,
                        subtitle = promptSubtitle,
                        description = promptDescription,
                        confirmationRequired = false,
                        allowedAuthenticators = BIOMETRIC_STRONG_AUTHENTICATOR,
                        negativeButtonText = cancelText
                    ),
                    onSuccess = {
                        onShowMessage(promptSuccess)
                    },
                    onError = { error ->
                        val message = when (error.code) {
                            BiometricPrompt.ERROR_NEGATIVE_BUTTON -> promptCancelled
                            BiometricPrompt.ERROR_LOCKOUT,
                            BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> promptLockout
                            BiometricPrompt.ERROR_NO_BIOMETRICS -> promptNoBiometrics
                            BiometricPrompt.ERROR_HW_UNAVAILABLE -> promptHardwareUnavailable
                            else -> error.message
                        }
                        onShowMessage(message)
                    }
                )
            }
        ) {
            Text(text = context.getString(R.string.basic_prompt_button))
        }
    }
}

@Composable
private fun AvailabilityCard(availability: Int) {
    val (titleRes, bodyRes) = when (availability) {
        BiometricManager.BIOMETRIC_SUCCESS -> R.string.basic_available_title to R.string.basic_available_body
        BiometricManager.BIOMETRIC_STATUS_UNKNOWN -> R.string.basic_unknown_title to R.string.basic_unknown_body
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> R.string.basic_none_enrolled_title to R.string.basic_none_enrolled_body
        BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> R.string.basic_hw_unavailable_title to R.string.basic_hw_unavailable_body
        BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> R.string.basic_no_hardware_title to R.string.basic_no_hardware_body
        BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> R.string.basic_security_update_title to R.string.basic_security_update_body
        else -> R.string.basic_unknown_title to R.string.basic_unknown_body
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
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(bodyRes),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private const val BIOMETRIC_STRONG_AUTHENTICATOR = BiometricManager.Authenticators.BIOMETRIC_STRONG
