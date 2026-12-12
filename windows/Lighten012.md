# Lighten012-Moonlight · Windows

本目录基于 [Moonlight Qt v6.2.0](https://github.com/moonlight-stream/moonlight-qt/tree/de2467e433821664cdd2224aad8c89a625be1ad9)，由 Lighten012 于 2026-12-12 修改。遵循 [GNU GPL v3](LICENSE)，保留上游版权和第三方许可。[README.md](README.md) 为上游资料，本分支的运行方式见下文。

## 连接

1. 在 [Lighten012-Sunshine](https://github.com/Lighten012/Lighten012-Sunshine) 桌面程序中先设置主机密码。
2. 在可信局域网内启动 `Lighten012-Moonlight.exe`，选择发现的主机或手动添加其 IP。
3. 首次连接时在客户端输入密码。密码按 UTF-8 编码后为 8 至 128 字节，保留首尾空格，不接受回车、换行或 NUL。
4. 认证成功后进入应用列表。以后使用本机证书重连。修改主机密码后，需再次输入新密码。

只支持 Lighten012 v1 密码认证。原版 Sunshine 的 PIN 流程和命令行 `pair` 已停用。客户端通过本地 PBKDF2-HMAC-SHA256 计算握手密钥，继续校验主机签名与 TLS 证书。密码不会写入配置或 URL。握手记录可用于离线猜测，请使用长且独立的随机密码，不要向公网开放服务。

便携版请解压至独立、当前用户可写的目录，在该目录运行程序。首次运行会在本地生成客户端私钥和证书。不要将使用过的便携目录分享给别人。常规安装使用 Lighten012 独立的配置空间。

## 从源码构建 x64 版

在 Windows 的 Visual Studio 2022 x64 开发者 PowerShell 环境中，将 Qt MSVC x64 的 `bin` 和 `jom` 加入 PATH。需要 Qt Quick、Quick Controls、Qt SVG 和 Qt Tools。本次验证使用 Qt 6.9.3，上游建议的 SDK 版本见 [Windows 构建要求](README.md#windows-build-requirements)。

在仓库根目录执行以下命令。上游依赖脚本会刷新 `windows/libs/windows`，应在新检出目录使用。

```powershell
git submodule update --init --recursive -- windows
Set-Location windows
.\setup-deps.ps1
New-Item -ItemType Directory -Force build | Out-Null
Push-Location build
qmake ..\moonlight-qt.pro
jom -j4 release
Pop-Location
.\scripts\package-portable.ps1
```

便携版生成在 `build/Lighten012-Moonlight-Windows-x64`。运行环境需要 Microsoft Visual C++ x64 运行库。预览包未签名，不会替换原版 Moonlight。此构建使用 [Moonlight Qt dependencies v19](https://github.com/moonlight-stream/moonlight-qt-deps/releases/tag/v19) 和 [Qt](https://www.qt.io/licensing/open-source-lgpl-obligations) 动态库，第三方组件适用各自许可证。项目源码见 [Lighten012-Moonlight](https://github.com/Lighten012/Lighten012-Moonlight)。

## 单独测试密码派生

在 `windows` 目录执行以下命令，需要上一步下载的 OpenSSL 头文件及库。

```powershell
$env:Path = (Resolve-Path libs\windows\lib\x64).Path + ';' + $env:Path
cl /nologo /utf-8 /std:c++17 /EHsc /I libs\windows\include\x64 tests\lightenauth.cpp /Fobuild\lightenauth.obj /Febuild\lightenauth.exe /link /LIBPATH:libs\windows\lib\x64 libcrypto.lib
.\build\lightenauth.exe
```

测试包括跨实现固定向量、中文和空格、长度边界、非法字符及盐值。它不覆盖视频或输入链路。

