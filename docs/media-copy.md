# BlueDucky Media Copy, Storyboards & Launch Kit

Reference copy for all visual showcase assets embedded in `README.md`, aligned with BlueDucky v2.0.0's minimal dark Material 3 palette (`Duck` tokens in `Theme.kt`) and current UI labels:

- **Ink background:** `#0C0E11`
- **Surface cards/sheets:** `#14171C`
- **Elevated inset / editor:** `#1B1F26`
- **Hairline borders:** `#262C35`
- **Signal blue (primary accent):** `#5BB8FF` (`#2A4256` container)
- **Duck amber (reserved for Run / execute):** `#FFC24B` (`#4A3A1C` container)
- **Emerald (connected state):** `#59E39A`
- **Error / Stop:** `#FF6B6B`
- **Foreground text:** `#E7EBF0`
- **Muted text:** `#8A94A3`
- **Faint text:** `#7B8594`

> **Asset status note:** All visuals in `docs/assets/` (`icon.svg`, `icon.png`, `banner.png`, `demo.gif`, `connect.gif`, `editor.gif`, and `architecture.svg`) are recreated showcase assets built to match the v2.0.0 minimal dark Compose UI and Rune Duck 5a brand mark (not Android emulator screen recordings, since emulators lack physical Bluetooth HID hardware).

---

## Asset Copy & Storyboards

### 1. Hero Banner — `docs/assets/banner.png`

- **Format / Dimensions:** PNG, `1280x640` (2:1 GitHub social preview / README hero ratio; keep a `64px` safe margin on all edges so card crops never clip copy)
- **Alt Text (exact match with `README.md`):**
  > BlueDucky hero banner showing the Rune Duck logo, NO ROOT Android 9+ badges, and a dark v2.0.0 phone UI in Connected state sending wireless Bluetooth HID keystrokes to a desktop computer
- **README Caption (exact match with `README.md`):**
  > Stock Android 9+ → standard Bluetooth HID keyboard. No root, no USB dongle, no host software.
- **Visual Direction & On-Screen Copy:**
  - **Background:** Deep near-black ink (`#0C0E11`) with subtle dark slate surface framing (`#14171C`), `#262C35` hairlines, and restrained `#5BB8FF` / `#FFC24B` / `#59E39A` accents.
  - **Left Zone (Brand & Value Prop):**
    - Rune Duck 5a mark (`icon.svg` / `icon.png`) paired with wordmark: **BlueDucky**
    - Headline: **Turn any stock Android phone into a wireless Bluetooth HID keyboard.**
    - Compact pill badges: `NO ROOT · Android 9+` · `Windows·macOS·Linux` · `Swedish & US Layouts` · `MIT`
  - **Right Zone (Product Visual):**
    - Accurate v2.0.0 dark phone UI in **Connected** state (emerald `#59E39A` status dot, 3-step cue `1–2–3` lit, syntax-highlighted script editor showing `GUI r`, `DELAY 300`, `STRINGLN notepad`, `STRINGLN Hello from BlueDucky!`, and amber **Run script** button).
    - Wireless signal arcs flowing from the phone to a minimal desktop editor window typing `Hello from BlueDucky!`.

---

### 2. App Icon — `docs/assets/icon.png` & `docs/assets/icon.svg`

- **Format / Dimensions:** SVG (`512x512` viewBox) and PNG (`512x512`; renders crisp down to `76x76` in `README.md` and matches Android adaptive launcher drawables `ic_launcher_background.xml`, `ic_launcher_foreground.xml`, and `ic_launcher_monochrome.xml`)
- **Alt Text (exact match with `README.md`):**
  > BlueDucky Rune Duck 5a app icon: a signal-blue angular rune duck with an amber bill on a flat dark rounded-square tile
- **README Caption (when captioned standalone):**
  > BlueDucky Rune Duck 5a app mark.
