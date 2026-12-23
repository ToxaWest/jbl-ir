# JBL Remote

**An infrared remote for the JBL Bar Studio soundbar, right in Quick Settings.**

The app has no launcher icon. Add the **JBL** tile to Quick Settings, and tapping it opens a small panel over the shade, styled like the ColorOS system dialogs. Your phone sends the commands through its IR blaster.

## Features

- Power, volume, and bass. Hold − or + to keep changing the level.
- Sources: HDMI ARC, Optical, Bluetooth, AUX, USB. The app remembers the last one you picked.
- Mute, Surround, Sound mode, Night mode, and button beeps.
- Translucent, blurred panel that follows the system light/dark theme and font.
- English interface, plus a Ukrainian translation.

## Requirements

- Android 16 (API 36) or newer.
- A phone with an IR blaster (`ConsumerIrManager`). Without one, the tile shows **No IR** and is disabled.

## Install

1. Install the APK.
2. Open Quick Settings and tap **Edit**.
3. Drag the **JBL** tile into place.

Long-pressing the tile opens the same panel as a separate window.

## How it works

Commands are NEC extended frames at 38 kHz.

| Address  | Commands |
|----------|----------|
| `0x8474` | Power |
| `0x8070` | Volume, mute, bass, surround, beeps, HDMI ARC, Optical, Bluetooth, AUX |
| `0x8676` | USB, sound mode |
| `0x8272` | Night mode |

## Build

You need JDK 17 or newer and the Android SDK (platform 36). Point to the SDK with `ANDROID_HOME`, or with `sdk.dir` in `local.properties`.

```sh
./gradlew :app:assembleRelease
# app/build/outputs/apk/release/app-release.apk
```

### Signing

Android installs an update only if it is signed with the same key as the installed app. Every release so far uses this certificate:

```
SHA-256: 63:EC:E9:51:DB:D1:CD:F0:CB:EF:13:54:C3:C9:11:BA:A7:F9:0A:AF:CA:D2:5A:D6:F5:84:BB:E7:45:D2:F0:C2
```

How the release build picks its key:
- If `SIGNING_KEYSTORE` is set, it signs with that keystore. It reads the other values from `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, and `SIGNING_KEY_PASSWORD`.
- If `SIGNING_KEYSTORE` is not set, it falls back to the local debug key (`~/.android/debug.keystore`).

To check which key an APK is signed with:

```sh
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```

To publish an update, raise `versionCode` and `versionName` in `app/build.gradle.kts`.
