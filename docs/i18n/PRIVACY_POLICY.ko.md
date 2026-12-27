# 개인정보 처리방침 — PodMark

**시행일:** 2026년 12월 27일  
**제공자:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**연락처:** maanindersinghsidhu@gmail.com  
**온라인 URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#pod-mark

## 1. 오프라인 퍼스트 로컬 저장소
PodMark는 Room(SQLite) 및 Android DataStore를 사용하여 쇼, 에피소드, 타임스탬프 큐 마커, 스폰서 원고, 썸네일 A/B 초안을 기기에 로컬로 저장합니다. 핵심 녹음 큐, 스폰서 프롬프터 타이밍 및 유튜브 챕터 포맷팅은 계정이나 광고 SDK 없이 100% 오프라인으로 작동합니다.

## 2. 선택적 Google 로그인 및 클라우드 동기화 (Pro)
**스튜디오**에서 멀티 기기 클라우드 백업을 활성화하기로 선택한 경우, PodMark는 Google 로그인이 포함된 Android Credential Manager와 테넌트 격리된 Firebase Authentication(`pod-mark-s92ul`)을 사용합니다. 동기화된 쇼, 에피소드, 큐, 스폰서 및 썸네일 레코드는 Cloud Firestore(`pod-mark`) 내의 개인 소유자 전용 경로에 저장되며 제3자나 광고주와 절대 공유되지 않습니다.

## 3. 선택적 AI 스튜디오 분석 (Pro)
**Gemini 2.5 Flash CTR 분석** 또는 **AI 다듬기**를 명시적으로 탭하면, 선택한 제목 초안, 큐 라벨 또는 썸네일 프레임이 요청된 분석 또는 다듬어진 챕터 제목을 반환하기 위한 목적으로만 Firebase AI Logic을 통해 Google Gemini API로 전송됩니다.

## 4. 구독 및 결제
선택적 Pro 구독(`podmark_pro_monthly`, `podmark_pro_yearly`, `podmark_pro_lifetime`)은 Google Play Billing을 통해서만 독점 처리됩니다. Northfield Software LTD는 결제 카드 정보를 수신하거나 저장하지 않습니다.

## 5. 데이터 삭제 및 지원
앱 내에서 로컬 에피소드와 큐를 언제든지 삭제하거나 안드로이드 설정에서 앱 저장소를 지울 수 있습니다. 클라우드 동기화된 Firestore 레코드 삭제를 요청하려면 계정 이메일과 함께 `maanindersinghsidhu@gmail.com`으로 이메일을 보내주세요.
