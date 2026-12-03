package ui.paneller; // Bu dosya arayüz panellerinin bulunduğu pakettedir

// Gerekli servis, varlık, tablo bağlayıcı, doğrulama ve Swing kütüphanelerini ekler
import bal.servisler.IstasyonServisi;
import bal.varliklar.Istasyon;
import bal.veri_baglama.TabloBaglayici;
import ui.dogrulama.GirisDogrulama;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class IstasyonPaneli extends JPanel { // İstasyon yönetim ekranını (ekle, güncelle, sil) oluşturan panel
    private final IstasyonServisi servis = new IstasyonServisi(); // İstasyon işlemlerini yapan servis
    private JTextField txtAd; // İstasyon adı giriş kutusu
    private JTextField txtKapasite; // Kapasite giriş kutusu
    private JTable tablo; // İstasyonların listeleneceği tablo
    private DefaultTableModel model; // Tablonun veri modeli
    private int seciliId = -1; // Tablodan seçilen istasyonun ID'si (-1 ise seçim yok)

    // Yapıcı metod: Panelin tasarımını ve buton olaylarını kurar
    public IstasyonPaneli() {
        setLayout(new BorderLayout(5, 5)); // Ana düzeni BorderLayout yapar

        // Üstteki form alanını (2 satır, 2 sütun) oluşturur
        JPanel form = new JPanel(new GridLayout(2, 2, 5, 5));
        form.add(new JLabel("İstasyon Adı:"));
        txtAd = new JTextField();
        form.add(txtAd);
        form.add(new JLabel("Kapasite:"));
        txtKapasite = new JTextField();
        form.add(txtKapasite);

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

        // Tablodan bir satıra tıklandığında bilgileri metin kutularına doldurur
        tablo.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return; // Seçim tamamlanmadıysa bekle
            int row = tablo.getSelectedRow(); // Seçilen satır numarasını al
            if (row >= 0) {
                seciliId = (Integer) model.getValueAt(row, 0); // 0. sütundan ID'yi al
                txtAd.setText(String.valueOf(model.getValueAt(row, 1))); // 1. sütundan adı yaz
                txtKapasite.setText(String.valueOf(model.getValueAt(row, 2))); // 2. sütundan kapasiteyi yaz
            }
        });

        yenile(); // Panel açıldığında tabloyu güncel verilerle doldurur
    }

    // Tabloyu veritabanındaki güncel istasyon listesiyle yeniler
    private void yenile() {
        model = TabloBaglayici.istasyonTablosuOlustur(servis.tumIstasyonlariGetir());
        tablo.setModel(model);
    }

    // Form alanlarını ve tablo seçimini sıfırlar
    private void temizle() {
        txtAd.setText("");
        txtKapasite.setText("");
        seciliId = -1;
        tablo.clearSelection();
    }

    // Yeni istasyon ekler
    private void ekle() {
        if (!GirisDogrulama.zorunluAlanDoluMu(txtAd.getText())) { // İstasyon adı boşsa uyarır
            JOptionPane.showMessageDialog(this, "İstasyon adı boş olamaz.");
            return;
        }
        int kap = 0;
        try {
            kap = Integer.parseInt(txtKapasite.getText().trim()); // Girilen metni sayıya çevirir
        } catch (Exception ex) {
            kap = 0; // Geçersiz sayı girilirse 0 kabul eder
        }
        if (kap < 0) kap = 0; // Negatif kapasite girilirse 0 yapar

        Istasyon i = new Istasyon(); // Yeni istasyon nesnesi oluşturur
        i.istasyonAdi = txtAd.getText().trim();
        i.kapasite = kap;
        i.mevcutBisikletSayisi = 0; // Yeni istasyon başlangıçta boştur
        servis.kaydet(i); // Dosyaya kaydeder
        yenile(); // Tabloyu günceller
        temizle(); // Formu temizler
    }

    // Seçili istasyonun adını ve kapasitesini günceller
    private void guncelle() {
        if (seciliId == -1) { // Seçim yapılmadıysa uyarır
            JOptionPane.showMessageDialog(this, "Güncellemek için bir istasyon seçin.");
            return;
        }
        int kap = 0;
        try {
            kap = Integer.parseInt(txtKapasite.getText().trim()); // Kapasiteyi sayıya çevirir
        } catch (Exception ex) {
            kap = 0;
        }
        if (kap < 0) kap = 0;

        Istasyon i = servis.idIleGetir(seciliId); // Seçili istasyonu getirir
        i.istasyonAdi = txtAd.getText().trim(); // Yeni adı atar
        i.kapasite = kap; // Yeni kapasiteyi atar
        servis.kaydet(i); // Değişikliği kaydeder
        yenile();
        temizle();
    }

    // Seçili istasyonu siler (içinde bisiklet varsa uyarı verir)
    private void sil() {
        if (seciliId == -1) { // Seçim yapılmadıysa uyarır
            JOptionPane.showMessageDialog(this, "Silmek için bir istasyon seçin.");
            return;
        }
        Istasyon i = servis.idIleGetir(seciliId); // İstasyonu getirir
        i.silindiMi = true; // Silindi olarak işaretler
        boolean ok = servis.kaydet(i); // Servis üzerinden silmeyi dener
        if (!ok) { // İçinde bisiklet varsa servis false döner ve kullanıcı uyarılır
            JOptionPane.showMessageDialog(this, "İstasyon silinemedi (içinde bisiklet var).");
        }
        yenile();
        temizle();
    }
}