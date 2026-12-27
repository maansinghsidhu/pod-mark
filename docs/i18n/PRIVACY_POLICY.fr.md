# Politique de confidentialité — PodMark

**Date d'entrée en vigueur :** 27 décembre 2026  
**Éditeur :** Northfield Software LTD (89 Queens Head Road, Birmingham, Royaume-Uni)  
**Contact :** maanindersinghsidhu@gmail.com  
**URL en ligne :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#pod-mark

## 1. Stockage local hors ligne par défaut
PodMark stocke vos émissions, épisodes, repères temporels, scripts de sponsors et brouillons de miniatures localement sur votre appareil via Room (SQLite) et Android DataStore. Les repères d'enregistrement, le téléprompteur sponsor et le formatage des chapitres YouTube fonctionnent à 100 % hors ligne, sans compte requis ni SDK publicitaire.

## 2. Connexion Google optionnelle & Synchronisation cloud (Pro)
Si vous choisissez d'activer la sauvegarde cloud multi-appareil dans **Studio**, PodMark utilise Android Credential Manager avec Google Sign-In et une authentification Firebase isolée (`pod-mark-s92ul`). Vos émissions, épisodes, repères, scripts et miniatures synchronisés sont stockés dans votre dossier privé sur Cloud Firestore (`pod-mark`) et ne sont jamais partagés avec des tiers ou des publicitaires.

## 3. Critique IA optionnelle du Studio (Pro)
Lorsque vous appuyez explicitement sur **Critique CTR Gemini 2.5 Flash** ou **Amélioration IA**, les titres de brouillon, libellés de repères ou images sélectionnés sont envoyés via Firebase AI Logic à l'API Gemini de Google uniquement pour vous renvoyer la critique demandée ou les titres de chapitres améliorés.

## 4. Abonnements & Paiements
Les abonnements Pro optionnels (`podmark_pro_monthly`, `podmark_pro_yearly`, `podmark_pro_lifetime`) sont traités exclusivement par Google Play Billing. Northfield Software LTD ne reçoit ni ne stocke jamais les détails de votre carte bancaire.

## 5. Suppression des données & Support
Vous pouvez supprimer les épisodes et repères locaux dans l'application à tout moment ou effacer les données de l'application dans les paramètres Android. Pour demander la suppression des enregistrements Firestore synchronisés dans le cloud, envoyez un e-mail à `maanindersinghsidhu@gmail.com` avec l'adresse e-mail de votre compte.
