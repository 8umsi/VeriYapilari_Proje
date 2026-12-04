# 🚲 VY-016 | Bisiklet Kiralama ve İstasyon Yönetim Sistemi

## 📌 Proje Tanımı
Bu proje, şehir içi bisiklet kiralama ve istasyon yönetim süreçlerini masaüstü ortamında takip etmek için geliştirilmiş bir Java uygulamasıdır. Sistem; istasyon kapasitelerini takip etmeyi, bisiklet durumlarını (`Müsait`, `Kirada`, `Bakımda`) yönetmeyi, kullanıcı kayıtlarını tutmayı, kiralama/iade süreçlerini yürütmeyi ve temel veri yapılarını (`HashMap`, `Queue`, `Stack`, `PriorityQueue`) gerçek senaryolar üzerinde çalıştırmayı sağlar. Veriler JSON dosyalarında kalıcı olarak saklanır ve arayüz `FlatLaf` desteğiyle karanlık/aydınlık mod sunar.

---

## 👤 Proje Sahibi ve Geliştirici

| Ad Soyad | GitHub Hesabı | Sorumluluklar |
| :--- | :--- | :--- |
| **Muhammed Elhumsi** | `@8umsi` | Tüm katmanların (`dal`, `bal`, `ui`) geliştirilmesi, veri yapılarının (`HashMap`, `Queue`, `Stack`, `PriorityQueue`) kurgulanması, JSON kalıcı depolama, canlı saat/girdi sınırları ve Swing arayüzünün tasarlanması |

---

## 🛠️ Kullanılan Teknolojiler
- **Programlama Dili:** Java (JDK)
- **Kullanıcı Arayüzü (GUI):** Java Swing (`JFrame`, `JPanel`, `JTable`, `JComboBox`, `CardLayout`, `javax.swing.Timer`) ve **FlatLaf** (`FlatDarkLaf` / `FlatLightLaf`)
- **Veri Saklama ve Serileştirme:** JSON dosyaları ve **Google Gson (`gson-2.9.1.jar`)** kütüphanesi
- **Mimari Yapı:** 3 Katmanlı Modüler Mimari (`DAL` - `BAL` - `UI`)

---

## ⚙️ Projenin Temel İşlevleri
1. **İstasyon Yönetimi (`IstasyonPaneli`):** Yeni istasyon ekleme, kapasite güncelleme, istasyon silme ve boş yer/doluluk kontrolü. *(İş kuralı: İçinde bisiklet bulunan istasyon silinemez; kapasitesi dolu istasyona ekleme yapılamaz.)*
2. **Bisiklet Yönetimi (`BisikletPaneli`):** Bisiklet ekleme, düzenleme, silme, durum güncelleme (`Müsait`, `Kirada`, `Bakımda`), son işlem tarih/saati kaydı ve anlık arama/filtreleme. *(İş kuralı: Kirada olan bisiklet silinemez; kod uzunluğu sınırlandırılır ve mükerrer kod engellenir.)*
3. **Kullanıcı Yönetimi (`KullaniciPaneli`):** Sisteme yeni kullanıcı kaydetme, bilgilerini güncelleme, silme ve doğrulama kurallarıyla veri girişi.
4. **Kiralama ve İade İşlemleri (`KiralamaPaneli`):** Müsait bisikleti kullanıcıya kiralama, kiradaki bisikleti uygun istasyona iade etme, kiralama sayacını artırma ve gelir hesabını güncelleme.
5. **Sorgulama ve Raporlama (`SorgulamaPaneli`):** İstasyondaki bisikletleri listeleme, kullanıcı kiralama geçmişi, boş yeri olan istasyonlar, bakımdaki bisikletler, aktif kiralamalar ve en çok kiralanan bisikletleri görüntüleme.

---

## 🧠 Kullanılan Veri Yapıları ve Tercih Nedenleri

