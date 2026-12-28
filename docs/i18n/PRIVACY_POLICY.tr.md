# Gizlilik Politikası — PodMark

**Yürürlük Tarihi:** 27 Aralık 2026  
**Yayıncı:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**İletişim:** maanindersinghsidhu@gmail.com  
**Çevrimiçi URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#pod-mark

## 1. Çevrimdışı Öncelikli Yerel Depolama
PodMark; yayınlarınızı, bölümlerinizi, zaman damgası işaretçilerinizi, sponsor metinlerinizi ve kapak A/B taslaklarınızı Room (SQLite) ve Android DataStore kullanarak cihazınızda yerel olarak saklar. Temel kayıt işaretleri, sponsor prompter zamanlaması ve YouTube bölüm biçimlendirme özellikleri hesap gerektirmeden ve reklam SDK'sı olmadan %100 çevrimdışı çalışır.

## 2. İsteğe Bağlı Google Girişi ve Bulut Eşitleme (Pro)
**Stüdyo** bölümünde çoklu cihaz bulut yedeklemeyi etkinleştirmeyi seçerseniz, PodMark Google ile Giriş için Android Credential Manager ve kiracı bazlı yalıtılmış Firebase Authentication (`pod-mark-s92ul`) kullanır. Eşitlenen yayın, bölüm, işaret, sponsor ve kapak verileriniz Cloud Firestore (`pod-mark`) içinde size özel sahip kapsamlı yolunuzda saklanır ve asla üçüncü taraflarla veya reklamverenlerle paylaşılmaz.

## 3. İsteğe Bağlı YZ Stüdyo Analizi (Pro)
**Gemini 2.5 Flash TO Analizi** veya **YZ İyileştirme** seçeneğine açıkça dokunduğunuzda, seçilen taslak başlıklar, işaret etiketleri veya kapak kareleri yalnızca talep ettiğiniz analizi veya iyileştirilmiş bölüm başlıklarını döndürmek üzere Firebase AI Logic aracılığıyla Google'ın Gemini API'sine gönderilir.

## 4. Abonelikler ve Ödemeler
İsteğe bağlı Pro abonelikler (`podmark_pro_monthly`, `podmark_pro_yearly`, `podmark_pro_lifetime`) yalnızca Google Play Billing üzerinden işlenir. Northfield Software LTD ödeme kartı bilgilerinizi asla almaz veya saklamaz.

## 5. Veri Silme ve Destek
Yerel bölümleri ve işaretleri istediğiniz zaman uygulama içinden silebilir veya Android Ayarları'ndan uygulama depolamasını temizleyebilirsiniz. Bulutla eşitlenmiş Firestore kayıtlarının silinmesini talep etmek için hesap e-posta adresinizle birlikte `maanindersinghsidhu@gmail.com` adresine e-posta gönderin.
