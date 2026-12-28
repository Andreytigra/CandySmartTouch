# Candy Smart Touch

**English** · [Русский](README.ru.md)

An unofficial Android app for the **Candy GVSW45 485TWHC-S** washer-dryer with the **3D_NFC** interface. The APK includes an offline program catalog. You can use the app without an internet connection, a Candy account, root access, or the simply-Fi app.

The Material Design 3 interface follows the system light or dark theme. On compatible devices running Android 12 or later, Material You uses the system color palette.

## Screenshots

| Program catalog | Program settings | Start via NFC |
|:---:|:---:|:---:|
| [![Search and filter programs](images/program-catalog.png)](images/program-catalog.png) | [![Choose temperature and spin speed](images/program-settings.png)](images/program-settings.png) | [![Set a delay and confirm the start](images/nfc-start.png)](images/nfc-start.png) |

## Language

The app supports Russian and English.

## Tested on

| Washer-dryer | Android version | Verified features |
|---|---|---|
| Candy GVSW45 485TWHC-S | Android 17 | Pairing and starting a built-in program via NFC |

## Compatibility and programs

You need a phone running Android 11 (API 30) or later with NFC and `IsoDep` support.

| Category | Count | Features |
|---|---:|---|
| Built-in programs | 16 | Adjust available settings, save locally, and start via NFC |
| Self-clean | 1 | Upload and start separately with an empty drum |
| Additional wash programs | 20 | Upload and start separately |
| Additional drying programs | 21 | Upload and start separately |

The catalog lists 58 unique programs. Self-clean appears in both source lists and is shown once. Durations are estimates. Uploads, starting uploaded programs, and delayed starts have only been tested in software.

## Pair your machine

1. Enable NFC on your phone and select **Smart Touch** on the machine.
2. Tap **Pair → Pair machine via NFC**. Hold the phone against the Smart Touch mark until you see a result.
3. Check the model and the last four digits of the serial number against the machine label. Tap **They match** only if both match.
4. Tap **Check NFC** to verify pairing without starting a cycle. To switch machines, select **NFC → Unpair machine**.

The app stores a SHA-256 fingerprint of the model and serial number in `noBackupFilesDir` on the phone. Before sending a command, it checks this fingerprint locally to verify the selected machine. Pairing grants no additional write permissions.

## Build and install

Tested with JDK 21, Android SDK Platform 36.1, Android Gradle Plugin 9.2.1, and Gradle Wrapper 9.4.1. The first build requires access to the dependency repositories.

Open the project root in Android Studio and choose JDK 21 for Gradle. For command-line builds, set `JAVA_HOME` and point `ANDROID_HOME` to the SDK, or specify the SDK path with `sdk.dir` in `local.properties`.

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. To install it on a connected phone with USB debugging enabled:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Use the same signing key when updating to preserve pairing and saved settings. On Windows, use `gradlew.bat`. The application ID is `eureka.software.candysmarttouch`.

## Troubleshooting

Open **NFC → Check NFC**. If Android reports only `IsoDep` and `NfcA`, the app reads NDEF using NFC Type 4. This is expected for this model.

| Symptom | What to check |
|---|---|
| Tag not detected | Enable NFC, select Smart Touch, and align the phone’s NFC antenna with the mark on the panel. |
| Connection lost | Keep the phone still until the operation finishes. |
| Different machine detected | Check the model and pairing. Do not send commands to an unfamiliar machine. |
| Error `6982` | The tag rejected the write. Avoid automatic retries. Check operation with the official app. |
| Upload unconfirmed | Check the machine panel and NFC log. The app blocks the start to avoid running a previously stored program. |

**Copy** copies the NFC log, including the last start attempt if available. Check logs and screenshots for personal information before sharing them.

## Project structure

- [`app/src/main/assets/candy-catalog.json`](app/src/main/assets/candy-catalog.json) — model and program parameters.
- [`app/src/main/java/eureka/software/candysmarttouch/`](app/src/main/java/eureka/software/candysmarttouch/) — catalog, UI, local pairing, tag checks, and command handling.
- [`app/src/main/res/layout/`](app/src/main/res/layout/) — Material 3 screens, cards, and program settings.
- [`app/src/test/java/`](app/src/test/java/) — tests for the catalog, command generation, record detection, pairing, and NFC file selection. These tests do not operate the machine.
