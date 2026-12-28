# PodMark — Consola de Cues de Capítulos, Timer de Sponsor y Miniaturas A/B

PodMark (`com.northfield.podmark`) es una consola de producción de audio offline para podcasters y creadores de YouTube. Marca cues en vivo con precisión de milisegundos desde el panel, notificación en pantalla de bloqueo o ajuste rápido; controla tus lecturas de sponsors con un teleprompter WPM a 60 fps, previsualiza zonas seguras para miniaturas en móvil/TV y exporta capítulos limpios o JSON de Podcasting 2.0.

## Características Principales
- **Panel de Cues Táctil en Vivo:** Botones de un toque para Capítulo, Repetición, B-Roll, Patrocinador, Gancho y Corte con copiado instantáneo a YouTube `00:00` y Markdown.
- **Superpoder de Pantalla de Bloqueo y Ajustes Rápidos:** Notificación multimedia de control de cues y mosaico de ajustes rápidos para marcar sin desbloquear tu teléfono durante la grabación.
- **Teleprompter para Patrocinadores:** Espacios de duración objetivo (`30s`, `45s`, `60s`, `90s`), medidor de ritmo WPM en vivo y registro de cumplimiento de tiempo en antena.
- **Banco de Pruebas A/B de Miniaturas y Títulos:** Límites de truncamiento móvil (`50` car.) / escritorio (`70` car.) además de simulador de zonas seguras con insignia de duración y overscan de TV.
- **PodMark Pro (Google Play Billing v8):** Crítica de CTR en miniaturas con Gemini 2.5 Flash, pulido de capítulos SEO, Podcasting 2.0 JSON, EDL/CSV para DaVinci Resolve, PDF de comprobante para patrocinadores y sincronización opcional en Firestore con inicio de sesión de Google.

## Compilar desde el código fuente
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
