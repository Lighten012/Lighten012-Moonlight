# Lighten012-Moonlight

面向 Windows 和 Android 的局域网串流客户端。配合 [Lighten012-Sunshine](https://github.com/Lighten012/Lighten012-Sunshine) 使用，首次连接只在客户端输入主机密码。主机无需打开网页、填写 PIN 或点击确认。

## 连接

1. 在主机上启动 Lighten012-Sunshine，并在桌面控制台设置一条独立长密码。
2. 在客户端选择自动发现的主机，或者手动添加它的局域网地址。
3. 输入密码。通过验证后选择桌面或应用。客户端保存证书供后续连接，不保存主机密码。
4. 在主机上更改密码会撤销所有设备的授权，需用新密码重新连接。若客户端仍缓存旧状态，先刷新主机列表。

两个客户端使用相同的 [密码协议](https://github.com/Lighten012/Lighten012-Sunshine/blob/main/PROTOCOL.md)。首次登录需要本项目的主机端，无法直接用密码登录原版 Sunshine。请仅在可信局域网内使用，避免将端口暴露到公网。

## 从源码构建

| 平台 | 构建和测试说明 | 源码基线 |
| --- | --- | --- |
| Windows x64 | [Qt 客户端](windows/Lighten012.md) | [Moonlight Qt v6.2.0](https://github.com/moonlight-stream/moonlight-qt/tree/de2467e433821664cdd2224aad8c89a625be1ad9) |
| Android | [非 root 客户端](android/Lighten012.md) | [Moonlight Android v12.2](https://github.com/moonlight-stream/moonlight-android/tree/b48494cb96bff23d8886c4775cc4f39a1075495d) |

```sh
git clone --recurse-submodules https://github.com/Lighten012/Lighten012-Moonlight.git
cd Lighten012-Moonlight
```

首版为开发预览。验证串流时请分别检查首次连接、错误密码重试、证书重连、主机更改密码、画面、声音、键鼠和触控。

## 来源和许可

Lighten012 于 2026-12-12 修改了两个上游项目的应用标识、首次连接界面、认证逻辑和测试，并整合为一个仓库。保留上游版权声明和 [Windows 许可证](windows/LICENSE)、[Android 许可证](android/LICENSE.txt)。本项目按 [GNU GPL v3](LICENSE) 发布。第三方库、子模块和商标沿用各自的许可与权利声明。此衍生版由 Lighten012 独立维护。
