# PodMark (`pod-mark`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #59 of 150 (Wave 2 · Position #29/30)
- **Package ID:** `com.northfield.podmark`
- **Google Play Title (`<= 30` chars):** `PodMark: Chapter Timestamps`
- **Cluster & Pillar:** `C5` — Filmmaking, Writing, Miniature Painting, Tabletop & Visual Art Studios (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `pod-mark-s92ul`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `pod-mark`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#pod-mark`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Live recording cue-marker pad, sponsor-read timer, chapter exporter & thumbnail A/B workbench.
- **Competitor Gap Verified:** Creators currently rely on bloated desktop hosting dashboards (Buzzsprout, Descript) or browser-based AI transcript scrapers that misplace chapter timestamps and charge recurring credits just to format clean `00:00` YouTube chapter blocks and manage live mid-roll sponsor-read pacing.
- **Primary ASO Keyword:** `youtube chapter timestamp maker`
- **Secondary ASO Keywords:** `podcast timestamp marker offline`, `sponsor read timer youtuber`, `youtube title thumbnail tester`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Real-Time Timeline & Cue Console**
- **Design Archetype:** Broadcast Studio Cue-Console & Tactile Stream Deck
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F8F9FC` · Dark Surface: `#111318`
  - Primary Accent: `#FF4D4F` · Secondary Accent: `#5B6CFF`
- **Typography Pairing:** Syne (Display) + Plus Jakarta Sans (Body) + JetBrains Mono (Elapsed Timecodes) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Tactile Stream-Deck style live timestamp matrix + drag-scrub YouTube mobile-feed thumbnail safe-zone & timestamp-pill overlap simulator
- **Native Android Superpower:** Foreground Media-Style Lock-Screen Notification & Quick Settings Tile to drop chapter/retake timestamps without unlocking the phone mid-recording
- **Permissions Policy:** `android.permission.POST_NOTIFICATIONS`

## 3. Core Pure-Kotlin Domain Engine
Offline recording session clock with millisecond-accurate elapsed cue stamping, YouTube/Podcasting 2.0 `00:00` & JSON-chapters formatter, 60fps sponsor-read word-count pacing timer, and safe-zone YouTube mobile/TV thumbnail crop & title-truncation simulator (50/70-char limits).

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline live Timestamp Marker pad with one-tap chapter, retake, and B-roll cues (zero login)
- Built-in Sponsor-Read teleprompter & countdown timer with WPM over/under pace bar
- YouTube Title length & Thumbnail mobile-feed A/B preview card (checks truncation & timestamp badge overlap)
- Instant 1-tap copy/share of formatted YouTube `00:00` chapters and Markdown show notes

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`podmark_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`podmark_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`podmark_pro_lifetime`): `$54.99`
- **Pro Features:**
- Gemini 2.5 Flash Thumbnail A/B Contrast Critique & SEO Chapter Title Refiner
- Multi-show cloud backup & co-host shared cue-sheet sync via Google Sign-In & Firestore
- Podcasting 2.0 JSON Chapters, DaVinci Resolve EDL/CSV marker, and sponsor-compliance PDF proof-of-air export
- Episode pacing analytics, recurring sponsor script library, and A/B thumbnail archive matrix
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash Thumbnail CTR Critique & Chapter Polish: evaluates two A/B thumbnail images (via Android Photo Picker) + title drafts for mobile legibility, visual hierarchy, and hook clarity, and refines rough live cue labels into SEO-ready chapter titles.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`shows`, `episodes`, `timestamp_markers`, `sponsor_reads`, `ab_tests`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `android-qa-testing`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-podmark-live-cue-stamp.yaml`
- `.maestro/02-podmark-sponsor-countdown.yaml`
- `.maestro/03-podmark-thumbnail-ab-preview.yaml`
