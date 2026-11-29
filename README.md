# Bisiklet Kiralama Yönetim Sistemi

## 1. Proje Tanımı
Bu proje, şehir içi bisiklet kiralama istasyonlarını, bisikletleri, kullanıcıları ve kiralama/iade hareketlerini takip etmek amacıyla Java ile geliştirilen bir **Veri Yapıları** ders projesidir. Veriler JSON formatında kalıcı olarak saklanmaktadır.

## 2. Ekip Üyeleri ve İş Bölümü
* **Muhammed Elhumsı (8umsi):** Proje mimarisi, varlık sınıflarının (`varliklar`) tasarımı, JSON veri bağlama (`veri_baglama` / Gson) katmanı, veri yapılarının uygulanması ve test işlemleri.

## 3. Kullanılan Teknolojiler
* **Programlama Dili:** Java
* **Kütüphane:** Google Gson (`gson-2.9.1.jar`) – Nesneleri JSON formatına dönüştürmek için
* **Geliştirme Ortamı:** Visual Studio Code & Git / GitHub

## 4. Projenin Temel İşlevleri
* **Bisiklet Yönetimi:** Yeni bisiklet ekleme, durum güncelleme (Müsait, Kirada, Bakımda) ve listeleme.
* **İstasyon Yönetimi:** İstasyon kapasitesi ve boş park yeri (`bosYerSayisiHesapla()`) kontrolü.
* **Kullanıcı Yönetimi:** Kullanıcı kaydı ve bilgilerinin saklanması.
* **Kiralama ve İade İşlemleri:** Bisiklet kiralama, iade alma ve geçmiş kiralama hareketlerinin kaydı.
* **Veri Kalıcılığı:** Tüm kayıtların JSON dosyalarına yazılması ve okunması.

## 5. Kullanılan Veri Yapıları ve Tercih Sebepleri

| İşlev | Kullanılan Veri Yapısı | Tercih Sebebi |
| :--- | :--- | :--- |
| Bisiklet, İstasyon, Kullanıcı ve Hareket Listeleri | **`ArrayList` (Dinamik Dizi)** | Kayıt sayısı çalışma zamanında sürekli değiştiği için sabit boyutlu `Array` yerine dinamik `ArrayList` seçildi. Okuma/listeleme işlemlerinde indekse $O(1)$ sürede hızlı erişim sağlar ve `LinkedList` gibi ekstra pointer belleği harcamaz. |
| Varlık Modelleme | **Özel Sınıflar (`Class`)** | İlgili alanları tek bir nesnede toplayarak (Encapsulation) paralel dizilerin yaratacağı hata riskini önler. |
| Veri Saklama Formatı | **JSON (Anahtar-Değer)** | Düz metin (`.txt`) parçalamaya göre daha güvenlidir ve Gson ile nesnelere tek satırda dönüşür. |
| Silme İşlemi | **`boolean silindiMi` (Mantıksal Silme)** | Listeden doğrudan `remove()` yapmak geçmiş kiralama kayıtlarını bozacağı için veri bütünlüğü bu şekilde korunur. |
| JSON Dönüşümü | **Generic Metod (`<T>`)** | Her sınıf için ayrı `fromJson` metodu yazmadan tek metodla kod tekrarını önler. |

## 6. Temel Sınıf Yapıları (Taslak)

```text
+-----------------------------------+
|             Bisiklet              |
+-----------------------------------+
| - id: int                         |
| - bisikletKodu: String            |
| - modelBilgisi: String            |
| - durum: String                   |
| - bulunduguIstasyonId: int        |
| - kiralanmaSayisi: int            |
| - silindiMi: boolean              |
+-----------------------------------+

+-----------------------------------+
|             Istasyon              |
+-----------------------------------+
| - id: int                         |
| - istasyonAdi: String             |
| - kapasite: int                   |
| - mevcutBisikletSayisi: int       |
| - silindiMi: boolean              |
+-----------------------------------+
| + bosYerSayisiHesapla(): int      |
+-----------------------------------+

+-----------------------------------+
|             Kullanici             |
+-----------------------------------+
| - id: int                         |
| - adSoyad: String                 |
| - telefon: String                 |
| - silindiMi: boolean              |
+-----------------------------------+

+-----------------------------------+
|         KiralamaHareketi          |
+-----------------------------------+
| - id: int                         |
| - bisikletKodu: String            |
| - kullaniciId: int                |
| - baslangicIstasyonId: int        |
| - iadeIstasyonId: int             |
| - aktifMi: boolean                |
| - silindiMi: boolean              |
+-----------------------------------+

+-----------------------------------+
|           JsonBaglayici           |
+-----------------------------------+
| - gson: Gson (static final)       |
+-----------------------------------+
| + toJson(Object): String          |
| + fromJson(String, Class<T>): T   |
+-----------------------------------+
