# Política de Privacidade — PodMark

**Data de Vigência:** 27 de dezembro de 2026  
**Editora:** Northfield Software LTD (89 Queens Head Road, Birmingham, Reino Unido)  
**Contato:** maanindersinghsidhu@gmail.com  
**URL Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#pod-mark

## 1. Armazenamento Local Offline-First
O PodMark armazena seus programas, episódios, carimbos de tempo (cues), roteiros de patrocinadores e rascunhos de miniaturas localmente no seu dispositivo usando Room (SQLite) e Android DataStore. Os cues de gravação, o teleprompter e a formatação de capítulos para o YouTube funcionam 100% offline, sem necessidade de conta e sem SDKs de anúncios.

## 2. Google Sign-In Opcional & Sincronização em Nuvem (Pro)
Se você optar por ativar o backup em nuvem multidispositivo em **Estúdio**, o PodMark usa o Android Credential Manager com Google Sign-In e autenticação do Firebase isolada por locatário (`pod-mark-s92ul`). Seus registros sincronizados de programas, episódios, cues, patrocinadores e miniaturas são armazenados no seu caminho privado dentro do Cloud Firestore (`pod-mark`) e nunca são compartilhados com terceiros ou anunciantes.

## 3. Crítica Opcional por IA no Estúdio (Pro)
Quando você toca explicitamente em **Crítica de CTR Gemini 2.5 Flash** ou **Ajuste por IA**, os títulos de rascunho selecionados, rótulos de cues ou quadros de miniaturas são enviados via Firebase AI Logic para a API Gemini do Google exclusivamente para retornar a crítica solicitada ou os títulos de capítulos aprimorados.

## 4. Assinaturas & Pagamentos
Assinaturas Pro opcionais (`podmark_pro_monthly`, `podmark_pro_yearly`, `podmark_pro_lifetime`) são processadas exclusivamente pelo Google Play Billing. A Northfield Software LTD nunca recebe ou armazena os dados do seu cartão de pagamento.

## 5. Exclusão de Dados & Suporte
Você pode excluir episódios e cues locais dentro do aplicativo a quais quer momento ou limpar o armazenamento do app nas Configurações do Android. Para solicitar a exclusão de registros sincronizados na nuvem no Firestore, envie um e-mail para `maanindersinghsidhu@gmail.com` com o e-mail da sua conta.
