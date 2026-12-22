# Enough · 知足

Android 8+ 的有限阅读器。每天一份简报，读完就停。无需注册应用账号，无广告，无自建后端，无第三方运行库。

## 0.10 · 小知的阅读记忆

- 在卡片上点「多看这类」「少看这类」，再点一次可撤回。读完是弱信号，主动反馈优先。每篇只计一次。下次整理按标题推断的主题、来源、日期、手动关键词、报道重合和可选模型的重要性判断排序。手动屏蔽规则优先。
- 在「我的 → 阅读记忆与来源检查」查看、暂停或清空学习记录。默认开启，偏好日志只在手机保存，包含条目及来源标识、粗粒度主题、反馈和日期。最多 120 条，满 60 天降权，满 180 天不参与计算。清空偏好不会清空已读记录和手动规则。可对小知说“你记住了什么”。
- 每次整理对比来源前 20 条有效记录，双方至少各 5 篇且较小样本至少 75% 重合时展示最高重合的一对。优先建议暂停偏好较低的来源，分数相同时参考样本数量。仅在用户点按后暂停，可撤销或恢复。仅用标题和链接估算，不能证明两个站点完全重复。
- 所有参与检查的来源成功读取且没有达到本地推荐阈值的候选时，显示“今天可以不用阅读”。可重新检查以查看低优先级内容。来源失效、未标日期、关键词未匹配、模型误判等都会影响结果，简报不保证完整覆盖。

## 0.9 · 小知

点底栏中央的海鸟进入「小知」。对话属于当前应用会话，切换栏目后可继续，点「新对话」清空；离开时尚未完成的请求可能需要重发。无需模型密钥即可执行常用指令。自由问答需要在「我的 → 小知与自动整理」配置模型。

| 你可以说 | 小知的操作 |
| --- | --- |
| 帮我找机器人资讯 | 联网找源并显示核验结果，点选后订阅 |
| 订阅少数派 | 匹配精选来源并请你确认 |
| 我的订阅、暂停少数派、恢复少数派 | 列出匹配来源，点按后执行 |
| 今天还有什么 | 在本机列出今天的未读标题 |
| 每天三条，两分钟 | 提出偏好草案，点「应用阅读偏好」后生效 |

「我的 → 订阅管理」支持按名称或域名搜索，预览、订阅、暂停、恢复、移除即时保存。暂停保留订阅名额并跳过后续采集，已生成的简报保持不变。移除后可在当前页面撤销。阅读偏好单独保存，订阅不会改写全局主题与预算。

## 应用内阅读

点标题或「阅读原文」会在 Android 系统 WebView 中显示源站网页。网页可运行 JavaScript、使用本地存储和第一方 Cookie，源站能看到访问请求。阅读器禁用文件及内容 URI 访问、混合内容和第三方 Cookie。返回键回退网页历史，点「关闭」回到应用。需登录、付费或限制内嵌访问的文章仍受原网站规则限制。更新下载和项目链接仍用外部浏览器。

偏好页支持多选兴趣标签，来源按推荐、已订阅和全部切换。推荐抽屉可预览样例并一键订阅。预算可拖动、点加减或直接输入。简报助手可切换每日整理。标记读完和移除来源后 6 秒内可在当前页面撤销，订阅操作自动保存。

## 晨光与潮汐

「我的 → 系统设置 → 外观」可选择跟随系统、晨光与潮汐或深夜月相。默认跟随系统。首页显示剩余事件数和阅读进度。点事件下的「查看依据」展开原文清单，点「查看推荐来源」打开订阅抽屉。阅读偏好可以拖动刻度或直接填写数字。

底部切换和弹层使用原生动画，系统停用动画时直接切换。海景由 Canvas 绘制，没有持续运行的动画循环。读完后的可选反馈只保留在手机中，选择少读会进入偏好设置，修改后需保存。

## 0.6 · 让助手联网找源

打开「小知」，发送“我想关注 Android 和机器人，每天三条”。无需提供 RSS 地址或模型密钥。默认在本机提取主题。开启模型后，也会用现有服务生成规则草案。每次输入最多搜索两个主题，发送前请确认不含私人信息。

应用将主题发送至 Feedly 订阅目录和 Google 新闻，直接连接候选网站检查内容。即使不开启付费模型，搜索也需要联网。应用只接受公开 HTTPS 地址，检查最多三次跳转，读取不超过 2 MB。仅保留可解析且含可打开的 HTTPS 文章链接、标题或正文命中主题（或来源名命中）的订阅。可识别的最新日期早于 180 天则跳过，无日期不代表内容新鲜。核验不等于事实核查。网络限制、目录覆盖、服务限流或超时会影响结果。

结果列出域名、文章样例、匹配依据和可用的更新日期。点「一键订阅」仅保存所选来源，保留已有订阅，总计最多 8 个。可继续订阅多个，或点「前往今日简报」。已有清单可以手动重新生成。没有合适结果时可缩短主题、重试或使用精选目录。

