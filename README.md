# 🚲 VY-016 | Bisiklet Kiralama ve İstasyon Yönetim Sistemi

## 📌 Proje Tanımı
Bu proje, şehir içi bisiklet kiralama ve istasyon yönetim süreçlerini masaüstü ortamında takip etmek için geliştirilmiş bir Java uygulamasıdır. Sistem; istasyon, bisiklet, kullanıcı ve kiralama hareketlerinin yönetimini, iş kurallarına uygun şekilde (kapasite kontrolü, müsaitlik durumu, bakım süreci vb.) gerçekleştirir ve verileri JSON formatında kalıcı olarak saklar.

---

## 👤 Proje Sahibi ve Geliştirici

| Ad Soyad | GitHub Hesabı | Sorumluluklar |
| :--- | :--- | :--- |
| **Muhammed Elhumsi** | `@8umsi` | Tüm katmanların (`dal`, `bal`, `ui`) tasarımı, veri yapılarının kurgulanması, JSON kalıcı depolama ve Swing arayüzünün geliştirilmesi |

---

## 🛠️ Kullanılan Teknolojiler
- **Programlama Dili:** Java (JDK)
- **Kullanıcı Arayüzü (GUI):** Java Swing (`JFrame`, `JTabbedPane`, `JPanel`, `JTable`, `JComboBox`)
- **Veri Saklama ve Serileştirme:** JSON dosyaları ve **Google Gson (`gson-2.9.1.jar`)** kütüphanesi
- **Mimari Yapı:** 3 Katmanlı Modüler Mimari (`DAL` - `BAL` - `UI`)

---

## ⚙️ Projenin Temel İşlevleri
1. **İstasyon Yönetimi:** Yeni istasyon ekleme, kapasite güncelleme ve istasyon silme. *(İş kuralı: İçinde bisiklet bulunan istasyon silinemez.)*
2. **Bisiklet Yönetimi:** Bisiklet ekleme, güncelleme, silme, bakıma alma ve müsait yapma. *(İş kuralı: Kirada olan bisiklet silinemez; istasyon değişiminde sayaçlar otomatik güncellenir.)*
3. **Kullanıcı Yönetimi:** Sisteme yeni kullanıcı kaydetme, bilgilerini güncelleme ve silme.
4. **Kiralama ve İade İşlemleri:** Müsait bisikleti kullanıcıya kiralama ve kiradaki bisikleti boş yeri olan bir istasyona iade etme.
5. **Sorgulama ve Raporlama:** İstasyondaki bisikletleri listeleme, kullanıcı kiralama geçmişi, en çok kiralanan bisikletler, boş yeri olan istasyonlar, bakımdaki bisikletler ve aktif kiralamaları görüntüleme.

---

## 🧠 Kullanılan Veri Yapıları ve Tercih Nedenleri

| İşlev | Kullanılan Veri Yapısı / Algoritma | Tercih Nedeni |
| :--- | :--- | :--- |
| **Varlık Listeleme ve Saklama** (`Bisiklet`, `Istasyon`, `Kullanici`, `KiralamaHareketi`) | `ArrayList<T>` (`List` arayüzü) | Kayıt sayısı çalışma zamanında dinamik olarak artıp azaldığı için sabit boyutlu diziler yerine dinamik boyutlanan `ArrayList` tercih edilmiştir. İndeks tabanlı hızlı erişim ($O(1)$) ve Gson ile doğrudan JSON dizisine dönüşüm kolaylığı sağlar. |
| **ID / Kod ile Arama ve Filtreleme** (`idIleGetir`, `kodIleGetir`, `aktifHareketleriGetir`) | Doğrusal Arama (Linear Search) | Kayıtlar üzerinde birden fazla kritere göre (`durum`, `bulunduguIstasyonId`, `aktifMi`, `kullaniciId`) esnek filtreleme yapabilmek için `ArrayList` üzerinde $O(n)$ karmaşıklıkla tarama yapılır. |
| **Son Aktif Kiralamayı Bulma** (`iadeEt`) | Sondan Başa Doğrusal Arama | En güncel aktif kiralama kaydı genellikle listenin sonunda yer aldığı için liste sondan başa (`size() - 1`'den `0`'a) taranarak ortalama arama süresi kısaltılmıştır. |
| **En Çok Kiralanan Bisikletler Raporu** (`enCokKiralanan`) | Karşılaştırmalı Sıralama (Bubble / Selection yaklaşımı) | Bisiklet listesini `kiralanmaSayisi` alanına göre büyükten küçüğe sıralayarak raporlamak için ek bellek gerektirmeyen yerinde (in-place) sıralama uygulanmıştır. |
| **Arayüz Tablo Verileri** (`TabloBaglayici`) | `DefaultTableModel` & `Object[]` Satır Dizileri | Java Swing `JTable` bileşenine dinamik satır ve sütun verilerini düzenli şekilde aktarmak için kullanılmıştır. |

---

## 🏗️ Temel Sınıf Taslağı (UML Diyagramı)

```mermaid
classDiagram
    class Istasyon {
        +int id
        +String istasyonAdi
        +int kapasite
        +int mevcutBisikletSayisi
        +boolean silindiMi
        +bosYerSayisiHesapla() int
    }

    class Bisiklet {
        +int id
        +String bisikletKodu
        +String modelBilgisi
        +String durum
        +int bulunduguIstasyonId
        +int kiralanmaSayisi
        +boolean silindiMi
    }

    class Kullanici {
        +int id
        +String adSoyad
        +String telefon
        +boolean silindiMi
    }

    class KiralamaHareketi {
        +int id
        +String bisikletKodu
        +int kullaniciId
        +int baslangicIstasyonId
        +int iadeIstasyonId
        +boolean aktifMi
        +boolean silindiMi
    }

    class JsonDosyaYoneticisi {
        -String dosyaYolu
        +ekle(String json) int
        +guncelle(String json) boolean
        +sil(int id) boolean
        +tumunuGetirJson() String
    }

    Istasyon "1" -- "0..*" Bisiklet : barındırır
    Kullanici "1" -- "0..*" KiralamaHareketi : yapar
    Bisiklet "1" -- "0..*" KiralamaHareketi : kiralanır




---------------------------------------------------------------------------------------------------------------------------
📂 Proje Klasör Yapısı


├── data/                         # Verilerin saklandığı JSON dosyaları
│   ├── bisikletler.json
│   ├── istasyonlar.json
│   ├── kiralamalar.json
│   └── kullanicilar.json
├── lib/                          # Harici kütüphaneler (Gson)
│   └── gson-2.9.1.jar
└── src/
    ├── dal/                      # Veri Erişim Katmanı (Data Access Layer)
    │   └── JsonDosyaYoneticisi.java
    ├── bal/                      # İş Mantığı Katmanı (Business Logic Layer)
    │   ├── varliklar/            # Veri modelleri (Bisiklet, Istasyon, Kullanici, KiralamaHareketi)
    │   ├── servisler/            # CRUD ve iş kuralları servisleri
    │   └── veri_baglama/         # JSON ve JTable dönüştürücüleri
    └── ui/                       # Kullanıcı Arayüzü Katmanı (Presentation Layer)
        ├── dogrulama/            # Form giriş doğrulamaları (GirisDogrulama)
        ├── formlar/              # Ana pencere (AnaEkranFormu - main metodu)
        └── paneller/             # Sekme panelleri (Bisiklet, Istasyon, Kiralama, Kullanici, Sorgulama)



