package io.github.nonsomroop.biometrickeyinvalidate

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import io.github.nonsomroop.biometrickeyinvalidate.biometrics.BiometricKeyStoreManager
import io.github.nonsomroop.biometrickeyinvalidate.biometrics.BiometricPromptHost
import io.github.nonsomroop.biometrickeyinvalidate.ui.BiometricKeyInvalidateApp

class MainActivity : AppCompatActivity() {

    private lateinit var promptHost: BiometricPromptHost
    private val keyStoreManager = BiometricKeyStoreManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        promptHost = BiometricPromptHost(this)
        setContent {
            BiometricKeyInvalidateApp(
                promptHost = promptHost,
                keyStoreManager = keyStoreManager
            )
        }
    }
}