- **Visual Direction & On-Screen Copy:**
  - Flat `#0C0E11` rounded-square tile (`rx="116"` on `512x512`) — **no radial gradient and no outer border**.
  - Minimal angular Rune Duck 5a stroke in signal blue (`#5BB8FF`) paired with a sharp duck-amber bill (`#FFC24B`) separated cleanly by a masked gap; echoed by the in-app `DuckMark` composable and monochrome themed-icon layer.
  - No text inside the mark so it stays crisp from `30dp` header chrome to `76px` README headers and launcher grids.

---

### 3. End-to-End Walkthrough GIF — `docs/assets/demo.gif`

- **Format / Dimensions:** Looping recreated product walkthrough GIF, landscape (side-by-side v2.0.0 dark phone UI + host desktop window), ~10–12 seconds, target under `4 MB`.
- **Alt Text (exact match with `README.md`):**
  > End-to-end BlueDucky v2.0.0 walkthrough showing Bluetooth HID connection turning emerald Connected, tapping amber Run script, live desktop typing, and Pause/Resume controls
- **README Caption (exact match with `README.md`):**
  > Wireless end-to-end flow: pair over Bluetooth HID, tap Run script, and type straight into Windows, macOS, or Linux with live Pause/Stop controls.
- **Storyboard & On-Screen Copy (v2.0.0 UI):**
  1. **Connect (`Keyboard ready → Connected`):** Phone connection card transitions from signal-blue **Keyboard ready** (`1–2` lit) to emerald **Connected** (`#59E39A`, `1–2–3` lit) with amber **Run script** enabled.
  2. **Execute (`Run script`):** User taps amber **Run script**; transport bar switches to the indeterminate amber progress bar with **Pause** and red-glyph **Stop**.
  3. **Live Desktop Typing + Pause/Resume:** Host desktop window receives live keystrokes wirelessly; user taps **Pause** (button switches to **Resume**) and taps **Resume** to finish typing.
  4. **Success Hold:** Typing completes cleanly and holds briefly before looping.

---

### 4. Pairing Lifecycle GIF — `docs/assets/connect.gif`

- **Format / Dimensions:** Looping recreated product walkthrough GIF, compact phone viewport (matching `editor.gif` dimensions for a clean 2-column README table), ~7–9 seconds, target under `2.5 MB`.
- **Alt Text (exact match with `README.md`):**
  > BlueDucky pairing lifecycle walkthrough from Keyboard ready through Target device scan and pair, Connecting, to emerald Connected with Change device and Disconnect
- **README Caption (exact match with `README.md`):**
  > Register the HID profile, scan for nearby hosts, pair, and switch or reconnect cleanly — no Location permission on Android 12+.
- **Storyboard & On-Screen Copy (v2.0.0 UI):**
  1. **HID Profile Ready:** Connection card shows signal-blue **Keyboard ready** and primary button **Select host device**.
  2. **Target Device Sheet Scan & Pair:** User taps **Select host device**, opening the **Target device** bottom sheet (`PAIRED` / `NEARBY` sections + **Scan** button), discovers a nearby host, and taps **Pair**.
  3. **Connecting:** Sheet closes and the connection card enters **Connecting** (with **Cancel** action).
  4. **Connected:** Card transitions to emerald **Connected** (`1–2–3` lit) with **Change device** primary button and quiet **Disconnect** action. Hold before looping.

---

### 5. Flagship Authoring GIF — `docs/assets/editor.gif`

- **Format / Dimensions:** Looping recreated product walkthrough GIF, matching `connect.gif` aspect ratio for clean side-by-side table alignment, ~8–10 seconds, target under `2.5 MB`.
- **Alt Text (exact match with `README.md`):**
  > BlueDucky authoring walkthrough showing the Library sheet, Open Notepad template, REPEAT and ÅÄÖ inline validation on US layout, and switching to Swedish layout with typing speed tuning in Options
