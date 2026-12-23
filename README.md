<p align="center"><img src="docs/icon.svg" width="112" alt=""></p>
<h1 align="center">JBL Remote</h1>
<p align="center"><b>Control a JBL Bar Studio soundbar from Quick Settings, through your phone’s IR blaster.</b></p>
<p align="center">
  <a href="https://github.com/ToxaWest/jbl-ir/releases/latest"><img src="https://img.shields.io/github/v/release/ToxaWest/jbl-ir?label=release" alt="Latest release"></a>
  <a href="https://github.com/ToxaWest/jbl-ir/actions/workflows/build.yml"><img src="https://img.shields.io/github/actions/workflow/status/ToxaWest/jbl-ir/build.yml?branch=main" alt="Build"></a>
  <img src="https://img.shields.io/badge/Android-16%2B-3ddc84?logo=android&logoColor=white" alt="Android 16 or newer">
</p>
<p align="center"><a href="https://github.com/ToxaWest/jbl-ir/releases/latest/download/jbl-remote.apk"><b>⬇ Download the APK</b></a></p>

<p align="center">
  <img src="docs/panel.png" width="320" alt="The remote panel: power, volume, bass, sources and sound modes">
</p>

The soundbar’s remote as a tile in Quick Settings: tap it and a panel opens over the shade. It needs no Wi‑Fi, no pairing, and no internet permission.

## Features

- Power, volume, and bass. Hold − or + to keep changing the level.
- Sources: HDMI ARC, Optical, Bluetooth, AUX, USB. The app remembers the last one you picked.
- Mute, Surround, Sound mode, Night mode, and button beeps.
- Translucent, blurred panel that follows the system light/dark theme and font.
- English and Ukrainian.

## Install

You need Android 16 or newer and a phone with an **IR blaster**. Without one, the tile shows **No IR** and is disabled.

1. Install [`jbl-remote.apk`](https://github.com/ToxaWest/jbl-ir/releases/latest/download/jbl-remote.apk).
2. Open Quick Settings and tap **Edit**.
3. Drag the **JBL** tile into place.

<p align="center"><img src="docs/tile.png" width="220" alt="The JBL tile in Quick Settings"></p>

The app has no launcher icon: it lives only in Quick Settings. Long-press the tile to open the same panel as a separate window.

To get updates automatically, add this repository to [Obtainium](https://github.com/ImranR98/Obtainium).

## IR codes

Commands are NEC extended frames at 38 kHz, sent as address (high byte, low byte), command, and inverted command, least significant bit first. The codes come from [potchin/hass-jbl-bar-studio](https://github.com/potchin/hass-jbl-bar-studio).

<details>
<summary>All codes</summary>

| Address  | Command | Button |
|----------|---------|--------|
| `0x8474` | `0xFF` | Power |
| `0x8070` | `0xC7` | Volume up |
| `0x8070` | `0xC8` | Volume down |
| `0x8070` | `0xC1` | Mute |
| `0x8070` | `0xEC` | Bass up |
| `0x8070` | `0xED` | Bass down |
| `0x8070` | `0xAE` | Surround |
| `0x8070` | `0xEA` | Beeps |
| `0x8070` | `0xB9` | HDMI ARC |
| `0x8070` | `0xF9` | Optical |
| `0x8070` | `0xBA` | Bluetooth |
| `0x8070` | `0xB4` | AUX |
| `0x8676` | `0xB5` | USB |
| `0x8676` | `0xAF` | Sound mode |
| `0x8272` | `0x96` | Night mode |

</details>

## Build

You need JDK 17 or newer and the Android SDK (platform 36). Point to the SDK with `ANDROID_HOME`, or with `sdk.dir` in `local.properties`.

```sh
./gradlew :app:assembleRelease
# app/build/outputs/apk/release/app-release.apk
```

<details>
<summary>Signing and releases</summary>

### Signing

Android installs an update only if it is signed with the same key as the installed app. Every version so far uses this certificate:

```
SHA-256: 63:EC:E9:51:DB:D1:CD:F0:CB:EF:13:54:C3:C9:11:BA:A7:F9:0A:AF:CA:D2:5A:D6:F5:84:BB:E7:45:D2:F0:C2
```

- If `SIGNING_KEYSTORE` is set, the release build signs with that keystore. It reads the other values from `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, and `SIGNING_KEY_PASSWORD`.
- If it is not set, the build falls back to the local debug key (`~/.android/debug.keystore`).

To check which key an APK is signed with:

```sh
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```

### Releasing

1. Raise `versionCode` and `versionName` in `app/build.gradle.kts`, and describe the version in `CHANGELOG.md`.
2. Push to `main`. GitHub Actions builds and signs the APK, checks the key and the version, and prepares a draft release.
3. Publish the draft.

GitHub Actions takes the key from the repository secrets `SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, and `SIGNING_KEY_PASSWORD`.

</details>

---

Not affiliated with JBL or HARMAN. JBL is a trademark of HARMAN International Industries.
