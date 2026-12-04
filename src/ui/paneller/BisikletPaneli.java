 package ui.paneller; // Bisiklet ekranı bu pakette yer alır

import bal.servisler.BisikletServisi; // Bisiklet verilerini yöneten servis
import bal.servisler.IstasyonServisi; // İstasyon verilerini ve sayaçlarını yöneten servis
import bal.servisler.VeriYapilariYoneticisi; // HashMap, Queue ve Stack yöneticisi
import bal.varliklar.Bisiklet; // Bisiklet varlık sınıfı
import bal.varliklar.Istasyon; // İstasyon varlık sınıfı
import bal.veri_baglama.TabloBaglayici; // İstasyon listesini ComboBox'a dolduran yardımcı
import ui.dogrulama.GirisDogrulama; // Boş alan kontrolü yardımcı sınıfı

import javax.swing.*; // Swing arayüz bileşenleri
import javax.swing.border.EmptyBorder; // İç boşluk ayarı için
import javax.swing.event.DocumentEvent; // Arama kutusu değişiklik olayı
import javax.swing.event.DocumentListener; // Arama kutusunu dinlemek için
import javax.swing.table.DefaultTableCellRenderer; // Tablo hücrelerini ortalamak ve renklendirmek için
import javax.swing.table.DefaultTableModel; // Tablo veri modeli
import javax.swing.table.TableRowSorter; // Anlık arama ve sıralama aracı
import javax.swing.text.AbstractDocument; // Metin kutusuna belge filtresi eklemek için
import javax.swing.text.AttributeSet; // Metin özelliklerini tutan sınıf
import javax.swing.text.BadLocationException; // Geçersiz konum hatası
import javax.swing.text.DocumentFilter; // Yazarken karakter sınırını denetleyen sınıf
import java.awt.*; // Layout, renk, yazı tipi ve 2D çizim sınıfları
import java.awt.event.MouseAdapter; // Çift tıklama olayını dinlemek için
import java.awt.event.MouseEvent; // Fare tıklama olayı
import java.awt.geom.Path2D; // Mini trend grafiklerini çizmek için
import java.text.DecimalFormat; // Gelir tutarını ₺12.450 şeklinde yazmak için
import java.text.DecimalFormatSymbols; // Türkçe binlik ayraç (nokta) ayarı
import java.time.LocalDateTime; // Güncel tarih ve saati almak için
import java.time.format.DateTimeFormatter; // Tarih-saat formatlayıcı
import java.util.ArrayList; // Dinamik liste sınıfı
import java.util.HashMap; // ID ile son işlem zamanını tutmak için
import java.util.List; // Liste arayüzü
import java.util.Map; // Map arayüzü
import java.util.regex.Pattern; // Arama metnini güvenli hale getirmek için

public class BisikletPaneli extends JPanel { // Bisiklet yönetim ekranı
    private static final int MAX_KOD_UZUNLUK = 10; // Bisiklet kodu için maksimum karakter sınırı
    private static final int MAX_MODEL_UZUNLUK = 25; // Model bilgisi için maksimum karakter sınırı
    private static final int KIRALAMA_BIRIM_UCRET = 50; // Gelir hesabında tek kiralama ücreti (TL)
    private static final DateTimeFormatter TARIH_SAAT_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"); // Tablo tarih-saat biçimi
    private static final DateTimeFormatter SAAT_FORMATI = DateTimeFormatter.ofPattern("HH:mm:ss"); // Stack saat biçimi
    private static final Map<Integer, String> SON_ISLEM_ZAMANLARI = new HashMap<>(); // Bisiklet ID'sine göre son işlem zamanı

    private final BisikletServisi servis = new BisikletServisi(); // Bisiklet servis nesnesi
    private final IstasyonServisi istasyonServisi = new IstasyonServisi(); // İstasyon servis nesnesi
    private final List<Bisiklet> gorunenBisikletler = new ArrayList<>(); // Tablo satırlarıyla eşleşen aktif bisikletler

    private JTextField txtArama; // Üstteki arama kutusu
    private JTable tablo; // Bisiklet listesi tablosu
    private DefaultTableModel model; // Tablo veri modeli
    private TableRowSorter<DefaultTableModel> siralayici; // Tablo filtreleme yöneticisi
    private JLabel lblSonucSatiri; // Tablo altında özet sonucu ve son zamanı gösteren etiket

    private JLabel lblKpiMusait; // Müsait bisiklet sayısı
    private JLabel lblKpiKirada; // Kiradaki bisiklet sayısı
    private JLabel lblKpiBakimda; // Bakımdaki bisiklet sayısı
    private JLabel lblKpiGelir; // Toplam gelir sonucu

    private DefaultListModel<String> kuyrukListeModeli; // Queue listesi modeli
    private DefaultListModel<String> stackListeModeli; // Stack listesi modeli

