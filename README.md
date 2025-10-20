# Biometric Key Invalidate Demo

Android demo app that showcases two biometric authentication flows:

- **Basic biometric prompt** – demonstrates a standard `BiometricPrompt` request that keeps working after new biometrics are enrolled.
- **Keystore-bound prompt** – generates an AES key in the Android Keystore, requires strong biometric auth to use it, and invalidates the key when enrollment changes. The flow also shows how to decrypt the latest payload and reset the key with a demo PIN.

## Project Structure

```
app/
├─ src/main/java/io/github/nonsomroop/biometrickeyinvalidate/
│  ├─ MainActivity.kt                // Hosts the Compose UI with a single activity
│  ├─ biometrics/                    // Biometric prompt host and keystore manager
│  └─ ui/                            // Compose screens, theme, and UI components
├─ src/main/res/                     // Material resources and string copy
└─ build.gradle.kts                  // Module Gradle build script
```

Key files:

- `biometrics/BiometricKeyStoreManager.kt`: wraps key creation, encryption, and decryption helpers tied to biometric auth.
- `biometrics/BiometricPromptHost.kt`: bridges `FragmentActivity` and `BiometricPrompt` for the Compose layer.
- `ui/screens/BasicBiometricScreen.kt`: simple prompt experience without keystore binding.
- `ui/screens/KeystoreScreen.kt`: keystore-bound experience with encryption, decryption, and demo PIN reset.

## Requirements

- Android Studio Ladybug or newer with the Android Gradle Plugin `8.13.0`
- JDK 17 (configured via Gradle)
- Android device or emulator running Android 11 (API 30) or newer with biometric hardware and at least one enrolled biometric for the keystore flow

## Getting Started

1. Clone the repository and open it in Android Studio.
2. Sync Gradle when prompted; the project uses the version catalog declared in `gradle/libs.versions.toml`.
3. Build and install the debug variant:
   ```bash
   ./gradlew assembleDebug
   ./gradlew installDebug
   ```
   > On Windows PowerShell, prefer `.\gradlew.bat`.
4. Launch the app on your device/emulator.

## Using the Demo

1. **Basic Prompt**
   - Navigate to “Practice basic prompt” and tap **Authenticate**.
   - Authenticate with your enrolled biometric to see the success snackbar.

2. **Keystore-bound Prompt**
   - Open “Try keystore-bound prompt” and tap **Authenticate with key**.
   - After biometric success, a ciphertext sample appears.
   - Use **Decrypt latest payload** to run another biometric prompt that decrypts the stored ciphertext.
   - Enroll or remove a biometric in system settings to invalidate the key. The screen will show **Key invalidated**.
   - Tap **Enter demo PIN (1234)**, supply the demo PIN, and a fresh key is created.

## Testing

Sample placeholder unit/instrumented tests have been removed during cleanup. Add targeted tests as you extend the project—for example, JVM tests around keystore wrappers (using Robolectric or mocking) or UI tests with Compose testing APIs.

## Notes

- The app theme inherits from `Theme.MaterialComponents.DayNight.NoActionBar` to allow Compose’s edge-to-edge layout.
- The sample encryption payload is fixed and prints the ciphertext in Base64 for clarity.
- When biometrics are invalidated or authentication fails, the UI surfaces contextual snackbar messages to guide further actions.

## License

Released under the [MIT License](LICENSE).
