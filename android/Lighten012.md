# Lighten012-Moonlight 安卓客户端

2026-12-12 基于 [Moonlight Android v12.2](https://github.com/moonlight-stream/moonlight-android/tree/b48494cb96bff23d8886c4775cc4f39a1075495d) 修改。许可证沿用 [GNU GPL v3](LICENSE.txt)。本版更换了应用标识和名称，添加了中英文主机密码对话框及认证测试。原版和本版可各自保留独立数据。

## 首次连接

1. 在 [Lighten012-Sunshine](https://github.com/Lighten012/Lighten012-Sunshine) 桌面应用中设置主机密码。请在受信任的局域网内使用，并选择足够长的独立密码。
2. 在安卓客户端中选择自动发现的电脑，或手动添加内网地址。输入主机密码后点「连接」，主机端无需确认。
3. 验证成功后，客户端记住主机证书并进入应用列表。下次可以直接连接。主机改密后，重新输入新密码即可授权。

密码按原样编码为 8 至 128 个 UTF-8 字节，保留首尾空格，不支持换行、回车和空字符。客户端在后台线程完成 PBKDF2-HMAC-SHA256 派生及双向挑战验证。密码不会写入应用设置或放进 URL。主机必须支持 Lighten012 v1 协议，原版 Sunshine 的 PIN 登录流程已停用。

## 从源码构建

准备 JDK 21 和 Android SDK，设置 `JAVA_HOME` 和 `ANDROID_HOME`。在仓库根目录执行下列命令。Windows 使用 `gradlew.bat` 和 `sdkmanager.bat`。

```sh
git submodule update --init --recursive -- android/app/src/main/jni/moonlight-core/moonlight-common-c
sdkmanager "platforms;android-37.0" "build-tools;37.0.0" "ndk;29.0.14206865"
cd android
./gradlew :app:testNonRootDebugUnitTest :app:assembleNonRootDebug
```

普通设备选择 `nonRoot`，最低 Android 5.0（API 21）。调试包生成在 `app/build/outputs/apk/nonRoot/debug/`，包名为 `io.github.lighten012.moonlight.debug`。发布版保留上游要求的 `.unofficial` 后缀，使用自己的签名密钥。请勿将签名文件或本地 SDK 配置提交到仓库。

单元测试覆盖英文、中文、Emoji、首尾空格、字节边界、非法字符和服务端协议字段。设备端验证需分别检查首次连接、错误密码重试、重启后重连、主机改密后重登和实际视频、声音及输入。
