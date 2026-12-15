# BlueDucky Media Copy, Storyboards & Launch Kit

Reference copy for all visual assets embedded in `README.md`, aligned with BlueDucky's minimal dark Material 3 palette (`#0C0E11` ink background, `#14171C` surface cards/sheets, `#1B1F26` elevated inset surface, `#262C35` hairline borders, `#5BB8FF` signal blue primary accent, `#FFC24B` duck amber reserved for Run/execute actions, `#59E39A` emerald connected accent, `#FF6B6B` error/stop, `#E7EBF0` foreground text, `#8A94A3` muted text, `#5A6472` faint text) and current app behavior.

> **Asset status note:** `docs/assets/icon.png` and `docs/assets/icon.svg` match the current Rune Duck adaptive launcher icon. `docs/assets/banner.png`, `docs/assets/demo.gif`, `docs/assets/connect.gif`, `docs/assets/editor.gif`, and `docs/assets/architecture.svg` were produced from earlier visual mockups and serve as product walkthroughs; the storyboards below reflect the current minimal dark UI and button labels for reference or future refreshes.

---

## Asset Copy & Storyboards

### 1. Hero Banner — `docs/assets/banner.png`

- **Format / Dimensions:** PNG, `1280x640` (2:1 GitHub social preview / README hero ratio; keep safe margin of `64px` on all edges so GitHub's card crop never clips text)
- **Alt Text (exact match with `README.md`):**
  > BlueDucky hero banner showing a non-root Android smartphone acting as a wireless Bluetooth HID keyboard sending automated keystrokes to a desktop computer
- **README Caption (optional / social preview subtitle):**
  > BlueDucky turns any Android 9+ phone into a non-root Bluetooth HID keyboard for wireless typing automation.
- **Visual Direction & On-Screen Copy:**
  - **Background:** Deep near-black ink (`#0C0E11`) transitioning subtly to dark slate surface (`#14171C`) with fine `#262C35` hairline accents and restrained `#5BB8FF` / `#FFC24B` highlights.
  - **Left Zone (Brand & Value Prop):**
    - App mark (`icon.png`, Rune Duck) paired with wordmark: **BlueDucky**
    - Subtitle: **Non-Root Android Bluetooth HID Keyboard**
    - Compact pill badges along bottom-left: `Android 9+ (API 28)` · `Kotlin + Compose` · `Swedish / US Layouts` · `MIT Licensed`
  - **Right Zone (Product Visual):**
    - Clean Android phone frame showing BlueDucky's minimal dark Compose UI with emerald **Connected** indicator (`#59E39A`), amber **Run script** control (`#FFC24B`), and a syntax-highlighted monospace snippet:
      ```text
      DELAY 500
      GUI r
      STRINGLN notepad
      STRINGLN Hello from BlueDucky!
      ```
    - Subtle Bluetooth signal wave lines flowing right from the phone toward a minimal desktop/laptop window receiving `Hello from BlueDucky!`.

---

### 2. App Icon — `docs/assets/icon.png` & `docs/assets/icon.svg`

- **Format / Dimensions:** SVG (`512x512` viewBox) and PNG (`512x512`; renders crisp down to `76x76` in `README.md` and matches Android adaptive launcher icon drawables `ic_launcher_background.xml`, `ic_launcher_foreground.xml`, and `ic_launcher_monochrome.xml`)
- **Alt Text (exact match with `README.md`):**
  > BlueDucky app icon: a signal-blue angular rune duck with an amber bill on a dark rounded-square badge
- **README Caption (when captioned standalone):**
  > BlueDucky Rune Duck app mark.
- **Visual Direction & On-Screen Copy:**
  - Rounded-square dark badge with radial gradient (`#17202B` → `#0C0E11`) and subtle hairline border (`#FFFFFF` at 9% opacity).
  - Minimal angular rune duck in signal blue (`#5BB8FF`) with a sharp amber bill (`#FFC24B`) separated by a small gap, on an ink tile (`#0C0E11`); echoed by the in-app `DuckMark` composable and monochrome themed-icon layer.
  - No text inside the icon so it stays legible from `30dp` in-app header chrome to `76px` README headers and launcher grids.

---

### 3. End-to-End Walkthrough GIF — `docs/assets/demo.gif`

- **Format / Dimensions:** Looping product walkthrough GIF, landscape `960x540` or `1000x560` (side-by-side phone + target host text editor), ~10–12 seconds total, target file size under `4 MB`. *(Current file is a product walkthrough from an earlier UI mockup.)*
- **Alt Text (exact match with `README.md`):**
  > End-to-end BlueDucky product walkthrough showing connecting an Android phone over Bluetooth HID, editing an automation script, and running keystrokes wirelessly on a host
- **README Caption (exact match with `README.md`):**
  > End-to-end product walkthrough: register the Bluetooth HID keyboard, connect to a host, edit or pick a script, and run with live Pause/Stop controls.
- **Storyboard & On-Screen Copy (Current UI Reference):**
  1. **0.0s – 2.5s | Connect (`Keyboard ready → Connected`)**
     - Left panel (Android phone): BlueDucky minimal dark header + connection card transitions from blue **Keyboard ready** (`1–2` step cue) to emerald **Connected** (`Connected to: Workstation-PC`, `1–2–3` step cue).
     - Subtle step callout pill at top: `1. Connect over Bluetooth HID`
  2. **2.5s – 5.5s | Load / Edit Script**
     - User picks a starter template or edits a syntax-highlighted script in the monospace editor:
       ```text
       REM Quick BlueDucky demo
       DELAY 300
       STRINGLN BlueDucky HID Connected!
       STRINGLN Non-root wireless typing from Android.
       ```
     - Subtle step callout pill: `2. Edit or pick a template`
  3. **5.5s – 9.5s | Run & Live Playback Controls**
     - User taps duck-amber **Run script**; transport bar reveals the indeterminate amber progress bar with **Pause** and red-glyph **Stop**.
     - Right panel (desktop editor window): Characters stream onto the screen cleanly line-by-line (`BlueDucky HID Connected!` → newline → `Non-root wireless typing from Android.`).
     - Subtle step callout pill: `3. Run wirelessly (with Pause / Stop)`
  4. **9.5s – 11.5s | Completion Hold**
     - Status updates to `Payload executed successfully.`; hold 1.5–2 seconds before looping so viewers can read the final output.

---

### 4. Device Connect & Pairing GIF — `docs/assets/connect.gif`

- **Format / Dimensions:** Looping product walkthrough GIF, portrait/compact (`420x740` or `480x720` phone viewport so it pairs cleanly beside `editor.gif` in the 2-column README table), ~7–9 seconds, target under `2.5 MB`. *(Current file is a product walkthrough from an earlier UI mockup.)*
- **Alt Text (exact match with `README.md`):**
  > BlueDucky device connection walkthrough showing HID keyboard registration, scanning for nearby Bluetooth hosts, pairing, and switching to the green Connected status
- **README Caption (exact match with `README.md`):**
  > Register the HID profile, scan for nearby Bluetooth devices, pair, and connect.
- **Storyboard & On-Screen Copy (Current UI Reference):**
  1. **0.0s – 2.0s | HID Profile Ready**
     - Connection card shows signal-blue **Keyboard ready** (`Keyboard ready. Select a host device.`).
     - Tap **Select host device**.
  2. **2.0s – 4.5s | Scan & Discover**
     - **Target device** bottom sheet opens with **PAIRED** and **NEARBY** sections and triggers **Scan**.
     - Nearby host (e.g., `Dev-Laptop` with example MAC `AA:BB:CC:11:22:33`) appears under **NEARBY** with a **Pair** pill.
  3. **4.5s – 6.5s | Pair & Connect**
     - Tap `Dev-Laptop`; connection card enters **Connecting** (`Connecting to Dev-Laptop…` with **Cancel** action).
  4. **6.5s – 8.5s | Connected**
     - Connection card flips to emerald **Connected** (`Connected to: Dev-Laptop`) with **Change device**, quiet **Disconnect** link, and amber **Run script** enabled. Hold 2 seconds before loop.

---

### 5. Editor, Templates & Options GIF — `docs/assets/editor.gif`

- **Format / Dimensions:** Looping product walkthrough GIF, matching `connect.gif` aspect ratio (`420x740` or `480x720` phone viewport for clean side-by-side table alignment), ~8–10 seconds, target under `2.5 MB`. *(Current file is a product walkthrough from an earlier UI mockup.)*
- **Alt Text (exact match with `README.md`):**
  > BlueDucky script editor walkthrough showing starter templates, Swedish and US keyboard layout selection, adjustable typing speed, and file save and load actions
- **README Caption (exact match with `README.md`):**
  > Load starter templates or `.txt` files, convert plain text, pick Swedish/US layout, and tune typing speed.
- **Storyboard & On-Screen Copy (Current UI Reference):**
  1. **0.0s – 2.5s | Starter Templates**
     - Tap the **Library** toolbar icon to open the **Library** bottom sheet (**Hello world**, **Open Notepad**, **Spotlight**, **Terminal greeting**) and pick a starter script; syntax-highlighted editor updates with live line/char count.
  2. **2.5s – 5.0s | Plain-Text Conversion or File Actions**
     - Show compact editor toolbar icons (**Load file**, **Save file**, **Convert plain text**, **Clear script**, **Library**) — paste `Hello ÅÄÖ!` and tap **Convert plain text** to transform it into `STRING Hello ÅÄÖ!`.
  3. **5.0s – 8.0s | Options Sheet (Layout & Typing Speed)**
     - Open **Options** from the header settings icon.
     - Drag the **Typing speed** slider (`0–250 ms / key`, **Fast** ↔ **Reliable**) and switch the segmented **Keyboard layout** control between **Swedish** and **US English**.
  4. **8.0s – 9.5s | Ready State Hold**
     - Dismiss the sheet back to the clean editor; hold 1.5 seconds before loop.

---

### 6. Architecture Diagram — `docs/assets/architecture.svg`

- **Format / Dimensions:** Vector SVG (`1200x600`, dark rounded backdrop so labels stay legible on both GitHub Light and GitHub Dark modes). *(Current SVG uses the earlier visual palette and accurately shows the Compose UI → Script parser → `BluetoothHidDevice` → 8-byte HID report → Host OS pipeline.)*
- **Alt Text (exact match with `README.md`):**
  > BlueDucky architecture diagram illustrating how a script on an Android phone is parsed into layout-mapped 8-byte USB HID reports and sent via Android BluetoothHidDevice to a host operating system
- **README Caption (exact match with `README.md`):**
  > Data flow from the Jetpack Compose script editor through `PayloadParser` and Android's `BluetoothHidDevice` API to the host OS.
- **Diagram Nodes & Architecture Reference:**
  1. **Node 1 — Compose UI & Playback (`MainActivity`, `ui/`, `MainViewModel`)**
     - Subtitle: `Syntax-highlighted editor · Library · .txt (SAF)`
     - Tags: `0–250 ms Speed` · `Run / Pause / Resume / Stop`
  2. **Arrow 1 →** Label: `Script lines`
  3. **Node 2 — Parser & Layout Map (`PayloadParser`)**
     - Subtitle: `Action List (KeyPress / Delay)`
     - Tags: `Swedish ISO-SE` · `US ANSI-US`
  4. **Arrow 2 →** Label: `8-byte HID reports` (`key-down` + `key-up`, with retries)
  5. **Node 3 — Guarded HID Profile (`BluetoothHidManager`)**
     - Subtitle: `BluetoothHidDevice API (API 28+)`
     - Tags: `Report ID 0x01` · `SDP: BlueDucky Keyboard`
  6. **Arrow 3 →** Dashed wireless Bluetooth wave arrow, Label: `Bluetooth Classic HID (No Root)`
  7. **Node 4 — Host OS**
     - Subtitle: `Windows · macOS · Linux`
     - Tags: `Standard Keyboard Input`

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

> **NO ROOT REQUIRED.** Built BlueDucky — an MIT-licensed Android Bluetooth HID keyboard app in Kotlin & Jetpack Compose.
>
> Runs on stock, unrooted Android 9+ using the standard `BluetoothHidDevice` API to pair with Windows/macOS/Linux and run typing automation scripts wirelessly — no root, Magisk, USB dongle, custom ROM, or host software needed. Includes a minimal dark UI, syntax-highlighted editor, templates, Swedish/US layouts, adjustable speed, and Pause/Stop controls.
>
> https://github.com/ToTt0G/blue-ducky-android

### 2. Show HN / Reddit (`r/androiddev` or `r/selfhosted`)

> **NO ROOT REQUIRED — BlueDucky: Android Bluetooth HID keyboard & wireless typing automation app (Kotlin + Jetpack Compose, MIT)**
>
> I built an MIT-licensed Android app that turns a stock, unrooted Android 9+ phone into a wireless Bluetooth HID keyboard using the standard `BluetoothHidDevice` API — **no root, no Magisk, no custom ROM/kernel, no USB dongle, and no computer-side software required.**
>
> What it does:
> - Registers a standard 8-byte HID keyboard descriptor (including the 5-bit LED output report Windows requires) behind a guarded connection state machine with Disconnect/Reconnect, clean host switching, timeouts/watchdogs, and Bluetooth off/on recovery
> - Requests only `BLUETOOTH_CONNECT` and `BLUETOOTH_SCAN` (`neverForLocation`) on Android 12+ — no Location permission needed on modern Android
> - Gives you a syntax-highlighted monospace editor, starter templates, `.txt` import/export via SAF, plain-text conversion, Swedish (ISO-SE) / US (ANSI-US) layouts, and adjustable `0–250 ms` typing speed
> - Runs scripts with live Pause, Resume, and Stop controls, key report retries, and an all-zero release report so keys never get stuck
>
> Intended for personal automation, lab demos, and authorized testing on your own devices. Prebuilt signed release APKs are published on GitHub Releases for `v*` tags, or you can build from source with `./gradlew testDebugUnitTest lintDebug assembleDebug`.
>
> Repo: https://github.com/ToTt0G/blue-ducky-android

### 3. Developer / LinkedIn Post

> **NO ROOT REQUIRED:** any stock Android 9+ phone can act as a standard wireless Bluetooth keyboard using Android's `BluetoothHidDevice` API.
>
> I've been building **BlueDucky**, an MIT-licensed Kotlin + Jetpack Compose app that pairs wirelessly with Windows, macOS, or Linux hosts and executes text-based typing automation scripts over standard 8-byte HID reports — no root, Magisk, custom ROM, USB dongle, or host software.
>
> Highlights from the implementation:
> - Guarded Bluetooth HID state machine with Disconnect/Reconnect, disconnect-before-switch, watchdogs/timeouts, Bluetooth off/on recovery, and zero Location permissions on Android 12+
> - Minimal dark Material 3 Compose UI with syntax-highlighted editor, starter templates, Swedish (ISO-SE) / US (ANSI-US) scan-code maps, `0–250 ms` pacing, and safe Pause/Resume/Stop controls
> - JVM unit tests and automated GitHub Actions builds/prereleases on every push to `main`
>
> Check out the code, try the latest APK on your own hardware, or contribute additional keyboard layouts here:
> https://github.com/ToTt0G/blue-ducky-android
