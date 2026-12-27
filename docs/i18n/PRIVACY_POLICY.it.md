# Informativa sulla Privacy — PodMark

**Data di entrata in vigore:** 27 dicembre 2026  
**Editore:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Contatto:** maanindersinghsidhu@gmail.com  
**URL online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#pod-mark

## 1. Archiviazione Locale Offline-First
PodMark salva i tuoi show, episodi, marcatori cue con timestamp, testi sponsor e bozze A/B delle miniature localmente sul tuo dispositivo tramite Room (SQLite) e Android DataStore. Le funzioni principali di registrazione cue, timer teleprompter sponsor e formattazione dei capitoli YouTube funzionano al 100% offline, senza alcun account richiesto e senza SDK pubblicitari.

## 2. Accesso Google & Sync Cloud Opzionale (Pro)
Se scegli di attivare il backup cloud multi-dispositivo nella sezione **Studio**, PodMark utilizza Android Credential Manager con Google Sign-In e Firebase Authentication isolato per tenant (`pod-mark-s92ul`). I dati sincronizzati di show, episodi, cue, sponsor e miniature vengono archiviati nel tuo percorso privato associato al proprietario su Cloud Firestore (`pod-mark`) e non vengono mai condivisi con terze parti o inserzionisti.

## 3. Analisi IA Studio Opzionale (Pro)
Quando tocchi esplicitamente **Analisi CTR Gemini 2.5 Flash** o **Rifinitura IA**, le bozze dei titoli, le etichette dei cue o i frame delle miniature selezionati vengono inviati tramite Firebase AI Logic all'API Gemini di Google esclusivamente per restituire l'analisi richiesta o i titoli dei capitoli perfezionati.

## 4. Abbonamenti e Pagamenti
Gli abbonamenti Pro opzionali (`podmark_pro_monthly`, `podmark_pro_yearly`, `podmark_pro_lifetime`) sono elaborati esclusivamente tramite Google Play Billing. Northfield Software LTD non riceve né memorizza mai i dati della tua carta di pagamento.

## 5. Cancellazione dei Dati e Supporto
Puoi eliminare episodi e cue locali all'interno dell'app in qualsiasi momento o cancellare i dati dell'app dalle Impostazioni di Android. Per richiedere l'eliminazione dei record sincronizzati su Firestore nel cloud, scrivi a `maanindersinghsidhu@gmail.com` indicando l'email del tuo account.
