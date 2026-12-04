package ui.formlar; // Ana pencere formu bu pakette yer alır

import com.formdev.flatlaf.FlatDarkLaf; // FlatLaf karanlık tema sınıfı
import com.formdev.flatlaf.FlatLightLaf; // FlatLaf aydınlık tema sınıfı
import ui.paneller.BisikletPaneli; // Bisiklet yönetim paneli
import ui.paneller.IstasyonPaneli; // İstasyon yönetim paneli
import ui.paneller.KiralamaPaneli; // Kiralama ve iade paneli
import ui.paneller.KullaniciPaneli; // Kullanıcı yönetim paneli
import ui.paneller.SorgulamaPaneli; // Raporlama ve sorgulama paneli

import javax.sound.sampled.AudioFormat; // Hafif tıklama sesi formatı
import javax.sound.sampled.AudioSystem; // Ses çıkış hattını açmak için
import javax.sound.sampled.SourceDataLine; // Kısa ses verisini çalmak için
import javax.swing.*; // Swing arayüz bileşenleri
import javax.swing.border.EmptyBorder; // İç boşluk ayarı için
import javax.swing.plaf.ColorUIResource; // Tema değişince Swing renklerini yenilemek için
import javax.swing.table.DefaultTableCellRenderer; // Tablo hücrelerini ortalamak için
import javax.swing.table.TableCellRenderer; // Tablo başlıklarını ortalamak için
import java.awt.*; // Layout, renk, font ve 2D çizim sınıfları
import java.util.LinkedHashMap; // Menü butonlarını sırayla tutmak için
import java.util.Map; // Anahtar-değer haritası arayüzü

public class AnaEkranFormu extends JFrame { // Uygulamanın ana penceresi

    private final CardLayout kartDuzeni = new CardLayout(); // Ekranlar arası geçiş düzeni
    private final JPanel icerikPaneli = new JPanel(kartDuzeni); // Orta alandaki dinamik içerik paneli
    private final Map<String, JButton> menuButonlari = new LinkedHashMap<>(); // Sol menü butonlarını saklar

    // Alt panelleri referans olarak tutuyoruz ki sekme değişince otomatik yenileyebilelim
    private final BisikletPaneli bisikletPaneli = new BisikletPaneli(); // Bisikletler ekranı
    private final IstasyonPaneli istasyonPaneli = new IstasyonPaneli(); // İstasyonlar ekranı
    private final KullaniciPaneli kullaniciPaneli = new KullaniciPaneli(); // Kullanıcılar ekranı
    private final KiralamaPaneli kiralamaPaneli = new KiralamaPaneli(); // Kiralama ekranı
    private final SorgulamaPaneli sorgulamaPaneli = new SorgulamaPaneli(); // Sorgulama ekranı

    private JPanel yanMenu; // Sol yan menü referansı
    private JLabel lblBaslik; // Üst çubuktaki sayfa başlığı
    private JLabel lblCanliSaat; // Üst sağ köşedeki canlı tarih ve saat etiketi
    private String aktifSekme = "Bisikletler"; // O an ekranda açık olan sekmenin adı
    private boolean karanlikMod = true; // Varsayılan olarak gece laciverti karanlık tema açık başlar

