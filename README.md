<div align="center">

<img src="docs/assets/icon.png" alt="BlueDucky Rune Duck 5a app icon: a signal-blue angular rune duck with an amber bill on a flat dark rounded-square tile" width="76" />

# BlueDucky

**Wireless Bluetooth DuckyScript injector — turn any stock Android phone into a HID keyboard. NO ROOT REQUIRED.**

[![NO ROOT REQUIRED](https://img.shields.io/badge/NO_ROOT_REQUIRED-stock_Android_9%2B-59E39A?style=for-the-badge&labelColor=0C0E11)](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice)
[![Release](https://img.shields.io/github/v/release/ToTt0G/blue-ducky-android?style=for-the-badge&label=Release&color=FFC24B&labelColor=0C0E11)](https://github.com/ToTt0G/blue-ducky-android/releases)

[![CI and Release](https://github.com/ToTt0G/blue-ducky-android/actions/workflows/build.yml/badge.svg)](https://github.com/ToTt0G/blue-ducky-android/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-5BB8FF.svg)](LICENSE)
[![Android API 28+](https://img.shields.io/badge/Android-API%2028%2B%20%28Android%209%2B%29-59E39A?logo=android&logoColor=0C0E11)](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice)
[![Kotlin 2.5.0](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-5BB8FF?logo=jetpackcompose&logoColor=0C0E11)](https://developer.android.com/compose)
[![GitHub Stars](https://img.shields.io/github/stars/ToTt0G/blue-ducky-android?style=flat&logo=github&label=Star&color=FFC24B)](https://github.com/ToTt0G/blue-ducky-android)

[Download APK](#quick-start--download) · [Walkthrough](#walkthrough) · [Features](#features) · [How It Works](#how-it-works) · [DuckyScript Syntax](#supported-duckyscript-commands) · [FAQ](#faq--troubleshooting)

</div>

![BlueDucky hero banner showing the Rune Duck logo, NO ROOT Android 9+ badges, and a dark v2.0.0 phone UI in Connected state sending wireless Bluetooth HID keystrokes to a desktop computer](docs/assets/banner.png)

*Stock Android 9+ → wireless Bluetooth DuckyScript injector and HID keyboard. No root, no USB dongle, no host software.*

> [!IMPORTANT]
> **NO ROOT REQUIRED.** BlueDucky is a wireless Bluetooth DuckyScript injector that runs on stock, unrooted Android 9+ phones using Android's standard `BluetoothHidDevice` API — **no root, no Magisk, no custom ROM or kernel, no USB dongle, and no companion app on the target computer.**

**BlueDucky** is an MIT-licensed Android **wireless Bluetooth DuckyScript injector**, Bluetooth HID keyboard, and keystroke injection app built with Kotlin and Jetpack Compose. Pair your unrooted Android 9+ (API 28+) phone with a Windows, macOS, or Linux host and run DuckyScript payloads for wireless keystroke injection, typing automation, desktop workflows, lab demos, or authorized security testing — completely wire-free.

## Walkthrough

![End-to-end BlueDucky v2.0.0 walkthrough showing Bluetooth HID connection turning emerald Connected, tapping amber Run script, live desktop typing, and Pause/Resume controls](docs/assets/demo.gif)

*Wireless end-to-end flow: pair over Bluetooth HID, tap Run script to fire a DuckyScript payload, and type straight into Windows, macOS, or Linux with live Pause/Stop controls.*

| Pairing & Connection Lifecycle | Library, Validation & Layout Tuning |
| :---: | :---: |
| ![BlueDucky pairing lifecycle walkthrough from Keyboard ready through Target device scan and pair, Connecting, to emerald Connected with Change device and Disconnect](docs/assets/connect.gif) | ![BlueDucky authoring walkthrough showing the Library sheet, Open Notepad template, REPEAT and ÅÄÖ inline validation on US layout, and switching to Swedish layout with typing speed tuning in Options](docs/assets/editor.gif) |
| *Register the HID profile, scan for nearby hosts, pair, and switch or reconnect cleanly — no Location permission on Android 12+.* | *Reusable Script Library, expanded commands (REPEAT, KEYCODE, STRING_DELAY), live validation, and Swedish ISO-SE / US English tuning.* |

<sub>*Visuals above are recreated product walkthroughs modeled directly on the v2.0.0 dark Compose UI (Android emulators do not expose physical Bluetooth HID hardware).*</sub>

## Why BlueDucky?

| | **BlueDucky** | Rooted USB-gadget HID tools |
| :--- | :--- | :--- |
| **Root access** | **NO ROOT REQUIRED** — stock unrooted Android 9+ | Typically requires root, a custom kernel, or USB gadget support |
| **Hardware** | Any phone with standard Bluetooth | USB OTG + ConfigFS gadget support plus a host cable |
| **Setup** | Pair over Bluetooth and run | Configure USB gadget, identities, and host connection |
| **Authoring** | Syntax-highlighted editor, inline validation, saved Script Library, starter templates, quick reference, `.txt` import/export | Varies |
| **Host OS** | Windows, macOS, Linux, and other Bluetooth HID hosts | Varies by USB gadget stack |

BlueDucky deliberately uses **authenticated Bluetooth HID pairing** on a stock device, so there is no root requirement, no USB dongle, and no host-side software to install.

## Features

- **NO ROOT REQUIRED — Wireless Bluetooth DuckyScript Injector**: Registers your stock, unrooted Android 9+ phone as a standard Bluetooth HID keyboard via `BluetoothHidDevice` (`BlueDucky Keyboard`) and executes DuckyScript payloads over Bluetooth. Works out of the box with Windows, macOS, Linux, and other HID-capable hosts — no root, Magisk, custom kernel, USB dongle, or computer-side software.
- **Hardened Connection State Machine**: Explicit `Connecting` state, user-facing **Disconnect** and **Reconnect** (remembering your last connected host), clean disconnect-before-switch when changing hosts, pairing with a short grace delay before connecting, ACL auto-upgrade scoped only to the remembered host, Bluetooth off/on recovery, and host-removed / `KEY_MISSING` re-pair prompts.
- **Payload Library, Live Validation & Templates**: Syntax-highlighted monospace Compose DuckyScript editor with live line/character count and inline red validation (unknown commands, bad timings, unsupported layout characters). Open the **Library** sheet to save, load, and delete reusable DuckyScript payloads, pick starter templates (**Hello world**, **Open Notepad**, **Spotlight**, **Terminal greeting**), or check the built-in **Quick Reference** — plus SAF `.txt` import/export and one-tap plain-text-to-`STRING` conversion.
- **Expanded DuckyScript Engine**: Supports `STRING`/`STRINGLN`, `DELAY`, `DEFAULTDELAY`, `STRING_DELAY`, `REM`/`REM_BLOCK`/`//` comments, `REPEAT` (previous line or inline command), `KEYCODE`/`INJECT` explicit HID codes, dashed and spaced modifier chords, full key aliases (`PAGE_UP`, `DOWN_ARROW`, `BKSP`, `PRTSCN`, `F1`–`F24`, `NUMPAD0`–`9`, `KP*`), and Swedish dead-key handling.
- **Safe Suspendable Playback**: Amber **Run script** transport bar with **Pause**, **Resume**, **Stop**, and an indeterminate progress indicator. Report/key-up retries, screen-awake during playback, automatic stop if the link drops (even while paused), and an all-zero HID release report in `finally` prevent stuck keys.
- **Swedish (ISO-SE) & US (ANSI-US) Layouts + Speed Pacing**: Open **Options** to match the host keyboard layout (including Nordic `Å`, `Ä`, `Ö` and AltGr symbols) and tune inter-key delay (`0–250 ms / key`). Swedish dead keys (`´`, `` ` ``, `¨`, `^`, `~`) emit a trailing space for PC layouts; scripts, layout, and speed persist locally.
- **Minimal Permissions**: On Android 12+, enabling and connecting asks only for `BLUETOOTH_CONNECT`, and scanning adds `BLUETOOTH_SCAN` (`neverForLocation`) — no Location permission and no `BLUETOOTH_ADVERTISE`. On Android 9–11, Location is requested only while scanning and is never needed to register or connect to a paired host.
- **Minimal Dark Material 3 UI**: Edge-to-edge dark interface with IME padding, quiet 3-step connection cue (`Register` → `Connect` → `Run`), custom Rune Duck 5a adaptive launcher icon (with monochrome layer), lean icon set (`material-icons-core` + custom vectors), and R8 minification + resource shrinking on release builds.

## Quick Start & Download

### Option 1: Install a Prebuilt Signed Release APK

1. **No root needed:** BlueDucky is a wireless Bluetooth DuckyScript injector that runs on any stock, unrooted Android 9+ phone with Bluetooth.
2. Download `app-release.apk` (and optional `app-release.apk.sha256` checksum) from [GitHub Releases](https://github.com/ToTt0G/blue-ducky-android/releases). Signed, R8-minified releases are published automatically by CI on `v*` tags after tests and Android Lint pass. Push/PR debug builds are also available as `BlueDucky-debug` artifacts in [GitHub Actions](https://github.com/ToTt0G/blue-ducky-android/actions/workflows/build.yml).
3. Transfer the APK to your Android 9+ device, allow *Install unknown apps* if prompted, and install.

### Option 2: Build from Source

**Prerequisites:** JDK 17, Android SDK (`platforms;android-37.2` and `build-tools;36.0.0`), Android Studio (or the committed Gradle 9.8.2 wrapper), and a physical Android 9+ (API 28+) phone with Bluetooth.

```bash
git clone https://github.com/ToTt0G/blue-ducky-android.git
cd blue-ducky-android
```

- **Android Studio (recommended):** Open the cloned directory, wait for Gradle sync, connect your Android phone via USB debugging, and click **Run**.
- **Command line (bundled Gradle 9.8.2 wrapper):**

  ```bash
  ./gradlew testDebugUnitTest lintDebug assembleDebug
  adb install app/build/outputs/apk/debug/app-debug.apk
  ```

> [!NOTE]
> Android emulators do not expose physical Bluetooth HID hardware. Test Bluetooth pairing and keystroke delivery on a real Android device.

## How It Works

![BlueDucky 4-stage architecture diagram from Jetpack Compose UI and Library through PayloadParser and 8-byte USB HID reports (02 00 0B 00 00 00 00 00) over Android BluetoothHidDevice API 28+ to Windows, macOS, and Linux hosts](docs/assets/architecture.svg)

*From Jetpack Compose DuckyScript editor to standard 8-byte USB HID keyboard reports over Android's BluetoothHidDevice API — zero root, zero host drivers.*

1. **Compose UI & Library (`MainActivity.kt`, `ui/`)**: Edge-to-edge dark Compose interface (`BlueDuckyHome.kt`, `BlueDuckySheets.kt`, `ScriptHighlight.kt`) with syntax highlighting, live validation, **Library** sheet (saved scripts, starter templates, quick reference), SAF `.txt` import/export, **Options** sheet, and **Target device** picker.
2. **Parser & Layout Maps (`PayloadParser.kt`)**: Parses scripts into ordered `Action` items (`KeyPress`, `Delay`) and maps characters to `(modifierMask, hidKeycode)` pairs for **Swedish (ISO-SE)** or **US (ANSI-US)**, verified by JVM unit tests in `PayloadParserTest.kt`.
3. **8-Byte HID Reports & Transport (`MainViewModel.kt`, `BluetoothHidManager.kt`)**: Emits standard 8-byte key-down frames (e.g., `02 00 0B 00 00 00 00 00` for Shift+H) followed by all-zero key-up frames over Android's `BluetoothHidDevice` API 28+ (`BlueDucky Keyboard`, `SUBCLASS1_KEYBOARD`, Report ID `0x01` + 5-bit LED output report). Includes report/key-up retries, configurable pacing (`0–250 ms`), guaranteed `releaseAllKeys()` in `finally`, watchdogs/timeouts, stale-callback guards, Bluetooth off/on recovery, and `KEY_MISSING` detection.
4. **Host OS**: Windows, macOS, Linux, or any Bluetooth HID-capable host receives standard keyboard input with zero drivers or companion software.

### HID Handshake Tips

Desktop operating systems inspect Bluetooth SDP descriptors during initial pairing and cache the device's capabilities.

- **Register before pairing:** Open BlueDucky and wait for the connection card to show **Keyboard ready** before pairing with your computer.
- **Unpair existing phone connections first:** If your phone and computer are already paired for audio or file transfer, forget the pairing on **both** devices first, then pair again while BlueDucky is registered so the host negotiates the HID keyboard profile cleanly.
- **Keep the host discoverable:** On Windows, keep *Settings → Bluetooth & devices* open while scanning from BlueDucky.

## Usage

### 1. Pair & Connect

1. Enable Bluetooth on your Android phone and target computer.
2. Open **BlueDucky** and grant permissions (**Android 12+** asks for Nearby devices; **Android 9–11** asks for Location only when scanning for a new host).
3. Confirm the connection card reads **Keyboard ready** (if idle, tap **Enable keyboard**).
4. Tap **Select host device** to open the **Target device** sheet, pick a **PAIRED** host, or tap **Scan** to discover **NEARBY** hosts and tap **Pair** or **Connect**.
5. Confirm the pairing PIN on both devices; BlueDucky connects automatically after bonding completes.
6. Wait for **Connected** (emerald). Use **Change device** to switch hosts or **Disconnect** to drop the link (and **Reconnect** later to return to the last host).

### 2. Configure Layout & Typing Speed

- Tap the settings icon in the header to open **Options**.
- Pick **Swedish** (ISO-SE) or **US English** (ANSI-US) to match the host's active keyboard layout.
- Adjust **Typing speed** (`0–250 ms / key`, default `15 ms`) between **Fast** and **Reliable**.

### 3. Write & Run a DuckyScript Payload

Focus a target window on your computer, write a DuckyScript payload or pick one from the **Library** toolbar button, and tap **Run script**:

```text
REM Open Notepad on Windows and type a greeting
DEFAULTDELAY 40
DELAY 1000
GUI r
DELAY 300
STRINGLN notepad
DELAY 600
STRINGLN Hello from BlueDucky over Bluetooth HID!
```

Tap **Pause**, **Resume**, or **Stop** at any time while running.

## Supported DuckyScript Commands

Commands, comments, modifiers, and special key names are case-insensitive. `STRING` and `STRINGLN` preserve exact character casing and whitespace.

### Core Commands

| Command | Description | Example |
| :--- | :--- | :--- |
| `REM <text>` / `REM_BLOCK`…`END_REM` / `// <text>` | Comment line or block; ignored during parsing (blank lines are also ignored). | `REM Startup sequence` |
| `STRING <text>` | Types `<text>` character-by-character without pressing Enter (trailing spaces preserved). | `STRING Hello World!` |
| `STRINGLN <text>` | Types `<text>` character-by-character, then presses `ENTER`. | `STRINGLN echo ready` |
| `DELAY <ms>` | Pauses execution for `<ms>` milliseconds. | `DELAY 500` |
| `DEFAULTDELAY <ms>` | Inserts `<ms>` ms between characters in `STRING`/`STRINGLN` and after every non-`DELAY`/non-`STRING` line. Alias: `DEFAULT_DELAY`. (DuckyScript-style; per-character pacing can also be set in Options.) | `DEFAULTDELAY 30` |
| `STRING_DELAY <ms>` | Adds an extra per-character delay between characters in `STRING`/`STRINGLN`. | `STRING_DELAY 25` |
| `REPEAT <n> [command]` | Repeats the previous line `n` times, or repeats an inline command (`REPEAT 3 ENTER`). Capped at 20,000 repetitions. | `REPEAT 3` or `REPEAT 3 ENTER` |
| `KEYCODE <code>` / `INJECT <code>` | Emits an explicit HID usage code (`0x04` = A) or packed modifier+key (`0x0204` = Shift+A). Low-byte keycodes are limited to `0x01`–`0x73` by our HID descriptor. | `KEYCODE 0x04` |
| `<MOD> [...] <KEY>` | Holds one or more modifiers with a special key or single character key; spaces or hyphens work. | `CTRL ALT DELETE`, `CTRL-ALT DELETE`, `GUI r`, `SHIFT F10` |
| `<SPECIAL_KEY>` | Presses and releases a single special or function key. Underscores are ignored in key names. | `ENTER`, `TAB`, `PAGE_UP`, `NUMPAD0` |

### Modifier Keys

| Category | Supported Keywords |
| :--- | :--- |
| **Left Modifiers** | `CTRL` (`CONTROL`), `SHIFT`, `ALT` (`OPTION`), `GUI` (`WINDOWS`, `WIN`, `META`, `COMMAND`, `CMD`) |
| **Right Modifiers** | `RCTRL` (`RCONTROL`), `RSHIFT`, `RALT` (AltGr), `RGUI` (`RWINDOWS`, `RCOMMAND`) |

### Special & Function Keys

| Group | Supported Keywords |
| :--- | :--- |
| **Editing & Core** | `ENTER` (`RETURN`), `ESCAPE` (`ESC`), `BACKSPACE` (`BKSP`), `TAB`, `SPACE`, `INSERT` (`INS`), `DELETE` (`DEL`) |
| **Navigation** | `UP`/`UPARROW`/`UP_ARROW`, `DOWN`/`DOWNARROW`/`DOWN_ARROW`, `LEFT`/`LEFTARROW`/`LEFT_ARROW`, `RIGHT`/`RIGHTARROW`/`RIGHT_ARROW`, `HOME`, `END`, `PAGEUP`/`PAGE_UP`, `PAGEDOWN`/`PAGE_DOWN` |
| **Function Keys** | `F1`–`F24` (`F1`–`F12` plus extended `F13`–`F24`) |
| **System & Locks** | `CAPSLOCK`/`CAPS_LOCK`, `NUMLOCK`/`NUM_LOCK`, `SCROLLLOCK`/`SCROLL_LOCK`, `PRINTSCREEN`/`PRINTSCRN`/`PRTSCN`/`PRINT_SCREEN`, `PAUSE`/`BREAK`, `APP`/`MENU` |
| **Numpad** | `NUMPAD0`–`NUMPAD9`, `NUMPAD_DIVIDE`/`NUMPAD_MULTIPLY`/`NUMPAD_MINUS`/`NUMPAD_PLUS`/`NUMPAD_ENTER`/`NUMPAD_PERIOD`, plus `KP0`–`KP9`, `KPSLASH`, `KPASTERISK`, `KPMINUS`, `KPPLUS`, `KPENTER`, `KPDOT` |

> Lines with unknown commands or keys are rejected as a whole and flagged inline by the editor validator instead of firing remaining tokens. `STRING`/`STRINGLN` lines containing characters unsupported by the active keyboard layout are also flagged inline with their line number.

### Keyboard Layout Notes (Swedish ISO-SE & US ANSI-US)

Bluetooth HID keyboards send physical USB HID scan codes rather than Unicode characters; the host OS interprets those scan codes using its own active keyboard layout. Match the layout in **Options** before running scripts:

- **Swedish (ISO-SE, PC/Windows/Linux)**: Maps Nordic characters (`å`, `ä`, `ö`, `Å`, `Ä`, `Ö`), `§`, `½`, `¤`, `£`, `€`, and AltGr (`RALT`) symbols (`@`, `{`, `[`, `]`, `}`, `\`, `|`, `~`, `$`). Dead keys (`´`, `` ` ``, `¨`, `^`, `~`) emit a trailing space so `STRING ~` types `~` instead of combining with the next character. macOS Swedish uses different key positions for some symbols.
- **US (ANSI-US)**: Maps standard US QWERTY punctuation, shifted number-row symbols, and brackets.

## Quick Facts

| Field | Details |
| :--- | :--- |
| **Project** | BlueDucky (`io.github.tott0g.blueducky`, v2.1.0 / versionCode `20100`) |
| **Platform** | Android 9.0+ (`minSdk 28`, `targetSdk 36`, `compileSdk 37.2`) — physical Bluetooth hardware required |
| **Root / Hardware** | **NO ROOT REQUIRED** — stock unrooted Android 9+; no Magisk, custom kernel/ROM, USB dongle, or host companion app |
| **Core API** | Android `BluetoothHidDevice` (standard 8-byte HID keyboard descriptor, Report ID `0x01` + 5-bit LED output report) |
| **Tech Stack** | Kotlin `2.5.0`, Jetpack Compose (BOM `2026.12.00` / Material 3 `1.5.0`), Coroutines `1.11.0`, AGP `9.5.3`, Gradle `9.8.2` |
| **Keyboard Layouts** | Selectable **Swedish (ISO-SE)** and **US (ANSI-US)** |
| **License** | [MIT License](LICENSE) (Copyright © 2026 Luka Koehler) |
| **Repository** | [https://github.com/ToTt0G/blue-ducky-android](https://github.com/ToTt0G/blue-ducky-android) |
| **Agent Index** | [`llms.txt`](llms.txt) |

## FAQ & Troubleshooting

<details>
<summary><strong>The host refuses to connect or disconnects immediately after pairing.</strong></summary>

1. Forget/remove the pairing on **both** the host OS and your Android phone's Bluetooth settings (if the host removed the bond, BlueDucky detects the unplug/`KEY_MISSING` event and prompts you to re-pair).
2. Open BlueDucky and confirm the connection card shows **Keyboard ready**.
3. Pair again from BlueDucky's **Target device** picker while the host Bluetooth settings screen is open so the host discovers the HID keyboard SDP record on the first handshake.

</details>

<details>
<summary><strong>Why does the app request Location permissions?</strong></summary>

Location permissions (`ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION`) are scoped with `maxSdkVersion="30"` and are **only requested when you scan for devices on Android 11 and below** (Android 9–11), where Android requires Location access to run classic Bluetooth discovery (`ACTION_FOUND`). Registering the keyboard and connecting to already-paired hosts never requires Location. On **Android 12+ (API 31+)**, BlueDucky requests only `BLUETOOTH_CONNECT` (and `BLUETOOTH_SCAN` with `neverForLocation` when scanning) and requires **no Location permission**.

</details>

<details>
<summary><strong>Typed symbols or punctuation don't match my script (or show a red Line error).</strong></summary>

Open **Options** (settings icon in the header) and verify that BlueDucky's selected keyboard layout (**Swedish** or **US English**) matches both your script characters and the active input layout on the connected computer. For example, `STRING ÅÄÖ` triggers an inline validation error under **US English** and clears once you switch to **Swedish**.

</details>

<details>
<summary><strong>Characters or modifier shortcuts are occasionally dropped.</strong></summary>

Open **Options** and raise the **Typing speed** delay (`0–250 ms / key`, toward **Reliable**), or add explicit `DELAY` lines right after window-opening shortcuts (for example, `DELAY 300` after `GUI r`) so the host has time to focus the new input field.

</details>

<details>
<summary><strong>How do I stop a script mid-run without getting stuck keys?</strong></summary>

Tap **Pause** or **Stop**. BlueDucky finishes the current key-up, pauses cleanly between keystrokes, and releases any held keys immediately on Stop or disconnect with an all-zero 8-byte HID report (also guaranteed in `finally`). The screen stays awake while a script runs, and playback stops automatically if the host link drops.

</details>

## For AI Agents & LLMs

A concise, machine-readable index of this repository is available in [`llms.txt`](llms.txt) following the `llms.txt` convention.

```text
blue-ducky-android/
├── README.md                                                    # Project overview, showcase, setup, syntax, FAQ
├── llms.txt                                                     # Concise LLM/agent project index
├── LICENSE                                                      # MIT License (Copyright 2026 Luka Koehler)
├── CONTRIBUTING.md                                              # Contribution workflow, local checks & release tagging
├── SECURITY.md                                                  # Private vulnerability disclosure policy
├── CODE_OF_CONDUCT.md                                           # Community standards
├── .editorconfig                                                # Cross-editor formatting defaults
├── gradlew / gradlew.bat                                        # Committed Gradle 9.8.2 wrapper scripts
├── gradle/libs.versions.toml                                    # Version catalog (AGP 9.5.3, Kotlin 2.5.0, Compose BOM 2026.12.00)
├── .github/
│   ├── workflows/build.yml                                      # CI tests, lint, debug artifacts & signed v* tag releases
│   ├── dependabot.yml                                           # Weekly Gradle & GitHub Actions dependency updates
│   ├── ISSUE_TEMPLATE/                                          # bug_report.yml, feature_request.yml, config.yml
│   └── PULL_REQUEST_TEMPLATE.md                                 # Pull request checklist
├── docs/
│   ├── media-copy.md                                            # Brand palette, alt text, captions, storyboards, launch copy
│   ├── assets/                                                  # Banner, Rune Duck 5a icon, walkthrough GIFs & architecture SVG
│   └── logo-concepts/                                           # Five original logo concepts + chosen Rune Duck variants
├── fastlane/metadata/android/en-US/                             # F-Droid store listing (descriptions, changelog, graphics, screenshots)
└── app/src/
    ├── main/
    │   ├── AndroidManifest.xml                                  # Scoped Bluetooth & API ≤30 location permissions
    │   ├── res/
    │   │   ├── drawable/ic_launcher_{background,foreground,monochrome}.xml
    │   │   └── mipmap-anydpi-v26/                               # Adaptive launcher icon & themed monochrome layer
    │   └── java/io/github/tott0g/blueducky/
    │       ├── MainActivity.kt                                  # Edge-to-edge host, runtime permissions, SAF file picker
    │       ├── MainViewModel.kt                                 # Playback state machine, retries, persisted prefs & library
    │       ├── BluetoothHidManager.kt                           # Guarded BluetoothHidDevice state machine & 8-byte HID reports
    │       ├── PayloadParser.kt                                 # Script parser, validator, Swedish/US HID maps, raw-text converter
    │       └── ui/
    │           ├── BlueDuckyContract.kt                         # UI state & action interfaces
    │           ├── BlueDuckyHome.kt                             # Header, connection card, editor card, transport bar
    │           ├── BlueDuckySheets.kt                           # Target device, Options, and Library sheets
    │           ├── BlueDuckyGlyphs.kt                           # Custom vector icons, transport glyphs & Rune Duck mark
    │           ├── ScriptHighlight.kt                           # Syntax highlighting VisualTransformation
    │           ├── Theme.kt                                     # Minimal dark Material 3 color tokens (Duck palette)
    │           └── Util.kt                                      # Clickable helper
    └── test/java/io/github/tott0g/blueducky/
        └── PayloadParserTest.kt                                 # Unit tests for parser, validator, layouts & 8-byte HID reports
```

## Contributing

Bug reports, additional keyboard layouts, parser improvements, and UI refinements are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) for local checks (`./gradlew testDebugUnitTest lintDebug assembleDebug`) and release conventions, [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) for community expectations, [SECURITY.md](SECURITY.md) for private security reporting, and [LICENSE](LICENSE) for MIT licensing terms.

If BlueDucky is useful in your workflow or lab setup, consider starring the repository on [GitHub](https://github.com/ToTt0G/blue-ducky-android).

## Disclaimer

BlueDucky is intended strictly for educational use, personal typing automation, and authorized security testing. Only execute scripts against your own devices or systems for which you have explicit permission. You are solely responsible for complying with all applicable laws and organizational policies.
