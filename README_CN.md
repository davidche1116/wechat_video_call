# wechat_video_call

[![Pub](https://img.shields.io/pub/v/wechat_video_call)](https://pub.dev/packages/wechat_video_call)
[![License](https://img.shields.io/badge/license-MIT-green.svg)](/LICENSE)
[![Platform Flutter](https://img.shields.io/badge/platform-Flutter-blue.svg)](https://flutter.dev)

## [English](README.md) | 中文

Flutter 插件：在 Android 上通过**用户校准的手势坐标**自动拨打微信视频 / 语音通话。

新版微信会封锁无障碍节点树，系统粘贴也不一定可用。本插件 **不内置硬编码坐标**：悬浮向导引导用户在本机微信界面录制点击点，再用 `dispatchGesture` 回放。

## 平台支持

| Android | iOS | MacOS | Web | Linux | Windows |
| :-----: | :-: | :---: | :-: | :---: | :-----: |
|   ✅    | ❌  |  ❌  | ❌  |  ❌  |   ❌   |

## 环境要求

- Flutter >= 3.50.0（开发与验证于 3.50.1 stable）
- Dart >= 3.14.0
- Android `minSdk` 24，`compileSdk` / `targetSdk` 36
- 已安装并登录微信
- 无障碍服务 + 悬浮窗权限
- Android 13+ 通知权限，否则校准前台服务的通知无法显示

## 启用步骤

1. 安装并登录微信。
2. 调用 `requestAccessibilityPermission()`，在系统无障碍设置里打开 **微信自动拨打**。
   Android 13+ 侧载应用可能被「受限设置」拦住：先到应用信息菜单里允许受限设置，再打开本服务。
3. 调用 `requestOverlayPermission()`，允许显示在其他应用上层。悬浮窗只给校准向导用，拨打本身不需要。
4. Android 13+ 在系统询问时允许通知。向导以 `specialUse` 前台服务运行。
5. 每台设备、每种微信语言、每种微信布局都要跑一次 `openCalibrationWizard()`，录完必录点。
6. 调用 `videoCall` / `voiceCall`。返回 `true` 只表示会话已开始。结果看 `events` 里的 `sessionSuccess` / `sessionFailed`。

服务只申请 `canPerformGestures`，不读取窗口节点树。清单里声明了对 `com.tencent.mm` 的 `<queries>`，否则 Android 11+ 的软件包可见性会认为未安装微信。

## 限制

- 新版微信封锁无障碍节点，本插件**不按文案查找控件**。搜索、粘贴、通话按钮都回放你录下的坐标。微信改成英文或其他语言后，按钮位置会变，必须重新校准。向导文案本身是中文。
- 没有 IME 或 `SET_TEXT` 回退。系统「粘贴」气泡位置不同时，重新录 `searchBoxLongPress` 和 `pasteBubble`。
- Android 10+ 进程不在前台时，写剪贴板可能失败，会话以 `WVC_0010` 结束。
- `dispatchGesture` 只表示系统接受了手势。之后若收到 `status: cancelled` 的 `gesture` 事件，表示系统取消了这一笔。会话仍会继续，因为部分机型会在点击已经生效后仍回调取消。
- 插件不知道对方是否接听。
- 上一通还在进行时再次 `videoCall` / `voiceCall`，会替换旧会话，并对旧会话发出 `WVC_0019`。
- Android 14–16：校准浮窗是 `specialUse` 前台服务。上架 Play 时保持 `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` 不变，并在 Play Console 声明该特殊用途。

## 输入策略（固定）

1. 将联系人备注 / 昵称写入剪贴板  
2. 长按微信搜索框（已校准坐标）  
3. 点击「粘贴」气泡（已校准坐标）  

没有 IME-剪贴板回退。若系统粘贴 UI 不同，请重新录制相关坐标。

## 快速开始

```dart
// 权限（返回的是*当前*授权状态；回前台后请重新查询）
await WeChatVideoCall.requestAccessibilityPermission();
await WeChatVideoCall.requestOverlayPermission();

// 每台设备 / 每种微信布局校准一次
await WeChatVideoCall.openCalibrationWizard();

// 拨打 —— true 表示会话已启动，不代表对方已接听
WeChatVideoCall.events.listen((e) => print(e));
await WeChatVideoCall.videoCall('Alice');
await WeChatVideoCall.voiceCall('Alice');

await WeChatVideoCall.cancel();
await WeChatVideoCall.hangUp();
```

> **重要：** `videoCall` / `voiceCall` 返回 `true` 表示自动化会话*已启动*。  
> 对方是否接听只能在微信里看。请监听 `events` 中的 `sessionSuccess` / `sessionFailed`。

## 校准步骤（向导顺序）

| Step id | 必录 | 操作 |
|---------|------|------|
| homeTab | 可选 | tap |
| searchIcon | 是 | tap |
| searchBoxLongPress | 是 | longPress |
| pasteBubble | 是 | tap |
| searchResult | 是 | tap |
| plusButton | 是 | tap |
| videoMenu | 是 | tap |
| videoConfirm | 是 | tap |
| voiceConfirm | 是（语音） | tap |
| hangUp | 推荐 | hangUp |

## 架构：插件 vs 示例

| 能力 | 位置 |
|------|------|
| 无障碍 / 悬浮窗权限申请 | **插件**（`WeChatVideoCallPlugin`） |
| 悬浮校准向导（球、步骤卡、录点层） | **插件**（`CalibrationOverlayService`） |
| 配置读写 / 重置 / 导入导出 | **插件**（`ConfigStore`） |
| 拨打状态机 + `dispatchGesture` | **插件**（`WeChatCallService`） |
| 宿主 UI | **示例只调 API** — 无校准 UI 或配置逻辑 |

```dart
await WeChatVideoCall.getPermissionStatus();
await WeChatVideoCall.requestAccessibilityPermission();
await WeChatVideoCall.requestOverlayPermission();
await WeChatVideoCall.openCalibrationWizard(); // 原生悬浮 UI
await WeChatVideoCall.loadConfig();
await WeChatVideoCall.videoCall('Alice');
```

## 示例

```bash
cd example
flutter run
```

示例是薄宿主：只调用插件 API（权限、向导、配置、拨打）。

## 警告

- Android 无障碍能力很强、也很敏感。请仅为此用途开启。  
  服务只申请 `canPerformGestures`（不读取窗口内容树）。
- 坐标与机型相关；微信大版本 UI 改版、微信语言切换，或分辨率 / 显示模式变化后请重新校准。
- 插件只负责自动拨打，**不**报告对方是否接听。

## Play Store / 前台服务说明

校准向导以 `specialUse` 前台服务运行  
（`user_guided_coordinate_calibration_overlay`），以便悬浮录点 UI 在微信上保持可见。  
上架时请准备 `specialUse` 策略说明，并保持 `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` 值不变。

## 贡献

欢迎 Issue 与 PR。

## 许可证

MIT
