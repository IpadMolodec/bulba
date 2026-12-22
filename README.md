# Bulba

An offline-first Android keyboard prototype with an embedded CMF Watch 3 Pro emulator entry point.

## Features

- English QWERTY and Russian ЙЦУКЕН keyboard layouts
- Material You 3, Nothing and Android 12 keyboard styles
- Embedded CMF Watch 3 Pro stock-firmware browser emulator
- No ads, analytics or telemetry

## CMF Watch 3 Pro emulator

Open **Открыть эмулятор CMF Watch 3 Pro** from the Bulba home screen. The app loads the community browser emulator at:

https://cmf.arnv.dev/emulator/watch-pro-3/

Tap **Boot stock** on the emulator page. The hosted emulator supplies its stock Watch 3 Pro firmware and virtual flash files. The firmware binaries are not copied into this repository; Bulba does not redistribute proprietary Nothing/CMF firmware.

The emulator requires an internet connection and a current Android System WebView. First boot downloads virtual storage and may take a while. Emulation speed depends on the phone. Some browser-emulator features may be limited inside Android WebView.

The embedded emulator is based on the independent CMF Watch Utils project:
https://github.com/fmctools/cmf-watch-utils

## Build

Requires JDK 17 and Android SDK 35.

```bash
gradle assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Install

1. Install the APK and open **Bulba**.
2. Use the keyboard style selector if needed.
3. Tap **Открыть эмулятор CMF Watch 3 Pro** to start the watch emulator.
4. To use the keyboard, enable Bulba in system keyboard settings and select it from the input method picker.

The keyboard itself works offline. The emulator requires internet access.
