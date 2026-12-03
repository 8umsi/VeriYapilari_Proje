package ui.formlar; // Bu dosya ana ekran formlarının bulunduğu pakettedir

// Arayüzdeki 5 farklı sekme panelini ve Swing kütüphanesini projeye ekler
import ui.paneller.BisikletPaneli;
import ui.paneller.IstasyonPaneli;
import ui.paneller.KiralamaPaneli;
import ui.paneller.KullaniciPaneli;
import ui.paneller.SorgulamaPaneli;

import javax.swing.*; // JFrame, JTabbedPane gibi Swing bileşenlerini ekler

public class AnaEkranFormu extends JFrame { // JFrame'den miras alan ana uygulama penceresi
    // Yapıcı metod: Pencere açıldığında ayarları ve sekmeleri oluşturur
    public AnaEkranFormu() {
        super("VY-016 | Bisiklet Kiralama ve İstasyon Yönetim Sistemi"); // Pencerenin üst başlığını belirler
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Pencere kapatıldığında programı tamamen sonlandırır
        setSize(900, 600); // Pencerenin genişliğini 900, yüksekliğini 600 piksel yapar
        setLocationRelativeTo(null); // Pencereyi bilgisayar ekranının tam ortasında açar

        JTabbedPane tabs = new JTabbedPane(); // Sekmeli yapı (Tab) oluşturur
        tabs.addTab("İstasyonlar", new IstasyonPaneli()); // 1. sekme: İstasyon yönetim paneli
        tabs.addTab("Kullanıcılar", new KullaniciPaneli()); // 2. sekme: Kullanıcı yönetim paneli
        tabs.addTab("Bisikletler", new BisikletPaneli()); // 3. sekme: Bisiklet yönetim paneli
        tabs.addTab("Kiralama", new KiralamaPaneli()); // 4. sekme: Kiralama ve iade paneli
        tabs.addTab("Sorgulama", new SorgulamaPaneli()); // 5. sekme: Raporlama ve sorgulama paneli

        add(tabs); // Hazırlanan sekmeli yapıyı ana pencereye ekler
    }

    // Programın başlangıç noktası (main metodu)
    public static void main(String[] args) {
        // Swing arayüzünü güvenli iş parçacığı (EDT) üzerinden başlatır
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                AnaEkranFormu form = new AnaEkranFormu(); // Ana pencere nesnesini oluşturur
                form.setVisible(true); // Pencereyi ekranda görünür yapar
            }
        });
    }
}