- **README Caption (exact match with `README.md`):**
  > Reusable Script Library, expanded commands (REPEAT, KEYCODE, STRING_DELAY), live validation, and Swedish ISO-SE / US English tuning.
- **Storyboard & On-Screen Copy (v2.0.0 UI):**
  1. **Library Sheet:** User opens the **Library** bottom sheet showing **SAVED SCRIPTS**, **Save current script**, **STARTER TEMPLATES**, and **QUICK REFERENCE**, then picks **Open Notepad**.
  2. **Expanded Commands & Live Validation:** Editor loads the syntax-highlighted **Open Notepad** script; user appends `REPEAT 3 ENTER` and `STRING ÅÄÖ` while on **US English** layout, triggering the inline red (`#FF6B6B`) validation error on `Line 6`.
  3. **Options Sheet Layout & Speed Tuning:** User opens **Options**, switches **Keyboard layout** from **US English** to **Swedish**, and adjusts **Typing speed** from `15 ms / key` to `30 ms / key`.
  4. **Validation Clears:** Returning to the editor, the inline `Line 6` error clears and the script is ready to run. Hold before looping.

---

### 6. Architecture Diagram — `docs/assets/architecture.svg`

- **Format / Dimensions:** Vector SVG (`1200x600`, dark `#0C0E11` rounded backdrop so labels stay legible on both GitHub Light and GitHub Dark modes), styled in ink/blue/amber/emerald with the Rune Duck 5a mark.
- **Alt Text (exact match with `README.md`):**
  > BlueDucky 4-stage architecture diagram from Jetpack Compose UI and Library through PayloadParser and 8-byte USB HID reports (02 00 0B 00 00 00 00 00) over Android BluetoothHidDevice API 28+ to Windows, macOS, and Linux hosts
- **README Caption (exact match with `README.md`):**
  > From Jetpack Compose script to standard 8-byte USB HID keyboard reports over Android's BluetoothHidDevice API — zero root, zero host drivers.
- **4-Stage Pipeline Reference:**
  1. **Stage 1 — Compose UI & Library (`MainActivity`, `ui/`, `MainViewModel`)**
     - Syntax-highlighted editor, inline validation, Script Library, SAF `.txt`, `0–250 ms` pacing, `Run / Pause / Resume / Stop`.
  2. **Stage 2 — Parser & Layout Maps (`PayloadParser`)**
     - Command parser (`STRING`, `REPEAT`, `KEYCODE`, `STRING_DELAY`, modifiers, aliases) + Swedish (ISO-SE) & US (ANSI-US) scan-code maps.
  3. **Stage 3 — 8-Byte HID Reports via `BluetoothHidDevice` API 28+ (`BluetoothHidManager`)**
     - Key-down frame (`02 00 0B 00 00 00 00 00`) + all-zero key-up frame, Report ID `0x01` + 5-bit LED output report, SDP `BlueDucky Keyboard`.
  4. **Stage 4 — Host OS**
     - Windows · macOS · Linux receiving standard Bluetooth HID keyboard input with zero root and zero host drivers.

---

## GitHub Repository Metadata

*(Description and topics are configured on GitHub; kept here for reference.)*

### Short Description (About Sidebar)

- **Primary (configured on GitHub):**
  > NO ROOT REQUIRED: Android Bluetooth HID keyboard & wireless typing automation app built with Kotlin and Jetpack Compose.
- **Alternative:**
  > Non-root Android Bluetooth HID keyboard app (Kotlin + Jetpack Compose, API 28+) for wireless typing automation with Swedish & US layouts.

### GitHub Topics

```text
android
bluetooth-hid
bluetooth-keyboard
hid-keyboard
kotlin
jetpack-compose
material3
non-root
typing-automation
keyboard-emulator
duckyscript
android-app
wireless-keyboard
automation
```

---

## Social & Community Launch Copy

### 1. Short Post (X / Bluesky / Mastodon)

