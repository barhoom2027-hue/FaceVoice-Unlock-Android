# FaceVoice Unlock

Android prototype for dual-step access verification using Android's system biometric prompt and a spoken passphrase.

## Important Android limitation
A normal third-party Android app cannot replace or bypass the secure system lock screen, start the camera/microphone freely while the device is locked, or unlock the device by itself. This project implements **in-app access verification**, not system lock-screen replacement.

## Prototype features
- Kotlin + AndroidX
- Android BiometricPrompt (uses biometrics enrolled with Android; face availability depends on the device's biometric security class)
- Spoken passphrase check using the installed Android speech-recognition service
- Arabic-first interface
- GitHub Actions debug APK workflow

The spoken phrase is a knowledge check, **not speaker identity verification**. Anyone who knows the phrase may be able to say it. True voice identity verification and anti-replay/liveness checks require a separate, validated speaker-verification model.

## Build
Open in Android Studio with JDK 17 and Android SDK 35. Android Studio can generate the Gradle wrapper when importing the project. Or install Gradle 8.9 and run `gradle assembleDebug`.

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Privacy
Biometric matching is delegated to Android. The app does not upload face images or voice recordings. Speech recognition availability and whether processing is on-device depend on the installed recognition service.
