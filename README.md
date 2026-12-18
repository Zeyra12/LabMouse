# LabMouse — Laboratuvar Deney Hayvanları Takip ve Yönetim Sistemi
 Deney farelerine ait kayıtları, ilaç bilgilerini, deney protokollerini ve uygulama planlarını tek bir mobil arayüzde toplayarak araştırmacı ve laboratuvar personelinin takip süreçlerini kolaylaştırır

## Öne Çıkan Özellikler
* **Rol Tabanlı Giriş ve Yönetici Paneli:** Kullanıcı girişi, hesap yönetimi ve yetkiye uygun erişim akışı[cite: 9, 10, 13].
* **Kayıt Yönetimi (CRUD):** Benzersiz kimlik, deney grubu ve ağırlık (g) ile fare kayıtları; ad, açıklama ve ölçü birimi ile ilaç kayıtları[cite: 11, 13].
* **Protokol ve Uygulama Planları:** Fare, ilaç ve protokolü tarih, saat ve doz bilgisiyle eşleştirme; durum takibi ve işlem geçmişi[cite: 11, 13].
* **Bildirim ve Hatırlatmalar:** Planlanan uygulamalar için Android bildirim altyapısı[cite: 12, 13].
* **Yerel Veri Saklama:** Room (SQLite) Entity/DAO yapısı ile cihazda kalıcı kayıt ve form/benzersizlik doğrulamaları[cite: 12, 13].

## Kullanılan Teknolojiler
* **Dil ve Ortam:** Kotlin, Android Studio, Gradle[cite: 12]
* **Arayüz:** Jetpack Compose, Material 3[cite: 12]
* **Veri ve Eşzamansızlık:** Room (SQLite), Kotlin Coroutines, Flow[cite: 12, 13]
* **Sistem Özelliği:** Android Bildirim Altyapısı[cite: 12]

## Not
Uygulama bir kayıt ve takip aracıdır; deney protokolü veya ilaç dozu belirleyen karar destek sistemi değildir[cite: 9].



## Teslim İçeriği
* **Kaynak Kod:** `LabMouse_KaynakKod` klasörü[cite: 7]
* **APK:** İhtiyaç halinde **Releases** bölümünde paylaşılır