## 用一句话设置关注

1. 首次启动点「用一句话开始」，升级用户从「小知」进入。输入“关注 AI 和开源，每天五条，三分钟，屏蔽广告”。可以接着说“改成两条”。每轮沿用上次草案，不会自动保存。
2. 点「微调草案」，核对关键词、屏蔽词、条数和时间。已有用户保留原订阅。按需添加来源，回到「今日」。
3. 点「生成今日简报」。修改规则后可从简报底部手动重新生成。确认后会替换未读清单，保留已读记录，没有新结果时保留原简报。再次生成会重新计算本次预算。

默认本地解析支持“关注”“只看”“屏蔽”“清空屏蔽”“不限主题”和中文或阿拉伯数字的分钟数、条数。关注词是任一匹配的硬过滤，内容太少可留空。复杂表达建议启用模型。草案只在当前会话中保留。

## 添加信息源

- 「我的 → 订阅管理 → 推荐」可选少数派、IT之家、Science、Ars Technica、Google、Folo 和 Read You。
- 「添加网址」支持直达 HTTPS RSS/Atom、网站首页、GitHub 项目网址或 owner/repo。GitHub 项目读取 Releases，需已有发布记录。
- 示例可粘贴 https://wordpress.org/news/feed/ 。检测后预览最多三篇标题，点「加入列表」后立即保存。点击已有来源即可检查或移除。
- 首页仅识别包含标准 RSS/Atom link 标签的公开网页，发现新地址后需确认再访问。无声明、重定向、登录限制、拒绝访问、超出 2 MB 或非 UTF-8 时请改用直达源。不要添加含密钥或私人信息的地址。

## 模型与隐私

「我的 → 小知与自动整理」选择 [OpenAI GPT-4.1 mini](https://developers.openai.com/api/docs/models/gpt-4.1-mini)、[DeepSeek Flash](https://api-docs.deepseek.com/quick_start/pricing) 或 [通义千问 Qwen Plus](https://help.aliyun.com/zh/model-studio/compatibility-of-openai-with-dashscope)（北京，另需工作空间 ID）。也可以选择 MiniMax M4 [国内](https://platform.minimaxi.com/docs/api-reference/text-openai-api) 或 [国际](https://platform.minimax.io/docs/api-reference/text-openai-api)，请选择与密钥匹配的区域。输入对应 API Key，测试成功后确认启用。仅保留一个活跃配置，切换需重新输入密钥。旧版 OpenAI 配置默认沿用。

密钥通过 Android Keystore 加密保存在手机上。测试连接、发送对话和生成简报都可能产生费用。模型对话发送本轮输入、近期对话和当前规则，简报发送阅读目标及最多 12 条标题、日期与短摘录，交由所选服务排序、合并事件和摘要。请勿发送敏感内容。模型可能出错，请核对原文。可以停用并移除密钥。调用失败回退到本地规则或摘录。访问订阅、原文和版本检查时对应站点可见网络请求。

自动整理默认关闭，启用后每天 07:00 后由系统安排联网尝试，省电策略可能延迟。开启模型后自动整理也可能产生费用。

## 手机更新与个人设置

[下载 Enough.apk](https://github.com/charleshwang497/enough-android/releases/latest/download/Enough.apk) · Android 8.0 及以上。安装来自本仓库的 APK 前请确认来源，系统提示时只为下载使用的浏览器或文件管理器授权。旧版 0.1 用户首次需手动安装。

打开「我的 → 个人资料」编辑昵称与阅读目标。重看入门指南不会改动已有订阅。「关注」支持输入 GitHub 的 owner/repo 自动补全 Releases 订阅。

「我的 → 系统设置 → 检查更新」手动查询 GitHub 最新稳定版，无后台轮询。发现新版后点下载，从手机通知或下载目录打开 APK，再由 Android 确认覆盖安装。遇到签名冲突请先核对安装来源，卸载会清除本地数据。自行构建的版本使用独立签名，不能直接覆盖安装官方包。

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
javac -encoding UTF-8 -cp build/json.jar -d build/test src/Digest.java src/Agent.java src/PreferencesPlan.java src/Sources.java src/Discovery.java src/Zhi.java src/Reading.java tests/ReadingTest.java tests/ZhiTest.java tests/AgentTest.java tests/SetupTest.java tests/DiscoveryTest.java
java -ea -cp build/test:build/json.jar io.github.charleshwang497.enough.DiscoveryTest
java -ea -cp build/test:build/json.jar io.github.charleshwang497.enough.ReadingTest
java -ea -cp build/test:build/json.jar io.github.charleshwang497.enough.ZhiTest
java -ea -cp build/test:build/json.jar io.github.charleshwang497.enough.SetupTest
java -ea -cp build/test:build/json.jar io.github.charleshwang497.enough.AgentTest
```