> **NO ROOT REQUIRED.** BlueDucky v2.0.0 turns any stock, unrooted Android 9+ phone into a wireless Bluetooth HID keyboard using Kotlin, Jetpack Compose, and Android's standard `BluetoothHidDevice` API.
>
> Pair with Windows, macOS, or Linux — no root, Magisk, USB dongle, or host software. Includes a dark Compose UI, Script Library, live validation, `REPEAT`/`KEYCODE`/`STRING_DELAY`, Swedish & US layouts, speed tuning, and live Pause/Stop controls.
>
> https://github.com/ToTt0G/blue-ducky-android

### 2. Show HN / Reddit (`r/androiddev` or `r/selfhosted`)

> **NO ROOT REQUIRED — BlueDucky v2.0.0: Android Bluetooth HID keyboard & wireless typing automation app (Kotlin + Jetpack Compose, MIT)**
>
> I built an MIT-licensed Android app that turns a stock, unrooted Android 9+ phone into a wireless Bluetooth HID keyboard using Android's standard `BluetoothHidDevice` API — **no root, no Magisk, no custom ROM/kernel, no USB dongle, and no computer-side software required.**
>
> What it does:
> - Registers a standard 8-byte HID keyboard descriptor (Report ID `0x01` + 5-bit LED output report) behind a guarded connection state machine with Disconnect/Reconnect, clean host switching, timeouts/watchdogs, and Bluetooth off/on recovery
> - Requests only `BLUETOOTH_CONNECT` and `BLUETOOTH_SCAN` (`neverForLocation`) on Android 12+ — no Location permission needed on modern Android
> - Includes a syntax-highlighted monospace editor, inline line-numbered validation, reusable Script Library with starter templates & quick reference, expanded commands (`REPEAT`, `KEYCODE`/`INJECT`, `STRING_DELAY`, `REM_BLOCK`), Swedish (ISO-SE) / US (ANSI-US) layouts, `.txt` import/export via SAF, and `0–250 ms` typing speed pacing
> - Runs scripts with live Pause, Resume, and Stop controls, key report retries, and an all-zero release report in `finally` so keys never get stuck
>
> Intended for personal automation, lab demos, and authorized testing on your own devices. Signed, R8-minified release APKs (with SHA-256 checksums) are published on GitHub Releases for `v*` tags, or build from source with `./gradlew testDebugUnitTest lintDebug assembleDebug`.
>
> Repo: https://github.com/ToTt0G/blue-ducky-android

### 3. Developer / LinkedIn Post

> **NO ROOT REQUIRED:** any stock Android 9+ phone can act as a standard wireless Bluetooth keyboard using Android's `BluetoothHidDevice` API.
>
> I've been building **BlueDucky**, an MIT-licensed Kotlin + Jetpack Compose app that pairs wirelessly with Windows, macOS, or Linux hosts and executes text-based typing automation scripts over standard 8-byte HID reports — no root, Magisk, custom ROM, USB dongle, or host software.
>
> Highlights from v2.0.0:
> - Guarded Bluetooth HID state machine with Disconnect/Reconnect, disconnect-before-switch, watchdogs/timeouts, Bluetooth off/on recovery, and zero Location permissions on Android 12+
> - Minimal dark Material 3 Compose UI with syntax-highlighted editor, live validation, reusable Script Library, expanded commands (`REPEAT`, `KEYCODE`, `STRING_DELAY`), Swedish (ISO-SE) / US (ANSI-US) scan-code maps, `0–250 ms` pacing, and safe Pause/Resume/Stop controls
> - JVM unit tests, Android Lint, debug CI artifacts on `main` and PRs, and signed R8-minified release APKs published to GitHub Releases with SHA-256 checksums on `v*` tags
>
> Check out the code, try the latest signed APK on your own hardware, or contribute additional keyboard layouts here:
> https://github.com/ToTt0G/blue-ducky-android
