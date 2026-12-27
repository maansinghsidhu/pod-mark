# PodMark — Design Identity (`docs/DESIGN_IDENTITY.md`)

## 1. Visual Archetype & Navigation Paradigm
- **Brand:** **PodMark** (`com.northfield.podmark`) — Broadcast Studio Cue-Console & Tactile Stream Deck
- **UX Navigation Paradigm:** **Real-Time Timeline & Cue Console**
  - A live studio cue-console header anchors the top of the viewport (`statusBarsPadding()` aware), displaying the active episode, pulsing tally indicator (`REC` / `PAUSED` / `STANDBY`), high-contrast tabular timecode (`00:00:00.0` in `JetBrains Mono` with `fontFeatureSettings = "tnum"`), and quick sync/tier status.
  - A 4-destination hardware console rail anchors navigation:
    1. **Cue Deck** — 2x3 Tactile Stream-Deck cue matrix (Chapter, Retake, B-Roll, Sponsor, Clip Hook, Cut) + live chronological cue timeline, quick inline rename, undo/delete, 1-tap YouTube `00:00` / Markdown copy & share, and Pro exports (Podcasting 2.0 JSON Chapters, DaVinci Resolve EDL/CSV, Sponsor Proof-of-Air PDF).
    2. **Sponsor** — 60fps Sponsor-Read teleprompter & WPM countdown timer with real-time over/under pace meter, target slot presets (`30s` / `45s` / `60s` / `90s`), target WPM control (`120–180`), and recurring sponsor script vault (Pro).
    3. **Thumb A/B** — YouTube mobile-feed & TV safe-zone thumbnail + title truncation workbench (`50`-char mobile / `70`-char desktop threshold), Photo Picker A/B slot upload, interactive drag-scrub duration timestamp badge (`00:15`–`02:30:00`) overlap & safe-zone `Canvas` simulator, and **Gemini 2.5 Flash Thumbnail CTR Critique & Chapter Polish** (Pro).
    4. **Studio** — Shows & Episodes archive, episode pacing analytics (Pro), optional Google Credential Manager sign-in & tenant-scoped Firestore sync (Pro), Material You dynamic color toggle, Google Play Billing v8 upgrade/restore sheet, and Debug/Test Pro Preview switch.

## 2. Verified Light & Dark Color System (`>= 4.5:1` WCAG Contrast)
- **Brand Tokens:**
  - Light Surface: `#F8F9FC` · Dark Surface: `#111318`
  - Primary Tally Accent: `#FF4D4F` (Dark `primary` with `#111318` ink = `5.64:1`; Light `primary` uses `#B71C1C` with `#FFFFFF` ink = `6.73:1` and `#F8F9FC` text contrast = `6.40:1`, while `#FF4D4F` serves as the illuminated tally LED / Stream-Deck bezel highlight)
  - Secondary Cue Indigo: `#5B6CFF` (Light `secondary` uses `#3949AB` with `#FFFFFF` ink = `6.9:1`; Dark `secondary` uses `#7B89FF` with `#111318` ink = `5.9:1`)
  - Tertiary Broadcast Emerald: Light `#15803D` (`#FFFFFF` ink = `5.1:1`) · Dark `#34D399` (`#06281A` ink = `9.4:1`)
  - Surface Elevations (Light): `#F8F9FC` -> `#F1F3F8` -> `#E9ECF4` -> `#DFE4EE`
  - Surface Elevations (Dark): `#111318` -> `#181B22` -> `#1F232C` -> `#282D38`
- **Material You Dynamic Color:** Off by default so PodMark's Broadcast Studio Cue-Console identity is unmistakable out of the box; user-toggleable in **Studio** settings.

## 3. Typography & Tabular Numerals
- **Display (`display*`, `headline*`):** `Syne` (SemiBold / Bold) for studio headers and cue console titles.
- **Body & Controls (`title*`, `body*`, `label*`):** `Plus Jakarta Sans` (Regular / Medium / SemiBold / Bold).
- **Timecodes & Numeric Telemetry:** `JetBrains Mono` with `fontFeatureSettings = "tnum"` on every timer, cue timestamp, WPM gauge, character counter, and price readout so digits never jitter at 60fps.
- **150% Font Scale Resilience:** All cue buttons, chip rows, bottom navigation labels, and split-pane telemetry cards wrap or scroll vertically cleanly up to `fontScale = 1.5f` with minimum `48.dp` touch targets.

## 4. Signature Interactive Compose `Canvas` Engines & Haptics
1. **Tactile Stream-Deck Cue Matrix & Live Timeline Waveform (`CueDeckCanvas`):**
   - Renders beveled studio cue pads with subtle LED keylines, press-depth spring animation, `HapticFeedbackType.LongPress` / `TextHandleMove` feedback, and a live 60fps scrolling beat/marker ribbon showing stamped cues color-coded by cue type.
2. **Drag-Scrub YouTube Safe-Zone & Timestamp-Pill Overlap Simulator (`ThumbnailSafeZoneCanvas`):**
   - Interactive Compose `Canvas` where creators drag horizontally across a simulated YouTube mobile-feed / TV-overscan 16:9 frame to preview how the bottom-right duration pill (`12:45`, `1:18:04`), TV 5% overscan safe frame, and mobile feed edge crops interact with thumbnail focal zones and text overlays, flagging collision risk in real time.

## 5. Native Android Superpowers
1. **Foreground Media-Style Lock-Screen Notification (`RecordingCueService`):**
   - Runs as a user-initiated `mediaPlayback` / `specialUse` foreground notification (`POST_NOTIFICATIONS` requested gracefully on cue start; never blocks offline usage if denied) with live elapsed session readout and lock-screen action buttons (`+ Chapter`, `Retake`, `Pause/Resume`) so creators mark cues hands-free without unlocking their phone mid-recording.
2. **Quick Settings Tile (`PodMarkTileService`):**
   - Drops a timestamp cue straight from the Android Quick Settings shade (or starts a live session if idle).
3. **Jetpack Glance Home Screen Widget (`PodMarkGlanceWidget`) & App Shortcuts (`shortcuts.xml`):**
   - Live home screen widget showing active episode, cue count, and last timecode, plus long-press shortcuts for **Cue Deck** and **Sponsor Timer**.
