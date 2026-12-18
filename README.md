# LabMouse — Laboratuvar Deney Hayvanları Takip ve Yönetim Sistemi
 Deney farelerine ait kayıtları, ilaç bilgilerini, deney protokollerini ve uygulama planlarını tek bir mobil arayüzde toplayarak araştırmacı ve laboratuvar personelinin takip süreçlerini kolaylaştırır

## Öne Çıkan Özellikler
* **Rol Tabanlı Giriş ve Yönetici Paneli:** Kullanıcı girişi, hesap yönetimi ve yetkiye uygun erişim akışı
* **Kayıt Yönetimi (CRUD):** Benzersiz kimlik, deney grubu ve ağırlık (g) ile fare kayıtları; ad, açıklama ve ölçü birimi ile ilaç kayıtları
* **Protokol ve Uygulama Planları:** Fare, ilaç ve protokolü tarih, saat ve doz bilgisiyle eşleştirme; durum takibi ve işlem geçmişi
* **Bildirim ve Hatırlatmalar:** Planlanan uygulamalar için Android bildirim altyapısı
* **Yerel Veri Saklama:** Room (SQLite) Entity/DAO yapısı ile cihazda kalıcı kayıt ve form/benzersizlik doğrulamaları

## Kullanılan Teknolojiler
* **Dil ve Ortam:** Kotlin, Android Studio, Gradle
* **Arayüz:** Jetpack Compose, Material 3
* **Veri ve Eşzamansızlık:** Room (SQLite), Kotlin Coroutines,
* **Sistem Özelliği:** Android Bildirim Altyapısı

## Not
Uygulama bir kayıt ve takip aracıdır; deney protokolü veya ilaç dozu belirleyen karar destek sistemi değildir.



## Teslim İçeriği
* **Kaynak Kod:** `LabMouse_KaynakKod` klasörü
* **APK:** İhtiyaç halinde **Releases** bölümünde paylaşılır

