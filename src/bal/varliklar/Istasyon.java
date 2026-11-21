// BAL (İş Mantığı Katmanı) altındaki varlıklar paketini belirtir.
package bal.varliklar;

/**
- Istasyon sınıfı - Sistemdeki bisiklet istasyonunu (garajını) temsil eden tablo sınıfıdır (TableClass).
- Açıklama: NullPointerException hatalarını önlemek için null yerine varsayılan değerler kullanılır.
 */
public class Istasyon {
    // İstasyonun benzersiz kimliği (-1: henüz kaydedilmemiş yeni istasyon)
    public int id = -1;
    
    // İstasyonun adı veya konumu (Örn: "Merkez İstasyon")
    public String istasyonAdi = "";
    
    // İstasyonun alabileceği maksimum bisiklet kapasitesi
    public int kapasite = 0;
    
    // İstasyonda şu an park halinde bulunan bisiklet sayısı
    public int mevcutBisikletSayisi = 0;
    
    // Mantıksal silme (Soft Delete) durumu (false: aktif, true: silinmiş)
    public boolean silindiMi = false;

    /**
- İstasyonun doluluk durumunu kontrol etmek için boş park yeri sayısını hesaplar.
- @return istasyonun boş kalan kapasitesi (kapasite - mevcutBisikletSayisi)
     */
    public int bosYerSayisiHesapla() {
        return kapasite - mevcutBisikletSayisi;
    }

    // JSON okumaları ve boş nesne oluşturmak için varsayılan kurucu metot
    public Istasyon() {}

    // Arayüzdeki açılır listelerde (JComboBox) "id - istasyonAdi" şeklinde görünmesini sağlar
    public String toString() {
        return id + " - " + istasyonAdi;
    }

    // Tüm bilgileri tek seferde atayarak istasyon nesnesi oluşturan kurucu metot
    public Istasyon(int id, String istasyonAdi, int kapasite, int mevcutBisikletSayisi) {
        this.id = id;
        this.istasyonAdi = istasyonAdi != null ? istasyonAdi : ""; // Null gelirse boş metin atar
        this.kapasite = kapasite;
        this.mevcutBisikletSayisi = mevcutBisikletSayisi;
    }
}