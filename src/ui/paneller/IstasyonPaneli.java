 package ui.paneller; // İstasyon ekranı bu pakette yer alır

import bal.servisler.IstasyonServisi; // İstasyon işlemleri için servis
import bal.servisler.VeriYapilariYoneticisi; // Stack geçmişine işlem eklemek için
import bal.varliklar.Istasyon; // İstasyon modeli
import bal.veri_baglama.TabloBaglayici; // İstasyon tablosu oluşturma yardımcısı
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

public class IstasyonPaneli extends JPanel { // İstasyon yönetim ekranı
    private static final DateTimeFormatter SAAT_FORMATI = DateTimeFormatter.ofPattern("HH:mm:ss"); // Saat formatı
    private final IstasyonServisi servis = new IstasyonServisi(); // İstasyon servis nesnesi

    private JTextField txtArama; // Hızlı arama kutusu
    private JTextField txtAd; // İstasyon adı giriş kutusu
    private JTextField txtKapasite; // Kapasite giriş kutusu

    private JTable tablo; // İstasyonlar tablosu
    private DefaultTableModel model; // Tablo modeli
    private TableRowSorter<DefaultTableModel> siralayici; // Tablo filtreleme aracı
    private int seciliId = -1; // Seçilen istasyonun ID'si (-1 ise seçim yok)

    public IstasyonPaneli() { // Panel açıldığında arayüzü kuran kurucu metot
        setLayout(new BorderLayout(12, 12)); // Ana düzen ve bileşen boşlukları
        setBorder(new EmptyBorder(4, 0, 0, 0)); // Üstten hafif boşluk bırakır

        JPanel ustKart = new JPanel(new BorderLayout(0, 10)); // Arama, form ve butonların üst kartı
        ustKart.setBorder(BorderFactory.createCompoundBorder( // İnce çerçeve ve iç boşluk
            BorderFactory.createLineBorder(new Color(128, 128, 128, 60), 1, true),
            new EmptyBorder(12, 14, 12, 14)
        ));

        // Hızlı arama satırı
        JPanel aramaPanel = new JPanel(new BorderLayout(8, 0)); // Etiket ve kutuyu yan yana tutar
        JLabel lblAra = new JLabel("Hızlı Ara:"); // Arama etiketi
        lblAra.setFont(new Font("Segoe UI", Font.BOLD, 12)); // Etiketi kalın yapar
        txtArama = new JTextField(); // Arama kutusunu oluşturur
        txtArama.putClientProperty("JTextField.placeholderText", "İstasyon adı veya kapasite ara..."); // İpucu yazısı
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
        form.add(new JLabel("İstasyon Adı:")); // İstasyon adı etiketi
        txtAd = new JTextField(); // İstasyon adı kutusu
        txtAd.putClientProperty("JTextField.placeholderText", "En fazla 40 karakter (Örn: Merkez Kampüs)"); // İpucu yazısı
        GirisDogrulama.karakterSiniriEkle(txtAd, 40, false); // En fazla 40 karakter sınırı koyar
        form.add(txtAd); // Kutuyu forma ekler

        form.add(new JLabel("Kapasite:")); // Kapasite etiketi
        txtKapasite = new JTextField(); // Kapasite kutusu
        txtKapasite.putClientProperty("JTextField.placeholderText", "Örn: 15 (En fazla 4 rakam)"); // İpucu yazısı
        GirisDogrulama.karakterSiniriEkle(txtKapasite, 4, true); // Sadece rakam ve en fazla 4 hane
        form.add(txtKapasite); // Kutuyu forma ekler

        // İşlem butonları
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); // Butonları soldan dizer
        JButton btnEkle = new JButton("+ Yeni İstasyon"); // Ekleme butonu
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

