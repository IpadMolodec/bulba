# Bulba

Offline-first Android projects written in Kotlin.

## Bulba Keyboard
A small Android keyboard prototype with English QWERTY and Russian ЙЦУКЕН layouts, plus Material You, Nothing and Android 12 styles.

## Bulba TV
An Android TV home launcher inspired by the Samsung Tizen 5 Smart Hub:
- Landscape home screen with a dark palette
- Horizontal app rail and remote-friendly focus states
- Launches installed TV apps
- No network permission, ads, analytics or telemetry

The TV launcher is a separate APK/module and does not replace the keyboard app.

## Build
Requires JDK 17 and Android SDK 35.

```bash
gradle assembleDebug
```

APKs:
- Keyboard: app/build/outputs/apk/debug/app-debug.apk
- TV launcher: tvlauncher/build/outputs/apk/debug/tvlauncher-debug.apk

Select Bulba TV as the device's Home app to use it as the launcher.
