# PodMark — Bölüm Zaman Damgaları, Sponsor Sayacı ve Kapak A/B Stüdyosu

PodMark (`com.northfield.podmark`), podcast yayıncıları ve YouTube içerik üreticileri için geliştirilmiş çevrimdışı öncelikli ticari bir Android prodüksiyon işaret konsoludur. Stüdyo panelinden, kilit ekranı bildiriminden veya Hızlı Ayarlar kutucuğundan milisaniye hassasiyetinde canlı bölüm/tekrar/B-roll işaretleri bırakın, 60 fps WPM prompter ile sponsor okumalarınızı zamanlayın, mobil/TV kapak güvenli alanlarını önizleyin ve temiz bölümler veya Podcasting 2.0 JSON dışa aktarın.

## Temel Özellikler
- **Canlı Dokunsal İşaret Paneli:** Anında YouTube `00:00` ve Markdown bölüm notu kopyalama/paylaşma özellikli tek dokunuşlu Bölüm, Tekrar, B-Roll, Sponsor, Klip Kancası ve Kesim işaretçileri.
- **Kilit Ekranı ve Hızlı Ayarlar Süper Gücü:** Ön plandaki medya tarzı İşaret Bildirimi ve Android Hızlı Ayarlar Kutucuğu, kayıt sırasında telefon kilidini açmadan işaret bırakmanızı sağlar.
- **Sponsor Okuma Prompteri:** Hedef süre dilimleri (`30s`, `45s`, `60s`, `90s`), canlı WPM hız ölçer ve yayın süresi uyumluluk kaydı.
- **Kapak Resmi ve Başlık A/B Atölyesi:** `50` karakter mobil / `70` karakter masaüstü kesilme kontrolleri ile sürüklenebilir süre rozeti ve TV taşma güvenli alan simülatörü.
- **PodMark Pro (Google Play Billing v8):** Gemini 2.5 Flash Kapak TO Analizi ve SEO Bölüm İyileştirme, Podcasting 2.0 JSON, DaVinci Resolve EDL/CSV, Sponsor Yayın Kanıtı PDF ve isteğe bağlı Google Credential Manager + kiracı kilitli Firestore eşitleme.

## Kaynaktan Derleme
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```