    public BisikletPaneli() { // Panel açıldığında düzeni kuran kurucu metot
        setLayout(new BorderLayout(14, 14)); // Ana düzen ve bileşen boşlukları
        setBorder(new EmptyBorder(4, 0, 0, 0)); // Üstten hafif iç boşluk

        JPanel ustAlan = new JPanel(new BorderLayout(0, 14)); // Üst arama çubuğu ve KPI kartları kapsayıcısı
        ustAlan.setOpaque(false); // Arka planı tema rengine bırakır
        ustAlan.add(ustAramaVeEkleCubuguOlustur(), BorderLayout.NORTH); // Arama ve "+ Yeni Bisiklet" butonu
        ustAlan.add(kpiKartlariOlustur(), BorderLayout.CENTER); // 4 adet KPI kartı
        add(ustAlan, BorderLayout.NORTH); // Üst alanı ana panele ekler

        JPanel ortaAlan = new JPanel(new BorderLayout(14, 0)); // Sol tablo ve sağ veri yapıları alanı
        ortaAlan.setOpaque(false); // Arka planı tema rengine bırakır
        ortaAlan.add(solTabloAlaniOlustur(), BorderLayout.CENTER); // Tablo ve işlem butonları
        ortaAlan.add(sagVeriYapilariPaneliOlustur(), BorderLayout.EAST); // Queue ve Stack kartları
        add(ortaAlan, BorderLayout.CENTER); // Orta alanı ana panele ekler

        yenile(); // İlk açılışta verileri yükler
    }

    // Arama kutusu ve yeni bisiklet ekleme butonunu oluşturur
    private JPanel ustAramaVeEkleCubuguOlustur() {
        JPanel bar = new JPanel(new BorderLayout(12, 0)); // Yatay düzen
        bar.setOpaque(false); // Arka planı şeffaf bırakır

        txtArama = new JTextField(); // Arama kutusunu oluşturur
        txtArama.setPreferredSize(new Dimension(0, 38)); // Kutu yüksekliği
        txtArama.putClientProperty("JTextField.placeholderText", "  Kod, model, istasyon veya tarih ara..."); // İpucu metni
        karakterSiniriEkle(txtArama, 30, false); // Arama kutusuna 30 karakter sınırı
        txtArama.getDocument().addDocumentListener(new DocumentListener() { // Yazdıkça filtreler
            public void insertUpdate(DocumentEvent e) { filtrele(); }
            public void removeUpdate(DocumentEvent e) { filtrele(); }
            public void changedUpdate(DocumentEvent e) { filtrele(); }
        });

        JButton btnYeni = new JButton("+ Yeni Bisiklet"); // Yeni bisiklet penceresini açan buton
        btnYeni.setFont(new Font("Segoe UI", Font.BOLD, 13)); // Kalın yazı tipi
        btnYeni.setForeground(Color.WHITE); // Beyaz yazı rengi
        btnYeni.setBackground(new Color(79, 110, 247)); // Mavi vurgu rengi
        btnYeni.setPreferredSize(new Dimension(150, 38)); // Buton boyutu
        btnYeni.setFocusPainted(false); // Odak çerçevesini gizler
        btnYeni.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // El imleci
        btnYeni.addActionListener(e -> bisikletFormuAc(null)); // Ekleme penceresini açar

        bar.add(txtArama, BorderLayout.CENTER); // Arama kutusunu ortaya yayar
        bar.add(btnYeni, BorderLayout.EAST); // Ekle butonunu sağa koyar
        return bar;
    }

