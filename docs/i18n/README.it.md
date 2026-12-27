# PodMark — Timestamp Capitoli, Timer Sponsor & Studio A/B Miniature

PodMark (`com.northfield.podmark`) è una console cue commerciale offline-first per Android dedicata a podcaster e creator YouTube. Inserisci marcatori live precisi al millisecondo per capitoli, rifacimenti e B-roll dal pad in studio, dalla notifica su schermata di blocco o dal riquadro Impostazioni Rapide, gestisci il ritmo delle letture sponsor con un teleprompter WPM a 60 fps, verifica le zone sicure delle miniature su mobile/TV ed esporta capitoli puliti o JSON Podcasting 2.0.

## Funzionalità Principali
- **Cue Deck Live Tattile:** Marcatori in un tocco per Capitolo, Rifacimento, B-Roll, Sponsor, Clip Hook e Taglio, con copia/condivisione istantanea per YouTube `00:00` e note Markdown.
- **Superpotere Schermata di Blocco & Impostazioni Rapide:** La notifica cue in primo piano in stile media e il riquadro Impostazioni Rapide di Android permettono di segnare i cue senza sbloccare il telefono durante la registrazione.
- **Teleprompter per Letture Sponsor:** Slot di durata target (`30s`, `45s`, `60s`, `90s`), misuratore di ritmo WPM in tempo reale e registrazione della conformità in onda.
- **Banco A/B Miniature & Titoli:** Controlli di troncamento a `50` caratteri su mobile / `70` caratteri su desktop, oltre al simulatore trascinabile di zona sicura per badge durata e overscan TV.
- **PodMark Pro (Google Play Billing v8):** Analisi CTR miniature & rifinitura SEO capitoli con Gemini 2.5 Flash, JSON Podcasting 2.0, EDL/CSV DaVinci Resolve, PDF Prova di Messa in Onda per sponsor e sincronizzazione opzionale con Google Credential Manager + Firestore isolato per tenant.

## Compilazione da Sorgente
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
