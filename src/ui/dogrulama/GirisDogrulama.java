 package ui.dogrulama; // Bu dosya giriş doğrulama araçlarının bulunduğu pakettedir

import javax.swing.JTextField; // Metin giriş kutusu (JTextField) bileşenini içe aktarır
import javax.swing.text.AbstractDocument; // Metin kutusunun belge yapısına erişmek için içe aktarır
import javax.swing.text.AttributeSet; // Yazı biçimlendirme özelliklerini tutan sınıfı içe aktarır
import javax.swing.text.BadLocationException; // Geçersiz metin konumu hatasını yakalamak için içe aktarır
import javax.swing.text.DocumentFilter; // Yazılan karakterleri anlık olarak filtreleyen sınıfı içe aktarır

public class GirisDogrulama { // Tüm ekranlarda ortak kullanılan doğrulama ve karakter sınırı sınıfı

    // Verilen metnin boş veya sadece boşluklardan oluşup oluşmadığını kontrol eder
    public static boolean zorunluAlanDoluMu(String metin) {
        return metin != null && !metin.trim().isEmpty(); // Metin null değilse ve boşluklar silinince boş kalmıyorsa true döner
    }

    // Herhangi bir metin kutusuna maksimum karakter sınırı ve isteğe bağlı sadece rakam kuralı ekler
    public static void karakterSiniriEkle(JTextField alan, int maxUzunluk, boolean sadeceRakam) {
        ((AbstractDocument) alan.getDocument()).setDocumentFilter(new DocumentFilter() { // Metin kutusuna anlık karakter filtresi bağlar

            @Override
            public void insertString(FilterBypass fb, int offset, String text, AttributeSet attr) throws BadLocationException {
                replace(fb, offset, 0, text, attr); // Tüm metin ekleme işlemlerini tek noktadan kontrol etmek için replace metoduna yönlendirir
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text == null) return; // Gelen metin boş (null) ise hiçbir işlem yapmadan çıkar
                String temiz = sadeceRakam ? text.replaceAll("\\D", "") : text; // Sadece rakam modu açıksa rakam dışındaki tüm karakterleri siler
                int mevcutUzunluk = fb.getDocument().getLength() - length; // Değiştirilecek kısım hariç kutudaki mevcut karakter sayısını hesaplar
                int kalanYer = maxUzunluk - mevcutUzunluk; // Sınıra ulaşmadan yazılabilecek kalan karakter hakkını bulur
                if (kalanYer <= 0) return; // Kalan karakter hakkı bittiyse yeni harf veya rakam yazılmasını engeller
                if (temiz.length() > kalanYer) { // Yapıştırılan metin kalan karakter hakkından uzunsa kontrol eder
                    temiz = temiz.substring(0, kalanYer); // Sınırı aşan fazla karakterleri keser
                }
                super.replace(fb, offset, length, temiz, attrs); // Kurallara uyan temizlenmiş metni kutuya yazar
            }
        });
    }
}