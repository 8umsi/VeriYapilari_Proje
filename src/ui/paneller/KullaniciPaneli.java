 package ui.paneller; // Kullanıcı ekranı bu pakette yer alır

import bal.servisler.KullaniciServisi; // Kullanıcı işlemleri için servis
import bal.servisler.VeriYapilariYoneticisi; // Stack geçmişine işlem eklemek için
import bal.varliklar.Kullanici; // Kullanıcı modeli
import bal.veri_baglama.TabloBaglayici; // Kullanıcı tablosu oluşturma yardımcısı
import ui.dogrulama.GirisDogrulama; // Boş alan ve karakter sınırı kontrolleri

import javax.swing.*; // Swing arayüz bileşenleri
import javax.swing.border.EmptyBorder; // İç boşluk ayarı
import javax.swing.event.DocumentEvent; // Arama kutusu değişiklik olayı
import javax.swing.event.DocumentListener; // Arama kutusunu dinlemek için
import javax.swing.table.DefaultTableCellRenderer; // Tablo hücrelerini ortalamak için
import javax.swing.table.DefaultTableModel; // Tablo veri modeli
import javax.swing.table.TableRowSorter; // Anlık tablo filtreleme ve sıralama
import java.awt.*; // Layout, renk ve font ayarları
import java.time.LocalTime; // İşlem saatini almak için
import java.time.format.DateTimeFormatter; // Saati HH:mm:ss formatında yazmak için
import java.util.regex.Pattern; // Arama metnini güvenli hale getirmek için

public class KullaniciPaneli extends JPanel { // Kullanıcı yönetim ekranı
    private static final int MAX_AD_UZUNLUK = 30; // Ad soyad için üst sınır
    private static final int MIN_AD_UZUNLUK = 3; // Ad soyad için alt sınır
    private static final int MAX_TEL_UZUNLUK = 11; // Telefon numarası için hane sınırı
    private static final DateTimeFormatter SAAT_FORMATI = DateTimeFormatter.ofPattern("HH:mm:ss"); // Saat formatı

    private final KullaniciServisi servis = new KullaniciServisi(); // Kullanıcı servis nesnesi

    private JTextField txtArama; // Hızlı arama kutusu
    private JTextField txtAdSoyad; // Ad soyad giriş kutusu
    private JTextField txtTelefon; // Telefon giriş kutusu

    private JTable tablo; // Kullanıcılar tablosu
    private DefaultTableModel model; // Tablo modeli
    private TableRowSorter<DefaultTableModel> siralayici; // Tablo filtreleme aracı
    private int seciliId = -1; // Seçilen kullanıcının ID'si (-1 ise seçim yok)

