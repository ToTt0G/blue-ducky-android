<div align="center">

<img src="docs/assets/icon.png" alt="BlueDucky app icon: a signal-blue angular rune duck with an amber bill on a dark rounded-square badge" width="76" />

# BlueDucky

**NO ROOT REQUIRED. Non-root Android Bluetooth HID keyboard and wireless typing automation app.**

[![Build and Release APK](https://github.com/ToTt0G/blue-ducky-android/actions/workflows/build.yml/badge.svg)](https://github.com/ToTt0G/blue-ducky-android/actions/workflows/build.yml)
[![NO ROOT REQUIRED](https://img.shields.io/badge/NO_ROOT_REQUIRED-stock_Android_9%2B-59E39A?style=for-the-badge&labelColor=0C0E11)](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice)
[![Release](https://img.shields.io/github/v/release/ToTt0G/blue-ducky-android?include_prereleases&label=Release&color=FFC24B)](https://github.com/ToTt0G/blue-ducky-android/releases)
[![License: MIT](https://img.shields.io/badge/License-MIT-5BB8FF.svg)](LICENSE)
[![Android API 28+](https://img.shields.io/badge/Android-API%2028%2B%20%28Android%209%2B%29-59E39A?logo=android&logoColor=0C0E11)](https://developer.android.com/reference/android/bluetooth/BluetoothHidDevice)
[![Kotlin 2.5.0](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-5BB8FF?logo=jetpackcompose&logoColor=0C0E11)](https://developer.android.com/compose)
[![GitHub Stars](https://img.shields.io/github/stars/ToTt0G/blue-ducky-android?style=flat&logo=github&label=Star&color=FFC24B)](https://github.com/ToTt0G/blue-ducky-android)

</div>

![BlueDucky hero banner showing a non-root Android smartphone acting as a wireless Bluetooth HID keyboard sending automated keystrokes to a desktop computer](docs/assets/banner.png)

> [!IMPORTANT]
> **NO ROOT REQUIRED.** BlueDucky runs on stock, unrooted Android 9+ phones using the standard `BluetoothHidDevice` API — **no root, no Magisk, no custom ROM/kernel, no USB dongle, and no companion app on the computer.**

BlueDucky is an MIT-licensed Android Bluetooth HID keyboard app built with Kotlin and Jetpack Compose. It turns a stock, **unrooted** Android 9+ (API 28+) phone into a wireless Bluetooth HID keyboard and typing automation tool. Pair with a Windows, macOS, or Linux host and run simple HID automation scripts for repetitive typing automation, desktop workflows, lab demos, or authorized security testing — completely wire-free and with no root required.

## Real App Capture

![Actual BlueDucky Android app recording showing templates, script editing, and options on an Android 15 emulator](docs/assets/app-tour.gif)

*Recorded from the real APK on an Android 15 emulator: open the Library, pick a template, edit the script, and tune Options. (Bluetooth HID pairing requires physical Bluetooth hardware, which emulators do not expose.)*

| Home | Library |
| :---: | :---: |
| ![BlueDucky home screen showing Keyboard ready status, Rune Duck mark, and script editor](docs/screenshots/home.png) | ![BlueDucky Library sheet with saved scripts, starter templates, and quick reference](docs/screenshots/library.png) |
| **Editor** | **Options** |
| ![BlueDucky editor showing a loaded Open Notepad script with syntax highlighting](docs/screenshots/editor.png) | ![BlueDucky options sheet with typing speed slider and Swedish / US English layout selector](docs/screenshots/options.png) |
| **Target device** | **Screen recording** |
| ![BlueDucky target device bottom sheet with scan control](docs/screenshots/devices.png) | [Download / watch the real Android 15 screen recording (MP4)](docs/assets/app-tour.mp4) |

## Why BlueDucky?

| | **BlueDucky** | Rooted USB-gadget HID tools |
| :--- | :--- | :--- |
| **Root access** | **NO ROOT REQUIRED** — stock unrooted Android 9+ | Typically requires root, a custom kernel, or USB gadget support |
| **Hardware** | Any phone with standard Bluetooth | USB OTG + ConfigFS gadget support plus a host cable |
| **Setup** | Pair over Bluetooth and run | Configure USB gadget, identities, and host connection |
| **Scripting** | Syntax-highlighted editor, validation, saved script library, templates, quick reference, `.txt` import/export | Varies |
| **Host OS** | Windows, macOS, Linux, and other Bluetooth HID hosts | Varies by USB gadget stack |

BlueDucky deliberately uses **authenticated Bluetooth HID pairing** on a stock device, so there is no root requirement, no USB dongle, and no host-side software.

## Quick Facts

| Field | Details |
| :--- | :--- |
| **Project** | BlueDucky (`com.example.blueducky`, v2.0.0 / versionCode 20000) |
| **Platform** | Android 9.0+ (`minSdk 28`, `targetSdk 36`, `compileSdk 37.2`) — physical Bluetooth hardware required |
| **Root / Hardware** | **NO ROOT REQUIRED** — stock unrooted Android 9+; no Magisk, custom kernel/ROM, USB dongle, or host companion app |
| **Core API** | Android `BluetoothHidDevice` (standard 8-byte HID keyboard descriptor with LED output report) |
| **Tech Stack** | Kotlin 2.5.0, Jetpack Compose (BOM 2026.12.00 / Material 3 1.5.0), Coroutines 1.11.0, AGP 9.5.3, Gradle 9.8.2 |
| **Keyboard Layouts** | Selectable **Swedish (ISO-SE)** and **US (ANSI-US)** |
| **License** | [MIT License](LICENSE) (Copyright © 2026 Luka Koehler) |
| **Repository** | [https://github.com/ToTt0G/blue-ducky-android](https://github.com/ToTt0G/blue-ducky-android) |
| **Agent Index** | [`llms.txt`](llms.txt) |

## Walkthrough

![End-to-end BlueDucky product walkthrough showing connecting an Android phone over Bluetooth HID, editing an automation script, and running keystrokes wirelessly on a host](docs/assets/demo.gif)

*End-to-end product walkthrough: register the Bluetooth HID keyboard, connect to a host, edit or pick a script, and run with live Pause/Stop controls.*

| Connect & Pair | Editor, Templates & Options |
| :---: | :---: |
| ![BlueDucky device connection walkthrough showing HID keyboard registration, scanning for nearby Bluetooth hosts, pairing, and switching to the green Connected status](docs/assets/connect.gif) | ![BlueDucky script editor walkthrough showing starter templates, Swedish and US keyboard layout selection, adjustable typing speed, and file save and load actions](docs/assets/editor.gif) |
| *Register the HID profile, scan for nearby Bluetooth devices, pair, and connect.* | *Load starter templates or `.txt` files, convert plain text, pick Swedish/US layout, and tune typing speed.* |

*Note: The banner and walkthrough animations above are product walkthroughs rendered from earlier visual mockups; the current app uses the minimal dark interface described below.*

## Features

- **NO ROOT REQUIRED — Wireless Bluetooth HID**: Registers your stock, unrooted Android phone as a standard Bluetooth keyboard via `BluetoothHidDevice`—no root, Magisk, custom kernel, USB dongle, or computer-side software required. Works out of the box with Windows, macOS, Linux, and other HID-capable hosts.
- **Guarded Connection State Machine**: Explicit `Connecting` state, user-facing **Disconnect** and **Reconnect** (remembering your last connected host), clean disconnect-before-switch when changing hosts, pairing with a short grace delay before connecting, ACL auto-upgrade scoped only to the remembered host, Bluetooth off/on recovery, and host-removed / key-missing re-pair prompts.
- **Script Library, Validation & Templates**: Monospace Compose editor with syntax highlighting, live line/character count, inline validation (unknown commands, bad timings, unsupported layout characters), starter templates (**Hello world**, **Open Notepad**, **Spotlight**, **Terminal greeting**), a **Library** sheet to save/load/delete scripts plus a built-in quick reference, `.txt` import/export via Android's Storage Access Framework (SAF), and one-tap plain-text-to-`STRING` conversion.
- **Expanded Script Engine**: `STRING`/`STRINGLN`, `DELAY`, `DEFAULTDELAY`, `STRING_DELAY`, `REM`/`REM_BLOCK`/`//` comments, `REPEAT` (legacy and inline), `KEYCODE`/`INJECT` explicit HID codes, dashed and spaced modifier combos, full key aliases (`PAGE_UP`, `DOWN_ARROW`, `BKSP`, `PRTSCN`, `NUMPAD0`–`9`, `KP*`), and Swedish dead-key handling.
- **Suspendable Execution Controls**: **Run script** with **Pause**, **Resume**, **Stop**, and an indeterminate progress bar. Report and key-up retries, automatic stop if the link drops (even while paused), and an all-zero HID release report in `finally` prevent stuck keys.
- **Swedish (ISO-SE) & US (ANSI-US) Layouts + Speed Pacing**: Open the **Options** bottom sheet to match the host keyboard layout (including Nordic `Å`, `Ä`, `Ö` and AltGr symbols) and tune inter-key delay (`0–250 ms`). Swedish dead keys (`´`, `` ` ``, `¨`, `^`, `~`) automatically emit a trailing space for PC layouts; scripts, layout, and speed persist locally.
- **Minimal Permissions**: On Android 12+, enabling/connecting asks only for `BLUETOOTH_CONNECT` and scanning adds `BLUETOOTH_SCAN` (`neverForLocation`)—no Location permission and no `BLUETOOTH_ADVERTISE`. On Android 9–11, Location is requested only when scanning and is never required to register or connect to a paired host.
- **Minimal Dark Material 3 UI**: Edge-to-edge dark interface with IME padding, minimal header (brand mark, Options, subtle GitHub **Star** pill), a quiet 3-step connection cue (`Register` / `Connect` / `Run`), custom Rune Duck adaptive launcher icon (with monochrome layer), lean icon dependencies (`material-icons-core` + custom vectors), and R8 minification + resource shrinking on release builds.

## Quick Start & Download

### Option 1: Install a Prebuilt Signed Release APK

1. **No root needed:** BlueDucky works on a stock, unrooted Android 9+ phone with Bluetooth.
2. Download `app-release.apk` from the latest release on [GitHub Releases](https://github.com/ToTt0G/blue-ducky-android/releases) (a signed, minified release built from a `v*` tag after tests and lint pass), or grab the `BlueDucky-release-*` artifact from [GitHub Actions](https://github.com/ToTt0G/blue-ducky-android/actions/workflows/build.yml). Pull-request builds upload a debug `BlueDucky-debug` artifact instead.
3. Transfer the APK to your Android 9+ device, allow *Install unknown apps* if prompted, and install.

### Option 2: Build from Source

**Prerequisites:** JDK 17, Android SDK (`platforms;android-37.2` and `build-tools;36.0.0`), Android Studio (or the committed Gradle 9.8.2 wrapper), and a physical Android 9+ (API 28+) device with Bluetooth.

```bash
git clone https://github.com/ToTt0G/blue-ducky-android.git
cd blue-ducky-android
```

- **Android Studio (recommended):** Open the cloned directory, allow Gradle sync to finish, connect your Android phone via USB debugging, and click **Run**.
- **Command line (using the bundled Gradle 9.8.2 wrapper):**

  ```bash
  ./gradlew testDebugUnitTest assembleDebug
  adb install app/build/outputs/apk/debug/app-debug.apk
  ```

  Run `./gradlew lintDebug` for Android Lint checks.

> **Note:** Android emulators do not expose physical Bluetooth HID hardware. Test on a real Android device.

## How It Works

![BlueDucky architecture diagram illustrating how a script on an Android phone is parsed into layout-mapped 8-byte USB HID reports and sent via Android BluetoothHidDevice to a host operating system](docs/assets/architecture.svg)

*Data flow from the Jetpack Compose script editor through `PayloadParser` and Android's `BluetoothHidDevice` API to the host OS.*

1. **Authoring & UI (`MainActivity.kt`, `ui/`)**: An edge-to-edge dark Compose interface (`BlueDuckyHome.kt`, `BlueDuckySheets.kt`, `ScriptHighlight.kt`) provides a syntax-highlighted monospace editor, starter templates, SAF `.txt` import/export, plain-text conversion, an **Options** sheet, and a **Target device** picker sheet.
2. **Parsing & Layout Mapping (`PayloadParser.kt`)**: Script lines are parsed into an ordered list of `Action` items (`KeyPress`, `Delay`). Characters map to `(modifierMask, hidKeycode)` pairs for **Swedish (ISO-SE)** or **US (ANSI-US)**, verified by unit tests in `PayloadParserTest.kt`.
3. **Playback & Report Safety (`MainViewModel.kt`)**: Each `KeyPress` emits an 8-byte key-down frame (`[modifier, 0x00, keycode, 0, 0, 0, 0, 0]`) and an all-zero key-up frame with report/key-up retries, minimum key/modifier hold times, configurable inter-key pacing (`0–250 ms`), automatic stop if the link drops (even while paused), and a guaranteed `releaseAllKeys()` in `finally`.
4. **Bluetooth HID State Machine (`BluetoothHidManager.kt`)**: Registers the SDP record (`BlueDucky Keyboard`, `SUBCLASS1_KEYBOARD`, Report ID `0x01`, including the 5-bit LED output report) and responds to `GET_REPORT` / `SET_REPORT`. A guarded state machine handles 8s profile/registration watchdogs, a 20s connect timeout, generation-token stale-callback guards, disconnect-before-switch when changing hosts, pairing + a short grace delay before connecting, ACL auto-upgrade scoped to the remembered last host, delayed post-connect zero report for Windows reliability, Bluetooth off/on recovery, host-removed / `KEY_MISSING` detection, and permission-safe cleanup.

### HID Handshake Tips

Desktop operating systems inspect Bluetooth SDP descriptors during initial pairing and cache the device's capabilities.

- **Register before pairing:** Launch BlueDucky and wait for the connection card to show **Keyboard ready** before pairing with your computer.
- **Unpair existing phone connections first:** If your phone and computer are already paired for audio or file transfer, remove/forget the pairing on **both** devices first, then pair again while BlueDucky is registered so the host negotiates the HID keyboard profile cleanly.
- **Keep the host discoverable:** On Windows, keep *Settings → Bluetooth & devices* open while scanning from BlueDucky.

## Usage

### 1. Pair & Connect

1. Enable Bluetooth on your Android phone and your target host.
2. Open **BlueDucky** and grant permissions as prompted (**Android 12+** asks for Nearby devices; **Android 9–11** asks for Location only when you scan for a new host).
3. Verify the connection card reads **Keyboard ready** (if idle, tap **Enable keyboard**).
4. Tap **Select host device** to open the **Target device** sheet, pick an already-**PAIRED** host, or tap **Scan** to discover **NEARBY** hosts and tap **Pair** or **Connect**.
5. Accept the pairing confirmation PIN on both the phone and the host; BlueDucky connects automatically after bonding completes.
6. Wait until the connection card switches to **Connected** (green). From there, tap **Change device** to switch hosts or **Disconnect** to drop the link (and **Reconnect** later to reconnect to the last host).

### 2. Configure Layout & Typing Speed

- Tap the settings icon in the header to open **Options**.
- Choose **Swedish** (ISO-SE) or **US English** (ANSI-US) to match the target host's active keyboard layout.
- Drag the **Typing speed** slider (`0–250 ms / key`, default `15 ms`) between **Fast** and **Reliable**.

### 3. Write & Run a Script

Focus a target window on your connected computer (for example, a text editor), write or load a script (or pick one from the **Library** toolbar icon), and tap **Run script**:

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

While running, tap **Pause**, **Resume**, or **Stop** at any time.

## Supported Script Commands

Commands, comments, modifiers, and special key names are case-insensitive. `STRING` and `STRINGLN` preserve exact character casing.

### Core Commands

| Command | Description | Example |
| :--- | :--- | :--- |
| `REM <text>` / `REM_BLOCK`…`END_REM` / `// <text>` | Comment line or comment block; ignored during parsing (blank lines are also ignored). | `REM Startup sequence` |
| `STRING <text>` | Types `<text>` character-by-character without pressing Enter (trailing spaces preserved). | `STRING Hello World!` |
| `STRINGLN <text>` | Types `<text>` character-by-character, then presses `ENTER`. | `STRINGLN echo ready` |
| `DELAY <ms>` | Pauses execution for `<ms>` milliseconds. | `DELAY 500` |
| `DEFAULTDELAY <ms>` | Inserts `<ms>` ms between characters in `STRING`/`STRINGLN` and after every non-`DELAY`/non-`STRING` line. Alias: `DEFAULT_DELAY`. | `DEFAULTDELAY 30` |
| `STRING_DELAY <ms>` | Adds an extra per-character delay between characters in `STRING`/`STRINGLN`. | `STRING_DELAY 25` |
| `REPEAT <n> [command]` | Repeats the previous line `n` times, or repeats an inline command (`REPEAT 5 ENTER`). Capped at 20,000 repetitions. | `REPEAT 3` or `REPEAT 5 ENTER` |
| `KEYCODE <code>` / `INJECT <code>` | Emits an explicit HID usage code (`0x04` = A) or packed modifier+key (`0x0204` = Shift+A). | `KEYCODE 0x04` |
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

> Lines with unknown commands or keys are rejected as a whole and flagged by the editor validator instead of firing the remaining tokens. `STRING`/`STRINGLN` lines with characters the active layout cannot type are also flagged inline.

### Keyboard Layout Notes (Swedish ISO-SE & US ANSI-US)

Bluetooth HID keyboards send physical USB HID scan codes rather than Unicode characters; the host OS interprets those scan codes using its own active keyboard layout. Select the matching layout in **Options** before running scripts:

- **Swedish (ISO-SE, PC/Windows/Linux)**: Maps Nordic characters (`å`, `ä`, `ö`, `Å`, `Ä`, `Ö`), `§`, `½`, `¤`, `£`, `€`, and AltGr (`RALT`) symbols (`@`, `{`, `[`, `]`, `}`, `\`, `|`, `~`, `$`). Dead keys (`´`, `` ` ``, `¨`, `^`, `~`) emit a trailing space so `STRING ~` produces `~` instead of combining with the next letter. macOS Swedish uses different key positions for some symbols.
- **US (ANSI-US)**: Maps standard US QWERTY punctuation, shifted number-row symbols, and brackets.

## FAQ & Troubleshooting

<details>
<summary><strong>The host refuses to connect or disconnects immediately after pairing.</strong></summary>

1. Forget/remove the pairing on **both** the host OS and your Android phone's Bluetooth settings (if the host deleted the bond, BlueDucky detects the unplug/`KEY_MISSING` event and prompts you to re-pair).
2. Open BlueDucky and confirm the connection card shows **Keyboard ready**.
3. Pair again from BlueDucky's **Target device** picker while the host Bluetooth settings screen is open so the host discovers the HID keyboard SDP record on the first handshake.

</details>

<details>
<summary><strong>Why does the app request Location permissions?</strong></summary>

Location permissions (`ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION`) are scoped with `maxSdkVersion="30"` and are **only requested when you scan for devices on Android 11 and below** (Android 9–11), where Android requires Location access to run classic Bluetooth discovery (`ACTION_FOUND`). Registering the keyboard and connecting to already-paired hosts never requires Location. On **Android 12+ (API 31+)**, BlueDucky requests only `BLUETOOTH_CONNECT` (and `BLUETOOTH_SCAN` with `neverForLocation` when scanning) and requires **no Location permission**.

</details>

<details>
<summary><strong>Typed symbols or punctuation don't match my script.</strong></summary>

Open **Options** (settings icon in the header) and verify that BlueDucky's selected keyboard layout (**Swedish** or **US English**) matches the active input layout on the connected computer. A mismatch causes keys like `@`, `/`, `-`, `\`, or brackets to map to different characters.

</details>

<details>
<summary><strong>Characters or modifier shortcuts are occasionally dropped.</strong></summary>

Open **Options** and raise the **Typing speed** delay (`0–250 ms / key`, toward **Reliable**), or add explicit `DELAY` lines right after window-opening shortcuts (for example, `DELAY 300` after `GUI r`) so the host has time to focus the new input field.

</details>

<details>
<summary><strong>How do I stop a script mid-run without getting stuck keys?</strong></summary>

Tap **Pause** or **Stop**. BlueDucky finishes the current key-up, pauses between keystrokes, and releases any held keys immediately on Stop or disconnect with an all-zero 8-byte HID report (also guaranteed in `finally`). The screen stays awake while a script runs, and playback stops automatically if the host link drops.

</details>

## For AI Agents & LLMs

A concise, machine-readable summary of this repository is available in [`llms.txt`](llms.txt) following the `llms.txt` convention.

```text
blue-ducky-android/
├── README.md                                                    # Project overview, setup, syntax, troubleshooting
├── llms.txt                                                     # Concise LLM/agent project index
├── LICENSE                                                      # MIT License (Copyright 2026 Luka Koehler)
├── CONTRIBUTING.md                                              # Contribution workflow & local check commands
├── SECURITY.md                                                  # Private vulnerability disclosure policy
├── CODE_OF_CONDUCT.md                                           # Community standards
├── .editorconfig                                                # Cross-editor formatting defaults
├── gradlew / gradlew.bat                                        # Committed Gradle 9.8.2 wrapper scripts
├── gradle/libs.versions.toml                                    # Version catalog (AGP 9.5.3, Kotlin 2.5.0, Compose BOM 2026.12.00)
├── .github/
│   ├── workflows/build.yml                                      # CI tests, lint, signed release APK & automated prereleases
│   ├── dependabot.yml                                           # Weekly Gradle & GitHub Actions dependency updates
│   ├── ISSUE_TEMPLATE/                                          # bug_report.yml, feature_request.yml, config.yml
│   └── PULL_REQUEST_TEMPLATE.md                                 # Pull request checklist
├── docs/
│   ├── media-copy.md                                            # Brand palette, alt text, captions, storyboards, launch copy
│   ├── assets/                                                  # Banner, Rune Duck icon, architecture SVG, walkthroughs + real app-tour.gif
│   ├── screenshots/                                             # Real app screenshots (home, library, editor, options, devices)
│   └── logo-concepts/                                           # Five original logo concepts + chosen Rune Duck variants
└── app/src/
    ├── main/
    │   ├── AndroidManifest.xml                                  # Scoped Bluetooth & API ≤30 location permissions
    │   ├── res/
    │   │   ├── drawable/ic_launcher_{background,foreground,monochrome}.xml
    │   │   └── mipmap-anydpi-v26/                               # Adaptive launcher icon & themed monochrome layer
    │   └── java/com/example/blueducky/
    │       ├── MainActivity.kt                                  # Edge-to-edge host, runtime permissions, SAF file picker
    │       ├── MainViewModel.kt                                 # Playback state machine, retries, persisted prefs
    │       ├── BluetoothHidManager.kt                           # Guarded BluetoothHidDevice state machine & 8-byte HID reports
    │       ├── PayloadParser.kt                                 # Script parser, Swedish/US HID keycode maps, raw-text converter
    │       └── ui/
    │           ├── BlueDuckyContract.kt                         # UI state & action interfaces
    │           ├── BlueDuckyHome.kt                             # Header, connection card, editor card, transport bar
    │           ├── BlueDuckySheets.kt                           # Device picker, Options, and Library (saved scripts/templates/reference) sheets
    │           ├── BlueDuckyGlyphs.kt                           # Custom vector icons, transport glyphs & Rune Duck mark
    │           ├── ScriptHighlight.kt                           # Syntax highlighting VisualTransformation
    │           ├── Theme.kt                                     # Minimal dark Material 3 color tokens (Duck palette)
    │           └── Util.kt                                      # Clickable helper
    └── test/java/com/example/blueducky/
        └── PayloadParserTest.kt                                 # Unit tests for parser, layouts, and 8-byte HID reports
```

## Contributing

Bug reports, additional keyboard layouts, parser improvements, and UI refinements are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) for local checks (`./gradlew testDebugUnitTest assembleDebug`) and guidelines, [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) for community expectations, [SECURITY.md](SECURITY.md) for private security reporting, and [LICENSE](LICENSE) for MIT licensing terms.

If BlueDucky is helpful in your automation workflow or lab setup, consider starring the repository on [GitHub](https://github.com/ToTt0G/blue-ducky-android).

## Disclaimer

BlueDucky is intended strictly for educational use, personal typing automation, and authorized security testing. Only execute scripts against your own devices or systems for which you have explicit permission. You are solely responsible for complying with all applicable laws and organizational policies.