        // İstasyonlar tablosu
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
                Istasyon st = servis.idIleGetir(seciliId); // İstasyonu servisten çeker
                txtAd.setText(st.istasyonAdi); // İstasyon adını kutuya yazar
                txtKapasite.setText(String.valueOf(st.kapasite)); // Kapasiteyi kutuya yazar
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
        model = TabloBaglayici.istasyonTablosuOlustur(servis.tumIstasyonlariGetir()); // Güncel listeyi alır
        tablo.setModel(model); // Modele bağlar
        tabloStiliniUygula(); // Hücreleri ortalar
        siralayici = new TableRowSorter<>(model); // Sıralayıcıyı bağlar
        tablo.setRowSorter(siralayici);
        filtrele(); // Arama metni varsa korur
    }

    // Formu ve seçimi sıfırlar
    private void temizle() {
        txtAd.setText(""); // İstasyon adı kutusunu boşaltır
        txtKapasite.setText(""); // Kapasite kutusunu boşaltır
        seciliId = -1; // Seçili ID'yi sıfırlar
        tablo.clearSelection(); // Tablo seçimini kaldırır
    }

    // Kapasite kutusundaki sayının geçerli pozitif tam sayı olup olmadığını kontrol eder
    private Integer kapasiteOku() {
        try { // Metni tam sayıya çevirir
            int kap = Integer.parseInt(txtKapasite.getText().trim());
            if (kap <= 0) { // 0 veya negatifse uyarır
                JOptionPane.showMessageDialog(this, "Kapasite 0'dan büyük bir tam sayı olmalıdır.");
                return null;
            }
            return kap; // Geçerli kapasiteyi döndürür
        } catch (NumberFormatException ex) { // Boş veya hatalı giriş olursa uyarır
            JOptionPane.showMessageDialog(this, "Lütfen kapasite için geçerli bir sayı giriniz.");
            return null;
        }
    }

    // Yeni istasyon kaydeder
    private void ekle() {
        String ad = txtAd.getText().trim().replaceAll("\\s+", " "); // Fazla boşlukları temizler
        if (!GirisDogrulama.zorunluAlanDoluMu(ad) || ad.length() < 2) { // Boş veya çok kısa mı kontrolü
            JOptionPane.showMessageDialog(this, "İstasyon adı en az 2 karakter olmalıdır.");
            return;
        }
        Integer kap = kapasiteOku(); // Kapasiteyi doğrular
        if (kap == null) return; // Geçersizse durdurur

        Istasyon i = new Istasyon(); // Yeni istasyon nesnesi oluşturur
        i.istasyonAdi = ad; // Adı atar
        i.kapasite = kap; // Kapasiteyi atar
        i.mevcutBisikletSayisi = 0; // Başlangıçta içinde bisiklet yok
        servis.kaydet(i); // JSON dosyasına kaydeder
        String saat = LocalTime.now().format(SAAT_FORMATI); // İşlem saatini alır
        VeriYapilariYoneticisi.islemEkle("[" + saat + "] Yeni istasyon: " + i.istasyonAdi); // Stack geçmişine ekler
        yenile(); // Tabloyu günceller
        temizle(); // Formu temizler
    }

    // Seçili istasyonu günceller
    private void guncelle() {
        if (seciliId == -1) { // Seçim yoksa uyarır
            JOptionPane.showMessageDialog(this, "Güncellemek için bir istasyon seçin.");
            return;
        }
        String ad = txtAd.getText().trim().replaceAll("\\s+", " "); // Adı alır
        if (!GirisDogrulama.zorunluAlanDoluMu(ad) || ad.length() < 2) { // Uzunluk kontrolü
            JOptionPane.showMessageDialog(this, "İstasyon adı en az 2 karakter olmalıdır.");
            return;
        }
        Integer kap = kapasiteOku(); // Yeni kapasiteyi okur
        if (kap == null) return; // Geçersizse durdurur

        Istasyon i = servis.idIleGetir(seciliId); // Seçili istasyonu bulur
        if (kap < i.mevcutBisikletSayisi) { // Mevcut bisiklet sayısından küçük olmasın
            JOptionPane.showMessageDialog(this, "Kapasite, mevcut bisiklet sayısından (" + i.mevcutBisikletSayisi + ") küçük olamaz.");
            return;
        }
        i.istasyonAdi = ad; // Yeni adı atar
        i.kapasite = kap; // Yeni kapasiteyi atar
        servis.kaydet(i); // Değişikliği kaydeder
        String saat = LocalTime.now().format(SAAT_FORMATI); // İşlem saatini alır
        VeriYapilariYoneticisi.islemEkle("[" + saat + "] İstasyon güncellendi: " + i.istasyonAdi); // Stack geçmişine ekler
        yenile(); // Tabloyu günceller
        temizle(); // Formu temizler
    }

    // Seçili istasyonu siler
    private void sil() {
        if (seciliId == -1) { // Seçim yoksa uyarır
            JOptionPane.showMessageDialog(this, "Silmek için bir istasyon seçin.");
            return;
        }
        Istasyon i = servis.idIleGetir(seciliId); // İstasyonu getirir
        i.silindiMi = true; // Silindi olarak işaretler
        boolean ok = servis.kaydet(i); // Silmeyi dener
        if (!ok) { // İçinde bisiklet varsa uyarır
            JOptionPane.showMessageDialog(this, "İstasyon silinemedi (içinde bisiklet var).");
        } else { // Silindiyse Stack geçmişine saatli kayıt atar
            String saat = LocalTime.now().format(SAAT_FORMATI);
            VeriYapilariYoneticisi.islemEkle("[" + saat + "] İstasyon silindi: " + i.istasyonAdi);
        }
        yenile(); // Tabloyu günceller
        temizle(); // Formu temizler
    }
}