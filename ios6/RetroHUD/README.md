# RetroHUD

A small jailbreak tweak prototype for iOS 6 on 32-bit devices.

## Features
- Long-press the status bar to toggle the HUD.
- Battery percentage and device uptime.
- Compact dark panel with an iOS 6-era visual style.
- No network access, analytics, accounts, or background services.

## Build
Requires Theos with an iOS 6.0 SDK and an armv7 toolchain.

```sh
make package
```

The package depends on MobileSubstrate.

## Current status
Version 0.1.1 is source-only. The status-bar hook has been moved to `UIStatusBar` and the implementation uses manual retain/release for the legacy runtime.

**Not yet compiled or tested on a device.** Private SpringBoard/UIKit classes can differ between iOS builds. Do not install until the package has been built and checked; keep a recovery path to remove the tweak if SpringBoard fails to start.