    public KullaniciPaneli() { // Panel açıldığında arayüzü kuran kurucu metot
        setLayout(new BorderLayout(12, 12)); // Ana düzen ve bileşen boşlukları
        setBorder(new EmptyBorder(4, 0, 0, 0)); // Üstten hafif boşluk bırakır

        JPanel ustKart = new JPanel(new BorderLayout(0, 10)); // Arama, form ve butonların üst kartı
        ustKart.setBorder(BorderFactory.createCompoundBorder( // İnce çerçeve ve iç boşluk
            BorderFactory.createLineBorder(new Color(128, 128, 128, 60), 1, true),
            new EmptyBorder(12, 14, 12, 14)
        ));

        // Hızlı arama satırı
        JPanel aramaPanel = new JPanel(new BorderLayout(8, 0)); // Arama etiketi ve kutusunu yan yana tutar
        JLabel lblAra = new JLabel("Hızlı Ara:"); // Arama etiketi
        lblAra.setFont(new Font("Segoe UI", Font.BOLD, 12)); // Etiketi kalın yapar
        txtArama = new JTextField(); // Arama kutusunu oluşturur
        txtArama.putClientProperty("JTextField.placeholderText", "Ad soyad veya telefon numarası ara..."); // İpucu yazısı
        GirisDogrulama.karakterSiniriEkle(txtArama, 40, false); // Arama kutusuna 40 karakter sınırı koyar
        txtArama.getDocument().addDocumentListener(new DocumentListener() { // Yazdıkça tabloyu filtreler
            public void insertUpdate(DocumentEvent e) { filtrele(); } // Harf yazılınca çalışır
            public void removeUpdate(DocumentEvent e) { filtrele(); } // Harf silinince çalışır
            public void changedUpdate(DocumentEvent e) { filtrele(); } // Değişiklik olunca çalışır
        });
        aramaPanel.add(lblAra, BorderLayout.WEST); // Etiketi sola koyar
        aramaPanel.add(txtArama, BorderLayout.CENTER); // Kutuyu ortaya yayar

        // Giriş formu satırı
        JPanel form = new JPanel(new GridLayout(1, 4, 10, 8)); // 1 satır 4 sütun yatay form
        form.add(new JLabel("Ad Soyad:")); // Ad soyad etiketi
        txtAdSoyad = new JTextField(); // Ad soyad kutusu
        txtAdSoyad.putClientProperty("JTextField.placeholderText", "En fazla 30 karakter (Örn: Ahmet Yılmaz)"); // İpucu yazısı
        GirisDogrulama.karakterSiniriEkle(txtAdSoyad, MAX_AD_UZUNLUK, false); // En fazla 30 karakter sınırı koyar
        form.add(txtAdSoyad); // Kutuyu forma ekler

        form.add(new JLabel("Telefon:")); // Telefon etiketi
        txtTelefon = new JTextField(); // Telefon kutusu
        txtTelefon.putClientProperty("JTextField.placeholderText", "Örn: 05551234567 (11 hane)"); // İpucu yazısı
        GirisDogrulama.karakterSiniriEkle(txtTelefon, MAX_TEL_UZUNLUK, true); // Sadece rakam ve en fazla 11 hane
        form.add(txtTelefon); // Kutuyu forma ekler

        // İşlem butonları
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); // Butonları soldan dizer
        JButton btnEkle = new JButton("+ Yeni Kullanıcı"); // Ekleme butonu
        btnEkle.putClientProperty("JButton.buttonType", "default"); // Vurgulu ana buton stili
        JButton btnGuncelle = new JButton("Güncelle"); // Güncelleme butonu
        JButton btnSil = new JButton("Sil"); // Silme butonu
        JButton btnTemizle = new JButton("Temizle"); // Temizleme butonu

        btnPanel.add(btnEkle); // Butonları sırayla panele ekler
        btnPanel.add(btnGuncelle);
        btnPanel.add(btnSil);
        btnPanel.add(btnTemizle);

        ustKart.add(aramaPanel, BorderLayout.NORTH); // Arama çubuğunu üste koyar
        ustKart.add(form, BorderLayout.CENTER); // Formu ortaya koyar
        ustKart.add(btnPanel, BorderLayout.SOUTH); // Butonları alta koyar
        add(ustKart, BorderLayout.NORTH); // Üst kartı panele ekler

