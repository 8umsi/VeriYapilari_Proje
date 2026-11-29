// BAL (İş Mantığı Katmanı) altındaki veri bağlama paketini belirtir.
package bal.veri_baglama;

// Kullanılacak varlık (model) sınıflarını içe aktarır.
import bal.varliklar.Bisiklet;
import bal.varliklar.Istasyon;
import bal.varliklar.KiralamaHareketi;
import bal.varliklar.Kullanici;

// Arayüz bileşenleri (JComboBox ve JTable modeli) ve liste yapısını içe aktarır.
import javax.swing.JComboBox;
import javax.swing.table.DefaultTableModel;
import java.util.List;

/**
 * TabloBaglayici sınıfı - Arayüzdeki JTable ve JComboBox bileşenlerini tek merkezden doldurur.
 * Açıklama: Silinmiş (silindiMi == true) kayıtları gizler ve tablo hücrelerinin elle değiştirilmesini engeller.
 */
public class TabloBaglayici {

    // ==================== TABLO (JTable) OLUŞTURMA METOTLARI ====================

    // İstasyon listesini JTable için hazır tablo modeline dönüştürür
    public static DefaultTableModel istasyonTablosuOlustur(List<Istasyon> liste) {
        // Tablonun sütun başlıklarını tanımlar
        String[] kolonlar = {"ID", "İstasyon Adı", "Kapasite", "Mevcut", "Boş Yer"};
        // Başlangıçta 0 satırlı yeni bir tablo modeli oluşturur
        DefaultTableModel model = new DefaultTableModel(kolonlar, 0) {
            // Kullanıcının tablo hücrelerine çift tıklayıp elle veri değiştirmesini engeller
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        // Liste null değilse (NullPointerException önlemi) döngüye girer
        if (liste != null) {
            // Listedeki her bir istasyonu tek tek dolaşır
            for (Istasyon i : liste) {
                // Mantıksal olarak silinmiş (Soft Delete) kayıtları atlar
                if (i.silindiMi) continue;
                // Tabloya eklenecek satır verilerini (boş yer hesabı dahil) hazırlar
                Object[] satir = {i.id, i.istasyonAdi, i.kapasite, i.mevcutBisikletSayisi, i.bosYerSayisiHesapla()};
                // Hazırlanan satırı tablo modeline ekler
                model.addRow(satir);
            }
        }
        // Doldurulmuş tablo modelini arayüze geri döndürür
        return model;
    }

    // Bisiklet listesini JTable için hazır tablo modeline dönüştürür
    public static DefaultTableModel bisikletTablosuOlustur(List<Bisiklet> liste) {
        // Tablonun sütun başlıklarını tanımlar
        String[] kolonlar = {"ID", "Bisiklet Kodu", "Model", "Durum", "İstasyon ID", "Kiralanma Sayısı"};
        // Başlangıçta 0 satırlı, düzenlenemez tablo modeli oluşturur
        DefaultTableModel model = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; } // Hücre düzenlemeyi kapatır
        };
        // Liste null değilse tüm bisikletleri gezer
        if (liste != null) {
            for (Bisiklet b : liste) {
                // Silinmiş bisikletleri tabloda göstermez
                if (b.silindiMi) continue;
                // Bisiklet bilgilerini bir satır dizisi olarak hazırlar
                Object[] satir = {b.id, b.bisikletKodu, b.modelBilgisi, b.durum, b.bulunduguIstasyonId, b.kiralanmaSayisi};
                // Satırı tabloya ekler
                model.addRow(satir);
            }
        }
        // Hazır tablo modelini döndürür
        return model;
    }

    // Kullanıcı listesini JTable için hazır tablo modeline dönüştürür
    public static DefaultTableModel kullaniciTablosuOlustur(List<Kullanici> liste) {
        // Tablonun sütun başlıklarını tanımlar
        String[] kolonlar = {"ID", "Ad Soyad", "Telefon"};
        // Başlangıçta 0 satırlı, düzenlenemez tablo modeli oluşturur
        DefaultTableModel model = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; } // Hücre düzenlemeyi kapatır
        };
        // Liste null değilse tüm kullanıcıları gezer
        if (liste != null) {
            for (Kullanici k : liste) {
                // Silinmiş kullanıcıları tabloda göstermez
                if (k.silindiMi) continue;
                // Kullanıcı bilgilerini bir satır dizisi olarak hazırlar
                Object[] satir = {k.id, k.adSoyad, k.telefon};
                // Satırı tabloya ekler
                model.addRow(satir);
            }
        }
        // Hazır tablo modelini döndürür
        return model;
    }

    // Kiralama hareketlerini JTable için hazır tablo modeline dönüştürür
    public static DefaultTableModel kiralamaTablosuOlustur(List<KiralamaHareketi> liste) {
        // Tablonun sütun başlıklarını tanımlar
        String[] kolonlar = {"ID", "Bisiklet Kodu", "Kullanıcı ID", "Başlangıç İst.", "İade İst.", "Aktif"};
        // Başlangıçta 0 satırlı, düzenlenemez tablo modeli oluşturur
        DefaultTableModel model = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; } // Hücre düzenlemeyi kapatır
        };
        // Liste null değilse tüm kiralama hareketlerini gezer
        if (liste != null) {
            for (KiralamaHareketi k : liste) {
                // Silinmiş kiralama kayıtlarını tabloda göstermez
                if (k.silindiMi) continue;
                // Kiralama bilgilerini bir satır dizisi olarak hazırlar
                Object[] satir = {k.id, k.bisikletKodu, k.kullaniciId, k.baslangicIstasyonId, k.iadeIstasyonId, k.aktifMi};
                // Satırı tabloya ekler
                model.addRow(satir);
            }
        }
        // Hazır tablo modelini döndürür
        return model;
    }

    // ==================== AÇILIR LİSTE (JComboBox) DOLDURMA METOTLARI ====================

    // Generic tip uyarısını gizler (JComboBox ham tip olarak kullanıldığı için)
    @SuppressWarnings({"unchecked", "rawtypes"})
    // Aktif istasyonları JComboBox açılır listesine doldurur
    public static void istasyonComboBoxDoldur(JComboBox comboBox, List<Istasyon> liste) {
        comboBox.removeAllItems(); // Tekrarı önlemek için önceki öğeleri temizler
        if (liste == null) return; // Liste null ise hata vermeden metottan çıkar
        for (Istasyon i : liste) {
            if (i.silindiMi) continue; // Silinmiş istasyonları listeye eklemez
            comboBox.addItem(i); // Nesneyi ekler (ekranda toString() formatında görünür)
        }
    }

    // Generic tip uyarısını gizler
    @SuppressWarnings({"unchecked", "rawtypes"})
    // Aktif bisikletleri JComboBox açılır listesine doldurur
    public static void bisikletComboBoxDoldur(JComboBox comboBox, List<Bisiklet> liste) {
        comboBox.removeAllItems(); // Önceki öğeleri temizler
        if (liste == null) return; // Liste null ise metottan çıkar
        for (Bisiklet b : liste) {
            if (b.silindiMi) continue; // Silinmiş bisikletleri listeye eklemez
            comboBox.addItem(b); // Nesneyi ekler (ekranda toString() formatında görünür)
        }
    }

    // Generic tip uyarısını gizler
    @SuppressWarnings({"unchecked", "rawtypes"})
    // Aktif kullanıcıları JComboBox açılır listesine doldurur
    public static void kullaniciComboBoxDoldur(JComboBox comboBox, List<Kullanici> liste) {
        comboBox.removeAllItems(); // Önceki öğeleri temizler
        if (liste == null) return; // Liste null ise metottan çıkar
        for (Kullanici k : liste) {
            if (k.silindiMi) continue; // Silinmiş kullanıcıları listeye eklemez
            comboBox.addItem(k); // Nesneyi ekler (ekranda toString() formatında görünür)
        }
    }
}