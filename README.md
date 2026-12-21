# Enough · 知足

Android 8+ 的有限阅读器。每天一份简报，读完就停。无账号、无广告、无后端、无第三方运行库。

## 试用

打开「设置关注」，先保留两个示例 GitHub Releases 订阅，关注词留空，保存并生成简报。可替换成自己的 HTTPS RSS 或 Atom 地址。GitHub 项目使用 https://github.com/OWNER/REPO/releases.atom 格式。

每天首次生成非空简报后锁定当天内容。点击「读完这条」移除卡片，全部读完后不再补位。只打开原文不会标记已读。已读记录、订阅和简报保存在应用本地，清除应用数据可删除。订阅服务器可看到请求，打开原文会调用外部浏览器。勿填含密钥的地址。

## 构建和测试

macOS / Linux，JDK 17、zip、Android SDK Platform 34 与 Build Tools 34.0.0。设置 ANDROID_HOME 指向 SDK，然后在仓库根目录运行

```sh
bash build.sh
javac -encoding UTF-8 -d build/test src/Digest.java tests/Test.java
java -ea -cp build/test io.github.charleshwang497.enough.Test
adb install -r build/Enough.apk
```

build/debug.jks 为本地生成的测试签名，仅供试用。不同签名不能覆盖安装。详见[产品方案与路线图](PLAN.md)。

MIT License
