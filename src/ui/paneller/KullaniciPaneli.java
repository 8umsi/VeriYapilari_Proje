package ui.paneller; // Bu dosya arayüz panellerinin bulunduğu pakettedir

// Gerekli servis, varlık, tablo bağlayıcı, doğrulama ve Swing kütüphanelerini ekler
import bal.servisler.KullaniciServisi;
import bal.varliklar.Kullanici;
import bal.veri_baglama.TabloBaglayici;
import ui.dogrulama.GirisDogrulama;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class KullaniciPaneli extends JPanel { // Kullanıcı yönetim ekranını (ekle, güncelle, sil) oluşturan panel
    private final KullaniciServisi servis = new KullaniciServisi(); // Kullanıcı işlemlerini yapan servis
    private JTextField txtAdSoyad; // Ad soyad giriş kutusu
    private JTextField txtTelefon; // Telefon giriş kutusu
    private JTable tablo; // Kullanıcıların listeleneceği tablo
    private DefaultTableModel model; // Tablonun veri modeli
    private int seciliId = -1; // Tablodan seçilen kullanıcının ID'si (-1 ise seçim yok)

    // Yapıcı metod: Panelin tasarımını ve buton olaylarını kurar
    public KullaniciPaneli() {
        setLayout(new BorderLayout(5, 5)); // Ana düzeni BorderLayout yapar

        // Üstteki form alanını (2 satır, 2 sütun) oluşturur
        JPanel form = new JPanel(new GridLayout(2, 2, 5, 5));
        form.add(new JLabel("Ad Soyad:"));
        txtAdSoyad = new JTextField();
        form.add(txtAdSoyad);
        form.add(new JLabel("Telefon:"));
        txtTelefon = new JTextField();
        form.add(txtTelefon);

        // İşlem butonlarını yan yana dizer
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEkle = new JButton("Ekle");
        JButton btnGuncelle = new JButton("Güncelle");
        JButton btnSil = new JButton("Sil");
        JButton btnTemizle = new JButton("Temizle");
        btnPanel.add(btnEkle);
        btnPanel.add(btnGuncelle);
        btnPanel.add(btnSil);
        btnPanel.add(btnTemizle);

        // Form ve butonları üst bölgede birleştirir
        JPanel ust = new JPanel(new BorderLayout());
        ust.add(form, BorderLayout.CENTER);
        ust.add(btnPanel, BorderLayout.SOUTH);
        add(ust, BorderLayout.NORTH);

        // Tabloyu kaydırma çubuğu (JScrollPane) içinde orta kısma ekler
        tablo = new JTable();
        add(new JScrollPane(tablo), BorderLayout.CENTER);

        // Butonlara tıklandığında ilgili metodları çalıştırır
        btnEkle.addActionListener(e -> ekle());
        btnGuncelle.addActionListener(e -> guncelle());
        btnSil.addActionListener(e -> sil());
        btnTemizle.addActionListener(e -> temizle());

        // Tablodan bir satıra tıklandığında kullanıcı bilgilerini metin kutularına doldurur
        tablo.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return; // Seçim tamamlanmadıysa bekle
            int row = tablo.getSelectedRow(); // Seçilen satır numarasını al
            if (row >= 0) {
                seciliId = (Integer) model.getValueAt(row, 0); // 0. sütundaki ID'yi al
                Kullanici k = servis.idIleGetir(seciliId); // Kullanıcıyı dosyadan getir
                txtAdSoyad.setText(k.adSoyad); // Ad soyad bilgisini kutuya yaz
                txtTelefon.setText(k.telefon); // Telefon bilgisini kutuya yaz
            }
        });

        yenile(); // Panel açıldığında tabloyu güncel verilerle doldurur
    }

    // Tabloyu veritabanındaki güncel kullanıcı listesiyle yeniler
    private void yenile() {
        model = TabloBaglayici.kullaniciTablosuOlustur(servis.tumKullanicilariGetir());
        tablo.setModel(model);
    }

    // Form alanlarını ve tablo seçimini sıfırlar
    private void temizle() {
        txtAdSoyad.setText("");
        txtTelefon.setText("");
        seciliId = -1;
        tablo.clearSelection();
    }

    // Yeni kullanıcı ekler
    private void ekle() {
        if (!GirisDogrulama.zorunluAlanDoluMu(txtAdSoyad.getText())) { // Ad soyad boşsa uyarır
            JOptionPane.showMessageDialog(this, "Ad soyad boş olamaz.");
            return;
        }
        Kullanici k = new Kullanici(); // Yeni kullanıcı nesnesi oluşturur
        k.adSoyad = txtAdSoyad.getText().trim();
        k.telefon = txtTelefon.getText().trim();
        servis.kaydet(k); // Dosyaya kaydeder
        yenile(); // Tabloyu günceller
        temizle(); // Formu temizler
    }

    // Seçili kullanıcının bilgilerini günceller
    private void guncelle() {
        if (seciliId == -1) { // Seçim yapılmadıysa uyarır
            JOptionPane.showMessageDialog(this, "Güncellemek için bir kullanıcı seçin.");
            return;
        }
        Kullanici k = servis.idIleGetir(seciliId); // Seçili kullanıcıyı getirir
        k.adSoyad = txtAdSoyad.getText().trim(); // Yeni ad soyadı atar
        k.telefon = txtTelefon.getText().trim(); // Yeni telefonu atar
        servis.kaydet(k); // Değişikliği kaydeder
        yenile();
        temizle();
    }

    // Seçili kullanıcıyı siler
    private void sil() {
        if (seciliId == -1) { // Seçim yapılmadıysa uyarır
            JOptionPane.showMessageDialog(this, "Silmek için bir kullanıcı seçin.");
            return;
        }
        Kullanici k = servis.idIleGetir(seciliId); // Kullanıcıyı getirir
        k.silindiMi = true; // Silindi olarak işaretler
        servis.kaydet(k); // Servis üzerinden siler
        yenile();
        temizle();
    }
}