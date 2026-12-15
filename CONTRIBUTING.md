# Contributing to BlueDucky

Thanks for taking the time to improve BlueDucky. Bug fixes, keyboard layouts, parser improvements, UI polish, and documentation fixes are all welcome.

## Quick start

1. Fork and clone the repository.
2. Open the project in Android Studio, or use JDK 17 with Android SDK packages `platforms;android-37.2` and `build-tools;36.0.0`.
3. Run the local checks before opening a pull request:

   ```bash
   ./gradlew testDebugUnitTest lintDebug assembleDebug
   ```

4. Install `app/build/outputs/apk/debug/app-debug.apk` on a physical Android 9+ (API 28+) phone. Android emulators do not expose Bluetooth HID hardware.

## CI and Releases

- **Pushes to `main` and pull requests** run `./gradlew testDebugUnitTest lintDebug assembleDebug` and upload a `BlueDucky-debug` APK artifact.
- **Release builds (`./gradlew assembleRelease`)** are minified with R8 (`isMinifyEnabled = true`, `isShrinkResources = true`) and signed in CI using repository secrets: `BLUEDUCKY_RELEASE_KEYSTORE_BASE64`, `BLUEDUCKY_RELEASE_STORE_PASSWORD`, `BLUEDUCKY_RELEASE_KEY_ALIAS`, `BLUEDUCKY_RELEASE_KEY_PASSWORD`, and `BLUEDUCKY_RELEASE_CERT_SHA256`. Without those environment variables, a local release build is unsigned.
- **Tag releases:** Bump `versionName` and `versionCode` in `app/build.gradle.kts` (plus a changelog under `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`) on `main` before tagging. CI verifies the tag matches `app/build.gradle.kts` and publishes a signed GitHub Release (minified `app-release.apk`, `app-release.apk.sha256`, and generated release notes) whenever a `vMAJOR.MINOR.PATCH` tag is pushed (e.g. `git tag v2.1.0 && git push origin v2.1.0`) after tests and lint pass.

## Project layout

- `app/src/main/java/io/github/tott0g/blueducky/MainActivity.kt` — edge-to-edge host, runtime permissions, and SAF `.txt` flows
- `app/src/main/java/io/github/tott0g/blueducky/MainViewModel.kt` — playback state machine, retries, persisted settings, and saved Script Library
- `app/src/main/java/io/github/tott0g/blueducky/BluetoothHidManager.kt` — `BluetoothHidDevice` profile, scanning, pairing, state machine, and 8-byte HID report delivery
- `app/src/main/java/io/github/tott0g/blueducky/PayloadParser.kt` — script parser, inline validator, keyboard layouts, and HID report encoding
- `app/src/main/java/io/github/tott0g/blueducky/ui/` — dark Material 3 theme, syntax highlighting, home screen, bottom sheets (`Target device`, `Options`, `Library`), and custom vector glyphs
- `app/src/test/` — JVM unit tests for the parser, validator, layouts, and HID reports

## Guidelines

- Keep changes focused and match the existing Kotlin/Compose style.
- Add or update unit tests when changing parser, validator, or layout behavior.
- Preserve the **NO ROOT REQUIRED**, standard `BluetoothHidDevice` approach and keep runtime permissions minimal.
- Update `README.md` and `llms.txt` when commands, UI flows, or build steps change.
- Never include personal device addresses, pairing secrets, or logs from devices you do not own.

## Reporting issues

Use the issue templates and include phone model, Android version, host OS, exact script, and `adb logcat -s BtHidManager` output when relevant. Report security problems privately through GitHub Security Advisories.
