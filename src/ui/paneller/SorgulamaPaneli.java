 package ui.paneller; // Bu dosya arayüz panellerinin bulunduğu pakettedir

import bal.servisler.BisikletServisi; // Bisiklet verilerini okumak için servisi içe aktarır
import bal.servisler.IstasyonServisi; // İstasyon verilerini okumak için servisi içe aktarır
import bal.servisler.KiralamaServisi; // Kiralama hareketlerini okumak için servisi içe aktarır
import bal.servisler.KullaniciServisi; // Kullanıcı verilerini okumak için servisi içe aktarır
import bal.varliklar.Bisiklet; // Bisiklet varlık sınıfını içe aktarır
import bal.varliklar.Istasyon; // İstasyon varlık sınıfını içe aktarır
import bal.varliklar.Kullanici; // Kullanıcı varlık sınıfını içe aktarır
import bal.veri_baglama.TabloBaglayici; // Verileri tablo ve açılır kutulara bağlayan sınıfı içe aktarır

import javax.swing.*; // Swing arayüz bileşenlerini (JPanel, JButton, JTable vb.) içe aktarır
import javax.swing.border.EmptyBorder; // Bileşen içi boşluk (padding) vermek için içe aktarır
import javax.swing.table.DefaultTableCellRenderer; // Hücre ortalama ve renkli rozet çizimi için içe aktarır
import javax.swing.table.DefaultTableModel; // Tablo veri modelini içe aktarır
import java.awt.*; // Düzen, renk, grafik ve yazı tipi sınıflarını içe aktarır
import java.util.ArrayList; // Dinamik liste veri yapısını içe aktarır
import java.util.List; // Liste arayüzünü içe aktarır
import java.util.PriorityQueue; // En çok kiralananları sıralayan Max-Heap öncelik kuyruğunu içe aktarır

public class SorgulamaPaneli extends JPanel { // Modern tasarımlı raporlama ve veri yapıları sorgulama paneli
    // Verileri JSON dosyalarından okuyan 4 servis nesnesi
    private final BisikletServisi bisikletServisi = new BisikletServisi();
    private final IstasyonServisi istasyonServisi = new IstasyonServisi();
    private final KullaniciServisi kullaniciServisi = new KullaniciServisi();
    private final KiralamaServisi kiralamaServisi = new KiralamaServisi();

    // Filtreleme açılır kutuları, aktif rapor başlığı ve sonuç tablosu
    private JComboBox<Istasyon> cmbIstasyon; // İstasyon seçim kutusu
    private JComboBox<Kullanici> cmbKullanici; // Kullanıcı seçim kutusu
    private JLabel lblAktifRapor; // Tablo üstünde aktif rapor adını gösterir
    private JTable tablo; // Sorgu sonuçlarının listelendiği ana tablo
    private DefaultTableModel model; // Tablonun veri modeli
    private String sonRaporTuru = "TUM_ISTASYONLAR"; // Sekmeye geri dönüldüğünde hangi raporun yenileneceğini hatırlar

