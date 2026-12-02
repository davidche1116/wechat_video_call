# wechat_video_call

[![Pub](https://img.shields.io/pub/v/wechat_video_call)](https://pub.dev/packages/wechat_video_call)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](/LICENSE)
[![Platform Flutter](https://img.shields.io/badge/platform-Flutter-blue.svg)](https://flutter.dev)

## English | [中文](README_CN.md)

Flutter plugin that dials WeChat video/voice calls on Android using **user-calibrated accessibility gestures**.

WeChat modern versions block accessibility node trees and system paste may be unavailable. This 2.0 design does **not** ship hardcoded coordinates: a floating wizard guides the user to record tap points, then the plugin replays them with `dispatchGesture`.

## Platform

| Android | iOS | MacOS | Web | Linux | Windows |
| :-----: | :-: | :---: | :-: | :---: | :-----: |
|   ✅    | ❌  |  ❌  | ❌  |  ❌  |   ❌   |

## Requirements

- Flutter >= 3.50.0 (developed and tested on 3.50.1 stable)
- Dart >= 3.14.0
- Android `minSdk` 24, `compileSdk` / `targetSdk` 36
- WeChat installed and logged in
- Accessibility service + Overlay permission
- Android 13+ notification permission, so the calibration foreground-service notification can be shown

## Setup

1. Install WeChat and sign in.
2. Call `requestAccessibilityPermission()` and enable **微信自动拨打** in system accessibility settings.
   On Android 13+ a sideloaded app may be blocked until you allow restricted settings for the app (app info → menu → Allow restricted settings), then enable the service.
3. Call `requestOverlayPermission()` and allow display over other apps. This is required for the calibration wizard, not for dialing itself.
4. On Android 13+, allow notifications when prompted. The wizard runs as a `specialUse` foreground service.
5. Run `openCalibrationWizard()` once per device, WeChat language, and WeChat layout. Record every required point.
6. Call `videoCall` / `voiceCall`. `true` means the session started. Listen to `events` for `sessionSuccess` or `sessionFailed`.

The service requests `canPerformGestures` only. It does not read the window node tree. The manifest declares `<queries>` for `com.tencent.mm` so Android 11+ package visibility can see WeChat.

## Limitations

- WeChat blocks accessibility node lookup, so this plugin does not match UI text. Search, paste, and the call buttons are replayed from coordinates you record. English, Traditional Chinese, and other WeChat languages move those buttons; re-calibrate after a language or layout change. The wizard copy itself is Chinese.
- There is no IME or `SET_TEXT` fallback. If the system paste bubble is in a different place, re-record `searchBoxLongPress` and `pasteBubble`.
- Writing the clipboard can fail on Android 10+ when the process is not allowed to. That ends the session with `WVC_0010`.
- `dispatchGesture` only reports that the system accepted the stroke. A later `gesture` event with `status: cancelled` means the system dropped it. The session continues, because some devices cancel a tap that still landed.
- The plugin does not know whether the callee answered.
- A second `videoCall` / `voiceCall` while one is running replaces it and emits `WVC_0019` for the old session.
- Android 14–16: the calibration overlay is a `specialUse` foreground service. Keep `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` unchanged if you ship to the Play Store, and declare that special-use case in Play Console.

## Input strategy (fixed)

1. Write contact name to clipboard
2. Long-press WeChat search box (calibrated point)
3. Tap paste bubble (calibrated point)

No IME-clipboard fallback. If paste UI differs by ROM, re-record those points.

## Quick start

```dart
// Permissions (both return the *current* grant state; re-check on resume)
await WeChatVideoCall.requestAccessibilityPermission();
await WeChatVideoCall.requestOverlayPermission();

// Calibrate once per device / WeChat layout
await WeChatVideoCall.openCalibrationWizard();

// Dial — **true means the session started, NOT that the callee answered**
WeChatVideoCall.events.listen((e) => print(e));
await WeChatVideoCall.videoCall('Alice');
await WeChatVideoCall.voiceCall('Alice');

await WeChatVideoCall.cancel();
await WeChatVideoCall.hangUp();
```

> **Important:** `videoCall` / `voiceCall` return `true` when the automation
> session *starts*. Whether the call is answered is only visible in WeChat.
> Listen to `sessionSuccess` / `sessionFailed` on `events` for the session result.

## Calibration steps (wizard order)

| Step id | Required | Action |
|---------|----------|--------|
| homeTab | optional | tap |
| searchIcon | yes | tap |
| searchBoxLongPress | yes | longPress |
| pasteBubble | yes | tap |
| searchResult | yes | tap |
| plusButton | yes | tap |
| videoMenu | yes | tap |
| videoConfirm | yes | tap |
| voiceConfirm | yes (voice) | tap |
| hangUp | recommended | hangUp |

## Architecture: plugin vs demo

| Capability | Where it lives |
|------------|----------------|
| Accessibility / overlay permission request | **Plugin** (`WeChatVideoCallPlugin`) |
| Floating wizard (ball, step card, record layer) | **Plugin** (`CalibrationOverlayService`) |
| Config read/write/reset/import/export | **Plugin** (`ConfigStore`) |
| Dial state machine + `dispatchGesture` | **Plugin** (`WeChatCallService`) |
| Host UI | **Demo only calls APIs** — no calibration UI or config logic |

```dart
await WeChatVideoCall.getPermissionStatus();
await WeChatVideoCall.requestAccessibilityPermission();
await WeChatVideoCall.requestOverlayPermission();
await WeChatVideoCall.openCalibrationWizard(); // native floating UI
await WeChatVideoCall.loadConfig();
await WeChatVideoCall.videoCall('Alice');
```

## Example

```bash
cd example
flutter run
```

Demo is a thin host: it only calls plugin APIs (permissions, wizard, config, dial).

## Warning

- Android accessibility is powerful and sensitive. Enable only for this purpose.
  The service requests `canPerformGestures` only (no window-content retrieval).
- Coordinates are device-specific; re-calibrate after major WeChat UI changes, a WeChat language change, or a resolution/display mode change.
- The plugin only automates dialing. It does not report whether the callee answers.

## Play Store / foreground service note

The calibration wizard runs as a `specialUse` foreground service
(`user_guided_coordinate_calibration_overlay`) so the floating record UI can stay
visible while the user taps in WeChat. Prepare a `specialUse` policy declaration
and keep the `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` value unchanged when publishing.

## Contributing

Issues and pull requests are welcome.

## License

MIT
