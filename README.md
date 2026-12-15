# Pixel IMS Lite

[下载精简版](https://github.com/pengyuw96/pixel-ims-crash-patch/releases/latest) · [上游项目](https://github.com/kyujin-cho/pixel-volte-patch) · [旧版 1.3.2 补丁说明](README.patch-1.3.2.md)

## Pixel IMS Lite · 5G 与 VoLTE

基于 [Pixel IMS 9f67ef5](https://github.com/kyujin-cho/pixel-volte-patch/commit/9f67ef5996929356a2323edbd7e784afc08388b8) 的非官方精简版，保留 Android 17 按 UID 清理授权的补丁。适用于 Android 12 及以上的 Pixel，中文界面。需要 Shizuku。

- 按 SIM 卡配置 5G SA + NSA 和 VoLTE。修改前核对卡槽、订阅和运营商，操作时可能短暂断网。
- 显示 IMS 注册状态。默认开启自动恢复，系统重启后需要 Shizuku 重新可用。
- 移除专家设置、VoWiFi、VoNR、APN 编辑界面、快捷磁贴、在线更新、诊断采集与报告导出。使用原生界面、R8 和资源裁剪，无 INTERNET 权限。
- 5G 开关修改运营商允许的 NR 模式，关闭时会写入空列表。VoLTE 开关修改可用性标志。请在系统设置里选择对应首选网络。运营商开通、覆盖、设备支持和 IMS 注册仍是必要条件。

### 安装提醒

沿用 `dev.bluehouse.enablevolte`，使用 Lite 专用签名。已安装上游版或旧 1.3.2 补丁版时，请先记录设置，卸载旧的 Pixel IMS 后再安装并重新授权。卸载会清除应用数据。请勿误删不同包名的 Carrier IMS。

本次发布通过本地单元测试、Release 构建、签名和对齐检查。尚未在 Pixel 真机验证移动网络和通话。

APK 大小为 475,128 字节，包含一个压缩的 DEX，无原生库。SHA-256 校验值见附件 SHA256SUMS.txt。

签名证书 SHA-256 为 `18112b18171cff4d89397b32c5a65b2bc8844709a13954cc5514785f5650d6d5`。

## Build

This unofficial GPL-3.0 fork targets Android 12+ and ships a Chinese native Android UI for 5G NR and VoLTE. It retains the Android 17 UID cleanup patch. The previous full source is available at [9e5e9ce](https://github.com/pengyuw96/pixel-ims-crash-patch/tree/9e5e9ce). The upstream documentation describes features that have been removed from Lite.

Use a dedicated Android SDK with platform 36, build tools 35.0.0 and the hidden API android.jar described in [the build workflow](.github/workflows/default.yml). Run `./gradlew :app:testDebugUnitTest :app:assembleRelease`. The APK is unsigned until signed locally. The signing key is never distributed. See [LICENSE](LICENSE).
