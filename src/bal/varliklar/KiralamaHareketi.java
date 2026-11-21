// BAL (İş Mantığı Katmanı) altındaki varlıklar paketini belirtir.
package bal.varliklar;

/**
- KiralamaHareketi sınıfı - Bisiklet kiralama ve iade hareketlerini tutan tablo sınıfıdır (TableClass).
- Açıklama: NullPointerException hatalarını önlemek için null yerine -1 veya "" varsayılan değerleri atanır.
 */
public class KiralamaHareketi {
    // Kiralama hareketinin benzersiz kimliği (-1: henüz kaydedilmemiş yeni hareket)
    public int id = -1;
    
    // Kiralanan bisikletin benzersiz kodu (Örn: "BSK-101")
    public String bisikletKodu = "";
    
    // Bisikleti kiralayan kullanıcının ID numarası
    public int kullaniciId = -1;
    
    // Bisikletin teslim alındığı (kiralandığı) istasyonun ID numarası
    public int baslangicIstasyonId = -1;
    
    // Bisikletin geri bırakıldığı istasyonun ID numarası (-1: bisiklet henüz iade edilmedi)
    public int iadeIstasyonId = -1;
    
    // Kiralama durumu (true: bisiklet hala kullanıcıda, false: bisiklet iade edildi ve işlem kapandı)
    public boolean aktifMi = true;
    
    // Mantıksal silme (Soft Delete) durumu (false: aktif, true: silinmiş)
    public boolean silindiMi = false;

    // JSON okumaları ve boş nesne oluşturmak için varsayılan kurucu metot
    public KiralamaHareketi() {}

    // Tüm hareket bilgilerini tek seferde atayarak kiralama nesnesi oluşturan kurucu metot
    public KiralamaHareketi(int id, String bisikletKodu, int kullaniciId, int baslangicIstasyonId, int iadeIstasyonId, boolean aktifMi) {
        this.id = id;
        this.bisikletKodu = bisikletKodu != null ? bisikletKodu : ""; // Null gelirse boş metin atar
        this.kullaniciId = kullaniciId;
        this.baslangicIstasyonId = baslangicIstasyonId;
        this.iadeIstasyonId = iadeIstasyonId;
        this.aktifMi = aktifMi;
    }
}