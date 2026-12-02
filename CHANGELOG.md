## 2.2.0

### Fixed

- Clipboard failures emit a single `sessionFailed` (`WVC_0010`). They previously
  emitted that event twice.
- Closing the calibration wizard cancels its delayed taps. Those taps used to
  keep firing on the accessibility service after the overlay was gone.
- Reopening the wizard after every required point is recorded stays on the last
  step instead of jumping back to the first step.
- `dispatchGesture` strokes are clamped inside the screen and have a 1px length.
  A zero-length path, or a point outside the display, is rejected on some
  Android versions.
- The calibration foreground service passes
  `FOREGROUND_SERVICE_TYPE_SPECIAL_USE` on Android 14+ (API 34). The previous
  two-argument `startForeground` is only the fallback.
- Accessibility-service detection tolerates spaces and the `package/.Class`
  form used by some OEMs.
- WeChat package lookup uses the Android 13 `PackageInfoFlags` API. The manifest
  `<queries>` entry for `com.tencent.mm` is still required.
- Starting a dial while another dial is running replaces it and emits
  `WVC_0019` (`sessionReplaced`) for the old session.
- `WeChatVideoCall.events` is a broadcast stream, so more than one listener
  can subscribe.
- The example log prints `errorCode` and `message` when the native side sends them.

### Compatibility

- Public method signatures are unchanged. `videoCall` / `voiceCall` still return
  `true` when the session *starts*, not when the callee answers. Listen to
  `events` for `sessionSuccess` / `sessionFailed`.
- `WVC_0019` is a new error code. Hosts that already ignore unknown codes need
  no change.

## 2.1.0

### Changed

- Require Dart `^3.14.0` and Flutter `>=3.50.0` (developed and verified on
  Flutter 3.50.1 / Dart 3.14.0). Apps still on Flutter 3.47 / Dart 3.13 keep
  resolving `2.0.2`.
- Android build tooling matches the Flutter 3.50.1 template: Android Gradle
  Plugin 9.3.1, Gradle 9.5.0, Kotlin 2.4.20, Java 17. `compileSdk` and
  `targetSdk` stay 36; `minSdk` stays 24 (`flutter.minSdkVersion`).
  `android.builtInKotlin=false` and `android.newDsl=false` stay set. Flutter's
  Gradle plugin still needs that legacy DSL; AGP 9 prints deprecation warnings
  for the flags, and turning them on breaks the build.
- Example app depends on `material_ui` and imports
  `package:material_ui/material_ui.dart`. `package:flutter/material.dart` is
  deprecated in Flutter 3.50.
- GitHub Actions pins Flutter 3.50.1 and builds the example APK.
- Android unit test for `CallTiming.scaled` now expects the clamped delay
  plus `pauseAfterStepMs`. Dial timing is unchanged.

### Compatibility

- Public Dart API and dial / calibration behaviour are unchanged.

## 2.0.2

### Fix

- **Paste bubble often unclickable after long-pressing the search box.**
  2.0.1 scheduled the paste tap `delayAfterMs` (default 400ms) from gesture
  *dispatch start*, while the long-press hold itself is 600ms — the paste tap
  fired before the hold finished and before the system paste menu appeared.
  Next-step scheduling now waits for the gesture hold to complete, then a
  post-long-press settle floor of 800ms (applied even to old configs that
  stored 400ms, and after `delayScale` so fast mode cannot starve the menu).
- `CallConfig.defaultDelay(searchBoxLongPress)` raised 400 → 800.

## 2.0.1

### Performance

- P0 timing: post-step waits capped at 200–1000ms (was 1500–3500ms hardcoded).
- Dial plan now uses `CallStep.delayAfterMs` / `CallTiming` instead of longer
  hardcoded `buildPlan` values.
- New `CallTiming.launchSettleMs` (default 500) replaces the fixed 2200ms
  first-gesture wait after opening WeChat.

## 2.0.0

### Breaking migration from 1.x

- **Calibration is mandatory.** `videoCall` / `voiceCall` now return `false` and
  emit `sessionFailed` / `WVC_0004` (`CONFIG_MISSING`) when required points have
  not been recorded. Run `openCalibrationWizard()` once per device / WeChat layout
  before dialing.
- **`setCoordinate` semantics changed.** It now persists a single step override
  into the device config (and creates a config if needed) instead of an in-memory
  runtime patch. Key names accept legacy aliases (`pastePopup` → `pasteBubble`,
  `searchBox` → `searchBoxLongPress`). Prefer the floating wizard.
- **Input strategy is fixed** to clipboard + long-press search box + paste bubble.
  The 1.x IME-clipboard / `SET_TEXT` fallback chain was removed. If paste UI
  differs by ROM, re-record `searchBoxLongPress` and `pasteBubble`.
- **`requestOverlayPermission` / `requestAccessibilityPermission` return the
  *current* grant state** (`false` after opening settings). Re-query on
  `AppLifecycleState.resumed`.
- API surface is facade-based (`WeChatVideoCall.*`) with a federated
  platform-interface layout. The 1.x method-channel helpers were removed.

### Features

* Rewrite plugin: user-calibrated coordinates via floating wizard overlay.
* Input path fixed to clipboard + long-press search box + paste bubble (no IME clipboard).
* Accessibility gestures via `dispatchGesture` (node tree not required).
* New APIs: overlay permission, calibration wizard, event stream, config load/reset.
* Example demo covers full flow: permissions → calibrate → dial → hang up.

## 1.0.4
* Support Android WeChat 8.0.78 (3180): dial via dispatchGesture coordinates.
* Adaptive coordinates; cancel()/hangUp() APIs.

## 1.0.3
* Test support Android WeChat 8.0.69 (3040).

## 1.0.2
* Add support Android WeChat 8.0.54 (2760).

## 1.0.1
* Update dependency

## 1.0.0
* Fix: requestAccessibilityPermission is no return value
* Fix: WeChat spelling
* Optimize WeChat return to home page

## 0.0.3
* Configure automated publishing through GitHub Actions

## 0.0.2
* Add support Android WeChat 8.0.51 (2720).
* Code formatting
* Support voice call

## 0.0.1
* Initial implementation of functions, support Android WeChat 8.0.50 (2701).
