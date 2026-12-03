package bal.veri_baglama; // Bu dosya veri bağlama paketinin içindedir

// Varlık sınıflarını (modelleri) projeye dahil ediyoruz
import bal.varliklar.Bisiklet;
import bal.varliklar.Istasyon;
import bal.varliklar.KiralamaHareketi;
import bal.varliklar.Kullanici;

// Swing arayüz bileşenleri (ComboBox, Tablo) ve Liste yapısı için kütüphaneler
import javax.swing.JComboBox;
import javax.swing.table.DefaultTableModel;
import java.util.List;

public class TabloBaglayici { // Listeleri Swing tablolarına ve ComboBox'lara bağlayan yardımcı sınıf

    // İstasyon listesini alıp JTable için tablo modeline çevirir
    public static DefaultTableModel istasyonTablosuOlustur(List<Istasyon> liste) {
        String[] kolonlar = {"ID", "İstasyon Adı", "Kapasite", "Mevcut", "Boş Yer"}; // Tablo başlıklarını belirler
        DefaultTableModel model = new DefaultTableModel(kolonlar, 0) { // 0 satırlı boş tablo modeli oluşturur
            public boolean isCellEditable(int r, int c) { return false; } // Kullanıcı tablo hücrelerini elle değiştiremesin diye kilitler
        };
        if (liste != null) { // Liste boş (null) değilse işlem yapar
            for (Istasyon i : liste) { // Listedeki her istasyonu tek tek gezer
                if (i.silindiMi == true) continue; // Mantıksal olarak silinmişse tabloya eklemez, atlar
                // İstasyon bilgilerini bir satır dizisi haline getirir
                Object[] satir = {i.id, i.istasyonAdi, i.kapasite, i.mevcutBisikletSayisi, i.bosYerSayisiHesapla()};
                model.addRow(satir); // Hazırlanan satırı tabloya ekler
            }
        }
        return model; // Doldurulmuş tablo modelini döndürür
    }

    // Bisiklet listesini alıp JTable için tablo modeline çevirir
    public static DefaultTableModel bisikletTablosuOlustur(List<Bisiklet> liste) {
        String[] kolonlar = {"ID", "Bisiklet Kodu", "Model", "Durum", "İstasyon ID", "Kiralanma Sayısı"}; // Tablo başlıkları
        DefaultTableModel model = new DefaultTableModel(kolonlar, 0) { // Boş tablo modeli oluşturur
            public boolean isCellEditable(int r, int c) { return false; } // Hücre düzenlemeyi kapatır
        };
        if (liste != null) { // Liste null değilse
            for (Bisiklet b : liste) { // Her bisikleti gezer
                if (b.silindiMi == true) continue; // Silinmiş bisikletleri gizler
                // Bisiklet bilgilerini satır olarak hazırlar
                Object[] satir = {b.id, b.bisikletKodu, b.modelBilgisi, b.durum, b.bulunduguIstasyonId, b.kiralanmaSayisi};
                model.addRow(satir); // Satırı tabloya ekler
            }
        }
        return model; // Tablo modelini döndürür
    }

    // Kullanıcı listesini alıp JTable için tablo modeline çevirir
    public static DefaultTableModel kullaniciTablosuOlustur(List<Kullanici> liste) {
        String[] kolonlar = {"ID", "Ad Soyad", "Telefon"}; // Tablo başlıkları
        DefaultTableModel model = new DefaultTableModel(kolonlar, 0) { // Boş tablo modeli oluşturur
            public boolean isCellEditable(int r, int c) { return false; } // Hücre düzenlemeyi kapatır
        };
        if (liste != null) { // Liste null değilse
            for (Kullanici k : liste) { // Her kullanıcıyı gezer
                if (k.silindiMi == true) continue; // Silinmiş kullanıcıları atlar
                Object[] satir = {k.id, k.adSoyad, k.telefon}; // Kullanıcı bilgilerini satır yapar
                model.addRow(satir); // Satırı tabloya ekler
            }
        }
        return model; // Tablo modelini döndürür
    }

    // Kiralama hareketlerini alıp JTable için tablo modeline çevirir
    public static DefaultTableModel kiralamaTablosuOlustur(List<KiralamaHareketi> liste) {
        String[] kolonlar = {"ID", "Bisiklet Kodu", "Kullanıcı ID", "Başlangıç İst.", "İade İst.", "Aktif"}; // Tablo başlıkları
        DefaultTableModel model = new DefaultTableModel(kolonlar, 0) { // Boş tablo modeli oluşturur
            public boolean isCellEditable(int r, int c) { return false; } // Hücre düzenlemeyi kapatır
        };
        if (liste != null) { // Liste null değilse
            for (KiralamaHareketi k : liste) { // Her kiralama hareketini gezer
                if (k.silindiMi == true) continue; // Silinmiş kayıtları atlar
                // Kiralama bilgilerini satır yapar
                Object[] satir = {k.id, k.bisikletKodu, k.kullaniciId, k.baslangicIstasyonId, k.iadeIstasyonId, k.aktifMi};
                model.addRow(satir); // Satırı tabloya ekler
            }
        }
        return model; // Tablo modelini döndürür
    }

    // İstasyon listesini açılır kutuya (JComboBox) doldurur
    @SuppressWarnings({"unchecked", "rawtypes"}) // Tip güvenliği uyarısını (warning) gizler
    public static void istasyonComboBoxDoldur(JComboBox comboBox, List<Istasyon> liste) {
        comboBox.removeAllItems(); // Önce kutunun içindeki eski verileri temizler
        if (liste == null) return; // Liste boşsa metodu bitirir
        for (Istasyon i : liste) { // İstasyonları gezer
            if (i.silindiMi == true) continue; // Silinmiş olanları eklemez
            comboBox.addItem(i); // İstasyonu açılır kutuya ekler
        }
    }

    // Bisiklet listesini açılır kutuya (JComboBox) doldurur
    @SuppressWarnings({"unchecked", "rawtypes"}) // Derleyici uyarısını gizler
    public static void bisikletComboBoxDoldur(JComboBox comboBox, List<Bisiklet> liste) {
        comboBox.removeAllItems(); // Eski öğeleri temizler
        if (liste == null) return; // Liste null ise çıkar
        for (Bisiklet b : liste) { // Bisikletleri gezer
            if (b.silindiMi == true) continue; // Silinmiş olanları atlar
            comboBox.addItem(b); // Bisikleti kutuya ekler
        }
    }

    // Kullanıcı listesini açılır kutuya (JComboBox) doldurur
    @SuppressWarnings({"unchecked", "rawtypes"}) // Derleyici uyarısını gizler
    public static void kullaniciComboBoxDoldur(JComboBox comboBox, List<Kullanici> liste) {
        comboBox.removeAllItems(); // Eski öğeleri temizler
        if (liste == null) return; // Liste null ise çıkar
        for (Kullanici k : liste) { // Kullanıcıları gezer
            if (k.silindiMi == true) continue; // Silinmiş olanları atlar
            comboBox.addItem(k); // Kullanıcıyı kutuya ekler
        }
    }
}