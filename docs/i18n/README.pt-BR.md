# PodMark — Painel de Cues, Timer de Patrocinador & Thumbnail A/B Studio

O PodMark (`com.northfield.podmark`) é um console de produção de áudio voltado para podcasters e criadores do YouTube. Marque cues ao vivo com precisão de milissegundos pelo painel, notificação na tela de bloqueio ou bloco de configurações rápidas; controle leituras de patrocinadores com um teleprompter WPM a 60 fps, pré-visualize zonas seguras de thumbnail para mobile/TV e exporte capítulos limpos ou JSON do Podcasting 2.0.

## Principais Funcionalidades
- **Painel de Cues Táteis ao Vivo:** Marcadores de um toque para Capítulo, Regravação, B-Roll, Patrocinador, Gancho e Corte com cópia instantânea para YouTube `00:00` e Markdown.
- **Superpoder de Tela de Bloqueio e Configurações Rápidas:** Notificação de mídia para controle de cues e Atalho Rápido para marcar sem desbloquear o celular durante a gravação.
- **Teleprompter para Patrocinadores:** Slots de duração alvo (`30s`, `45s`, `60s`, `90s`), medidor de ritmo WPM ao vivo e registro de conformidade de tempo de veiculação.
- **Ambiente de Teste A/B de Thumbnails & Títulos:** Limites de corte para mobile (`50` car.) / desktop (`70` car.) mais simulador de zonas seguras com selo de duração e overscan de TV.
- **PodMark Pro (Google Play Billing v8):** Crítica de CTR em thumbnails com Gemini 2.5 Flash, aprimoramento de capítulos SEO, Podcasting 2.0 JSON, EDL/CSV para DaVinci Resolve, PDF de comprovação para patrocinadores e sincronização opcional no Firestore via Google Sign-In.

## Compilar a Partir do Código Fonte
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
