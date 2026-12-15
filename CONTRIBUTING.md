# Contributing to BlueDucky

Thanks for taking the time to improve BlueDucky. Bug fixes, keyboard layouts, parser improvements, UI polish, and documentation fixes are all welcome.

## Quick start

1. Fork and clone the repository.
2. Open the project in Android Studio or use JDK 17 with the Android SDK.
3. Run the checks before opening a pull request:

   ```bash
   ./gradlew testDebugUnitTest lintDebug assembleDebug
   ```

4. Install `app/build/outputs/apk/debug/app-debug.apk` on a physical Android 9+ phone. Emulators do not provide Bluetooth HID hardware.

Release builds (`./gradlew assembleRelease`) are minified with R8 and signed in CI using repository secrets: `BLUEDUCKY_RELEASE_KEYSTORE_BASE64`, `BLUEDUCKY_RELEASE_STORE_PASSWORD`, `BLUEDUCKY_RELEASE_KEY_ALIAS`, and `BLUEDUCKY_RELEASE_KEY_PASSWORD`. Without those environment variables a local release build is unsigned. CI publishes a signed GitHub Release whenever a `vMAJOR.MINOR.PATCH` tag is pushed (e.g. `git tag v2.0.0 && git push origin v2.0.0`). CI publishes a signed GitHub Release whenever a `vMAJOR.MINOR.PATCH` tag is pushed (e.g. `git tag v2.0.0 && git push origin v2.0.0`).

## Project layout

- `app/src/main/java/com/example/blueducky/MainActivity.kt` — Compose UI and Android permission/SAF flows
- `app/src/main/java/com/example/blueducky/MainViewModel.kt` — playback state machine and persisted settings
- `app/src/main/java/com/example/blueducky/BluetoothHidManager.kt` — `BluetoothHidDevice` profile, scanning, pairing, report delivery
- `app/src/main/java/com/example/blueducky/PayloadParser.kt` — script parser, keyboard layouts, HID report encoding
- `app/src/main/java/com/example/blueducky/ui/` — theme, syntax highlighting, UI components
- `app/src/test/` — JVM unit tests for the parser

## Guidelines

- Keep changes focused and match the existing Kotlin/Compose style.
- Add or update unit tests when changing parser behavior.
- Preserve the non-root, standard `BluetoothHidDevice` approach and keep permissions minimal.
- Update `README.md` and `llms.txt` when commands, UI flows, or build steps change.
- Never include personal device addresses, pairing secrets, or logs from devices you do not own.

## Reporting issues

Use the issue templates and include phone model, Android version, host OS, exact script, and `adb logcat -s BtHidManager` output when relevant. Report security problems privately through GitHub Security Advisories.
