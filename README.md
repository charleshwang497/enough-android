# Enough · 知足

Android 8+ 的有限阅读器。每天一份简报，读完就停。无账号、无广告、无后端、无第三方运行库。

## 试用

首次启动选择「用示例订阅开始」，或打开「自己选择订阅」，先保留两个示例 GitHub Releases 订阅，关注词留空，保存并生成简报。可替换成自己的 HTTPS RSS 或 Atom 地址。GitHub 项目使用 https://github.com/OWNER/REPO/releases.atom 格式。

每天首次生成非空简报后锁定当天内容。点击「读完这条」移除卡片，全部读完后不再补位。只打开原文不会标记已读。已读记录、订阅和简报保存在应用本地，清除应用数据可删除。订阅服务器可看到请求，打开原文会调用外部浏览器。勿填含密钥的地址。

## 手机更新与个人设置

[下载 Enough.apk](https://github.com/charleshwang497/enough-android/releases/latest/download/Enough.apk) · Android 8.0 及以上。安装来自本仓库的 APK 前请确认来源，系统提示时只为下载使用的浏览器或文件管理器授权。旧版 0.1 用户首次需手动安装。

打开「我的」编辑昵称与阅读目标，保存后会在首页显示。重看入门指南不会改动已有订阅。「关注」支持输入 GitHub 的 owner/repo 自动补全 Releases 订阅。

「我的 → 检查更新」手动查询 GitHub 最新稳定版，无后台轮询。发现新版后点下载，从手机通知或下载目录打开 APK，再由 Android 确认覆盖安装。遇到签名冲突请先核对安装来源，卸载会清除本地数据。自行构建的版本使用独立签名，不能直接覆盖安装官方包。

发布者需沿用同一私钥、递增 versionCode 和 versionName，以 v主版本.次版本.修订号 标签发布稳定版并附加名为 Enough.apk 的文件。请单独安全备份签名文件，勿提交。当前早期预览版延续首个测试包签名。

## 构建和测试

macOS / Linux，JDK 17、zip、Android SDK Platform 34 与 Build Tools 34.0.0。设置 ANDROID_HOME 指向 SDK，然后在仓库根目录运行

```sh
bash build.sh
javac -encoding UTF-8 -d build/test src/Digest.java src/Version.java tests/Test.java
java -ea -cp build/test io.github.charleshwang497.enough.Test
adb install -r build/Enough.apk
```

build/debug.jks 为本地生成的测试签名，仅供试用。不同签名不能覆盖安装。详见[产品方案与路线图](PLAN.md)。

MIT License
