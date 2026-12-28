# PodMark — 章节时间戳、赞助商计时器与封面 A/B 演播室

PodMark (`com.northfield.podmark`) 是一款专为播客创作者和 YouTube UP 主打造的商用离线优先 Android 制作 Cue 控台。您可以通过演播室面板、锁屏通知或快捷磁贴毫秒级精准打上实时章节/重录/B-Roll 垫片 Cue，用 60fps WPM 提词器掌控赞助商口播语速，预览移动端/电视封面安全视效区，并导出整洁的章节或 Podcasting 2.0 JSON。

## 核心功能
- **实时触觉 Cue 控台:** 一键毫秒级标记章节、重录、B-Roll、赞助商、精彩吸睛点及剪切点，支持 YouTube `00:00` 格式与 Markdown 节目笔记的一键复制/分享。
- **锁屏与快捷磁贴超能力:** 在录音中途无需解锁手机，直接通过媒体样式锁屏 Cue 通知或 Android 快捷磁贴添加标记。
- **赞助商口播提词器:** 支持目标时长档位（`30秒`、`45秒`、`60秒`、`90秒`）、实时 WPM 语速进度条以及播出时长合规记录。
- **封面与标题 A/B 测试工作台:** 移动端 50 字符 / 桌面端 70 字符截断检测，外加进度条时长角标及电视 5% 过扫描安全框模拟器。
- **PodMark 专业版 (Google Play Billing v8):** Gemini 2.5 Flash 封面 CTR 评估与 SEO 章节标题智能润色、Podcasting 2.0 JSON、达芬奇 EDL/CSV、赞助商播出证明 PDF，以及可选的 Google Credential Manager + 隔离 Firestore 同步。

## 从源码构建
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
