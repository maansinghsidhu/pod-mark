# Política de Privacidad — PodMark

**Fecha de vigencia:** 27 de diciembre de 2026  
**Editor:** Northfield Software LTD (89 Queens Head Road, Birmingham, Reino Unido)  
**Contacto:** maanindersinghsidhu@gmail.com  
**URL en línea:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#pod-mark

## 1. Almacenamiento Local Offline-First
PodMark almacena tus programas, episodios, marcas de tiempo, guiones de patrocinadores y borradores de miniaturas localmente en tu dispositivo mediante Room (SQLite) y Android DataStore. Los cues de grabación, el teleprompter y el formato de capítulos para YouTube funcionan 100% offline sin necesidad de cuenta ni SDKs de publicidad.

## 2. Inicio de Sesión Opcional con Google y Sincronización en la Nube (Pro)
Si decides habilitar la copia de seguridad en la nube multidispositivo en **Estudio**, PodMark utiliza Android Credential Manager con Google Sign-In y autenticación de Firebase aislada por inquilino (`pod-mark-s92ul`). Tus registros de programas, episodios, cues, patrocinadores y miniaturas sincronizados se almacenan en tu ruta privada dentro de Cloud Firestore (`pod-mark`) y nunca se comparten con terceros ni anunciantes.

## 3. Crítica de Estudio AI Opcional (Pro)
Cuando tocas explícitamente **Crítica CTR Gemini 2.5 Flash** o **Pulido AI**, los títulos provisionales, etiquetas de cues o fotogramas seleccionados se envían a través de Firebase AI Logic a la API de Gemini de Google únicamente para devolver la crítica solicitada o los títulos de capítulos mejorados.

## 4. Suscripciones y Pagos
Las suscripciones Pro opcionales (`podmark_pro_monthly`, `podmark_pro_yearly`, `podmark_pro_lifetime`) son procesadas exclusivamente por Google Play Billing. Northfield Software LTD nunca recibe ni almacena los datos de tu tarjeta de pago.

## 5. Eliminación de Datos y Soporte
Puedes eliminar episodios y cues locales dentro de la aplicación en cualquier momento o borrar el almacenamiento de la app en la configuración de Android. Para solicitar la eliminación de registros sincronizados en la nube de Firestore, envía un correo a `maanindersinghsidhu@gmail.com` indicando el correo de tu cuenta.
