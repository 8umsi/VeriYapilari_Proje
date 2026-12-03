package ui.dogrulama; // Bu dosya kullanıcı girişlerini doğrulama paketindedir

public class GirisDogrulama { // Arayüzden (UI) girilen verilerin geçerliliğini kontrol eden yardımcı sınıf

    // Verilen metnin null veya sadece boşluktan oluşup oluşmadığını kontrol eder
    public static boolean bosMu(String deger) {
        return deger == null || deger.trim().equals(""); // Boşsa true, doluysa false döner
    }

    // Birden fazla zorunlu alanın hepsinin dolu olup olmadığını kontrol eder (varargs)
    public static boolean zorunluAlanDoluMu(String... alanlar) {
        if (alanlar == null) return false; // Hiç alan gönderilmediyse false döner
        for (String a : alanlar) { // Gönderilen tüm alanları tek tek gezer
            if (bosMu(a)) return false; // Biri bile boşsa geçersiz sayar ve false döner
        }
        return true; // Tüm alanlar doluysa true döner
    }

    // Sayının geçerli olup olmadığını kontrol eder (-1 geçersiz/seçilmemiş kabul edilir)
    public static boolean sayiGecerliMi(int deger) {
        return deger != -1; // -1 değilse geçerlidir (true)
    }

    // Sayının sıfırdan büyük (pozitif) olup olmadığını kontrol eder
    public static boolean pozitifMi(int deger) {
        return deger > 0; // Pozitifse true döner
    }

    // İstasyon kapasitesinin negatif olmamasını (0 veya daha büyük) kontrol eder
    public static boolean kapasiteGecerliMi(int kapasite) {
        return kapasite >= 0; // 0 veya büyükse geçerlidir (true)
    }

    // Telefon numarasının geçerliliğini kontrol eder
    public static boolean telefonGecerliMi(String telefon) {
        if (bosMu(telefon)) return false; // Telefon boşsa geçersizdir
        String rakam = telefon.replaceAll("[^0-9]", ""); // Rakam dışındaki tüm karakterleri (boşluk, tire vb.) temizler
        return rakam.length() >= 10; // Kalan rakam sayısı en az 10 ise geçerlidir (true)
    }
}