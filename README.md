# Enough · 知足

Android 8+ 的有限阅读器。每天一份简报，读完就停。无需注册应用账号，无广告，无自建后端，无第三方运行库。

## 0.3 · 每日简报

1. 从「关注 → 从精选订阅中选择」多选少数派、IT之家、Science、Ars Technica、Google 官方博客、Folo 或 Read You，再点「保存关注」。含自定义订阅最多 8 个。
2. 在「我的」保存阅读目标，例如“优先关注 Android 开发工具和隐私变化”。进入「简报助手」按需启用 AI 和自动整理，两者独立，默认都关闭。
3. 在「今日」生成简报。多条未读时可以展开速览，事件卡片保留原文和合并报道入口。已生成的简报不会被新设置覆盖。

本地模式轮流选取各源的内容，优先近期条目和标题匹配，按链接、规范化标题和近似标题合并，展示原文摘录。未识别日期或较早的内容也可能入选。相似度是启发式判断，可能漏合并或误合并。

**可选 AI** 使用自己的 OpenAI API Key，调用 GPT-4.1 mini，费用由用户承担。密钥经 Android Keystore 加密后保存在本机，调用时用于向 OpenAI 认证。每次生成最多请求一次，将阅读目标、最多 12 条候选的标题、日期和各最多 450 字符的摘录发给 OpenAI。勿输入敏感目标或私人订阅。模型按目标排序、合并多语言报道并给出中文摘要，可能出错，请核对原文。网络、额度或输出校验失败时回退本地。可在助手页停用并移除密钥。

**自动整理** 通过 Android JobScheduler 在有网络时约每小时检查本地日期，07:00 后每天尝试一次，重启后保留任务。系统省电或强制停止可能延迟或阻止运行。不会发通知。无结果可手动重试。开启两项功能后后台也会产生 API 费用。

## 试用

首次启动选择「用示例订阅开始」，或打开「自己选择订阅」，先保留两个示例 GitHub Releases 订阅，关注词留空，保存并生成简报。可替换成自己的 HTTPS RSS 或 Atom 地址。GitHub 项目使用 https://github.com/OWNER/REPO/releases.atom 格式。

每天首次生成非空简报后锁定当天内容。点击「读完」移除卡片，全部读完后不再补位。只打开原文不会标记已读。已读记录、订阅和简报保存在应用本地，清除应用数据可删除。订阅服务器可看到请求，打开原文会调用外部浏览器。勿填含密钥的地址。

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


模型响应测试仅在开发机使用 org.json，无需真实密钥。将 Maven Central 的 org.json:json:20240303 放到 build/json.jar 后运行

```sh
javac -encoding UTF-8 -cp build/json.jar -d build/test src/Digest.java src/Agent.java tests/AgentTest.java
java -ea -cp build/test:build/json.jar io.github.charleshwang497.enough.AgentTest
```
