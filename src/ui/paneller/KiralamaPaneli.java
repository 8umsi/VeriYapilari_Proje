package ui.paneller; // Bu dosya arayüz panellerinin bulunduğu pakettedir

// Kiralama, kullanıcı, bisiklet ve istasyon servisleri ile varlık ve Swing kütüphanelerini ekler
import bal.servisler.BisikletServisi;
import bal.servisler.IstasyonServisi;
import bal.servisler.KiralamaServisi;
import bal.servisler.KullaniciServisi;
import bal.varliklar.Bisiklet;
import bal.varliklar.Istasyon;
import bal.varliklar.Kullanici;
import bal.veri_baglama.TabloBaglayici;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class KiralamaPaneli extends JPanel { // Bisiklet kiralama ve iade işlemlerinin yapıldığı arayüz paneli
    // İş mantığını yürüten 4 servis nesnesini oluşturur
    private final KiralamaServisi kiralamaServisi = new KiralamaServisi();
    private final KullaniciServisi kullaniciServisi = new KullaniciServisi();
    private final BisikletServisi bisikletServisi = new BisikletServisi();
    private final IstasyonServisi istasyonServisi = new IstasyonServisi();

    // Kiralama ve iade için açılır listeler (ComboBox) ve geçmiş tablosu
    private JComboBox<Kullanici> cmbKullanici;
    private JComboBox<Bisiklet> cmbBisiklet;
    private JComboBox<Istasyon> cmbBaslangicIstasyon;
    private JComboBox<Bisiklet> cmbIadeBisiklet;
    private JComboBox<Istasyon> cmbIadeIstasyon;
    private JTable tablo;
    private DefaultTableModel model;

    // Yapıcı metod: Kiralama ve iade formlarını, tabloyu ve olayları (event) kurar
    public KiralamaPaneli() {
        setLayout(new BorderLayout(5, 5)); // Ana düzeni BorderLayout yapar

        // --- 1. Kiralama Formu (Üstte) ---
        JPanel kiralaForm = new JPanel(new GridLayout(4, 2, 5, 5));
        kiralaForm.setBorder(BorderFactory.createTitledBorder("Kiralama")); // Çerçeve başlığı ekler
        kiralaForm.add(new JLabel("Kullanıcı:"));
        cmbKullanici = new JComboBox<Kullanici>(); // Kullanıcı seçim kutusu
        kiralaForm.add(cmbKullanici);
        kiralaForm.add(new JLabel("Bisiklet (Müsait):"));
        cmbBisiklet = new JComboBox<Bisiklet>(); // Sadece müsait bisikletlerin listesi
        kiralaForm.add(cmbBisiklet);
        kiralaForm.add(new JLabel("Başlangıç İstasyonu:"));
        cmbBaslangicIstasyon = new JComboBox<Istasyon>(); // Bisikletin alınacağı istasyon
        kiralaForm.add(cmbBaslangicIstasyon);
        JButton btnKirala = new JButton("Kirala");
        kiralaForm.add(new JLabel("")); // Sol hücreyi boş bırakır
        kiralaForm.add(btnKirala);

        // --- 2. İade Formu ---
        JPanel iadeForm = new JPanel(new GridLayout(3, 2, 5, 5));
        iadeForm.setBorder(BorderFactory.createTitledBorder("İade")); // Çerçeve başlığı ekler
        iadeForm.add(new JLabel("Kiradaki Bisiklet:"));
        cmbIadeBisiklet = new JComboBox<Bisiklet>(); // Sadece kirada olan bisikletlerin listesi
        iadeForm.add(cmbIadeBisiklet);
        iadeForm.add(new JLabel("İade İstasyonu:"));
        cmbIadeIstasyon = new JComboBox<Istasyon>(); // Bisikletin bırakılacağı istasyon
        iadeForm.add(cmbIadeIstasyon);
        JButton btnIade = new JButton("İade Et");
        iadeForm.add(new JLabel("")); // Sol hücreyi boş bırakır
        iadeForm.add(btnIade);

        // Kiralama ve iade formlarını alt alta üst bölgeye yerleştirir
        JPanel ust = new JPanel(new GridLayout(2, 1, 5, 5));
        ust.add(kiralaForm);
        ust.add(iadeForm);
        add(ust, BorderLayout.NORTH);

        // Kiralama hareketlerinin listeleneceği tabloyu orta kısma ekler
        tablo = new JTable();
        add(new JScrollPane(tablo), BorderLayout.CENTER);

        // Alt kısma listeleri ve tabloyu tazeleyen "Yenile" butonunu ekler
        JButton btnYenile = new JButton("Yenile");
        JPanel alt = new JPanel(new FlowLayout(FlowLayout.LEFT));
        alt.add(btnYenile);
        add(alt, BorderLayout.SOUTH);

        // Buton tıklama olaylarını ilgili metodlara bağlar
        btnKirala.addActionListener(e -> kirala());
        btnIade.addActionListener(e -> iade());
        btnYenile.addActionListener(e -> yenile());

        // Müsait bisiklet seçildiğinde, o bisikletin bulunduğu istasyonu otomatik seçer
        cmbBisiklet.addActionListener(e -> {
            Bisiklet b = (Bisiklet) cmbBisiklet.getSelectedItem();
            if (b != null) {
                for (int i = 0; i < cmbBaslangicIstasyon.getItemCount(); i++) {
                    Istasyon st = cmbBaslangicIstasyon.getItemAt(i);
                    if (st.id == b.bulunduguIstasyonId) { // İstasyon ID eşleşirse
                        cmbBaslangicIstasyon.setSelectedIndex(i); // Otomatik seç
                        return;
                    }
                }
            }
        });

        yenile(); // Panel açıldığında tüm listeleri ve tabloyu doldurur
    }

    // Tüm açılır kutuları ve kiralama tablosunu güncel verilerle yeniler
    private void yenile() {
        // Kullanıcı listesini doldurur
        TabloBaglayici.kullaniciComboBoxDoldur(cmbKullanici, kullaniciServisi.tumKullanicilariGetir());

        // Sadece durumu "Müsait" olan (ve silinmemiş) bisikletleri kiralama kutusuna ekler
        cmbBisiklet.removeAllItems();
        List<Bisiklet> tumB = bisikletServisi.tumBisikletleriGetir();
        for (Bisiklet b : tumB) {
            if (b.silindiMi == true) continue;
            if ("Müsait".equals(b.durum)) cmbBisiklet.addItem(b);
        }

        // Sadece durumu "Kirada" olan (ve silinmemiş) bisikletleri iade kutusuna ekler
        cmbIadeBisiklet.removeAllItems();
        for (Bisiklet b : tumB) {
            if (b.silindiMi == true) continue;
            if ("Kirada".equals(b.durum)) cmbIadeBisiklet.addItem(b);
        }

        // Başlangıç ve iade istasyon kutularını doldurur
        List<Istasyon> istler = istasyonServisi.tumIstasyonlariGetir();
        TabloBaglayici.istasyonComboBoxDoldur(cmbBaslangicIstasyon, istler);
        TabloBaglayici.istasyonComboBoxDoldur(cmbIadeIstasyon, istler);

        // Kiralama hareketleri tablosunu günceller
        model = TabloBaglayici.kiralamaTablosuOlustur(kiralamaServisi.tumHareketleriGetir());
        tablo.setModel(model);
    }

    // Seçilen kullanıcı, müsait bisiklet ve istasyon ile kiralama işlemini başlatır
    private void kirala() {
        Kullanici k = (Kullanici) cmbKullanici.getSelectedItem();
        Bisiklet b = (Bisiklet) cmbBisiklet.getSelectedItem();
        Istasyon st = (Istasyon) cmbBaslangicIstasyon.getSelectedItem();
        if (k == null || b == null || st == null) { // Eksik seçim varsa uyarır
            JOptionPane.showMessageDialog(this, "Tüm alanları seçin.");
            return;
        }
        boolean ok = kiralamaServisi.kirala(k.id, b.bisikletKodu, st.id); // Servis üzerinden kiralar
        if (!ok) {
            JOptionPane.showMessageDialog(this, "Kiralama başarısız.");
        } else {
            JOptionPane.showMessageDialog(this, "Kiralama başarılı.");
        }
        yenile(); // Listeleri ve tabloyu günceller
    }

    // Kiradaki bisikleti seçilen istasyona iade eder
    private void iade() {
        Bisiklet b = (Bisiklet) cmbIadeBisiklet.getSelectedItem();
        Istasyon st = (Istasyon) cmbIadeIstasyon.getSelectedItem();
        if (b == null || st == null) { // Eksik seçim varsa uyarır
            JOptionPane.showMessageDialog(this, "Tüm alanları seçin.");
            return;
        }
        if (st.mevcutBisikletSayisi >= st.kapasite) { // İstasyon doluysa iadeyi engeller
            JOptionPane.showMessageDialog(this, "İstasyon dolu, iade edilemez.");
            return;
        }
        boolean ok = kiralamaServisi.iadeEt(b.bisikletKodu, st.id); // Servis üzerinden iade eder
        if (!ok) {
            JOptionPane.showMessageDialog(this, "İade başarısız.");
        } else {
            JOptionPane.showMessageDialog(this, "İade başarılı.");
        }
        yenile(); // Listeleri ve tabloyu günceller
    }
}