        // Kullanıcılar tablosu
        tablo = new JTable(); // Tabloyu oluşturur
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // Tek satır seçimine izin verir
        tablo.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13)); // Başlıkları kalın yapar
        JScrollPane scroll = new JScrollPane(tablo); // Kaydırma çubuğu ekler
        scroll.setBorder(BorderFactory.createLineBorder(new Color(128, 128, 128, 60), 1, true)); // İnce kenarlık
        add(scroll, BorderLayout.CENTER); // Tabloyu ortaya yerleştirir

        // Buton olayları
        btnEkle.addActionListener(e -> ekle()); // Ekle butonuna basılınca ekle() çalışır
        btnGuncelle.addActionListener(e -> guncelle()); // Güncelle butonuna basılınca guncelle() çalışır
        btnSil.addActionListener(e -> sil()); // Sil butonuna basılınca sil() çalışır
        btnTemizle.addActionListener(e -> temizle()); // Temizle butonuna basılınca form sıfırlanır

        // Tablodan satır seçilince kutuları doldurur
        tablo.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return; // Seçim tamamlanmadan tetiklenmesin
            int viewRow = tablo.getSelectedRow(); // Seçili satır indeksini alır
            if (viewRow >= 0) { // Satır seçiliyse bilgileri getirir
                int modelRow = tablo.convertRowIndexToModel(viewRow); // Filtreleme varsa gerçek satırı bulur
                seciliId = (Integer) model.getValueAt(modelRow, 0); // ID değerini alır
                Kullanici k = servis.idIleGetir(seciliId); // Kullanıcıyı servisten çeker
                txtAdSoyad.setText(k.adSoyad); // Ad soyadı kutuya yazar
                txtTelefon.setText(k.telefon); // Telefonu kutuya yazar
            }
        });

        yenile(); // Açılışta tabloyu doldurur
    }

    // Tablodaki hücreleri başlıkların altına ortalar ve ID sütununu daraltır
    private void tabloStiliniUygula() {
        DefaultTableCellRenderer ortali = new DefaultTableCellRenderer(); // Ortalama nesnesi
        ortali.setHorizontalAlignment(SwingConstants.CENTER); // Metinleri ortaya hizalar

        for (int i = 0; i < tablo.getColumnCount(); i++) { // Her sütuna uygular
            tablo.getColumnModel().getColumn(i).setCellRenderer(ortali);
        }
        if (tablo.getColumnCount() > 0) { // ID sütunu gereksiz geniş olmasın
            tablo.getColumnModel().getColumn(0).setMaxWidth(90);
            tablo.getColumnModel().getColumn(0).setPreferredWidth(70);
        }
    }

    // Arama kutusundaki yazıya göre tabloyu filtreler
    private void filtrele() {
        if (siralayici == null) return; // Tablo hazır değilse çıkar
        String metin = txtArama.getText().trim(); // Aranan metni alır
        if (metin.isEmpty()) { // Boşsa tüm satırları gösterir
            siralayici.setRowFilter(null);
        } else { // Büyük/küçük harf duyarsız arama yapar
            siralayici.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(metin)));
        }
    }

    // Sekmeye geçilince otomatik çağrılır, tabloyu güncel verilerle yeniler
    public void yenile() {
        model = TabloBaglayici.kullaniciTablosuOlustur(servis.tumKullanicilariGetir()); // Güncel listeyi alır
        tablo.setModel(model); // Modele bağlar
        tabloStiliniUygula(); // Hücreleri ortalar
        siralayici = new TableRowSorter<>(model); // Sıralayıcıyı bağlar
        tablo.setRowSorter(siralayici);
        filtrele(); // Arama metni varsa korur
    }

    // Formu ve seçimi sıfırlar
    private void temizle() {
        txtAdSoyad.setText(""); // Ad soyad kutusunu boşaltır
        txtTelefon.setText(""); // Telefon kutusunu boşaltır
        seciliId = -1; // Seçili ID'yi sıfırlar
        tablo.clearSelection(); // Tablo seçimini kaldırır
    }

    // Ad soyad ve telefon kurallarını kontrol eder
    private boolean girislerGecerliMi(String adSoyad, String telefon) {
        if (!GirisDogrulama.zorunluAlanDoluMu(adSoyad)) { // Ad soyad boş mu kontrolü
            JOptionPane.showMessageDialog(this, "Ad soyad boş olamaz.");
            return false;
        }
        if (adSoyad.length() < MIN_AD_UZUNLUK || adSoyad.length() > MAX_AD_UZUNLUK) { // Uzunluk kontrolü
            JOptionPane.showMessageDialog(this, "Ad soyad en az " + MIN_AD_UZUNLUK + ", en fazla " + MAX_AD_UZUNLUK + " karakter olmalıdır.");
            return false;
        }
        if (!adSoyad.matches("[\\p{L}\\s]+")) { // Sadece harf ve boşluk olsun
            JOptionPane.showMessageDialog(this, "Ad soyad sadece harf ve boşluk içerebilir.");
            return false;
        }
        if (adSoyad.toLowerCase().matches(".*(.)\\1{2,}.*")) { // Aynı harf 3 kez üst üste gelmesin
            JOptionPane.showMessageDialog(this, "Ad soyad içinde aynı harf 3 kez üst üste tekrar edemez.");
            return false;
        }
        if (!telefon.isEmpty() && !telefon.matches("\\d{10,11}")) { // Telefon girildiyse 10-11 rakam olsun
            JOptionPane.showMessageDialog(this, "Telefon numarası 10 veya 11 haneli rakamlardan oluşmalıdır.");
            return false;
        }
        return true; // Tüm kontroller geçti
    }

    // Yeni kullanıcı kaydeder
    private void ekle() {
        String adSoyad = txtAdSoyad.getText().trim().replaceAll("\\s+", " "); // Fazla boşlukları temizler
        String telefon = txtTelefon.getText().trim(); // Telefonu alır
        if (!girislerGecerliMi(adSoyad, telefon)) return; // Kurala uymuyorsa durdurur

        Kullanici k = new Kullanici(); // Yeni kullanıcı nesnesi oluşturur
        k.adSoyad = adSoyad; // Ad soyadı atar
        k.telefon = telefon; // Telefonu atar
        servis.kaydet(k); // JSON dosyasına kaydeder
        String saat = LocalTime.now().format(SAAT_FORMATI); // İşlem saatini alır
        VeriYapilariYoneticisi.islemEkle("[" + saat + "] Yeni kullanıcı: " + k.adSoyad); // Stack geçmişine ekler
        yenile(); // Tabloyu günceller
        temizle(); // Formu temizler
    }

    // Seçili kullanıcıyı günceller
    private void guncelle() {
        if (seciliId == -1) { // Seçim yoksa uyarır
            JOptionPane.showMessageDialog(this, "Güncellemek için bir kullanıcı seçin.");
            return;
        }
        String adSoyad = txtAdSoyad.getText().trim().replaceAll("\\s+", " "); // Ad soyadı alır
        String telefon = txtTelefon.getText().trim(); // Telefonu alır
        if (!girislerGecerliMi(adSoyad, telefon)) return; // Doğrulama kontrolü

        Kullanici k = servis.idIleGetir(seciliId); // Seçili kullanıcıyı bulur
        k.adSoyad = adSoyad; // Yeni adı atar
        k.telefon = telefon; // Yeni telefonu atar
        servis.kaydet(k); // Dosyaya kaydeder
        String saat = LocalTime.now().format(SAAT_FORMATI); // İşlem saatini alır
        VeriYapilariYoneticisi.islemEkle("[" + saat + "] Kullanıcı güncellendi: " + k.adSoyad); // Stack geçmişine ekler
        yenile(); // Tabloyu günceller
        temizle(); // Formu temizler
    }

    // Seçili kullanıcıyı siler
    private void sil() {
        if (seciliId == -1) { // Seçim yoksa uyarır
            JOptionPane.showMessageDialog(this, "Silmek için bir kullanıcı seçin.");
            return;
        }
        Kullanici k = servis.idIleGetir(seciliId); // Kullanıcıyı getirir
        k.silindiMi = true; // Silindi olarak işaretler
        servis.kaydet(k); // Değişikliği kaydeder
        String saat = LocalTime.now().format(SAAT_FORMATI); // İşlem saatini alır
        VeriYapilariYoneticisi.islemEkle("[" + saat + "] Kullanıcı silindi: " + k.adSoyad); // Stack geçmişine ekler
        yenile(); // Tabloyu günceller
        temizle(); // Formu temizler
    }
}