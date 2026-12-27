# PodMark — Chapter Timestamps, Sponsor Timer & Thumbnail A/B Studio

PodMark (`com.northfield.podmark`) is a commercial offline-first Android production cue console for podcasters and YouTube creators. Stamp millisecond-accurate live chapter/retake/B-roll cues from the studio pad, lock-screen notification, or Quick Settings tile, pace sponsor reads with a 60fps WPM teleprompter, preview mobile/TV thumbnail safe zones, and export clean chapters or Podcasting 2.0 JSON.

## Key Capabilities
- **Live Tactile Cue Deck:** One-tap Chapter, Retake, B-Roll, Sponsor, Clip Hook, and Cut markers with instant YouTube `00:00` and Markdown show-note copy/share.
- **Lock-Screen & Quick Settings Superpower:** Foreground Media-Style Cue Notification and Android Quick Settings Tile drop cues without unlocking your phone mid-recording.
- **Sponsor-Read Teleprompter:** Target duration slots (`30s`, `45s`, `60s`, `90s`), live WPM pace meter, and air-time compliance logging.
- **Thumbnail & Title A/B Workbench:** `50`-char mobile / `70`-char desktop truncation checks plus drag-scrub duration badge & TV overscan safe-zone simulator.
- **PodMark Pro (Google Play Billing v8):** Gemini 2.5 Flash Thumbnail CTR Critique & SEO Chapter Polish, Podcasting 2.0 JSON, DaVinci Resolve EDL/CSV, Sponsor Proof-of-Air PDF, and optional Google Credential Manager + tenant-locked Firestore sync.

## Build From Source
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