    public SorgulamaPaneli() { // Panel ilk açıldığında filtre kartını, butonları ve tabloyu kurar
        setLayout(new BorderLayout(12, 12)); // Ana düzeni BorderLayout yapar, aralarına 12 piksel boşluk bırakır
        setBorder(new EmptyBorder(4, 0, 0, 0)); // Üstten 4 piksel iç boşluk verir

        // --- ÜST KART: Filtreler ve Hazır Rapor Butonları ---
        JPanel ustKart = new JPanel(new BorderLayout(0, 10)); // İki satır arasına 10 piksel dikey boşluk koyar
        ustKart.setBorder(BorderFactory.createCompoundBorder( // Karta ince kenarlık ve iç boşluk ekler
            BorderFactory.createLineBorder(new Color(128, 128, 128, 60), 1, true),
            new EmptyBorder(12, 14, 12, 14)
        ));

        // 1. Satır: İstasyon ve Kullanıcı bazlı dinamik filtreler
        JPanel filtreSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtreSatiri.add(new JLabel("İstasyon:"));
        cmbIstasyon = new JComboBox<>(); // İstasyon seçim kutusunu oluşturur
        cmbIstasyon.setPreferredSize(new Dimension(170, 30)); // Kutu genişliğini 170 piksel yapar
        filtreSatiri.add(cmbIstasyon);

        JButton btnIstasyonBisiklet = new JButton("İstasyondaki Bisikletler"); // Seçili istasyondaki bisikletleri sorgular
        filtreSatiri.add(btnIstasyonBisiklet);

        filtreSatiri.add(Box.createHorizontalStrut(10)); // İki filtre grubu arasına boşluk koyar
        filtreSatiri.add(new JLabel("Kullanıcı:"));
        cmbKullanici = new JComboBox<>(); // Kullanıcı seçim kutusunu oluşturur
        cmbKullanici.setPreferredSize(new Dimension(170, 30)); // Kutu genişliğini 170 piksel yapar
        filtreSatiri.add(cmbKullanici);

        JButton btnKullaniciGecmis = new JButton("Kullanıcı Geçmişi"); // Seçili kullanıcının geçmişini sorgular
        filtreSatiri.add(btnKullaniciGecmis);

        JButton btnYenile = new JButton("Yenile"); // Listeleri ve aktif raporu manuel olarak tazeler
        filtreSatiri.add(btnYenile);

        // 2. Satır: Hazır Rapor ve PriorityQueue (Max-Heap) Butonları
        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnEnCok = new JButton("En Çok Kiralananlar (PriorityQueue)"); // Max-Heap sıralama butonu
        btnEnCok.putClientProperty("JButton.buttonType", "default"); // Ana vurgu butonu görünümü verir
        JButton btnBosYer = new JButton("Boş Yeri Olan İstasyonlar");
        JButton btnBakim = new JButton("Bakımdaki Bisikletler");
        JButton btnAktif = new JButton("Aktif Kiralamalar");
        JButton btnTumIstasyon = new JButton("Tüm İstasyonlar");
        JButton btnTumBisiklet = new JButton("Tüm Bisikletler");

        butonSatiri.add(btnEnCok);
        butonSatiri.add(btnBosYer);
        butonSatiri.add(btnBakim);
        butonSatiri.add(btnAktif);
        butonSatiri.add(btnTumIstasyon);
        butonSatiri.add(btnTumBisiklet);

        ustKart.add(filtreSatiri, BorderLayout.NORTH); // Filtre satırını üst kartın tepesine koyar
        ustKart.add(butonSatiri, BorderLayout.SOUTH); // Rapor butonlarını üst kartın altına koyar
        add(ustKart, BorderLayout.NORTH); // Üst kartı panelin üstüne ekler

        // --- ORTA ALAN: Aktif Rapor Başlığı + Sonuç Tablosu ---
        JPanel ortaPanel = new JPanel(new BorderLayout(0, 8));
        lblAktifRapor = new JLabel("Aktif Rapor: Tüm İstasyonlar"); // Varsayılan başlık
        lblAktifRapor.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Kalın 14 punto başlık
        ortaPanel.add(lblAktifRapor, BorderLayout.NORTH);

        tablo = new JTable(); // Sonuç tablosunu oluşturur
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Tek satır seçimine izin verir
        tablo.setRowHeight(36); // Renkli durum rozetlerinin rahat sığması için satır yüksekliğini ayarlar
        tablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13)); // Sütun başlıklarını kalın yapar
        JScrollPane scroll = new JScrollPane(tablo); // Kaydırma çubuğu ekler
        scroll.setBorder(BorderFactory.createLineBorder(new Color(128, 128, 128, 60), 1, true));
        ortaPanel.add(scroll, BorderLayout.CENTER);
        add(ortaPanel, BorderLayout.CENTER);

        // Buton tıklama olaylarını ilgili sorgu metotlarına bağlar
        btnIstasyonBisiklet.addActionListener(e -> istasyondakiBisikletler());
        btnKullaniciGecmis.addActionListener(e -> kullaniciGecmisi());
        btnYenile.addActionListener(e -> yenile());
        btnEnCok.addActionListener(e -> enCokKiralanan());
        btnBosYer.addActionListener(e -> bosYeriOlanIstasyonlar());
        btnBakim.addActionListener(e -> bakimdakiBisikletler());
        btnAktif.addActionListener(e -> aktifKiralamalar());
        btnTumIstasyon.addActionListener(e -> tumIstasyonlar());
        btnTumBisiklet.addActionListener(e -> tumBisikletler());

        yenile(); // Panel ilk açıldığında açılır kutuları ve varsayılan raporu doldurur
    }

    // Sekme açıldığında AnaEkranFormu tarafından otomatik çağrılır; listeleri ve aktif raporu günceller
    public void yenile() {
        yenileCombolar(); // İstasyon ve kullanıcı seçim kutularını güncel verilerle yeniler
        switch (sonRaporTuru) { // Son açık olan raporu güncel verilerle tekrar çalıştırır
            case "ISTASYON_BISIKLET": istasyondakiBisikletler(); break;
            case "KULLANICI_GECMIS": kullaniciGecmisi(); break;
            case "EN_COK": enCokKiralanan(); break;
            case "BOS_YER": bosYeriOlanIstasyonlar(); break;
            case "BAKIM": bakimdakiBisikletler(); break;
            case "AKTIF": aktifKiralamalar(); break;
            case "TUM_BISIKLETLER": tumBisikletler(); break;
            default: tumIstasyonlar(); break;
        }
    }

    // Açılır kutuları güncel verilerle doldururken önceki seçili öğeyi korumaya çalışır
    private void yenileCombolar() {
        Istasyon eskiIst = (Istasyon) cmbIstasyon.getSelectedItem(); // Önceki seçili istasyonu saklar
        Kullanici eskiKul = (Kullanici) cmbKullanici.getSelectedItem(); // Önceki seçili kullanıcıyı saklar

        TabloBaglayici.istasyonComboBoxDoldur(cmbIstasyon, istasyonServisi.tumIstasyonlariGetir()); // İstasyonları yükler
        TabloBaglayici.kullaniciComboBoxDoldur(cmbKullanici, kullaniciServisi.tumKullanicilariGetir()); // Kullanıcıları yükler

        if (eskiIst != null) { // Önceki istasyon hâlâ listedeyse tekrar seçili hale getirir
            for (int i = 0; i < cmbIstasyon.getItemCount(); i++) {
                if (cmbIstasyon.getItemAt(i).id == eskiIst.id) {
                    cmbIstasyon.setSelectedIndex(i);
                    break;
                }
            }
        }
        if (eskiKul != null) { // Önceki kullanıcı hâlâ listedeyse tekrar seçili hale getirir
            for (int i = 0; i < cmbKullanici.getItemCount(); i++) {
                if (cmbKullanici.getItemAt(i).id == eskiKul.id) {
                    cmbKullanici.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    // Tablodaki tüm hücreleri ortalar ve "Durum" sütunu varsa renkli hap rozet (badge) uygular
    private void tabloStiliniUygula() {
        DefaultTableCellRenderer ortali = new DefaultTableCellRenderer(); // Genel hücre ortalama çizicisi
        ortali.setHorizontalAlignment(SwingConstants.CENTER); // Hücreleri sütun başlıklarının tam altına ortalar

        for (int i = 0; i < tablo.getColumnCount(); i++) { // Tüm sütunları sırayla kontrol eder
            String sutunAdi = tablo.getColumnName(i).toLowerCase(); // Sütun adını küçük harfe çevirir
            if (sutunAdi.contains("durum")) { // "Durum" sütunuysa renkli rozet çizicisini bağlar
                tablo.getColumnModel().getColumn(i).setCellRenderer(new DurumRozetRenderer());
            } else { // Diğer tüm sütunları ortalar
                tablo.getColumnModel().getColumn(i).setCellRenderer(ortali);
            }
        }
    }

    // Seçilen istasyonda şu an bulunan bisikletleri filtreleyip tabloda gösterir
    private void istasyondakiBisikletler() {
        sonRaporTuru = "ISTASYON_BISIKLET"; // Aktif rapor türünü kaydeder
        Istasyon st = (Istasyon) cmbIstasyon.getSelectedItem();
        if (st == null) {
            tumIstasyonlar(); // Seçili istasyon yoksa varsayılan rapora döner
            return;
        }
        List<Bisiklet> sonuc = new ArrayList<>();
        for (Bisiklet b : bisikletServisi.tumBisikletleriGetir()) {
            if (b.silindiMi) continue; // Silinmiş kayıtları atlar
            if (b.bulunduguIstasyonId == st.id) sonuc.add(b); // İstasyon ID eşleşirse ekler
        }
        lblAktifRapor.setText("Aktif Rapor: " + st.istasyonAdi + " İstasyonundaki Bisikletler (" + sonuc.size() + ")");
        model = TabloBaglayici.bisikletTablosuOlustur(sonuc);
        tablo.setModel(model);
        tabloStiliniUygula(); // Ortalama ve renkli durum rozetlerini uygular
    }

    // Seçilen kullanıcının tüm kiralama ve iade geçmişini tabloda gösterir
    private void kullaniciGecmisi() {
        sonRaporTuru = "KULLANICI_GECMIS"; // Aktif rapor türünü kaydeder
        Kullanici k = (Kullanici) cmbKullanici.getSelectedItem();
        if (k == null) {
            tumIstasyonlar(); // Seçili kullanıcı yoksa varsayılan rapora döner
            return;
        }
        lblAktifRapor.setText("Aktif Rapor: Kullanıcı Kiralama Geçmişi — " + k.adSoyad);
        model = TabloBaglayici.kiralamaTablosuOlustur(kiralamaServisi.kullaniciHareketleri(k.id));
        tablo.setModel(model);
        tabloStiliniUygula();
    }

    // PriorityQueue (Max-Heap) kullanarak bisikletleri kiralanma sayısına göre büyükten küçüğe sıralar
    private void enCokKiralanan() {
        sonRaporTuru = "EN_COK"; // Aktif rapor türünü kaydeder
        PriorityQueue<Bisiklet> oncelikKuyrugu = new PriorityQueue<>( // Kiralanma sayısı yüksek olana öncelik veren Max-Heap
            (b1, b2) -> Integer.compare(b2.kiralanmaSayisi, b1.kiralanmaSayisi)
        );
        for (Bisiklet b : bisikletServisi.tumBisikletleriGetir()) { // Aktif tüm bisikletleri kuyruğa ekler — O(n log n)
            if (b.silindiMi) continue;
            oncelikKuyrugu.offer(b);
        }
        List<Bisiklet> siraliListe = new ArrayList<>(); // En çok kiralanandan başlayarak poll() ile sıralı listeye çeker
        while (!oncelikKuyrugu.isEmpty()) {
            siraliListe.add(oncelikKuyrugu.poll());
        }
        lblAktifRapor.setText("Aktif Rapor: En Çok Kiralanan Bisikletler (PriorityQueue / Max-Heap)");
        model = TabloBaglayici.bisikletTablosuOlustur(siraliListe);
        tablo.setModel(model);
        tabloStiliniUygula();
    }

    // Kapasitesinde en az 1 boş yeri olan istasyonları filtreleyip gösterir
    private void bosYeriOlanIstasyonlar() {
        sonRaporTuru = "BOS_YER"; // Aktif rapor türünü kaydeder
        List<Istasyon> sonuc = new ArrayList<>();
        for (Istasyon i : istasyonServisi.tumIstasyonlariGetir()) {
            if (i.silindiMi) continue;
            if (i.bosYerSayisiHesapla() > 0) sonuc.add(i); // Boş yeri varsa listeye ekler
        }
        lblAktifRapor.setText("Aktif Rapor: Boş Yeri Olan İstasyonlar (" + sonuc.size() + ")");
        model = TabloBaglayici.istasyonTablosuOlustur(sonuc);
        tablo.setModel(model);
        tabloStiliniUygula();
    }

    // Sadece durumu "Bakımda" olan bisikletleri filtreleyip gösterir
    private void bakimdakiBisikletler() {
        sonRaporTuru = "BAKIM"; // Aktif rapor türünü kaydeder
        List<Bisiklet> sonuc = new ArrayList<>();
        for (Bisiklet b : bisikletServisi.tumBisikletleriGetir()) {
            if (b.silindiMi) continue;
            if ("Bakımda".equals(b.durum)) sonuc.add(b);
        }
        lblAktifRapor.setText("Aktif Rapor: Bakımdaki Bisikletler (" + sonuc.size() + ")");
        model = TabloBaglayici.bisikletTablosuOlustur(sonuc);
        tablo.setModel(model);
        tabloStiliniUygula();
    }

    // Şu an iade edilmemiş (aktif) kiralamaları tabloda gösterir
    private void aktifKiralamalar() {
        sonRaporTuru = "AKTIF"; // Aktif rapor türünü kaydeder
        lblAktifRapor.setText("Aktif Rapor: Devam Eden Aktif Kiralamalar");
        model = TabloBaglayici.kiralamaTablosuOlustur(kiralamaServisi.aktifHareketleriGetir());
        tablo.setModel(model);
        tabloStiliniUygula();
    }

    // Tüm istasyonları tabloda listeler
    private void tumIstasyonlar() {
        sonRaporTuru = "TUM_ISTASYONLAR"; // Aktif rapor türünü kaydeder
        lblAktifRapor.setText("Aktif Rapor: Tüm İstasyonlar");
        model = TabloBaglayici.istasyonTablosuOlustur(istasyonServisi.tumIstasyonlariGetir());
        tablo.setModel(model);
        tabloStiliniUygula();
    }

    // Tüm bisikletleri tabloda listeler
    private void tumBisikletler() {
        sonRaporTuru = "TUM_BISIKLETLER"; // Aktif rapor türünü kaydeder
        lblAktifRapor.setText("Aktif Rapor: Tüm Bisikletler");
        model = TabloBaglayici.bisikletTablosuOlustur(bisikletServisi.tumBisikletleriGetir());
        tablo.setModel(model);
        tabloStiliniUygula();
    }

    // Tablodaki "Durum" sütununu yuvarlatılmış renkli hap rozet (badge) olarak çizen sınıf
    private static class DurumRozetRenderer extends DefaultTableCellRenderer {
        private String metin = ""; // Hücrede gösterilecek durum metni
        private Color rozetRengi = new Color(100, 116, 139); // Varsayılan rozet rengi

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column); // Satır seçim rengini korur
            metin = (value != null) ? value.toString() : ""; // Durum metnini alır

            if ("Müsait".equalsIgnoreCase(metin)) { // Müsait için yeşil rozet
                rozetRengi = new Color(30, 142, 96);
            } else if ("Kirada".equalsIgnoreCase(metin)) { // Kirada için mavi rozet
                rozetRengi = new Color(56, 128, 224);
            } else if ("Bakımda".equalsIgnoreCase(metin)) { // Bakımda için sıcak turuncu rozet
                rozetRengi = new Color(180, 125, 42);
            } else if ("Aktif".equalsIgnoreCase(metin)) { // Aktif kiralama için mavi rozet
                rozetRengi = new Color(56, 128, 224);
            } else if ("Tamamlandı".equalsIgnoreCase(metin) || "İade Edildi".equalsIgnoreCase(metin)) { // Tamamlanan için yeşil rozet
                rozetRengi = new Color(30, 142, 96);
            } else {
                rozetRengi = new Color(100, 116, 139);
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g); // Hücre arka planını çizer
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // Pürüzsüz yuvarlak kenar

            int rozetGenislik = Math.max(82, g2.getFontMetrics(new Font("Segoe UI", Font.BOLD, 12)).stringWidth(metin) + 22); // Metne göre rozet genişliği
            int rozetYukseklik = 24; // Sabit rozet yüksekliği
            int x = (getWidth() - rozetGenislik) / 2; // Rozeti hücrede yatay ortalar
            int y = (getHeight() - rozetYukseklik) / 2; // Rozeti hücrede dikey ortalar

            g2.setColor(rozetRengi);
            g2.fillRoundRect(x, y, rozetGenislik, rozetYukseklik, 12, 12); // Yuvarlatılmış hap rozetini çizer

            g2.setColor(Color.WHITE); // Rozet içi metni beyaz yapar
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12)); // Kalın 12 punto yazı tipi
            FontMetrics fm = g2.getFontMetrics(); // Metni rozet içine tam ortalamak için ölçü alır
            int metinX = x + (rozetGenislik - fm.stringWidth(metin)) / 2;
            int metinY = y + ((rozetYukseklik - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(metin, metinX, metinY); // Durum metnini rozetin tam ortasına yazar
            g2.dispose();
        }
    }
}