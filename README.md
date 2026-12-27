# 轻桌面 LightHome

<img src="res/mipmap-xxxhdpi/ic_launcher.png" width="96" alt="LightHome 图标">

一个极简 Android 桌面（约 62 KB），无第三方依赖、无权限、无广告。

[**下载最新 APK**](https://github.com/tfsggasd/LightHome/releases/latest)

功能：

- 时钟日期、搜索、应用宫格
- 桌面列数：自动或 4–8 列；图标大小可调（列数多时按列宽自动收紧）
- 显示系统壁纸，壁纸变暗程度可调（0%–80%）
- 图标包：读取 ADW 风格的 `appfilter.xml`，按包名替换已适配应用的图标（未适配应用保持原图标）
- 外观：可开关轻量 MD3 风格（圆角色调、56dp 搜索栏、卡片设置页）
- 莫奈取色：Android 12+ 读取系统动态色，Android 8.1–11 从壁纸主色近似生成
- 首次启动可一键去系统设置设为默认桌面；长按应用打开「应用信息」

设置入口：搜索框右侧的齿轮。

## 安装

1. 从 [Releases](https://github.com/tfsggasd/LightHome/releases) 下载 `LightHome-*.apk`。
2. 安装后打开应用，点「设为默认桌面」，在系统设置中选择「轻桌面」。
3. 点搜索框右侧齿轮可调整桌面布局、图标包与外观。

版本 1.1 使用本地自签名密钥；仓库不包含签名密钥。自行构建时会生成新的本地密钥，因此自建版本无法直接覆盖官方发布版。

## 构建

需要：

- JDK 17（`javac`、`jar`、`keytool`）
- Android SDK Platform 33 的 `android.jar`
- `aapt2`、`zipalign`、`apksigner`
- `zip`，以及 `d8` 或 R8 的 jar

没有 Gradle 和 Android Studio 依赖。示例：

```bash
ANDROID_JAR=/path/to/android-33/android.jar \
R8_JAR=/path/to/r8-9.6.3.jar \
KEY_STORE_PASS=your-keystore-password \
./build.sh
```

也可以通过 `ANDROID_SDK` 指向 SDK 根目录，并让 `R8_JAR` 留空以使用 PATH 中的 `d8`。
首次构建若没有 `lighthome-release.jks`，会使用 `KEY_STORE_PASS` 生成一个本地签名密钥；后续更新请保留该文件。

产物：`build/LightHome-1.1.apk`

包名：`com.mini.lighthome`，minSdk 21，targetSdk 33。

## 许可证

本项目基于 [Apache License 2.0](LICENSE) 发布。
