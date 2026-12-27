# Datenschutzerklärung — PodMark

**Gültig ab:** 27. Dezember 2026  
**Herausgeber:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontakt:** maanindersinghsidhu@gmail.com  
**Online-URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#pod-mark

## 1. Lokale Offline-First-Speicherung
PodMark speichert deine Shows, Episoden, Zeitmarken-Cues, Sponsor-Skripte und Thumbnail-A/B-Entwürfe lokal auf deinem Gerät mittels Room (SQLite) und Android DataStore. Die Kernfunktionen für Aufnahme-Cues, Sponsor-Teleprompter-Timing und YouTube-Kapitelformatierung funktionieren zu 100 % offline – ohne Konto-Zwang und ohne Werbe-SDKs.

## 2. Optionale Google-Anmeldung & Cloud-Sync (Pro)
Wenn du die geräteübergreifende Cloud-Sicherung im Bereich **Studio** aktivierst, nutzt PodMark den Android Credential Manager mit Google-Anmeldung und mandantengetrennter Firebase Authentication (`pod-mark-s92ul`). Deine synchronisierten Show-, Episoden-, Cue-, Sponsor- und Thumbnail-Datensätze werden unter deinem privaten, eigentümerbezogenen Pfad in Cloud Firestore (`pod-mark`) gespeichert und niemals an Dritte oder Werbetreibende weitergegeben.

## 3. Optionale KI-Studio-Analyse (Pro)
Wenn du ausdrücklich auf **Gemini 2.5 Flash CTR-Analyse** oder **KI-Feinschliff** tippst, werden die ausgewählten Titelentwürfe, Cue-Bezeichnungen oder Thumbnail-Frames über Firebase AI Logic ausschließlich zur Erstellung deiner angeforderten Analyse oder optimierten Kapiteltitel an Googles Gemini-API gesendet.

## 4. Abonnements & Zahlungen
Optionale Pro-Abonnements (`podmark_pro_monthly`, `podmark_pro_yearly`, `podmark_pro_lifetime`) werden ausschließlich über Google Play Billing abgewickelt. Northfield Software LTD erhält oder speichert zu keinem Zeitpunkt deine Zahlungskartendaten.

## 5. Datenlöschung & Support
Du kannst lokale Episoden und Cues jederzeit in der App löschen oder den App-Speicher in den Android-Einstellungen leeren. Um die Löschung cloud-synchronisierter Firestore-Daten zu beantragen, sende eine E-Mail mit deiner Konto-Adresse an `maanindersinghsidhu@gmail.com`.
