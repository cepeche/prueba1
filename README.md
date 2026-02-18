# BeeWi Mini Cooper — Android Controller

An Android 14 app to control the **BeeWi BBZ201 Mini Cooper S** Bluetooth toy car, whose official app is no longer supported by the manufacturer (Baracoda / BeeWi).

## Screenshots

_TODO: add screenshots once the UI is polished._

## How it works

The car communicates over **Classic Bluetooth 2.0+EDR** using the SPP (Serial Port Profile):

| Step | Detail |
|------|--------|
| UUID | `00001101-0000-1000-8000-00805F9B34FB` |
| Init | Send `[0xFF, 0xFF]` after connecting, wait 200 ms |
| Commands | Single-byte writes (see table below) |

| Byte | Hex | Meaning |
|------|-----|---------|
| 0 | `0x00` | Stop forward |
| 1 | `0x01` | Forward |
| 2 | `0x02` | Stop backward |
| 3 | `0x03` | Backward |
| 4 | `0x04` | Stop left |
| 5 | `0x05` | Left |
| 6 | `0x06` | Stop right |
| 7 | `0x07` | Right |

Up to **2 commands** can be active simultaneously (e.g. Forward + Right).

Protocol reverse-engineered from:
- [jimmckeeth/BeeMiniCtrl](https://github.com/jimmckeeth/BeeMiniCtrl) — Pascal/Delphi Android app (original by bit Time Software)
- [RolandasRazma/RRBee](https://github.com/RolandasRazma/RRBee) — iOS app with hardware schematics

## Requirements

- Android 8.0+ (API 26), **target Android 14 (API 34)**
- Android Studio Hedgehog (2023.1.1) or newer
- A BeeWi BBZ201 Mini Cooper S (or compatible BeeWi Bluetooth car)

## Setup

1. **Pair the car** via _Settings → Bluetooth_ on your Android device before opening the app.
2. **Open the project** in Android Studio — it will download Gradle and dependencies automatically.
3. **Build and run** on a physical device (Bluetooth does not work in the emulator).
4. Select the BeeWi device from the list and start driving.

> **Note:** The MAC address of the car is printed on a sticker on the underside of the vehicle.

## Project structure

```
app/src/main/
├── java/com/cepeche/prueba1/
│   ├── ControlCommand.kt          # SPP byte protocol enum
│   ├── BeeWiBluetoothService.kt   # RFCOMM connection & command sending
│   ├── MainActivity.kt            # Paired-device picker + BT permissions
│   └── ControlActivity.kt         # D-pad control screen
└── res/
    ├── layout/
    │   ├── activity_main.xml
    │   ├── activity_control.xml
    │   └── item_device.xml
    └── values/
        ├── strings.xml
        ├── colors.xml
        └── themes.xml
```

## License

MIT — see [LICENSE](LICENSE).
