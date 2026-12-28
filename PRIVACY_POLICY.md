# Privacy Policy — PodMark

**Effective Date:** December 27, 2026  
**Publisher:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contact:** maanindersinghsidhu@gmail.com  
**Online URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#pod-mark

## 1. Offline-First Local Storage
PodMark stores your shows, episodes, timestamp cue markers, sponsor scripts, and thumbnail A/B drafts locally on your device using Room (SQLite) and Android DataStore. Core recording cues, sponsor teleprompter timing, and YouTube chapter formatting work 100% offline with zero account required and zero advertising SDKs.

## 2. Optional Google Sign-In & Cloud Sync (Pro)
If you choose to enable multi-device cloud backup in **Studio**, PodMark uses Android Credential Manager with Google Sign-In and tenant-isolated Firebase Authentication (`pod-mark-s92ul`). Your synced show, episode, cue, sponsor, and thumbnail records are stored in your private owner-scoped path inside Cloud Firestore (`pod-mark`) and are never shared with third parties or advertisers.

## 3. Optional AI Studio Critique (Pro)
When you explicitly tap **Gemini 2.5 Flash CTR Critique** or **AI Polish**, the selected draft titles, cue labels, or thumbnail frames are sent via Firebase AI Logic to Google's Gemini API solely to return your requested critique or refined chapter titles.

## 4. Subscriptions & Payments
Optional Pro subscriptions (`podmark_pro_monthly`, `podmark_pro_yearly`, `podmark_pro_lifetime`) are processed exclusively by Google Play Billing. Northfield Software LTD never receives or stores your payment card details.

## 5. Data Deletion & Support
You can delete local episodes and cues inside the app at any time or clear app storage in Android Settings. To request deletion of cloud-synced Firestore records, email `maanindersinghsidhu@gmail.com` with your account email.
