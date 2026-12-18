# Bulba Keyboard

An open-source Android keyboard built with Kotlin.

## Current features

- English QWERTY and Russian ЙЦУКЕН layouts
- Language toggle
- Shift, backspace, space, punctuation and enter
- Offline-first: no network permission, analytics, ads or telemetry
- Minimal setup screen for enabling and selecting the input method

## Build

Requires JDK 17 and Android SDK 35.

```bash
gradle assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Install

1. Install the APK.
2. Open **Bulba Keyboard**.
3. Enable it in system keyboard settings.
4. Select it from the input method picker.

## Status

Early prototype. Number/symbol layout, suggestions, autocorrect, accessibility polish and automated tests are not implemented yet.
