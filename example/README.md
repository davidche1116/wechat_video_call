# wechat_video_call_example

Minimal host for the `wechat_video_call` plugin. The demo only calls plugin APIs —
permissions, the native floating calibration wizard, config import/export, and dialing all live inside the plugin.

## Requirements

- Flutter >= 3.50.0 / Dart >= 3.14.0 (tested on Flutter 3.50.1)
- Android device or emulator, `minSdk` 24, with WeChat installed and logged in

## Run

```bash
cd example
flutter run
```

## Feature tour

1. **Status chips** — accessibility / overlay / WeChat (health) and calibration state (neutral).
2. **Permissions** — open accessibility & overlay settings (re-checked on app resume).
3. **Calibration wizard** — launches the plugin's floating calibration UI over WeChat.
4. **Config IO** — export / import schemaVersion-2 JSON, reset one step or all.
5. **Dial flow** — `videoCall` / `voiceCall` / `cancel` / `hangUp`.
6. **Event log** — live EventChannel stream. Failures show `errorCode` and `message` (`sessionFailed`, `WVC_0010`, …).

## Notes

- `videoCall` returns whether the session *started*, not whether the callee answered.
- After granting permissions in system settings, return to the app — the status chips refresh on resume.
- See the plugin [README](../README.md) for calibration step ids and API docs.
