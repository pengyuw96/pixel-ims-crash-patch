# Pixel IMS · Android 17 兼容补丁

本仓库基于 [Pixel IMS 主分支 9f67ef5](https://github.com/kyujin-cho/pixel-volte-patch/commit/9f67ef5996929356a2323edbd7e784afc08388b8)，包含正式版 1.5.0 之后的提交。应用包名为 `dev.bluehouse.enablevolte`。本次同步只更新源码，旧版 Release 仍对应 1.3.2。

## 补丁范围

[BrokerInstrumentation.kt](app/src/main/java/dev/bluehouse/enablevolte/BrokerInstrumentation.kt) 在旧版代理路径的 finally 清理阶段优先查找接收 UID 的 stopDelegateShellPermissionIdentity 方法，传入启动委托时使用的进程 UID。找不到该重载时调用旧版无参方法，保留上游的异常处理。主路径继续使用上游的 UserService 和 UiAutomation。新源码尚未在 Android 17 真机上验证。

[旧版补丁记录](README.patch-1.3.2.md) 和 [smali 差异](patches/BrokerInstrumentation-stopDelegate-uid.patch) 仅供追溯，不要重复应用到新版。

## 安装与签名

旧补丁 APK 与上游 1.5.0 APK 使用不同签名。切换签名通常需要先卸载 Pixel IMS，卸载会清除应用本地数据。若设备有多个用户、工作资料或私密空间，请逐一检查。重装后按需重新授权 Shizuku。

## Source and license

This is an unofficial GPL-3.0 source merge with a UID-aware cleanup patch for the legacy shell delegate. See the [upstream README](README.upstream.md), [English guide](README.en.md) and [license](LICENSE). The existing 1.3.2 release predates this merge.