    // 4 adet KPI kartını oluşturur
    private JPanel kpiKartlariOlustur() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 12, 0)); // 1 satır 4 sütun
        panel.setOpaque(false); // Şeffaf arka plan

        lblKpiMusait = new JLabel("0"); // Müsait sayısı
        lblKpiKirada = new JLabel("0"); // Kiradaki sayısı
        lblKpiBakimda = new JLabel("0"); // Bakımdaki sayısı
        lblKpiGelir = new JLabel("₺0"); // Toplam gelir

        panel.add(tekKpiKarti("Müsait Bisiklet:", lblKpiMusait, new Color(45, 212, 160), new double[]{0.35, 0.55, 0.42, 0.72, 0.50, 0.85, 0.68}));
        panel.add(tekKpiKarti("Aktif Kiralama:", lblKpiKirada, new Color(96, 165, 250), new double[]{0.25, 0.48, 0.35, 0.62, 0.55, 0.78, 0.72}));
        panel.add(tekKpiKarti("Bakımda:", lblKpiBakimda, new Color(245, 180, 75), new double[]{0.40, 0.55, 0.30, 0.48, 0.35, 0.85, 0.52}));
        panel.add(tekKpiKarti("Toplam Gelir:", lblKpiGelir, new Color(45, 212, 160), new double[]{0.28, 0.44, 0.36, 0.58, 0.52, 0.74, 0.90}));

        return panel;
    }

    // Tek bir KPI kartını sayı ve mini grafikle hazırlar
    private JPanel tekKpiKarti(String baslik, JLabel degerEtiketi, Color grafikRengi, double[] grafikNoktalari) {
        KartPanel kart = new KartPanel(new BorderLayout(10, 4)); // Yuvarlatılmış kart
        kart.setBorder(new EmptyBorder(14, 16, 14, 14)); // İç boşluk

        JLabel lblBaslik = new JLabel(baslik); // Kart başlığı
        lblBaslik.setFont(new Font("Segoe UI", Font.PLAIN, 12)); // Küçük yazı tipi
        lblBaslik.setForeground(new Color(156, 163, 175)); // Gri ton

        degerEtiketi.setFont(new Font("Segoe UI", Font.BOLD, 26)); // Büyük sayı

        JPanel altSatir = new JPanel(new BorderLayout(8, 0)); // Sayı ve mini grafik satırı
        altSatir.setOpaque(false); // Kart zeminini gösterir
        altSatir.add(degerEtiketi, BorderLayout.WEST); // Sayıyı sola yaslar
        altSatir.add(new MiniGrafikPanel(grafikRengi, grafikNoktalari), BorderLayout.CENTER); // Mini grafiği sağa koyar

        kart.add(lblBaslik, BorderLayout.NORTH); // Başlığı üste koyar
        kart.add(altSatir, BorderLayout.CENTER); // Sayı ve grafiği ortaya koyar
        return kart;
    }

    // Tablo, sonuç satırı ve alt işlem butonlarını oluşturur
    private JPanel solTabloAlaniOlustur() {
        KartPanel kart = new KartPanel(new BorderLayout(0, 8)); // Tablo kartı
        kart.setBorder(new EmptyBorder(10, 12, 10, 12)); // İç boşluk

        tablo = new JTable(); // Ana tablo
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Tek satır seçimi
        tablo.setRowHeight(38); // Satır yüksekliği
        tablo.setShowVerticalLines(false); // Dikey çizgileri gizler
        tablo.setIntercellSpacing(new Dimension(0, 1)); // Hücre aralığı
        tablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13)); // Başlık yazı tipi
        tablo.getTableHeader().setPreferredSize(new Dimension(0, 36)); // Başlık yüksekliği

        tablo.addMouseListener(new MouseAdapter() { // Satıra çift tıklayınca düzenleme penceresini açar
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tablo.getSelectedRow() >= 0) {
                    Bisiklet secili = seciliBisikletiGetir();
                    if (secili != null) bisikletFormuAc(secili);
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tablo); // Kaydırma alanı
        scroll.setBorder(BorderFactory.createEmptyBorder()); // Dış çizgiyi kaldırır
        kart.add(scroll, BorderLayout.CENTER); // Tabloyu ortaya koyar

        JPanel altKisim = new JPanel(new BorderLayout(0, 6)); // Sonuç satırı ve buton satırını birleştirir
        altKisim.setOpaque(false); // Kart zeminini korur

        lblSonucSatiri = new JLabel("Sonuç: 0 Bisiklet  |  Gelir: ₺0  |  Son Güncelleme: —"); // Özet sonuç ve zaman satırı
        lblSonucSatiri.setFont(new Font("Segoe UI", Font.BOLD, 12)); // Okunaklı kalın yazı
        lblSonucSatiri.setBorder(new EmptyBorder(2, 4, 2, 4)); // Hafif kenar boşluğu
        altKisim.add(lblSonucSatiri, BorderLayout.NORTH); // Sonuç satırını butonların üstüne koyar

        JPanel altBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2)); // Alt buton satırı
        altBar.setOpaque(false); // Şeffaf arka plan

        JButton btnDuzenle = new JButton("Düzenle"); // Düzenleme butonu
        JButton btnBakim = new JButton("Bakıma Al (Queue)"); // Bakım kuyruğuna alma butonu
        JButton btnMusait = new JButton("Müsait Yap"); // Müsait yapma butonu
        JButton btnSil = new JButton("Sil"); // Silme butonu
        JButton btnYenile = new JButton("Yenile"); // Yenileme butonu

        btnDuzenle.addActionListener(e -> { // Seçili bisikleti düzenler
            Bisiklet b = seciliBisikletiGetir();
            if (b == null) {
                JOptionPane.showMessageDialog(this, "Düzenlemek için tablodan bir bisiklet seçin.");
                return;
            }
            bisikletFormuAc(b);
        });
        btnBakim.addActionListener(e -> durumDegistir("Bakımda")); // Bakıma alır
        btnMusait.addActionListener(e -> durumDegistir("Müsait")); // Müsait yapar
        btnSil.addActionListener(e -> sil()); // Siler
        btnYenile.addActionListener(e -> yenile()); // Yeniler

        altBar.add(btnDuzenle);
        altBar.add(btnBakim);
        altBar.add(btnMusait);
        altBar.add(btnSil);
        altBar.add(btnYenile);
        altKisim.add(altBar, BorderLayout.SOUTH);

        kart.add(altKisim, BorderLayout.SOUTH);
        return kart;
    }

    // Sağdaki Queue ve Stack kartlarını oluşturur
    private JPanel sagVeriYapilariPaneliOlustur() {
        JPanel sag = new JPanel(new GridLayout(2, 1, 0, 14)); // Üstte Queue, altta Stack
        sag.setPreferredSize(new Dimension(270, 0)); // Sağ panel genişliği
        sag.setOpaque(false); // Şeffaf arka plan

        KartPanel kuyrukKarti = new KartPanel(new BorderLayout(0, 10)); // Queue kartı
        kuyrukKarti.setBorder(new EmptyBorder(14, 14, 14, 14)); // İç boşluk
        JLabel lblKuyruk = new JLabel("Bakım Kuyruğu (Queue - FIFO)"); // Kart başlığı
        lblKuyruk.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Kalın başlık

        kuyrukListeModeli = new DefaultListModel<>(); // Queue veri modeli
        JList<String> lstKuyruk = new JList<>(kuyrukListeModeli); // Queue listesi
        lstKuyruk.setFont(new Font("Segoe UI", Font.PLAIN, 13)); // Yazı tipi
        lstKuyruk.setFixedCellHeight(28); // Satır yüksekliği
        JScrollPane kuyrukScroll = new JScrollPane(lstKuyruk); // Kaydırma çubuğu
        kuyrukScroll.setBorder(BorderFactory.createEmptyBorder()); // Dış çizgiyi kaldırır

        JButton btnSiradaki = new JButton("Sıradakini İşle"); // İlk giren bisikleti işleyen buton
        btnSiradaki.setFont(new Font("Segoe UI", Font.BOLD, 12)); // Kalın yazı
        btnSiradaki.setPreferredSize(new Dimension(0, 34)); // Buton yüksekliği
        btnSiradaki.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // El imleci
        btnSiradaki.addActionListener(e -> siradakiBakimiBitir()); // FIFO bakım bitirme

        kuyrukKarti.add(lblKuyruk, BorderLayout.NORTH);
        kuyrukKarti.add(kuyrukScroll, BorderLayout.CENTER);
        kuyrukKarti.add(btnSiradaki, BorderLayout.SOUTH);

        KartPanel stackKarti = new KartPanel(new BorderLayout(0, 10)); // Stack kartı
        stackKarti.setBorder(new EmptyBorder(14, 14, 14, 14)); // İç boşluk
        JLabel lblStack = new JLabel("Son İşlemler (Stack - LIFO)"); // Kart başlığı
        lblStack.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Kalın başlık

        stackListeModeli = new DefaultListModel<>(); // Stack veri modeli
        JList<String> lstStack = new JList<>(stackListeModeli); // Stack listesi
        lstStack.setFont(new Font("Segoe UI", Font.PLAIN, 12)); // Yazı tipi
        lstStack.setFixedCellHeight(26); // Satır yüksekliği
        JScrollPane stackScroll = new JScrollPane(lstStack); // Kaydırma çubuğu
        stackScroll.setBorder(BorderFactory.createEmptyBorder()); // Dış çizgiyi kaldırır

        stackKarti.add(lblStack, BorderLayout.NORTH);
        stackKarti.add(stackScroll, BorderLayout.CENTER);

        sag.add(kuyrukKarti);
        sag.add(stackKarti);
        return sag;
    }

    // Yeni bisiklet ekleme veya düzenleme penceresini açar
    private void bisikletFormuAc(Bisiklet duzenlenecek) {
        boolean yeniKayit = (duzenlenecek == null); // Yeni kayıt mı güncelleme mi kontrol eder
        Window anaPencere = SwingUtilities.getWindowAncestor(this); // Ana pencere
        JDialog pencere = new JDialog(anaPencere, yeniKayit ? "Yeni Bisiklet Ekle" : "Bisiklet Düzenle", Dialog.ModalityType.APPLICATION_MODAL); // Modal pencere
        pencere.setSize(420, 290); // Pencere boyutu
        pencere.setLocationRelativeTo(this); // Ortada açar
        pencere.setLayout(new BorderLayout(10, 10)); // Düzen

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 12)); // Form alanları
        form.setBorder(new EmptyBorder(18, 20, 10, 20)); // İç boşluk

        JTextField txtKod = new JTextField(); // Bisiklet kodu kutusu
        txtKod.putClientProperty("JTextField.placeholderText", "Örn: BK-001 (En fazla 10)"); // İpucu yazısı
        karakterSiniriEkle(txtKod, MAX_KOD_UZUNLUK, false); // Kodu en fazla 10 karakterle sınırlar

        JTextField txtModel = new JTextField(); // Model kutusu
        txtModel.putClientProperty("JTextField.placeholderText", "Örn: Mountain 200 (En fazla 25)"); // İpucu yazısı
        karakterSiniriEkle(txtModel, MAX_MODEL_UZUNLUK, false); // Modeli en fazla 25 karakterle sınırlar

        JComboBox<String> cmbDurum = new JComboBox<>(new String[]{"Müsait", "Kirada", "Bakımda"}); // Durum listesi
        JComboBox<Istasyon> cmbIstasyon = new JComboBox<>(); // İstasyon listesi
        TabloBaglayici.istasyonComboBoxDoldur(cmbIstasyon, istasyonServisi.tumIstasyonlariGetir()); // İstasyonları doldurur

        if (!yeniKayit) { // Düzenleme modundaysa mevcut değerleri doldurur
            txtKod.setText(duzenlenecek.bisikletKodu);
            txtModel.setText(duzenlenecek.modelBilgisi);
            cmbDurum.setSelectedItem(duzenlenecek.durum);
            cmbIstasyon.setSelectedIndex(-1);
            for (int i = 0; i < cmbIstasyon.getItemCount(); i++) {
                if (cmbIstasyon.getItemAt(i).id == duzenlenecek.bulunduguIstasyonId) {
                    cmbIstasyon.setSelectedIndex(i);
                    break;
                }
            }
        }

        form.add(new JLabel("Bisiklet Kodu:"));
        form.add(txtKod);
        form.add(new JLabel("Model Bilgisi:"));
        form.add(txtModel);
        form.add(new JLabel("Durum:"));
        form.add(cmbDurum);
        form.add(new JLabel("İstasyon:"));
        form.add(cmbIstasyon);

        JPanel butonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12)); // Alt butonlar
        JButton btnIptal = new JButton("İptal"); // İptal butonu
        JButton btnKaydet = new JButton(yeniKayit ? "Kaydet" : "Güncelle"); // Kaydet/Güncelle butonu
        btnKaydet.setBackground(new Color(79, 110, 247)); // Vurgu rengi
        btnKaydet.setForeground(Color.WHITE); // Beyaz yazı

        btnIptal.addActionListener(e -> pencere.dispose()); // Pencereyi kapatır
        btnKaydet.addActionListener(e -> { // Kaydetme ve doğrulama işlemleri
            String kod = txtKod.getText().trim(); // Kodu alır
            String modelAdi = txtModel.getText().trim(); // Modeli alır
            String durum = String.valueOf(cmbDurum.getSelectedItem()); // Durumu alır
            Object seciliObj = cmbIstasyon.getSelectedItem(); // İstasyonu alır
            Istasyon st = (seciliObj instanceof Istasyon) ? (Istasyon) seciliObj : null;

            if (!GirisDogrulama.zorunluAlanDoluMu(kod)) { // Kod boşsa uyarır
                JOptionPane.showMessageDialog(pencere, "Bisiklet kodu boş olamaz.");
                return;
            }
            if (kod.length() > MAX_KOD_UZUNLUK) { // Kod sınırını aşarsa engeller
                JOptionPane.showMessageDialog(pencere, "Bisiklet kodu en fazla " + MAX_KOD_UZUNLUK + " karakter olmalıdır.");
                return;
            }

            if (yeniKayit) { // Yeni bisiklet ekleme
                if (VeriYapilariYoneticisi.kodIleHizliAra(kod) != null) { // HashMap ile O(1) tekrar kontrolü
                    JOptionPane.showMessageDialog(pencere, "Bu bisiklet kodu zaten kayıtlı! Farklı bir kod giriniz.");
                    return;
                }
                if (st != null) { // İstasyon kapasite kontrolü
                    Istasyon ist = istasyonServisi.idIleGetir(st.id);
                    if (ist.mevcutBisikletSayisi >= ist.kapasite) {
                        JOptionPane.showMessageDialog(pencere, "Seçilen istasyon kapasitesi dolu! (" + ist.mevcutBisikletSayisi + "/" + ist.kapasite + ")");
                        return;
                    }
                }
                Bisiklet b = new Bisiklet(); // Yeni bisiklet nesnesi
                b.bisikletKodu = kod;
                b.modelBilgisi = modelAdi;
                b.durum = durum;
                b.bulunduguIstasyonId = (st != null) ? st.id : -1;
                b.kiralanmaSayisi = 0;
                servis.kaydet(b); // JSON dosyasına kaydeder

                if (st != null) { // İstasyon sayacını 1 artırır
                    Istasyon ist = istasyonServisi.idIleGetir(st.id);
                    ist.mevcutBisikletSayisi = ist.mevcutBisikletSayisi + 1;
                    istasyonServisi.kaydet(ist);
                }
                if ("Bakımda".equals(b.durum)) { // Bakımda eklendiyse Queue'ya ekler
                    VeriYapilariYoneticisi.bakimKuyrugunaEkle(b);
                }
                zamanDamgasiGuncelle(b.id); // İşlem tarih-saatini kaydeder
                VeriYapilariYoneticisi.islemEkle("[" + suAnkiSaat() + "] Yeni bisiklet eklendi: " + b.bisikletKodu); // Stack'e yazar
            } else { // Mevcut bisikleti güncelleme
                Bisiklet b = servis.idIleGetir(duzenlenecek.id);
                int eskiIstasyonId = b.bulunduguIstasyonId;
                int yeniIstasyonId = (st != null) ? st.id : -1;

                if (eskiIstasyonId != yeniIstasyonId && !"Kirada".equals(durum) && yeniIstasyonId != -1) { // Hedef istasyon kapasitesi
                    Istasyon yeni = istasyonServisi.idIleGetir(yeniIstasyonId);
                    if (yeni.id != -1 && yeni.mevcutBisikletSayisi >= yeni.kapasite) {
                        JOptionPane.showMessageDialog(pencere, "Hedef istasyon kapasitesi dolu! (" + yeni.mevcutBisikletSayisi + "/" + yeni.kapasite + ")");
                        return;
                    }
                }

                b.bisikletKodu = kod;
                b.modelBilgisi = modelAdi;
                b.durum = durum;

                if (eskiIstasyonId != yeniIstasyonId && !"Kirada".equals(b.durum)) { // İstasyon değişimi sayaçları
                    if (eskiIstasyonId != -1) {
                        Istasyon eski = istasyonServisi.idIleGetir(eskiIstasyonId);
                        if (eski.id != -1 && eski.mevcutBisikletSayisi > 0) {
                            eski.mevcutBisikletSayisi = eski.mevcutBisikletSayisi - 1;
                            istasyonServisi.kaydet(eski);
                        }
                    }
                    if (yeniIstasyonId != -1) {
                        Istasyon yeni = istasyonServisi.idIleGetir(yeniIstasyonId);
                        if (yeni.id != -1) {
                            yeni.mevcutBisikletSayisi = yeni.mevcutBisikletSayisi + 1;
                            istasyonServisi.kaydet(yeni);
                        }
                    }
                }
                b.bulunduguIstasyonId = yeniIstasyonId;
                servis.kaydet(b); // Değişikliği kaydeder
                zamanDamgasiGuncelle(b.id); // Son işlem zamanını günceller
                VeriYapilariYoneticisi.islemEkle("[" + suAnkiSaat() + "] Bisiklet güncellendi: " + b.bisikletKodu); // Stack'e yazar
            }

            yenile(); // Ekranı günceller
            pencere.dispose(); // Pencereyi kapatır
        });

        butonPanel.add(btnIptal);
        butonPanel.add(btnKaydet);
        pencere.add(form, BorderLayout.CENTER);
        pencere.add(butonPanel, BorderLayout.SOUTH);
        pencere.setVisible(true);
    }

    // Seçili bisikleti döndürür
    private Bisiklet seciliBisikletiGetir() {
        int viewRow = tablo.getSelectedRow(); // Ekrandaki seçili satır
        if (viewRow < 0) return null;
        int modelRow = tablo.convertRowIndexToModel(viewRow); // Gerçek model satırı
        if (modelRow >= 0 && modelRow < gorunenBisikletler.size()) {
            return gorunenBisikletler.get(modelRow);
        }
        return null;
    }

    // Tablo, KPI kartları, sonuç satırı, tarih-saat ve sağ paneli günceller
    public void yenile() {
        List<Bisiklet> liste = servis.tumBisikletleriGetir(); // Tüm bisikletleri okur
        VeriYapilariYoneticisi.haritayiGuncelle(liste); // HashMap ve Queue senkronizasyonu

        Map<Integer, String> istasyonAdlari = new HashMap<>(); // İstasyon ID -> Ad eşleşmesi
        for (Istasyon st : istasyonServisi.tumIstasyonlariGetir()) {
            if (!st.silindiMi) istasyonAdlari.put(st.id, st.istasyonAdi);
        }

        String[] sutunlar = {"Kod", "Model", "İstasyon", "Durum", "Son İşlem"}; // Tablo sütunları
        model = new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Hücre içi doğrudan düzenleme kapalı
            }
        };

        gorunenBisikletler.clear(); // Görünen listeyi sıfırlar
        int musait = 0, kirada = 0, bakimda = 0; // Sayaçlar
        long toplamKiralanma = 0; // Toplam kiralanma adedi
        String simdi = suAnkiTarihSaat(); // Güncel tarih ve saat

        for (Bisiklet b : liste) { // Aktif bisikletleri tabloya ekler
            if (b.silindiMi) continue;
            gorunenBisikletler.add(b);

            if ("Müsait".equalsIgnoreCase(b.durum)) musait++;
            else if ("Kirada".equalsIgnoreCase(b.durum)) kirada++;
            else if ("Bakımda".equalsIgnoreCase(b.durum)) bakimda++;
            toplamKiralanma += Math.max(0, b.kiralanmaSayisi);

            String istasyonAdi = istasyonAdlari.getOrDefault(b.bulunduguIstasyonId, "—"); // İstasyon adı
            String sonIslemZamani = SON_ISLEM_ZAMANLARI.computeIfAbsent(b.id, k -> simdi); // Tarih ve saat
            model.addRow(new Object[]{b.bisikletKodu, b.modelBilgisi, istasyonAdi, b.durum, sonIslemZamani});
        }

        tablo.setModel(model); // Modeli tabloya bağlar
        siralayici = new TableRowSorter<>(model); // Sıralayıcıyı bağlar
        tablo.setRowSorter(siralayici);
        tabloStiliniUygula(); // Ortalama ve rozet stillerini uygular
        filtrele(); // Arama filtresini korur

        int toplam = musait + kirada + bakimda; // Toplam bisiklet sayısı
        String gelirMetni = gelirFormatla(toplamKiralanma * KIRALAMA_BIRIM_UCRET); // Toplam gelir metni

        lblKpiMusait.setText(String.valueOf(musait)); // Müsait kartı
        lblKpiKirada.setText(String.valueOf(kirada)); // Kirada kartı
        lblKpiBakimda.setText(String.valueOf(bakimda)); // Bakımda kartı
        lblKpiGelir.setText(gelirMetni); // Toplam gelir kartı
        lblSonucSatiri.setText("Sonuç: " + toplam + " Bisiklet  |  Gelir: " + gelirMetni + "  |  Tarih & Saat: " + simdi); // Özet sonuç ve zaman

        kuyrukListeModeli.clear(); // Queue listesini yeniler
        for (Bisiklet b : VeriYapilariYoneticisi.bakimKuyrugunuGetir()) {
            kuyrukListeModeli.addElement("  " + b.bisikletKodu + (b.modelBilgisi != null && !b.modelBilgisi.isEmpty() ? "  —  " + b.modelBilgisi : ""));
        }
        if (kuyrukListeModeli.isEmpty()) {
            kuyrukListeModeli.addElement("  Kuyrukta bekleyen bisiklet yok.");
        }

        stackListeModeli.clear(); // Stack listesini yeniler
        for (String islem : VeriYapilariYoneticisi.sonIslemleriGetir()) {
            stackListeModeli.addElement("• " + islem);
        }
        if (stackListeModeli.isEmpty()) {
            stackListeModeli.addElement("• Henüz işlem yapılmadı.");
        }
    }

    // Hücreleri ortalar ve Durum sütununa rozet çizici bağlar
    private void tabloStiliniUygula() {
        DefaultTableCellRenderer ortali = new DefaultTableCellRenderer(); // Ortalama nesnesi
        ortali.setHorizontalAlignment(SwingConstants.CENTER); // Yatay ortalama

        for (int i = 0; i < tablo.getColumnCount(); i++) {
            if (i == 3) { // Durum sütunu
                tablo.getColumnModel().getColumn(i).setCellRenderer(new DurumRozetRenderer());
            } else { // Diğer sütunlar
                tablo.getColumnModel().getColumn(i).setCellRenderer(ortali);
            }
        }
        if (tablo.getColumnCount() >= 5) { // Sütun genişlikleri
            tablo.getColumnModel().getColumn(0).setPreferredWidth(115);
            tablo.getColumnModel().getColumn(1).setPreferredWidth(155);
            tablo.getColumnModel().getColumn(2).setPreferredWidth(135);
            tablo.getColumnModel().getColumn(3).setPreferredWidth(110);
            tablo.getColumnModel().getColumn(4).setPreferredWidth(160);
        }
    }

    // Arama kutusuna göre tabloyu filtreler
    private void filtrele() {
        if (siralayici == null) return;
        String metin = txtArama.getText().trim();
        if (metin.isEmpty()) {
            siralayici.setRowFilter(null);
        } else {
            siralayici.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(metin)));
        }
    }

    // Seçili bisikleti siler
    private void sil() {
        Bisiklet secili = seciliBisikletiGetir();
        if (secili == null) {
            JOptionPane.showMessageDialog(this, "Silmek için tablodan bir bisiklet seçin.");
            return;
        }
        Bisiklet b = servis.idIleGetir(secili.id);
        if ("Kirada".equals(b.durum)) { // Kiradaki bisiklet silinemez
            JOptionPane.showMessageDialog(this, "Kiradaki bisiklet silinemez.");
            return;
        }
        if (b.bulunduguIstasyonId != -1) { // İstasyon sayacını azaltır
            Istasyon st = istasyonServisi.idIleGetir(b.bulunduguIstasyonId);
            if (st.id != -1 && st.mevcutBisikletSayisi > 0) {
                st.mevcutBisikletSayisi = st.mevcutBisikletSayisi - 1;
                istasyonServisi.kaydet(st);
            }
        }
        b.silindiMi = true; // Silindi olarak işaretler
        servis.kaydet(b);
        VeriYapilariYoneticisi.islemEkle("[" + suAnkiSaat() + "] Bisiklet silindi: " + b.bisikletKodu); // Stack'e yazar
        yenile();
    }

    // Bisiklet durumunu günceller
    private void durumDegistir(String yeniDurum) {
        Bisiklet secili = seciliBisikletiGetir();
        if (secili == null) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan bir bisiklet seçin.");
            return;
        }
        Bisiklet b = servis.idIleGetir(secili.id);
        b.durum = yeniDurum;
        if ("Bakımda".equals(yeniDurum)) { // Bakıma alınınca Queue'ya girer
            if (b.bulunduguIstasyonId != -1) {
                Istasyon st = istasyonServisi.idIleGetir(b.bulunduguIstasyonId);
                if (st.id != -1 && st.mevcutBisikletSayisi > 0) {
                    st.mevcutBisikletSayisi = st.mevcutBisikletSayisi - 1;
                    istasyonServisi.kaydet(st);
                }
                b.bulunduguIstasyonId = -1;
            }
            VeriYapilariYoneticisi.bakimKuyrugunaEkle(b);
        } else {
            VeriYapilariYoneticisi.islemEkle("[" + suAnkiSaat() + "] Durum (" + yeniDurum + "): " + b.bisikletKodu);
        }
        servis.kaydet(b);
        zamanDamgasiGuncelle(b.id);
        yenile();
    }

    // Kuyruktaki ilk bisikletin bakımını bitirir (FIFO)
    private void siradakiBakimiBitir() {
        Bisiklet siradaki = VeriYapilariYoneticisi.siradakiBakimiAl();
        if (siradaki == null) {
            JOptionPane.showMessageDialog(this, "Bakım kuyruğunda bekleyen bisiklet yok.");
            return;
        }
        Bisiklet guncel = servis.idIleGetir(siradaki.id);
        guncel.durum = "Müsait";
        servis.kaydet(guncel);
        zamanDamgasiGuncelle(guncel.id);
        JOptionPane.showMessageDialog(this, "Bakımı tamamlanan bisiklet (FIFO): " + guncel.bisikletKodu);
        yenile();
    }

    // Güncel tarih ve saati döndürür
    private static String suAnkiTarihSaat() {
        return LocalDateTime.now().format(TARIH_SAAT_FORMATI);
    }

    // Güncel saati döndürür
    private static String suAnkiSaat() {
        return LocalDateTime.now().format(SAAT_FORMATI);
    }

    // Bisikletin son işlem zamanını günceller
    private static void zamanDamgasiGuncelle(int bisikletId) {
        SON_ISLEM_ZAMANLARI.put(bisikletId, suAnkiTarihSaat());
    }

    // Geliri ₺12.450 formatında yazar
    private static String gelirFormatla(long tutar) {
        DecimalFormatSymbols semboller = new DecimalFormatSymbols();
        semboller.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,###", semboller);
        return "₺" + df.format(tutar);
    }

    // Metin kutusuna yazarken anlık karakter sınırı uygular
    private static void karakterSiniriEkle(JTextField alan, int maxUzunluk, boolean sadeceRakam) {
        ((AbstractDocument) alan.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr) throws BadLocationException {
                replace(fb, offset, 0, text, attr);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text == null) return;
                String temiz = sadeceRakam ? text.replaceAll("\\D", "") : text; // Rakam kontrolü
                int kalanYer = maxUzunluk - (fb.getDocument().getLength() - length); // Kalan hak
                if (kalanYer <= 0) return; // Sınır dolduysa yazmayı durdurur
                if (temiz.length() > kalanYer) temiz = temiz.substring(0, kalanYer); // Fazlayı keser
                super.replace(fb, offset, length, temiz, attrs);
            }
        });
    }

    // Yuvarlatılmış kart paneli
    private static class KartPanel extends JPanel {
        public KartPanel(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean koyuTema = UIManager.getBoolean("laf.dark");
            Color dolgu = koyuTema ? new Color(34, 40, 50) : new Color(248, 250, 252);
            Color kenar = koyuTema ? new Color(62, 72, 88) : new Color(220, 226, 234);

            g2.setColor(dolgu);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(kenar);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // KPI kartlarındaki dalgalı mini grafik
    private static class MiniGrafikPanel extends JPanel {
        private final Color cizgiRengi;
        private final double[] noktalar;

        public MiniGrafikPanel(Color cizgiRengi, double[] noktalar) {
            this.cizgiRengi = cizgiRengi;
            this.noktalar = noktalar;
            setOpaque(false);
            setPreferredSize(new Dimension(90, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (noktalar == null || noktalar.length < 2) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth() - 6;
            int h = getHeight() - 8;
            double adim = (double) w / (noktalar.length - 1);

            Path2D.Double egri = new Path2D.Double();
            egri.moveTo(3, 4 + h * (1.0 - noktalar[0]));

            for (int i = 1; i < noktalar.length; i++) {
                double x1 = 3 + (i - 1) * adim;
                double y1 = 4 + h * (1.0 - noktalar[i - 1]);
                double x2 = 3 + i * adim;
                double y2 = 4 + h * (1.0 - noktalar[i]);
                double ortaX = (x1 + x2) / 2.0;
                egri.curveTo(ortaX, y1, ortaX, y2, x2, y2);
            }

            Path2D.Double dolguAlani = (Path2D.Double) egri.clone();
            dolguAlani.lineTo(3 + w, h + 6);
            dolguAlani.lineTo(3, h + 6);
            dolguAlani.closePath();
            g2.setPaint(new GradientPaint(0, 0, new Color(cizgiRengi.getRed(), cizgiRengi.getGreen(), cizgiRengi.getBlue(), 55),
                0, h + 6, new Color(cizgiRengi.getRed(), cizgiRengi.getGreen(), cizgiRengi.getBlue(), 0)));
            g2.fill(dolguAlani);

            g2.setColor(cizgiRengi);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(egri);
            g2.dispose();
        }
    }

    // Durum sütunu için renkli rozet çizici
    private static class DurumRozetRenderer extends DefaultTableCellRenderer {
        private String metin = "";
        private Color rozetRengi = new Color(100, 116, 139);

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, "", isSelected, hasFocus, row, column);
            metin = (value != null) ? value.toString() : "";

            if ("Müsait".equalsIgnoreCase(metin)) {
                rozetRengi = new Color(30, 142, 96);
            } else if ("Kirada".equalsIgnoreCase(metin)) {
                rozetRengi = new Color(56, 128, 224);
            } else if ("Bakımda".equalsIgnoreCase(metin)) {
                rozetRengi = new Color(180, 125, 42);
            } else {
                rozetRengi = new Color(100, 116, 139);
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int rozetGenislik = 78;
            int rozetYukseklik = 24;
            int x = (getWidth() - rozetGenislik) / 2;
            int y = (getHeight() - rozetYukseklik) / 2;

            g2.setColor(rozetRengi);
            g2.fillRoundRect(x, y, rozetGenislik, rozetYukseklik, 12, 12);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int metinX = x + (rozetGenislik - fm.stringWidth(metin)) / 2;
            int metinY = y + ((rozetYukseklik - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(metin, metinX, metinY);
            g2.dispose();
        }
    }
}