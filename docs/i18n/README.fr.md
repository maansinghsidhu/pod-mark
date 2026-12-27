# PodMark — Repères de chapitres, Minuteur sponsor & Studio miniatures A/B

PodMark (`com.northfield.podmark`) est une console de production audio hors ligne pour podcasteurs et créateurs YouTube. Marquez des repères en direct précis à la milliseconde depuis le pad studio, la notification de verrouillage ou les paramètres rapides ; cadencez vos lectures publicitaires avec un téléprompteur WPM à 60 fps, prévisualisez les zones sécurisées mobiles/TV et exportez des chapitres propres ou du JSON Podcasting 2.0.

## Fonctionnalités Clés
- **Console de repérage tactile en direct :** Boutons d'un toque pour Chapitre, À refaire, B-Roll, Sponsor, Accroche et Coupe avec copie instantanée YouTube `00:00` et Markdown.
- **Superpouvoir Écran de verrouillage & Paramètres rapides :** Notification multimédia de repérage et tuile d'accès rapide pour marquer sans déverrouiller votre téléphone.
- **Téléprompteur pour sponsors :** Créneaux de durée cibles (`30s`, `45s`, `60s`, `90s`), compteur de rythme WPM en direct et suivi de conformité du temps d'antenne.
- **Atelier de test A/B Miniatures & Titres :** Seuils de troncature mobile (`50` car.) / bureau (`70` car.) ainsi qu'un simulateur de zone sécurisée avec badge de durée et overscan TV.
- **PodMark Pro (Google Play Billing v8) :** Critique CTR des miniatures par Gemini 2.5 Flash, polissage des chapitres SEO, Podcasting 2.0 JSON, EDL/CSV DaVinci Resolve, PDF de preuve de diffusion et synchro cloud Firestore optionnelle.

## Compiler depuis le code source
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
