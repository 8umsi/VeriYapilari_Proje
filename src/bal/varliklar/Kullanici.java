// BAL (İş Mantığı Katmanı) altındaki varlıklar paketini belirtir.
package bal.varliklar;

/**
- Kullanıcı sınıfı - Sistemdeki kullanıcıyı temsil eden tablo sınıfıdır (TableClass).
- Açıklama: NullPointerException hatalarını önlemek için null yerine varsayılan değerler kullanılır.
 */
public class Kullanici {
    // Kullanıcının benzersiz kimliği (-1: henüz veritabanına kaydedilmemiş yeni kayıt)
    public int id = -1;
    
    // Kullanıcının adı ve soyadı (null yerine boş metin kullanılır)
    public String adSoyad = "";
           
    // Kullanıcının telefon numarası
    public String telefon = "";
    
    // Mantıksal silme (Soft Delete) durumu (false: aktif, true: silinmiş)
    public boolean silindiMi = false;

    // JSON okumaları ve boş nesne oluşturmak için varsayılan kurucu metot
    public Kullanici() {}

    // Arayüzdeki açılır listelerde (JComboBox) "id - adSoyad" şeklinde görünmesini sağlar
    public String toString() {
        return id + " - " + adSoyad;
    }

    // Tüm bilgileri tek seferde atayarak kullanıcı nesnesi oluşturan kurucu metot
    public Kullanici(int id, String adSoyad, String telefon) {
        this.id = id;
        this.adSoyad = adSoyad != null ? adSoyad : ""; // Null gelirse boş metin atar
        this.telefon = telefon != null ? telefon : ""; // Null gelirse boş metin atar
    }
}