package ui.paneller; // Bu dosya arayüz panellerinin bulunduğu pakettedir

// Tüm servisler, varlık sınıfları, tablo bağlayıcı ve Swing kütüphanelerini ekler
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
import java.util.ArrayList;
import java.util.List;

public class SorgulamaPaneli extends JPanel { // Sistemdeki verileri filtreleme, sıralama ve raporlama paneli
    // Verileri okumak için 4 servis nesnesini oluşturur
    private final BisikletServisi bisikletServisi = new BisikletServisi();
    private final IstasyonServisi istasyonServisi = new IstasyonServisi();
    private final KullaniciServisi kullaniciServisi = new KullaniciServisi();
    private final KiralamaServisi kiralamaServisi = new KiralamaServisi();

    // Filtreleme açılır kutuları ve sonuçların gösterileceği tablo
    private JComboBox<Istasyon> cmbIstasyon;
    private JComboBox<Kullanici> cmbKullanici;
    private JTable tablo;
    private DefaultTableModel model;

    // Yapıcı metod: Filtre alanlarını, rapor butonlarını ve tabloyu kurar
    public SorgulamaPaneli() {
        setLayout(new BorderLayout(5, 5)); // Ana düzeni BorderLayout yapar

        // --- 1. Üst Filtre Satırı (İstasyon ve Kullanıcı bazlı sorgular) ---
        JPanel filtre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtre.add(new JLabel("İstasyon:"));
        cmbIstasyon = new JComboBox<Istasyon>(); // İstasyon seçim kutusu
        filtre.add(cmbIstasyon);
        JButton btnIstasyonBisiklet = new JButton("İstasyondaki Bisikletler");
        filtre.add(btnIstasyonBisiklet);

        filtre.add(new JLabel("Kullanıcı:"));
        cmbKullanici = new JComboBox<Kullanici>(); // Kullanıcı seçim kutusu
        filtre.add(cmbKullanici);
        JButton btnKullaniciGecmis = new JButton("Kullanıcı Geçmişi");
        filtre.add(btnKullaniciGecmis);

        // --- 2. Hazır Rapor Butonları Satırı ---
        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEnCok = new JButton("En Çok Kiralanan Bisikletler");
        JButton btnBosYer = new JButton("Boş Yeri Olan İstasyonlar");
        JButton btnBakim = new JButton("Bakımdaki Bisikletler");
        JButton btnAktif = new JButton("Aktif Kiralamalar");
        JButton btnTumIstasyon = new JButton("Tüm İstasyonlar");
        JButton btnTumBisiklet = new JButton("Tüm Bisikletler");
        butonlar.add(btnEnCok);
        butonlar.add(btnBosYer);
        butonlar.add(btnBakim);
        butonlar.add(btnAktif);
        butonlar.add(btnTumIstasyon);
        butonlar.add(btnTumBisiklet);

        // Filtre ve buton satırlarını üst bölgede birleştirir
        JPanel ust = new JPanel(new BorderLayout());
        ust.add(filtre, BorderLayout.NORTH);
        ust.add(butonlar, BorderLayout.SOUTH);
        add(ust, BorderLayout.NORTH);

        // Sorgu sonuçlarının listeleneceği tabloyu orta kısma ekler
        tablo = new JTable();
        add(new JScrollPane(tablo), BorderLayout.CENTER);

        // Her butona tıklandığında ilgili sorgulama metodunu çalıştırır
        btnIstasyonBisiklet.addActionListener(e -> istasyondakiBisikletler());
        btnKullaniciGecmis.addActionListener(e -> kullaniciGecmisi());
        btnEnCok.addActionListener(e -> enCokKiralanan());
        btnBosYer.addActionListener(e -> bosYeriOlanIstasyonlar());
        btnBakim.addActionListener(e -> bakimdakiBisikletler());
        btnAktif.addActionListener(e -> aktifKiralamalar());
        btnTumIstasyon.addActionListener(e -> tumIstasyonlar());
        btnTumBisiklet.addActionListener(e -> tumBisikletler());

        yenileCombolar(); // Açılır kutuları verilerle doldurur
        tumIstasyonlar(); // Panel ilk açıldığında varsayılan olarak tüm istasyonları gösterir
    }

