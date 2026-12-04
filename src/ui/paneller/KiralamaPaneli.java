 package ui.paneller; // Kiralama ekranı bu pakette yer alır

import bal.servisler.BisikletServisi; // Bisiklet verileri için servis
import bal.servisler.IstasyonServisi; // İstasyon verileri için servis
import bal.servisler.KiralamaServisi; // Kiralama ve iade işlemleri için servis
import bal.servisler.KullaniciServisi; // Kullanıcı verileri için servis
import bal.servisler.VeriYapilariYoneticisi; // Stack işlem geçmişine kayıt atmak için
import bal.varliklar.Bisiklet; // Bisiklet modeli
import bal.varliklar.Istasyon; // İstasyon modeli
import bal.varliklar.Kullanici; // Kullanıcı modeli
import bal.veri_baglama.TabloBaglayici; // Tablo ve ComboBox doldurma yardımcısı

import javax.swing.*; // Swing arayüz bileşenleri
import javax.swing.border.EmptyBorder; // İç boşluk ayarı için
import javax.swing.table.DefaultTableCellRenderer; // Tablo hücrelerini ortalamak için
import javax.swing.table.DefaultTableModel; // Tablo modeli
import java.awt.*; // Layout, renk ve font ayarları
import java.time.LocalTime; // İşlem saatini almak için
import java.time.format.DateTimeFormatter; // Saati HH:mm:ss şeklinde yazmak için
import java.util.List; // Liste kullanımı için

public class KiralamaPaneli extends JPanel { // Bisiklet kiralama ve iade ekranı
    private static final DateTimeFormatter SAAT_FORMATI = DateTimeFormatter.ofPattern("HH:mm:ss"); // Saat formatı

    // Servis nesnelerini oluşturuyoruz
    private final KiralamaServisi kiralamaServisi = new KiralamaServisi();
    private final KullaniciServisi kullaniciServisi = new KullaniciServisi();
    private final BisikletServisi bisikletServisi = new BisikletServisi();
    private final IstasyonServisi istasyonServisi = new IstasyonServisi();

    // Kiralama ve iade kutuları ile hareket tablosu
    private JComboBox<Kullanici> cmbKullanici; // Kullanıcı seçimi
    private JComboBox<Bisiklet> cmbBisiklet; // Müsait bisikletler listesi
    private JComboBox<Istasyon> cmbBaslangicIstasyon; // Bisikletin alınacağı istasyon
    private JComboBox<Bisiklet> cmbIadeBisiklet; // Kirada olan bisikletler listesi
    private JComboBox<Istasyon> cmbIadeIstasyon; // İade edilecek istasyon
    private JTable tablo; // Kiralama geçmişi tablosu
    private DefaultTableModel model; // Tablo verilerini tutan model

