# RetroHUD

A lightweight jailbreak tweak prototype for legacy iOS 6 devices (including 32-bit iPads).

## What it does
- Long-press the status bar to show or hide a compact system panel.
- Shows battery percentage and uptime.
- Uses a deliberately native iOS 6 visual style.
- No network access, analytics, accounts, or background services.

## Build
Requires Theos configured for an iOS 6.0 armv7 target.

```sh
make package
```

Install the resulting package on a test device and respring. Keep a way to remove the package available; this is an early prototype.

## Status
Prototype source only. It has not yet been compiled or tested on-device.