# PodMark — Kapitel-Zeitmarken, Sponsor-Timer & Thumbnail-A/B-Studio

PodMark (`com.northfield.podmark`) ist eine kommerzielle, offline-fähige Android-Produktions-Cue-Konsole für Podcaster und YouTube-Creator. Setze millisekundengenaue Live-Marken für Kapitel, Retakes und B-Roll über das Studio-Pad, die Sperrbildschirm-Benachrichtigung oder die Schnelleinstellungen-Kachel, halte Sponsor-Texte mit einem 60-fps-WPM-Teleprompter im Timing, prüfe Mobil-/TV-Thumbnail-Safe-Zones und exportiere saubere Kapitel oder Podcasting 2.0 JSON.

## Hauptfunktionen
- **Taktiles Live-Cue-Deck:** Ein-Tipp-Marker für Kapitel, Retake, B-Roll, Sponsor, Clip-Hook und Schnitt mit sofortigem Kopieren/Teilen als YouTube-`00:00`-Block oder Markdown-Shownotes.
- **Sperrbildschirm- & Schnelleinstellungen-Superkraft:** Vordergrund-Cue-Benachrichtigung im Medien-Stil und Android-Schnelleinstellungen-Kachel zum Setzen von Marken ohne Entsperren während der Aufnahme.
- **Sponsor-Teleprompter:** Ziel-Zeitfenster (`30s`, `45s`, `60s`, `90s`), Live-WPM-Tempomesser und Protokollierung der Sendezeit-Compliance.
- **Thumbnail- & Titel-A/B-Studio:** Zeichenprüfung (`50` Zeichen Mobil / `70` Zeichen Desktop) sowie ziehbarer Simulator für Dauer-Badge und TV-Overscan-Safe-Zones.
- **PodMark Pro (Google Play Billing v8):** Gemini 2.5 Flash Thumbnail-CTR-Analyse & SEO-Kapitel-Feinschliff, Podcasting 2.0 JSON, DaVinci Resolve EDL/CSV, Sponsor-Nachweis-PDF sowie optionaler Google Credential Manager + mandantengetrennter Firestore-Sync.

## Aus dem Quellcode bauen
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
