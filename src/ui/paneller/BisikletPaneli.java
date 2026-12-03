package ui.paneller; // Bu dosya arayüz panellerinin bulunduğu pakettedir

// Gerekli servisler, varlıklar, tablo bağlayıcı, doğrulama ve Swing kütüphaneleri
import bal.servisler.BisikletServisi;
import bal.servisler.IstasyonServisi;
import bal.varliklar.Bisiklet;
import bal.varliklar.Istasyon;
import bal.veri_baglama.TabloBaglayici;
import ui.dogrulama.GirisDogrulama;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class BisikletPaneli extends JPanel { // Bisiklet yönetim ekranını (ekle, güncelle, sil, bakım) oluşturan panel
    private final BisikletServisi servis = new BisikletServisi(); // Bisiklet işlemlerini yapan servis
    private final IstasyonServisi istasyonServisi = new IstasyonServisi(); // İstasyon bisiklet sayısını güncellemek için servis

    // Arayüz bileşenleri (metin kutuları, açılır listeler, tablo)
    private JTextField txtKod;
    private JTextField txtModel;
    private JComboBox<String> cmbDurum;
    private JComboBox<Istasyon> cmbIstasyon;
    private JTable tablo;
    private DefaultTableModel model;
    private int seciliId = -1; // Tablodan seçilen bisikletin ID'sini tutar (-1 ise seçim yok)

    // Yapıcı metod: Panelin tasarımını ve buton olaylarını kurar
    public BisikletPaneli() {
        setLayout(new BorderLayout(5, 5)); // Ana düzeni BorderLayout yapar

        // Üstteki form alanını (4 satır, 2 sütun) oluşturur
        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));
        form.add(new JLabel("Bisiklet Kodu:"));
        txtKod = new JTextField();
        form.add(txtKod);
        form.add(new JLabel("Model Bilgisi:"));
        txtModel = new JTextField();
        form.add(txtModel);
        form.add(new JLabel("Durum:"));
        cmbDurum = new JComboBox<String>(); // Durum seçeneklerini ekler
        cmbDurum.addItem("Müsait");
        cmbDurum.addItem("Kirada");
        cmbDurum.addItem("Bakımda");
        form.add(cmbDurum);
        form.add(new JLabel("İstasyon:"));
        cmbIstasyon = new JComboBox<Istasyon>(); // İstasyonların listeleneceği kutu
        form.add(cmbIstasyon);

        // İşlem butonlarını yan yana dizer
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEkle = new JButton("Ekle");
        JButton btnGuncelle = new JButton("Güncelle");
        JButton btnSil = new JButton("Sil");
        JButton btnBakim = new JButton("Bakıma Al");
        JButton btnMusait = new JButton("Müsait Yap");
        JButton btnTemizle = new JButton("Temizle");
        btnPanel.add(btnEkle);
        btnPanel.add(btnGuncelle);
        btnPanel.add(btnSil);
        btnPanel.add(btnBakim);
        btnPanel.add(btnMusait);
        btnPanel.add(btnTemizle);

        // Form ve butonları üst bölgede birleştirir
        JPanel ust = new JPanel(new BorderLayout());
        ust.add(form, BorderLayout.CENTER);
        ust.add(btnPanel, BorderLayout.SOUTH);
        add(ust, BorderLayout.NORTH);

        // Bisikletlerin listeleneceği tabloyu orta kısma ekler
        tablo = new JTable();
        add(new JScrollPane(tablo), BorderLayout.CENTER);

        // Butonlara tıklandığında ilgili metodları çalıştırır
        btnEkle.addActionListener(e -> ekle());
        btnGuncelle.addActionListener(e -> guncelle());
        btnSil.addActionListener(e -> sil());
        btnBakim.addActionListener(e -> durumDegistir("Bakımda"));
        btnMusait.addActionListener(e -> durumDegistir("Müsait"));
        btnTemizle.addActionListener(e -> temizle());

        // Tablodan bir satıra tıklandığında bilgileri form alanlarına doldurur
        tablo.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return; // Seçim tamamlanmadıysa bekle
            int row = tablo.getSelectedRow(); // Seçilen satır numarasını al
            if (row >= 0) {
                seciliId = (Integer) model.getValueAt(row, 0); // 0. sütundaki ID'yi al
                Bisiklet b = servis.idIleGetir(seciliId); // Bisikleti dosyadan getir
                txtKod.setText(b.bisikletKodu);
                txtModel.setText(b.modelBilgisi);
                cmbDurum.setSelectedItem(b.durum);
                // Bisikletin bulunduğu istasyonu ComboBox'ta otomatik seçer
                for (int i = 0; i < cmbIstasyon.getItemCount(); i++) {
                    Istasyon st = cmbIstasyon.getItemAt(i);
                    if (st.id == b.bulunduguIstasyonId) {
                        cmbIstasyon.setSelectedIndex(i);
                        break;
                    }
                }
                if (b.bulunduguIstasyonId == -1) cmbIstasyon.setSelectedIndex(-1); // İstasyonu yoksa seçimi kaldır
            }
        });

        yenile(); // Panel açıldığında tabloyu ve listeleri doldurur
    }

    // Tabloyu ve istasyon açılır listesini güncel verilerle yeniler
    private void yenile() {
        model = TabloBaglayici.bisikletTablosuOlustur(servis.tumBisikletleriGetir());
        tablo.setModel(model);
        TabloBaglayici.istasyonComboBoxDoldur(cmbIstasyon, istasyonServisi.tumIstasyonlariGetir());
    }

    // Formdaki tüm alanları ve tablo seçimini sıfırlar
    private void temizle() {
        txtKod.setText("");
        txtModel.setText("");
        cmbDurum.setSelectedIndex(0);
        cmbIstasyon.setSelectedIndex(-1);
        seciliId = -1;
        tablo.clearSelection();
    }

    // ComboBox'ta seçili olan Istasyon nesnesini güvenli şekilde döndürür
    private Istasyon seciliIstasyon() {
        Object o = cmbIstasyon.getSelectedItem();
        if (o instanceof Istasyon) return (Istasyon) o;
        return null;
    }

    // Yeni bisiklet ekler ve seçili istasyonun bisiklet sayısını 1 artırır
    private void ekle() {
        if (!GirisDogrulama.zorunluAlanDoluMu(txtKod.getText())) { // Kod boşsa uyarır
            JOptionPane.showMessageDialog(this, "Bisiklet kodu boş olamaz.");
            return;
        }
        Bisiklet b = new Bisiklet();
        b.bisikletKodu = txtKod.getText().trim();
        b.modelBilgisi = txtModel.getText().trim();
        b.durum = String.valueOf(cmbDurum.getSelectedItem());
        Istasyon st = seciliIstasyon();
        if (st != null) {
            b.bulunduguIstasyonId = st.id; // İstasyon seçildiyse ID'sini atar
        } else {
            b.bulunduguIstasyonId = -1;
        }
        b.kiralanmaSayisi = 0;
        servis.kaydet(b); // Bisikleti kaydeder

        // Eğer bir istasyona eklendiyse o istasyonun mevcut bisiklet sayısını 1 artırır
        if (st != null) {
            Istasyon ist = istasyonServisi.idIleGetir(st.id);
            ist.mevcutBisikletSayisi = ist.mevcutBisikletSayisi + 1;
            istasyonServisi.kaydet(ist);
        }

        yenile(); // Ekranı günceller
        temizle(); // Formu temizler
    }

    // Seçili bisikleti günceller; istasyonu değiştiyse eski ve yeni istasyon sayaçlarını düzeltir
    private void guncelle() {
        if (seciliId == -1) {
            JOptionPane.showMessageDialog(this, "Güncellemek için bir bisiklet seçin.");
            return;
        }
        Bisiklet b = servis.idIleGetir(seciliId);
        int eskiIstasyonId = b.bulunduguIstasyonId; // Eski istasyonu hatırla
        b.bisikletKodu = txtKod.getText().trim();
        b.modelBilgisi = txtModel.getText().trim();
        b.durum = String.valueOf(cmbDurum.getSelectedItem());
        Istasyon yeniSt = seciliIstasyon();
        int yeniIstasyonId = (yeniSt != null) ? yeniSt.id : -1;

        // İstasyon değiştiyse ve bisiklet kirada değilse istasyon sayaçlarını günceller
        if (eskiIstasyonId != yeniIstasyonId && !"Kirada".equals(b.durum)) {
            if (eskiIstasyonId != -1) { // Eski istasyondan 1 düşer
                Istasyon eski = istasyonServisi.idIleGetir(eskiIstasyonId);
                if (eski.id != -1 && eski.mevcutBisikletSayisi > 0) {
                    eski.mevcutBisikletSayisi = eski.mevcutBisikletSayisi - 1;
                    istasyonServisi.kaydet(eski);
                }
            }
            if (yeniIstasyonId != -1) { // Yeni istasyona 1 ekler
                Istasyon yeni = istasyonServisi.idIleGetir(yeniIstasyonId);
                if (yeni.id != -1) {
                    yeni.mevcutBisikletSayisi = yeni.mevcutBisikletSayisi + 1;
                    istasyonServisi.kaydet(yeni);
                }
            }
        }
        b.bulunduguIstasyonId = yeniIstasyonId;
        servis.kaydet(b); // Güncellenmiş bisikleti kaydeder
        yenile();
        temizle();
    }

    // Seçili bisikleti siler (kiradaysa engeller, istasyondaysa istasyon sayısını düşürür)
    private void sil() {
        if (seciliId == -1) {
            JOptionPane.showMessageDialog(this, "Silmek için bir bisiklet seçin.");
            return;
        }
        Bisiklet b = servis.idIleGetir(seciliId);
        if ("Kirada".equals(b.durum)) { // İş kuralı: Kiradaki bisiklet silinemez
            JOptionPane.showMessageDialog(this, "Kiradaki bisiklet silinemez.");
            return;
        }
        // Silinen bisiklet bir istasyondaysa o istasyonun sayacını 1 azaltır
        if (b.bulunduguIstasyonId != -1) {
            Istasyon st = istasyonServisi.idIleGetir(b.bulunduguIstasyonId);
            if (st.id != -1 && st.mevcutBisikletSayisi > 0) {
                st.mevcutBisikletSayisi = st.mevcutBisikletSayisi - 1;
                istasyonServisi.kaydet(st);
            }
        }
        b.silindiMi = true; // Silindi olarak işaretler ve kaydeder
        servis.kaydet(b);
        yenile();
        temizle();
    }

    // Bisikletin durumunu tek tıkla "Bakımda" veya "Müsait" yapar
    private void durumDegistir(String yeniDurum) {
        if (seciliId == -1) {
            JOptionPane.showMessageDialog(this, "Bir bisiklet seçin.");
            return;
        }
        Bisiklet b = servis.idIleGetir(seciliId);
        b.durum = yeniDurum;
        if ("Bakımda".equals(yeniDurum) && b.bulunduguIstasyonId != -1) {
            // Bakıma alınan bisikleti istasyondan çıkarır ve istasyon sayısını 1 azaltır
            Istasyon st = istasyonServisi.idIleGetir(b.bulunduguIstasyonId);
            if (st.id != -1 && st.mevcutBisikletSayisi > 0) {
                st.mevcutBisikletSayisi = st.mevcutBisikletSayisi - 1;
                istasyonServisi.kaydet(st);
            }
            b.bulunduguIstasyonId = -1;
        }
        servis.kaydet(b); // Değişikliği kaydeder
        yenile();
        temizle();
    }
}