    // İstasyon ve kullanıcı açılır kutularını güncel verilerle doldurur
    private void yenileCombolar() {
        TabloBaglayici.istasyonComboBoxDoldur(cmbIstasyon, istasyonServisi.tumIstasyonlariGetir());
        TabloBaglayici.kullaniciComboBoxDoldur(cmbKullanici, kullaniciServisi.tumKullanicilariGetir());
    }

    // Seçilen istasyonda şu an bulunan bisikletleri filtreleyip tabloda gösterir
    private void istasyondakiBisikletler() {
        Istasyon st = (Istasyon) cmbIstasyon.getSelectedItem();
        if (st == null) return; // İstasyon seçilmediyse işlem yapmaz
        List<Bisiklet> sonuc = new ArrayList<Bisiklet>();
        for (Bisiklet b : bisikletServisi.tumBisikletleriGetir()) {
            if (b.silindiMi == true) continue; // Silinmişleri atlar
            if (b.bulunduguIstasyonId == st.id) sonuc.add(b); // İstasyon ID eşleşirse ekler
        }
        model = TabloBaglayici.bisikletTablosuOlustur(sonuc);
        tablo.setModel(model);
    }

    // Seçilen kullanıcının tüm kiralama geçmişini tabloda gösterir
    private void kullaniciGecmisi() {
        Kullanici k = (Kullanici) cmbKullanici.getSelectedItem();
        if (k == null) return; // Kullanıcı seçilmediyse işlem yapmaz
        model = TabloBaglayici.kiralamaTablosuOlustur(kiralamaServisi.kullaniciHareketleri(k.id));
        tablo.setModel(model);
    }

    // Bisikletleri kiralanma sayısına göre büyükten küçüğe sıralayıp tabloda gösterir
    private void enCokKiralanan() {
        List<Bisiklet> liste = new ArrayList<Bisiklet>();
        for (Bisiklet b : bisikletServisi.tumBisikletleriGetir()) {
            if (b.silindiMi == true) continue; // Silinmişleri atlar
            liste.add(b);
        }
        // Basit sıralama algoritması ile en çok kiralanandan en aza doğru sıralar
        for (int i = 0; i < liste.size(); i++) {
            for (int j = i + 1; j < liste.size(); j++) {
                if (liste.get(j).kiralanmaSayisi > liste.get(i).kiralanmaSayisi) {
                    Bisiklet tmp = liste.get(i); // Yer değiştirme (swap) işlemi
                    liste.set(i, liste.get(j));
                    liste.set(j, tmp);
                }
            }
        }
        model = TabloBaglayici.bisikletTablosuOlustur(liste);
        tablo.setModel(model);
    }

    // Kapasitesinde en az 1 boş yeri olan istasyonları filtreleyip gösterir
    private void bosYeriOlanIstasyonlar() {
        List<Istasyon> sonuc = new ArrayList<Istasyon>();
        for (Istasyon i : istasyonServisi.tumIstasyonlariGetir()) {
            if (i.silindiMi == true) continue;
            if (i.bosYerSayisiHesapla() > 0) sonuc.add(i); // Boş yeri varsa listeye ekler
        }
        model = TabloBaglayici.istasyonTablosuOlustur(sonuc);
        tablo.setModel(model);
    }

    // Sadece durumu "Bakımda" olan bisikletleri filtreleyip gösterir
    private void bakimdakiBisikletler() {
        List<Bisiklet> sonuc = new ArrayList<Bisiklet>();
        for (Bisiklet b : bisikletServisi.tumBisikletleriGetir()) {
            if (b.silindiMi == true) continue;
            if ("Bakımda".equals(b.durum)) sonuc.add(b); // Bakımdaysa listeye ekler
        }
        model = TabloBaglayici.bisikletTablosuOlustur(sonuc);
        tablo.setModel(model);
    }

    // Şu an iade edilmemiş (aktif) kiralamaları tabloda gösterir
    private void aktifKiralamalar() {
        model = TabloBaglayici.kiralamaTablosuOlustur(kiralamaServisi.aktifHareketleriGetir());
        tablo.setModel(model);
    }

    // Tüm istasyonları tabloda listeler
    private void tumIstasyonlar() {
        model = TabloBaglayici.istasyonTablosuOlustur(istasyonServisi.tumIstasyonlariGetir());
        tablo.setModel(model);
    }

    // Tüm bisikletleri tabloda listeler
    private void tumBisikletler() {
        model = TabloBaglayici.bisikletTablosuOlustur(bisikletServisi.tumBisikletleriGetir());
        tablo.setModel(model);
    }
}