    public AnaEkranFormu() { // Ana pencereyi ve tüm bileşenleri kuran kurucu metot
        super("Bisiklet Kiralama ve İstasyon Yönetim Sistemi"); // Pencere başlığı
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Kapatma tuşuna basınca programı sonlandırır
        setSize(1200, 740); // Başlangıç pencere boyutu
        setMinimumSize(new Dimension(980, 640)); // Pencerenin küçülebileceği en küçük boyut
        setLocationRelativeTo(null); // Pencereyi ekranın tam ortasında açar
        setLayout(new BorderLayout()); // Ana pencere düzenini BorderLayout yapar

        // Sol yan menüyü oluşturup batı (sol) bölgesine ekler
        yanMenu = yanMenuOlustur();
        add(yanMenu, BorderLayout.WEST);

        // Sağ taraftaki başlık ve içerik alanını hazırlar
        JPanel sagAlan = new JPanel(new BorderLayout());

        // Üst başlık çubuğu (solda sayfa başlığı, sağda canlı tarih ve saat)
        JPanel ustBar = new JPanel(new BorderLayout()); // Üst çubuk paneli
        ustBar.setBorder(new EmptyBorder(16, 24, 12, 24)); // Başlık çevresine boşluk bırakır
        lblBaslik = new JLabel("Bisiklet Yönetimi"); // Başlangıç başlık metni
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 22)); // Büyük ve kalın başlık yazı tipi

        lblCanliSaat = new JLabel(suAnkiTarihSaat()); // İlk açılışta güncel tarih ve saati yazar
        lblCanliSaat.setFont(new Font("Segoe UI", Font.BOLD, 13)); // Okunaklı saat yazı tipi
        canliSaatiBaslat(); // Her saniye saati güncelleyen zamanlayıcıyı başlatır

        ustBar.add(lblBaslik, BorderLayout.WEST); // Başlığı sola yaslar
        ustBar.add(lblCanliSaat, BorderLayout.EAST); // Canlı tarih ve saati sağ köşeye koyar
        sagAlan.add(ustBar, BorderLayout.NORTH); // Üst çubuğu sağ alanın tepesine ekler

        // Tüm panelleri CardLayout içine kendi anahtar isimleriyle ekler
        icerikPaneli.setBorder(new EmptyBorder(0, 20, 20, 20)); // İçerik çevresine kenar boşluğu verir
        icerikPaneli.add(bisikletPaneli, "Bisikletler");
        icerikPaneli.add(istasyonPaneli, "İstasyonlar");
        icerikPaneli.add(kullaniciPaneli, "Kullanıcılar");
        icerikPaneli.add(kiralamaPaneli, "Kiralama");
        icerikPaneli.add(sorgulamaPaneli, "Sorgulama");
        sagAlan.add(icerikPaneli, BorderLayout.CENTER); // İçerik panelini ortaya yerleştirir

        tumTablolariOrtala(icerikPaneli); // Tüm panellerdeki tabloların sayı ve başlıklarını ortalar

        add(sagAlan, BorderLayout.CENTER); // Sağ ana alanı pencereye ekler

        ekranDegistir("Bisikletler", "Bisiklet Yönetimi", false); // İlk açılışta ses çalmadan Bisikletler sekmesini açar
    }

    // Güncel tarih ve saati formatlı şekilde döndürür
    private static String suAnkiTarihSaat() {
        return java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy  |  HH:mm:ss"));
    }

    // Swing Timer kullanarak üst çubuktaki tarih ve saati her 1 saniyede bir günceller
    private void canliSaatiBaslat() {
        javax.swing.Timer saatZamanlayici = new javax.swing.Timer(1000, e -> { // Her 1000 ms (1 sn) çalışır
            lblCanliSaat.setText(suAnkiTarihSaat()); // Yeni tarih ve saati yazar
        });
        saatZamanlayici.start(); // Zamanlayıcıyı başlatır
    }

    // Web butonlarındaki gibi çok hafif, kısa ve yumuşak bir "tık" sesi üretir (Windows uyarısı çalmaz)
    private static void tiklamaSesiCal() {
        new Thread(() -> { // Arayüzü yavaşlatmamak için ayrı iş parçacığında çalışır
            try {
                float orneklemeHizi = 44100f; // Temiz dijital ses örnekleme hızı
                int sureMs = 12; // Çok kısa 12 ms web butonu tıklaması
                int ornekSayisi = (int) (orneklemeHizi * sureMs / 1000.0); // Toplam örnek adedi
                byte[] veri = new byte[ornekSayisi]; // Ses örneklerini tutan dizi

                for (int i = 0; i < ornekSayisi; i++) { // Hızlı sönümlenen yumuşak darbe üretir
                    double oran = (double) i / ornekSayisi;
                    double sonum = Math.pow(1.0 - oran, 3.0); // Çınlama yapmadan anında sönümlenir
                    double dalga = Math.sin(2.0 * Math.PI * 320.0 * (i / orneklemeHizi)) * sonum; // Düşük, tok ve yumuşak frekans
                    veri[i] = (byte) (dalga * 45); // Hafif ve kulağı yormayan ses seviyesi
                }

                AudioFormat format = new AudioFormat(orneklemeHizi, 8, 1, true, false); // Tek kanal PCM formatı
                try (SourceDataLine hat = AudioSystem.getSourceDataLine(format)) { // Ses hattını açar
                    hat.open(format, veri.length);
                    hat.start();
                    hat.write(veri, 0, veri.length); // Hafif tık sesini çalar
                    hat.drain();
                }
            } catch (Exception ignored) { // Ses donanımı yoksa sessizce geçer
            }
        }, "HafifTikSesi").start();
    }

    // Kısa yoldan tema uyumlu ColorUIResource nesnesi üreten yardımcı metot
    private static ColorUIResource c(int r, int g, int b) {
        return new ColorUIResource(r, g, b); // UIResource olarak döndüğü için tema değişiminde sorunsuz yenilenir
    }

    // Gece laciverti (Dark) ve temiz beyaz (Light) tema renklerini ColorUIResource olarak uygular
    private static void temaRenkleriniUygula(boolean karanlik) {
        ColorUIResource vurguMavi = c(79, 110, 247); // Ana butonlar ve odak çerçevesi için canlı mavi
        ColorUIResource beyaz = c(255, 255, 255); // Saf beyaz renk sabiti

        if (karanlik) {
            ColorUIResource arkaPlan = c(15, 20, 30); // Ana pencere için derin gece laciverti
            ColorUIResource kartYuzey = c(34, 40, 50); // Kart, tablo ve listeler için koyu lacivert
            ColorUIResource girisKutusu = c(23, 29, 41); // Arama ve metin kutuları için koyu zemin
            ColorUIResource tabloBaslik = c(24, 31, 44); // Tablo başlık şeridi rengi
            ColorUIResource kenarlik = c(54, 65, 84); // İnce kenar çizgisi rengi
            ColorUIResource metin = c(232, 238, 246); // Okunaklı açık metin rengi

            UIManager.put("Panel.background", arkaPlan); // Tüm panellerin arka planı
            UIManager.put("OptionPane.background", kartYuzey); // Uyarı penceresi arka planı
            UIManager.put("OptionPane.messageForeground", metin); // Uyarı penceresi yazı rengi
            UIManager.put("Viewport.background", kartYuzey); // Kaydırma alanı zemin rengi
            UIManager.put("ScrollPane.background", kartYuzey); // ScrollPane çerçeve zemin rengi
            UIManager.put("Table.background", kartYuzey); // Tablo satır arka planı
            UIManager.put("Table.foreground", metin); // Tablo yazı rengi
            UIManager.put("Table.gridColor", c(48, 58, 74)); // Tablo yatay çizgi rengi
            UIManager.put("Table.selectionBackground", c(46, 67, 110)); // Seçili satır arka planı
            UIManager.put("Table.selectionForeground", beyaz); // Seçili satır yazı rengi
            UIManager.put("TableHeader.background", tabloBaslik); // Sütun başlığı arka planı
            UIManager.put("TableHeader.foreground", c(186, 198, 216)); // Sütun başlığı yazı rengi
            UIManager.put("List.background", kartYuzey); // Queue ve Stack listelerinin arka planı
            UIManager.put("List.foreground", metin); // Liste yazı rengi
            UIManager.put("List.selectionBackground", c(46, 67, 110)); // Seçili liste öğesi rengi
            UIManager.put("List.selectionForeground", beyaz); // Seçili liste yazı rengi
            UIManager.put("TextField.background", girisKutusu); // Metin kutusu arka planı
            UIManager.put("TextField.foreground", metin); // Metin kutusu yazı rengi
            UIManager.put("TextField.caretForeground", beyaz); // İmleç rengi
            UIManager.put("TextField.placeholderForeground", c(130, 145, 168)); // İpucu yazısı rengi
            UIManager.put("ComboBox.background", girisKutusu); // Açılır kutu arka planı
            UIManager.put("ComboBox.foreground", metin); // Açılır kutu yazı rengi
            UIManager.put("Button.background", c(38, 47, 62)); // Normal buton arka planı
            UIManager.put("Button.foreground", metin); // Normal buton yazı rengi
            UIManager.put("Button.hoverBackground", c(50, 62, 82)); // Üzerine gelince buton rengi
            UIManager.put("Button.default.background", vurguMavi); // Ana vurgu butonu rengi
            UIManager.put("Button.default.foreground", beyaz); // Ana vurgu butonu yazı rengi
            UIManager.put("Button.default.hoverBackground", c(96, 125, 252)); // Vurgu butonu hover rengi
            UIManager.put("Label.foreground", metin); // Genel etiket yazı rengi
            UIManager.put("Component.borderColor", kenarlik); // Bileşen kenarlık rengi
            UIManager.put("Component.focusColor", vurguMavi); // Odak çerçeve rengi
            UIManager.put("TitlePane.background", c(19, 25, 36)); // Pencere üst şerit arka planı
            UIManager.put("TitlePane.foreground", metin); // Pencere üst şerit yazı rengi
        } else {
            ColorUIResource arkaPlan = c(241, 245, 249); // Aydınlık mod için ferah açık gri-mavi arka plan
            ColorUIResource kartYuzey = c(248, 250, 252); // Kart, tablo ve listeler için temiz beyaz ton
            ColorUIResource kenarlik = c(203, 213, 225); // Yumuşak kenar çizgisi rengi
            ColorUIResource metin = c(15, 23, 42); // Net koyu lacivert metin rengi

            UIManager.put("Panel.background", arkaPlan); // Tüm panellerin arka planı
            UIManager.put("OptionPane.background", beyaz); // Uyarı penceresi arka planı
            UIManager.put("OptionPane.messageForeground", metin); // Uyarı penceresi yazı rengi
            UIManager.put("Viewport.background", kartYuzey); // Kaydırma alanı zemin rengi
            UIManager.put("ScrollPane.background", kartYuzey); // ScrollPane çerçeve zemin rengi
            UIManager.put("Table.background", kartYuzey); // Tablo arka planı
            UIManager.put("Table.foreground", metin); // Tablo yazı rengi
            UIManager.put("Table.gridColor", c(226, 232, 240)); // Tablo yatay çizgi rengi
            UIManager.put("Table.selectionBackground", c(219, 234, 254)); // Seçili satır arka planı
            UIManager.put("Table.selectionForeground", metin); // Seçili satır yazı rengi
            UIManager.put("TableHeader.background", c(235, 240, 247)); // Sütun başlığı arka planı
            UIManager.put("TableHeader.foreground", metin); // Sütun başlığı yazı rengi
            UIManager.put("List.background", kartYuzey); // Queue ve Stack listelerinin arka planı
            UIManager.put("List.foreground", metin); // Liste yazı rengi
            UIManager.put("List.selectionBackground", c(219, 234, 254)); // Seçili liste öğesi rengi
            UIManager.put("List.selectionForeground", metin); // Seçili liste yazı rengi
            UIManager.put("TextField.background", beyaz); // Metin kutusu arka planı
            UIManager.put("TextField.foreground", metin); // Metin kutusu yazı rengi
            UIManager.put("TextField.caretForeground", metin); // İmleç rengi
            UIManager.put("TextField.placeholderForeground", c(100, 116, 139)); // İpucu yazısı rengi
            UIManager.put("ComboBox.background", beyaz); // Açılır kutu arka planı
            UIManager.put("ComboBox.foreground", metin); // Açılır kutu yazı rengi
            UIManager.put("Button.background", beyaz); // Normal buton arka planı
            UIManager.put("Button.foreground", metin); // Normal buton yazı rengi
            UIManager.put("Button.hoverBackground", c(232, 238, 246)); // Buton hover rengi
            UIManager.put("Button.default.background", vurguMavi); // Ana vurgu butonu rengi
            UIManager.put("Button.default.foreground", beyaz); // Ana vurgu butonu yazı rengi
            UIManager.put("Button.default.hoverBackground", c(65, 95, 235)); // Vurgu butonu hover rengi
            UIManager.put("Label.foreground", metin); // Genel etiket yazı rengi
            UIManager.put("Component.borderColor", kenarlik); // Bileşen kenarlık rengi
            UIManager.put("Component.focusColor", vurguMavi); // Odak çerçeve rengi
            UIManager.put("TitlePane.background", beyaz); // Pencere üst şerit arka planı
            UIManager.put("TitlePane.foreground", metin); // Pencere üst şerit yazı rengi
        }
    }

    // Tüm ekranlardaki JTable bileşenlerini bulup varsayılan hizalamayı orta yapar
    private void tumTablolariOrtala(Container kapsayici) {
        for (Component bilesen : kapsayici.getComponents()) { // Kapsayıcı içindeki tüm bileşenleri gezer
            if (bilesen instanceof JTable) { // Bileşen bir tablo ise ortalama kuralını uygular
                JTable tablo = (JTable) bilesen;
                DefaultTableCellRenderer ortali = new DefaultTableCellRenderer(); // Ortalama nesnesi oluşturur
                ortali.setHorizontalAlignment(SwingConstants.CENTER); // Hücre metinlerini ortaya hizalar

                tablo.setDefaultRenderer(Object.class, ortali); // Metin sütunlarını ortalar
                tablo.setDefaultRenderer(Number.class, ortali); // Sayısal sütunları ortalar
                tablo.setDefaultRenderer(Integer.class, ortali); // Tam sayı sütunlarını ortalar

                tablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13)); // Başlıkları kalın yapar
                TableCellRenderer baslikRenderer = tablo.getTableHeader().getDefaultRenderer(); // Başlık çizicisini alır
                if (baslikRenderer instanceof JLabel) { // Başlıkları da yatayda ortalar
                    ((JLabel) baslikRenderer).setHorizontalAlignment(SwingConstants.CENTER);
                }
            } else if (bilesen instanceof Container) { // Alt panellerin içini de tarar
                tumTablolariOrtala((Container) bilesen);
            }
        }
    }

    // Sol taraftaki dikey menüyü ve tema değiştirme butonunu oluşturur
    private JPanel yanMenuOlustur() {
        JPanel sidebar = new JPanel(new BorderLayout()); // Sol menü paneli
        sidebar.setPreferredSize(new Dimension(220, 0)); // Menü genişliğini 220 piksel sabitler
        sidebar.setOpaque(true); // Kendi arka plan rengini göstermesi için opak yapar
        yanMenuRenginiGuncelle(sidebar); // Aktif temaya göre sol menü rengini ayarlar

        // Menü butonlarını alt alta dizen kapsayıcı
        JPanel butonListesi = new JPanel();
        butonListesi.setLayout(new BoxLayout(butonListesi, BoxLayout.Y_AXIS)); // Dikey dizilim
        butonListesi.setOpaque(false); // Arka planı sol menü rengine bırakır

        // Her sekmeyi kendi ikonu ve sayfa başlığıyla menüye ekler
        menuButonuEkle(butonListesi, "Bisikletler", "Bisiklet Yönetimi");
        menuButonuEkle(butonListesi, "İstasyonlar", "İstasyon Yönetimi");
        menuButonuEkle(butonListesi, "Kullanıcılar", "Kullanıcı Yönetimi");
        menuButonuEkle(butonListesi, "Kiralama", "Kiralama ve İade İşlemleri");
        menuButonuEkle(butonListesi, "Sorgulama", "Raporlama ve Veri Yapıları");

        sidebar.add(butonListesi, BorderLayout.CENTER); // Buton listesini menünün ortasına koyar

        // Alt kısımdaki karanlık/aydınlık mod geçiş butonu
        JButton btnTema = new JButton("Aydınlık Mod"); // Tema değiştirme butonu
        btnTema.setIcon(new MenuIkonu("Tema")); // Butona yarım daire tema ikonu ekler
        btnTema.setIconTextGap(10); // İkon ile yazı arasına boşluk koyar
        btnTema.setFocusPainted(false); // Seçim çerçevesini gizler
        btnTema.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // El imleci gösterir
        btnTema.setPreferredSize(new Dimension(190, 38)); // Buton boyutunu ayarlar
        btnTema.addActionListener(e -> { // Tıklanınca hafif ses çalıp temayı değiştirir
            tiklamaSesiCal();
            temaDegistir(btnTema);
        });
        sidebar.add(btnTema, BorderLayout.SOUTH); // Butonu menünün en altına sabitler

        return sidebar; // Hazırlanan yan menüyü döndürür
    }

    // Sol menünün arka planını ve sağ ayırıcı çizgisini aktif temaya göre ayarlar
    private void yanMenuRenginiGuncelle(JPanel sidebar) {
        Color menuBg = karanlikMod ? new Color(21, 28, 40) : Color.WHITE; // Koyu lacivert veya temiz beyaz
        Color ayirici = karanlikMod ? new Color(42, 52, 70) : new Color(226, 232, 240); // İnce ayırıcı çizgi
        sidebar.setBackground(menuBg); // Menü arka plan rengini uygular
        sidebar.setBorder(BorderFactory.createCompoundBorder( // Sağ kenara çizgi ve iç boşluk ekler
            BorderFactory.createMatteBorder(0, 0, 0, 1, ayirici),
            new EmptyBorder(20, 14, 20, 14)
        ));
    }

    // Yan menüye ikonlu, sesli ve standart boyutlu buton ekleyen yardımcı metot
    private void menuButonuEkle(JPanel container, String anahtar, String sayfaBasligi) {
        JButton btn = new JButton(anahtar); // Sekme adıyla butonu oluşturur
        btn.setIcon(new MenuIkonu(anahtar)); // Sekmeye özel çizgi ikonunu ekler
        btn.setIconTextGap(12); // İkon ile metin arasına 12 piksel boşluk koyar
        btn.setHorizontalAlignment(SwingConstants.LEFT); // İçeriği sola yaslar
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Yazı tipini ayarlar
        btn.setFocusPainted(false); // Odak çerçevesini kapatır
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // Üzerine gelince el imleci çıkar
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); // Tam genişlik ve 42 piksel yükseklik
        btn.setBorder(new EmptyBorder(8, 14, 8, 14)); // İç boşluk verir
        btn.addActionListener(e -> ekranDegistir(anahtar, sayfaBasligi, true)); // Tıklanınca hafif sesle geçiş yapar

        menuButonlari.put(anahtar, btn); // Vurgulama işlemi için haritaya kaydeder
        container.add(btn); // Butonu listeye ekler
        container.add(Box.createVerticalStrut(6)); // Butonlar arasına 6 piksel boşluk koyar
    }

    // Seçilen sekmeye geçiş yapar, hafif tıklama sesi çalar, aktif butonu vurgular ve paneli yeniler
    private void ekranDegistir(String anahtar, String sayfaBasligi, boolean sesCal) {
        if (sesCal) { // Kullanıcı menü butonuna bastığında hafif ses verir
            tiklamaSesiCal();
        }
        aktifSekme = anahtar; // Aktif sekme bilgisini günceller
        kartDuzeni.show(icerikPaneli, anahtar); // İlgili paneli öne getirir
        lblBaslik.setText(sayfaBasligi); // Üst başlığı değiştirir
        aktifPaneliYenile(); // Açılan panelin verilerini otomatik olarak tazeler
        butonVurgusunuGuncelle(); // Aktif menü butonunu vurgular
    }

    // Sadece aktif sekmenin butonunu kalın ve mavi vurgulu yapar
    private void butonVurgusunuGuncelle() {
        for (Map.Entry<String, JButton> entry : menuButonlari.entrySet()) {
            JButton b = entry.getValue();
            if (entry.getKey().equals(aktifSekme)) {
                b.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Aktif buton kalın
                b.putClientProperty("JButton.buttonType", "default"); // Vurgulu mavi görünüm
            } else {
                b.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // Pasif buton normal
                b.putClientProperty("JButton.buttonType", "borderless"); // Sade kenarlıksız görünüm
            }
        }
    }

    // O an açık olan panelin yenile() metodunu çağırarak ekranlar arası veri tutarlılığı sağlar
    private void aktifPaneliYenile() {
        switch (aktifSekme) { // Aktif sekmeye göre ilgili paneli yeniler
            case "Bisikletler": bisikletPaneli.yenile(); break;
            case "İstasyonlar": istasyonPaneli.yenile(); break;
            case "Kullanıcılar": kullaniciPaneli.yenile(); break;
            case "Kiralama": kiralamaPaneli.yenile(); break;
            case "Sorgulama": sorgulamaPaneli.yenile(); break;
        }
    }

    // FlatLaf karanlık ve aydınlık temaları arasında tam uyumlu geçiş yapar
    private void temaDegistir(JButton btnTema) {
        try {
            karanlikMod = !karanlikMod; // Tema durumunu tersine çevirir
            if (karanlikMod) {
                UIManager.setLookAndFeel(new FlatDarkLaf()); // Karanlık temel temayı yükler
                btnTema.setText("Aydınlık Mod"); // Buton metnini günceller
            } else {
                UIManager.setLookAndFeel(new FlatLightLaf()); // Aydınlık temel temayı yükler
                btnTema.setText("Karanlık Mod"); // Buton metnini günceller
            }
            temaRenkleriniUygula(karanlikMod); // ColorUIResource paletini yeni temaya uygular
            SwingUtilities.updateComponentTreeUI(this); // Tüm bileşenleri yeni renklere geçirir
            yanMenuRenginiGuncelle(yanMenu); // Sol yan menünün rengini günceller
            butonVurgusunuGuncelle(); // Menü butonlarının aktif/pasif stilini korur
            tumTablolariOrtala(icerikPaneli); // Tablo ortalamasını korur
            aktifPaneliYenile(); // Aktif panelin renklerini ve tablolarını yeniler
            revalidate(); // Pencere yerleşimini yeniden hesaplar
            repaint(); // Pencereyi baştan çizer
        } catch (Exception ex) {
            ex.printStackTrace(); // Tema yüklenirken hata olursa konsola yazar
        }
    }

    // Yan menü butonları için tekerlekli/döşemeli ve tema uyumlu vektör ikonları çizer
    private static class MenuIkonu implements Icon {
        private final String tur; // Hangi ikonun çizileceğini belirler

        public MenuIkonu(String tur) {
            this.tur = tur; // İkon türünü saklar
        }

        @Override
        public int getIconWidth() { return 18; } // İkon genişliği

        @Override
        public int getIconHeight() { return 18; } // İkon yüksekliği

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create(); // 2D çizim bağlamı oluşturur
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // Çizgileri yumuşatır
            g2.setColor(c.getForeground()); // Butonun mevcut yazı rengini kullanır (Dark/Light uyumlu)
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)); // İnce ve yuvarlak uçlu çizgi

            switch (tur) {
                case "Bisikletler": // İki tekerlekli sade bisiklet ikonu
                    g2.drawOval(x + 1, y + 10, 5, 5); // Sol tekerlek
                    g2.drawOval(x + 11, y + 10, 5, 5); // Sağ tekerlek
                    g2.drawLine(x + 3, y + 12, x + 7, y + 6); // Arka kadro
                    g2.drawLine(x + 7, y + 6, x + 12, y + 6); // Üst kadro
                    g2.drawLine(x + 11, y + 4, x + 14, y + 12); // Ön maşa
                    break;
                case "İstasyonlar": // Altında iki tekerlek/döşeme bulunan istasyon ikonu
                    g2.drawRoundRect(x + 3, y + 2, 12, 8, 2, 2); // Üst istasyon gövdesi
                    g2.drawLine(x + 6, y + 5, x + 12, y + 5); // İstasyon iç çizgisi
                    g2.drawOval(x + 3, y + 11, 4, 4); // Sol tekerlek/döşeme
                    g2.drawOval(x + 11, y + 11, 4, 4); // Sağ tekerlek/döşeme
                    break;
                case "Kullanıcılar": // Profil/kişi ikonu
                    g2.drawOval(x + 6, y + 2, 6, 6); // Baş
                    g2.drawArc(x + 2, y + 10, 14, 10, 0, 180); // Omuz yayı
                    break;
                case "Kiralama": // İki tekerlekli hareket/kiralama ikonu
                    g2.drawOval(x + 2, y + 11, 4, 4); // Sol tekerlek
                    g2.drawOval(x + 12, y + 11, 4, 4); // Sağ tekerlek
                    g2.drawLine(x + 4, y + 12, x + 8, y + 7); // Arka kol
                    g2.drawLine(x + 8, y + 7, x + 13, y + 7); // Üst kol
                    g2.drawLine(x + 2, y + 4, x + 15, y + 4); // Üst hareket çizgisi
                    break;
                case "Sorgulama": // Büyüteç arama ikonu
                    g2.drawOval(x + 2, y + 2, 10, 10); // Mercek dairesi
                    g2.drawLine(x + 11, y + 11, x + 16, y + 16); // Büyüteç sapı
                    break;
                default: // Tema butonu için yarım daire ikonu
                    g2.drawOval(x + 3, y + 3, 12, 12); // Dış çember
                    g2.fillArc(x + 3, y + 3, 12, 12, 90, 180); // Yarım dolgu
                    break;
            }
            g2.dispose(); // Çizim kaynağını serbest bırakır
        }
    }

    // Programın başlangıç noktası
    public static void main(String[] args) {
        try {
            FlatDarkLaf.setup(); // Başlangıçta FlatLaf karanlık temelini yükler
            temaRenkleriniUygula(true); // Gece laciverti tema renklerini uygular
            UIManager.put("Button.arc", 10); // Buton köşelerini yumuşatır
            UIManager.put("Component.arc", 10); // Açılır kutu köşelerini yumuşatır
            UIManager.put("TextComponent.arc", 10); // Metin kutusu köşelerini yumuşatır
            UIManager.put("Table.rowHeight", 34); // Tablo satır yüksekliğini ferah tutar
            UIManager.put("Table.showHorizontalLines", true); // Yatay tablo çizgilerini gösterir
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Swing arayüzünü güvenli olay iş parçacığında (EDT) başlatır
        SwingUtilities.invokeLater(() -> {
            AnaEkranFormu form = new AnaEkranFormu();
            form.setVisible(true); // Pencereyi görünür yapar
        });
    }
}