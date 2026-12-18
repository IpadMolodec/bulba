# Bulba Keyboard

A small, offline-first Android keyboard prototype written in Kotlin.

## Styles

- **Material You 3** — soft rounded keys and lavender surfaces.
- **Nothing** — monochrome keys with a red accent.
- **Android 12** — light blue system-inspired palette.

Choose a style in the app. The keyboard applies it the next time it is opened.

## Features

- English QWERTY and Russian ЙЦУКЕН layouts
- Language toggle, shift, backspace, space, punctuation and enter
- No network permission, ads, analytics or telemetry
- No third-party runtime dependencies

## Build

Requires JDK 17 and Android SDK 35.

```bash
gradle assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Install

1. Install the APK and open **Bulba Keyboard**.
2. Select one of the three styles.
3. Enable Bulba in system keyboard settings.
4. Select Bulba from the input method picker.

Early prototype: numeric/symbol layout, suggestions, autocorrect and automated tests are not implemented yet.
