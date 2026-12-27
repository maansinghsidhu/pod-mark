# 隐私政策 — PodMark

**生效日期:** 2026年12月27日  
**发布者:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**联系邮箱:** maanindersinghsidhu@gmail.com  
**在线网址:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#pod-mark

## 1. 离线优先的本地存储
PodMark 使用 Room (SQLite) 和 Android DataStore 将您的节目、单集、时间戳 Cue 标记、赞助商文案和封面 A/B 草稿本地存储在您的设备上。核心录音 Cue、赞助商提词器计时和 YouTube 章节格式化功能 100% 离线运行，无需账号且不含任何广告 SDK。

## 2. 可选的 Google 登录与云端同步 (Pro)
如果您选择在**演播室**中启用多设备云备份，PodMark 将使用集成了 Google 登录的 Android Credential Manager 以及隔离租户的 Firebase Authentication (`pod-mark-s92ul`)。您同步的节目、单集、Cue、赞助商和封面记录均安全存储在 Cloud Firestore (`pod-mark`) 中您的专属所有者路径下，绝不会与任何第三方或广告商共享。

## 3. 可选的 AI 演播室评估 (Pro)
当您显式点击**Gemini 2.5 Flash CTR 评估**或**AI 润色**时，您所选的草稿标题、Cue 标签或封面画面将通过 Firebase AI Logic 发送至 Google Gemini API，仅用于返回您所请求的评估结果或润色后的章节标题。

## 4. 订阅与支付
可选的 Pro 订阅（`podmark_pro_monthly`、`podmark_pro_yearly`、`podmark_pro_lifetime`）均由 Google Play Billing 独家处理。Northfield Software LTD 从不接触或存储您的支付卡号信息。

## 5. 数据删除与支持
您随时可以在应用内删除本地单集和 Cue，或在 Android 设置中清除应用存储。如需请求删除云端同步的 Firestore 记录，请发送带有您的账号邮箱的邮件至 `maanindersinghsidhu@gmail.com`。
