// BAL (İş Mantığı Katmanı) altındaki varlıklar paketini belirtir.
package bal.varliklar;

/**
- Bisiklet sınıfı - Sistemdeki bisikletlerin bilgilerini tutan tablo sınıfıdır (TableClass).
- Açıklama: NullPointerException hatalarını önlemek için null yerine varsayılan değerler kullanılır.
 */
public class Bisiklet {


    public String sonIslemZamani; // Bisiklete yapılan son işlemin tarih ve saatini tutar

    // Bisikletin veritabanındaki benzersiz kimliği (-1: henüz kaydedilmemiş yeni bisiklet)
    public int id = -1;
    
    // Bisikletin arama ve kiralama işlemlerinde kullanılan benzersiz kodu (Örn: "BSK-101")
    public String bisikletKodu = "";
    
    // Bisikletin marka, tür veya donanım bilgisi (Örn: "Dağ Bisikleti")
    public String modelBilgisi = "";
    
    // Bisikletin anlık kullanım durumu (Sadece 3 değer alır: "Müsait", "Kirada", "Bakımda")
    public String durum = "Müsait";
    
    // Bisikletin şu an park halinde olduğu istasyonun ID numarası (-1: bisiklet şu an kirada, istasyonda değil)
    public int bulunduguIstasyonId = -1;
    
    // Bisikletin toplam kaç kez kiralandığını tutan sayaç (En çok kiralananları sıralamak için kullanılır)
    public int kiralanmaSayisi = 0;
    
    // Mantıksal silme (Soft Delete) durumu (false: aktif, true: silinmiş)
    public boolean silindiMi = false;

    // JSON okumaları ve boş nesne oluşturmak için varsayılan kurucu metot
    public Bisiklet() {}

    // Arayüzdeki açılır listelerde (JComboBox) "BSK-101 (Model)" formatında görünmesini sağlar
    public String toString() {
        return bisikletKodu + " (" + modelBilgisi + ")";
    }

    // Tüm bisiklet bilgilerini tek seferde atayarak nesne oluşturan kurucu metot
    public Bisiklet(int id, String bisikletKodu, String modelBilgisi, String durum, int bulunduguIstasyonId, int kiralanmaSayisi) {
        this.id = id;
        this.bisikletKodu = bisikletKodu != null ? bisikletKodu : ""; // Null gelirse boş metin atar
        this.modelBilgisi = modelBilgisi != null ? modelBilgisi : ""; // Null gelirse boş metin atar
        this.durum = durum != null ? durum : ""; // Null gelirse boş metin atar
        this.bulunduguIstasyonId = bulunduguIstasyonId;
        this.kiralanmaSayisi = kiralanmaSayisi;
    }
}