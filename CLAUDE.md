# CLAUDE.md

This file provides guidance for AI assistants (Claude and others) working in the `cepeche/prueba1` repository.

## Repository Overview

**Name:** BeeWi Mini Cooper Android Controller
**Owner:** cepeche
**License:** MIT
**Language:** Kotlin (Android)
**Min SDK:** 26 (Android 8.0) · **Target SDK:** 34 (Android 14)

An Android 14 app that controls a **BeeWi BBZ201 Mini Cooper S** Bluetooth toy car over Classic Bluetooth SPP. The manufacturer's official app is no longer available.

## Repository Structure

```
prueba1/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/cepeche/prueba1/
│       │   ├── ControlCommand.kt          # SPP byte protocol enum
│       │   ├── BeeWiBluetoothService.kt   # RFCOMM connect / send / disconnect
│       │   ├── MainActivity.kt            # Paired-device picker + permissions
│       │   └── ControlActivity.kt         # D-pad control UI
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml
│           │   ├── activity_control.xml
│           │   └── item_device.xml
│           └── values/
│               ├── strings.xml
│               ├── colors.xml
│               └── themes.xml
├── build.gradle.kts                       # Root build file (plugin versions)
├── settings.gradle.kts                    # Module config, repo declarations
├── gradle/wrapper/gradle-wrapper.properties
├── CLAUDE.md                              # This file
├── README.md
└── LICENSE                                # MIT
```

## Bluetooth Protocol

| Item | Value |
|------|-------|
| Type | Classic Bluetooth 2.0+EDR |
| Profile | SPP (Serial Port Profile) |
| UUID | `00001101-0000-1000-8000-00805F9B34FB` |
| Init | `[0xFF, 0xFF]` immediately after connect, then 200 ms delay |
| Commands | Single bytes 0x00–0x07 (see `ControlCommand.kt`) |
| Concurrency | Max 2 commands active simultaneously |

Protocol source: reverse-engineered from [jimmckeeth/BeeMiniCtrl](https://github.com/jimmckeeth/BeeMiniCtrl).

## Development Workflow

### Build & Run

- **IDE:** Android Studio (Hedgehog 2023.1.1+ recommended)
- **Build:** `./gradlew assembleDebug`
- **Install:** `./gradlew installDebug` (physical device required — BT not available in emulator)
- **Tests:** `./gradlew test` (unit) · `./gradlew connectedAndroidTest` (instrumented)

### Branches

- `master` — stable, PR-reviewed only
- Feature branches: `feature/<description>` or `fix/<description>`

### Git Conventions

- Imperative commit messages: `Add joystick UI`, `Fix reconnect on resume`
- One logical change per commit
- Never commit `local.properties`, build output, or APKs (covered by `.gitignore`)

### Making Changes

1. Always be on the correct branch before editing
2. Read files before modifying them
3. Prefer editing existing files over creating new ones
4. Delete dead code rather than commenting it out

## Code Conventions

- **Language:** Kotlin — follow [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
- **Formatting:** ktlint (run `./gradlew ktlintCheck` once configured)
- **Architecture:** Thin activities + service class; migrate to ViewModel/Flow for more complex state
- **Bluetooth calls** must run on a background thread (`Dispatchers.IO` / coroutines)
- **Runtime permissions:** handle `BLUETOOTH_CONNECT` + `BLUETOOTH_SCAN` for API 31+; check `Build.VERSION.SDK_INT` before calling permission-guarded APIs
- **View Binding** is enabled — use `ActivityXxxBinding`, never `findViewById`
- **No hardcoded MAC addresses** — the device picker in `MainActivity` populates from the system's paired-device list

## What AI Assistants Should Know

- The app uses **Classic Bluetooth** (RFCOMM/SPP), **not** BLE — do not use `BluetoothGatt` or BLE APIs
- Commands are **fire-and-forget single bytes**; there is no response to read from the car
- The `BeeWiBluetoothService` class owns the socket lifecycle; activities interact with it via coroutine wrappers
- `ControlActivity` uses `MotionEvent.ACTION_DOWN` / `ACTION_UP` pairs to send move + stop commands; this must be preserved
- Strings are in Spanish (the project owner's language) — keep user-facing strings in `strings.xml`, in Spanish unless asked otherwise
- MIT License applies to all added code

## Updating This File

Keep `CLAUDE.md` up to date whenever:
- New Kotlin/Android dependencies are added to `app/build.gradle.kts`
- Build, lint, or test commands change
- A new major class or architectural pattern is introduced
- The Bluetooth protocol understanding improves (e.g. speed control, lights discovered)