    public KiralamaPaneli() { // Panel açıldığında arayüzü kuran kurucu metot
        setLayout(new BorderLayout(12, 12)); // Ana yerleşim düzeni ve boşluklar
        setBorder(new EmptyBorder(4, 0, 0, 0)); // Üstten hafif boşluk bırakır

        JPanel ustKartlar = new JPanel(new GridLayout(1, 2, 12, 0)); // Kiralama ve iade kartlarını yan yana koyar

        // Kiralama kartı
        JPanel kiralaKarti = new JPanel(new BorderLayout(0, 10)); // Kiralama alanı için kart paneli
        kiralaKarti.setBorder(BorderFactory.createCompoundBorder( // İnce çerçeve ve iç boşluk ekler
            BorderFactory.createLineBorder(new Color(128, 128, 128, 60), 1, true),
            new EmptyBorder(12, 14, 12, 14)
        ));
        JLabel lblKiralaBaslik = new JLabel("Yeni Kiralama Başlat"); // Kiralama kartı başlığı
        lblKiralaBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Başlığı kalın yapar
        kiralaKarti.add(lblKiralaBaslik, BorderLayout.NORTH); // Başlığı üste ekler

        JPanel kiralaForm = new JPanel(new GridLayout(3, 2, 8, 8)); // 3 satır 2 sütun kiralama formu
        kiralaForm.add(new JLabel("Kullanıcı:")); // Kullanıcı etiketi
        cmbKullanici = new JComboBox<>(); // Kullanıcı açılır listesi
        kiralaForm.add(cmbKullanici); // Kutuyu forma ekler

        kiralaForm.add(new JLabel("Bisiklet (Müsait):")); // Müsait bisiklet etiketi
        cmbBisiklet = new JComboBox<>(); // Müsait bisiklet açılır listesi
        kiralaForm.add(cmbBisiklet); // Kutuyu forma ekler

        kiralaForm.add(new JLabel("Başlangıç İstasyonu:")); // Başlangıç istasyonu etiketi
        cmbBaslangicIstasyon = new JComboBox<>(); // İstasyon açılır listesi
        kiralaForm.add(cmbBaslangicIstasyon); // Kutuyu forma ekler
        kiralaKarti.add(kiralaForm, BorderLayout.CENTER); // Formu kartın ortasına yerleştirir

        JButton btnKirala = new JButton("Kirala"); // Kiralama işlemini başlatan buton
        btnKirala.putClientProperty("JButton.buttonType", "default"); // Vurgulu buton görünümü verir
        kiralaKarti.add(btnKirala, BorderLayout.SOUTH); // Butonu kartın altına ekler

        // İade kartı
        JPanel iadeKarti = new JPanel(new BorderLayout(0, 10)); // İade alanı için kart paneli
        iadeKarti.setBorder(BorderFactory.createCompoundBorder( // Çerçeve ve iç boşluk ekler
            BorderFactory.createLineBorder(new Color(128, 128, 128, 60), 1, true),
            new EmptyBorder(12, 14, 12, 14)
        ));
        JLabel lblIadeBaslik = new JLabel("Bisiklet İade Al"); // İade kartı başlığı
        lblIadeBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Başlığı kalın yapar
        iadeKarti.add(lblIadeBaslik, BorderLayout.NORTH); // Başlığı üste ekler

        JPanel iadeForm = new JPanel(new GridLayout(3, 2, 8, 8)); // 3 satır 2 sütun iade formu
        iadeForm.add(new JLabel("Kiradaki Bisiklet:")); // Kiradaki bisiklet etiketi
        cmbIadeBisiklet = new JComboBox<>(); // Kiradaki bisiklet listesi
        iadeForm.add(cmbIadeBisiklet); // Kutuyu forma ekler

        iadeForm.add(new JLabel("İade İstasyonu:")); // İade istasyonu etiketi
        cmbIadeIstasyon = new JComboBox<>(); // İade istasyonu listesi
        iadeForm.add(cmbIadeIstasyon); // Kutuyu forma ekler

        iadeForm.add(new JLabel("")); // Kiralama kartı ile aynı hizada kalması için boş alan
        iadeForm.add(new JLabel("")); // İkinci boş hücre
        iadeKarti.add(iadeForm, BorderLayout.CENTER); // Formu kartın ortasına koyar

        JButton btnIade = new JButton("İade Et"); // İade işlemini tamamlayan buton
        iadeKarti.add(btnIade, BorderLayout.SOUTH); // Butonu kartın altına ekler

        ustKartlar.add(kiralaKarti); // Sol tarafa kiralama kartını ekler
        ustKartlar.add(iadeKarti); // Sağ tarafa iade kartını ekler
        add(ustKartlar, BorderLayout.NORTH); // İki kartı ekranın üstüne koyar

        // Alt kısımdaki hareket tablosu alanı
        JPanel tabloAlani = new JPanel(new BorderLayout(0, 8)); // Tablo ve başlığı tutan panel
        JPanel tabloUst = new JPanel(new BorderLayout()); // Başlık ve yenile butonunu yan yana tutar
        JLabel lblTabloBaslik = new JLabel("Kiralama ve İade Hareketleri"); // Tablo başlığı
        lblTabloBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14)); // Kalın yazı tipi
        JButton btnYenile = new JButton("Listeleri Yenile"); // Manuel yenileme butonu
        tabloUst.add(lblTabloBaslik, BorderLayout.WEST); // Başlığı sola koyar
        tabloUst.add(btnYenile, BorderLayout.EAST); // Yenile butonunu sağa koyar

        tablo = new JTable(); // Hareket tablosunu oluşturur
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Tek satır seçimine izin verir
        tablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13)); // Sütun başlıklarını kalın yapar
        JScrollPane scroll = new JScrollPane(tablo); // Kaydırma çubuğu ekler
        scroll.setBorder(BorderFactory.createLineBorder(new Color(128, 128, 128, 60), 1, true)); // İnce kenarlık

        tabloAlani.add(tabloUst, BorderLayout.NORTH); // Tablo üst çubuğunu ekler
        tabloAlani.add(scroll, BorderLayout.CENTER); // Tabloyu ortaya yerleştirir
        add(tabloAlani, BorderLayout.CENTER); // Tablo alanını ana panele ekler

        // Buton olaylarını bağlıyoruz
        btnKirala.addActionListener(e -> kirala()); // Kirala butonuna tıklanınca kirala() çalışır
        btnIade.addActionListener(e -> iade()); // İade butonuna tıklanınca iade() çalışır
        btnYenile.addActionListener(e -> yenile()); // Yenile butonuna tıklanınca listeler güncellenir

        // Bisiklet seçilince bulunduğu istasyonu otomatik olarak seçer
        cmbBisiklet.addActionListener(e -> {
            Bisiklet b = (Bisiklet) cmbBisiklet.getSelectedItem(); // Seçilen bisikleti alır
            if (b != null) { // Bisiklet seçiliyse istasyonunu bulur
                for (int i = 0; i < cmbBaslangicIstasyon.getItemCount(); i++) { // İstasyonları gezer
                    Istasyon st = cmbBaslangicIstasyon.getItemAt(i); // Sıradaki istasyonu alır
                    if (st.id == b.bulunduguIstasyonId) { // ID uyuşuyorsa otomatik seçer
                        cmbBaslangicIstasyon.setSelectedIndex(i);
                        return; // Bulunca döngüden çıkar
                    }
                }
            }
        });

        yenile(); // Açılışta tüm listeleri ve tabloyu doldurur
    }

    // Sekmeye geçildiğinde otomatik çağrılır, tüm listeleri ve tabloyu yeniler
    public void yenile() {
        TabloBaglayici.kullaniciComboBoxDoldur(cmbKullanici, kullaniciServisi.tumKullanicilariGetir()); // Kullanıcıları doldurur

        List<Bisiklet> tumB = bisikletServisi.tumBisikletleriGetir(); // Tüm bisikletleri getirir

        cmbBisiklet.removeAllItems(); // Önceki müsait bisiklet listesini temizler
        for (Bisiklet b : tumB) { // Sadece silinmemiş ve müsait olanları ekler
            if (b.silindiMi) continue; // Silinmişse geçer
            if ("Müsait".equals(b.durum)) cmbBisiklet.addItem(b); // Müsaitse listeye ekler
        }

        cmbIadeBisiklet.removeAllItems(); // Önceki kiradaki bisiklet listesini temizler
        for (Bisiklet b : tumB) { // Sadece silinmemiş ve kirada olanları ekler
            if (b.silindiMi) continue; // Silinmişse geçer
            if ("Kirada".equals(b.durum)) cmbIadeBisiklet.addItem(b); // Kiradaysa iade listesine ekler
        }

        List<Istasyon> istler = istasyonServisi.tumIstasyonlariGetir(); // Tüm istasyonları alır
        TabloBaglayici.istasyonComboBoxDoldur(cmbBaslangicIstasyon, istler); // Başlangıç istasyonlarını doldurur
        TabloBaglayici.istasyonComboBoxDoldur(cmbIadeIstasyon, istler); // İade istasyonlarını doldurur

        model = TabloBaglayici.kiralamaTablosuOlustur(kiralamaServisi.tumHareketleriGetir()); // Hareket tablosunu oluşturur
        tablo.setModel(model); // Modeli tabloya bağlar
        tabloHucresiniOrtala(); // Tablo verilerini başlıkların altına ortalar
    }

    // Tablodaki tüm sütunları yatayda ortalar
    private void tabloHucresiniOrtala() {
        DefaultTableCellRenderer ortali = new DefaultTableCellRenderer(); // Ortalama nesnesi oluşturur
        ortali.setHorizontalAlignment(SwingConstants.CENTER); // Metni ortaya hizalar
        for (int i = 0; i < tablo.getColumnCount(); i++) { // Her sütuna tek tek uygular
            tablo.getColumnModel().getColumn(i).setCellRenderer(ortali);
        }
    }

    // Seçilen kullanıcı ve bisiklet ile kiralama işlemini yapar
    private void kirala() {
        Kullanici k = (Kullanici) cmbKullanici.getSelectedItem(); // Seçili kullanıcıyı alır
        Bisiklet b = (Bisiklet) cmbBisiklet.getSelectedItem(); // Seçili bisikleti alır
        Istasyon st = (Istasyon) cmbBaslangicIstasyon.getSelectedItem(); // Seçili istasyonu alır
        if (k == null || b == null || st == null) { // Eksik seçim varsa uyarır
            JOptionPane.showMessageDialog(this, "Lütfen tüm kiralama alanlarını seçin.");
            return; // İşlemi durdurur
        }
        boolean ok = kiralamaServisi.kirala(k.id, b.bisikletKodu, st.id); // Servis üzerinden kiralar
        if (!ok) { // Kiralama yapılamadıysa bilgi verir
            JOptionPane.showMessageDialog(this, "Kiralama işlemi başarısız oldu.");
        } else { // Başarılıysa Stack geçmişine saatli kayıt atar
            String saat = LocalTime.now().format(SAAT_FORMATI); // Anlık saati alır
            VeriYapilariYoneticisi.islemEkle("[" + saat + "] Kiralama: " + b.bisikletKodu + " -> " + k.adSoyad);
            JOptionPane.showMessageDialog(this, "Kiralama başarılı.");
        }
        yenile(); // Listeleri ve tabloyu günceller
    }

    // Kiradaki bisikleti seçilen istasyona geri teslim alır
    private void iade() {
        Bisiklet b = (Bisiklet) cmbIadeBisiklet.getSelectedItem(); // İade edilecek bisikleti alır
        Istasyon st = (Istasyon) cmbIadeIstasyon.getSelectedItem(); // İade istasyonunu alır
        if (b == null || st == null) { // Eksik seçim varsa uyarır
            JOptionPane.showMessageDialog(this, "Lütfen iade edilecek bisikleti ve istasyonu seçin.");
            return; // İşlemi durdurur
        }
        Istasyon guncelSt = istasyonServisi.idIleGetir(st.id); // İstasyonun güncel doluluk bilgisini alır
        if (guncelSt.mevcutBisikletSayisi >= guncelSt.kapasite) { // İstasyon doluysa iadeyi engeller
            JOptionPane.showMessageDialog(this, "Seçilen istasyon dolu (" + guncelSt.mevcutBisikletSayisi + "/" + guncelSt.kapasite + "), iade edilemez.");
            return; // İşlemi durdurur
        }
        boolean ok = kiralamaServisi.iadeEt(b.bisikletKodu, st.id); // Servis üzerinden iade işlemini yapar
        if (!ok) { // İade başarısız olursa uyarır
            JOptionPane.showMessageDialog(this, "İade işlemi başarısız oldu.");
        } else { // Başarılıysa Stack geçmişine saatli kayıt atar
            String saat = LocalTime.now().format(SAAT_FORMATI); // Anlık saati alır
            VeriYapilariYoneticisi.islemEkle("[" + saat + "] İade: " + b.bisikletKodu + " -> " + guncelSt.istasyonAdi);
            JOptionPane.showMessageDialog(this, "İade başarılı.");
        }
        yenile(); // Listeleri ve tabloyu günceller
    }
}