| İşlev | Kullanılan Veri Yapısı / Algoritma | Tercih Nedeni |
| :--- | :--- | :--- |
| **Bisiklet Kodu ile Hızlı Arama ve Tekrar Kontrolü** (`kodIleHizliAra`) | `HashMap<String, Bisiklet>` | Bisiklet koduna anahtar üzerinden doğrudan erişim sağlar; listede tek tek dolaşmadan ortalama $O(1)$ sürede arama ve çakışan kod kontrolü yapar. |
| **Bakım Kuyruğu Yönetimi** (`bakimKuyrugunaEkle`, `siradakiBakimiAl`) | `Queue<Bisiklet>` (`LinkedList` — **FIFO**) | Bakıma alınan bisikletlerin kuyruğa girme sırasına göre işlenmesi gerekir; ilk giren ilk çıkar (*First-In, First-Out*) prensibine doğrudan uygundur (`offer` / `poll`: $O(1)$). |
| **Son İşlemler Geçmişi** (`islemEkle`, `sonIslemleriGetir`) | `Stack<String>` (**LIFO**) | Yapılan işlemler arasında en son gerçekleşen işlemin en üstte görünmesini sağlar; son giren ilk çıkar (*Last-In, First-Out*) yapısı bu akışı doğal olarak karşılar (`push` / `pop`: $O(1)$). |
| **En Çok Kiralanan Bisikletler Raporu** (`enCokKiralananlariGetir`) | `PriorityQueue<Bisiklet>` (**Max-Heap**) | Bisikletleri `kiralanmaSayisi` değerine göre büyükten küçüğe önceliklendirerek sıralamak için kullanılır ($O(n \log n)$). |
| **Varlık Listeleme ve Saklama** (`Bisiklet`, `Istasyon`, `Kullanici`, `KiralamaHareketi`) | `ArrayList<T>` (`List` arayüzü) ve JSON serileştirme | Çalışma zamanında dinamik olarak değişen kayıtları tutmak ve Gson ile JSON dosyalarına kalıcı olarak kaydetmek için tercih edilmiştir. |
| **Arayüz Tablo ve Girdi Denetimi** (`TabloBaglayici`, `DocumentFilter`) | `DefaultTableModel` & `DocumentFilter` | Swing `JTable` satırlarını düzenli göstermek ve form alanlarında yazarken anlık karakter/rakam sınırlarını uygulamak için kullanılmıştır. |

---

## 🏗️ Temel Sınıf Taslağı (UML Diyagramı)

```text
+-----------------------------------+       +-----------------------------------+
|             Bisiklet              |       |             Istasyon              |
+-----------------------------------+       +-----------------------------------+
| + id: int                         |       | + id: int                         |
| + bisikletKodu: String            |       | + istasyonAdi: String             |
| + modelBilgisi: String            |       | + kapasite: int                   |
| + durum: String                   |       | + mevcutBisikletSayisi: int       |
| + bulunduguIstasyonId: int        |       | + silindiMi: boolean              |
| + kiralanmaSayisi: int            |       +-----------------------------------+
| + sonIslemZamani: String          |       | + bosYerSayisiHesapla(): int      |
| + silindiMi: boolean              |       +-----------------------------------+
+-----------------------------------+

+-----------------------------------+       +-----------------------------------+
|             Kullanici             |       |      VeriYapilariYoneticisi       |
+-----------------------------------+       +-----------------------------------+
| + id: int                         |       | - bisikletHaritasi: Map           |
| + adSoyad: String                 |       | - bakimKuyrugu: Queue             |
| + telefon: String                 |       | - sonIslemler: Stack              |
| + silindiMi: boolean              |       +-----------------------------------+
+-----------------------------------+       | + haritayiGuncelle(List): void    |
                                            | + kodIleHizliAra(String): Bisiklet|
+-----------------------------------+       | + bakimKuyrugunaEkle(Bisiklet)    |
|         KiralamaHareketi          |       | + siradakiBakimiAl(): Bisiklet    |
+-----------------------------------+       | + islemEkle(String): void         |
| + id: int                         |       | + sonIslemleriGetir(): List       |
| + bisikletKodu: String            |       | + enCokKiralananlariGetir(): List |
| + kullaniciId: int                |       +-----------------------------------+
| + baslangicIstasyonId: int        |
| + iadeIstasyonId: int             |
| + aktifMi: boolean                |
| + silindiMi: boolean              |
+-----------------------------------+

İlişkiler:
- Istasyon (1) ---- (0..*) Bisiklet         [barındırır]
- Kullanici (1) --- (0..*) KiralamaHareketi [yapar]
- Bisiklet (1) ---- (0..*) KiralamaHareketi [kiralanır]
- VeriYapilariYoneticisi --> Bisiklet       [yönetir]

📂 Proje Klasör Yapısı



├── data/                         # Verilerin saklandığı JSON dosyaları
│   ├── bisikletler.json
│   ├── istasyonlar.json
│   ├── kiralamalar.json
│   └── kullanicilar.json
├── lib/                          # Harici kütüphaneler (Gson, FlatLaf)
│   └── gson-2.9.1.jar
├── docs/                         # Dokümantasyon ve proje notları
└── src/
    ├── dal/                      # Veri Erişim Katmanı (Data Access Layer)
    │   └── JsonDosyaYoneticisi.java
    ├── bal/                      # İş Mantığı Katmanı (Business Logic Layer)
    │   ├── varliklar/            # Veri modelleri (Bisiklet, Istasyon, Kullanici, KiralamaHareketi)
    │   ├── servisler/            # CRUD, iş kuralları ve VeriYapilariYoneticisi
    │   └── veri_baglama/         # JSON ve JTable dönüştürücüleri (TabloBaglayici)
    └── ui/                       # Kullanıcı Arayüzü Katmanı (Presentation Layer)
        ├── dogrulama/            # Form giriş doğrulamaları (GirisDogrulama)
        ├── formlar/              # Ana pencere ve canlı saat/tema (AnaEkranFormu)
        └── paneller/             # Sekme panelleri (Bisiklet, Istasyon, Kiralama, Kullanici, Sorgulama)

