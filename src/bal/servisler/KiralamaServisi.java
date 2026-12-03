package bal.servisler; // Bu dosya iş mantığı servislerinin bulunduğu pakettedir

// Gerekli varlık, veri erişim, JSON (Gson) ve liste kütüphanelerini ekler
import bal.varliklar.Bisiklet;
import bal.varliklar.Istasyon;
import bal.varliklar.KiralamaHareketi;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import dal.JsonDosyaYoneticisi;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class KiralamaServisi { // Bisiklet kiralama ve iade süreçlerini yöneten ana servis sınıfı
    private final JsonDosyaYoneticisi dosyaYoneticisi; // kiralamalar.json dosyasına erişim sağlar
    private final Gson gson = new Gson(); // JSON dönüşümleri için Gson nesnesi

    // Yapıcı metod: Servis oluşunca "kiralamalar.json" dosyasını bağlar
    public KiralamaServisi() {
        this.dosyaYoneticisi = new JsonDosyaYoneticisi("kiralamalar.json");
    }

    // Verilen nesneyi JSON metnine (String) çevirir
    public String nesnedenJsona(Object nesne) {
        return gson.toJson(nesne);
    }

    // JSON metnini tek bir KiralamaHareketi nesnesine çevirir
    public KiralamaHareketi jsondanNesneye(String json) {
        if (json == null || json.trim().equals("") || json.trim().equals("{}")) {
            return new KiralamaHareketi(); // JSON boşsa varsayılan boş hareket döndürür
        }
        KiralamaHareketi k = gson.fromJson(json, KiralamaHareketi.class); // JSON'u nesneye dönüştürür
        if (k == null) k = new KiralamaHareketi(); // Null gelirse yeni nesne oluşturur
        if (k.bisikletKodu == null) k.bisikletKodu = ""; // Bisiklet kodu null ise boş metin yapar
        return k; // Hazırlanan nesneyi döndürür
    }

    // JSON dizisini KiralamaHareketi listesine (ArrayList) çevirir
    public List<KiralamaHareketi> jsondanListeye(String json) {
        List<KiralamaHareketi> liste = new ArrayList<KiralamaHareketi>(); // Dönüş için boş liste oluşturur
        if (json == null || json.trim().equals("")) return liste; // JSON boşsa boş liste döner
        try {
            Type tip = new TypeToken<List<KiralamaHareketi>>(){}.getType(); // Hedefin KiralamaHareketi listesi olduğunu belirtir
            List<KiralamaHareketi> parsed = gson.fromJson(json, tip); // JSON'u listeye çevirir
            if (parsed != null) { // Liste başarıyla okunduysa
                for (KiralamaHareketi k : parsed) { // Her kaydı kontrol eder
                    if (k == null) continue; // Null eleman varsa atlar
                    if (k.bisikletKodu == null) k.bisikletKodu = ""; // Null alanı temizler
                    liste.add(k); // Kaydı listeye ekler
                }
            }
        } catch (Exception e) {
            // Hata olursa program çökmez, mevcut listeyi döner
        }
        return liste;
    }

    // Akıllı kayıt metodu: Hareketin durumuna göre siler, yeni ekler veya günceller
    public boolean kaydet(KiralamaHareketi hareket) {
        if (hareket == null) return false; // Nesne yoksa işlem yapmaz
        if (hareket.silindiMi == true) { // Silinmek isteniyorsa
            return dosyaYoneticisi.sil(hareket.id); // Dosyadan siler
        } else if (hareket.id == -1) { // ID -1 ise yeni kayıttır
            String json = nesnedenJsona(hareket); // JSON'a çevirir
            int yeniId = dosyaYoneticisi.ekle(json); // Dosyaya ekleyip yeni ID alır
            hareket.id = yeniId; // Yeni ID'yi nesneye yazar
            return yeniId >= 0; // Başarılıysa true döner
        } else { // Mevcut ID varsa güncelleme yapar
            String json = nesnedenJsona(hareket);
            return dosyaYoneticisi.guncelle(json);
        }
    }

    // Tüm kiralama hareketlerini liste olarak getirir
    public List<KiralamaHareketi> tumHareketleriGetir() {
        return jsondanListeye(dosyaYoneticisi.tumunuGetirJson());
    }

    // Sadece şu an devam eden (iade edilmemiş) aktif kiralamaları filtreler
    public List<KiralamaHareketi> aktifHareketleriGetir() {
        List<KiralamaHareketi> tum = tumHareketleriGetir(); // Tüm kayıtları alır
        List<KiralamaHareketi> aktif = new ArrayList<KiralamaHareketi>(); // Aktifler için boş liste
        for (KiralamaHareketi k : tum) { // Tüm kayıtları gezer
            if (k.aktifMi == true) aktif.add(k); // Aktifse listeye ekler
        }
        return aktif; // Aktif kiralamaları döndürür
    }

    // Belirli bir kullanıcının yaptığı tüm kiralamaları getirir
    public List<KiralamaHareketi> kullaniciHareketleri(int kullaniciId) {
        List<KiralamaHareketi> tum = tumHareketleriGetir(); // Tüm kayıtları alır
        List<KiralamaHareketi> sonuc = new ArrayList<KiralamaHareketi>(); // Sonuç listesi
        for (KiralamaHareketi k : tum) { // Tüm kayıtları gezer
            if (k.kullaniciId == kullaniciId) sonuc.add(k); // Kullanıcı ID eşleşirse ekler
        }
        return sonuc; // Kullanıcının geçmişini döndürür
    }

    // Bisiklet kiralama işlemini tüm iş kurallarıyla birlikte gerçekleştirir
    public boolean kirala(int kullaniciId, String bisikletKodu, int baslangicIstasyonId) {
        if (bisikletKodu == null || bisikletKodu.equals("")) return false; // Kod boşsa iptal eder
        BisikletServisi bs = new BisikletServisi(); // Bisiklet servisini çağırır
        IstasyonServisi is = new IstasyonServisi(); // İstasyon servisini çağırır
        Bisiklet bisiklet = bs.kodIleGetir(bisikletKodu); // Bisikleti kodundan bulur
        if (bisiklet.id == -1) return false; // Bisiklet yoksa iptal eder
        if (!"Müsait".equals(bisiklet.durum)) return false; // Bisiklet müsait değilse kiralamaz
        Istasyon istasyon = is.idIleGetir(baslangicIstasyonId); // Başlangıç istasyonunu bulur
        if (istasyon.id == -1) return false; // İstasyon yoksa iptal eder

        // İstasyonun mevcut bisiklet sayısını 1 azaltır ve kaydeder
        if (istasyon.mevcutBisikletSayisi > 0) {
            istasyon.mevcutBisikletSayisi = istasyon.mevcutBisikletSayisi - 1;
        }
        is.kaydet(istasyon);

        // Bisikletin durumunu "Kirada" yapar, istasyondan çıkarır ve kiralanma sayısını 1 artırır
        bisiklet.durum = "Kirada";
        bisiklet.bulunduguIstasyonId = -1;
        bisiklet.kiralanmaSayisi = bisiklet.kiralanmaSayisi + 1;
        bs.kaydet(bisiklet);

        // Yeni bir aktif kiralama hareketi oluşturup dosyaya ekler
        KiralamaHareketi h = new KiralamaHareketi();
        h.bisikletKodu = bisikletKodu;
        h.kullaniciId = kullaniciId;
        h.baslangicIstasyonId = baslangicIstasyonId;
        h.iadeIstasyonId = -1; // Henüz iade edilmediği için -1
        h.aktifMi = true; // Kiralama aktif olarak başlar
        String json = nesnedenJsona(h);
        int yeniId = dosyaYoneticisi.ekle(json);
        h.id = yeniId;
        return yeniId >= 0; // Başarılıysa true döner
    }

    // Kiradaki bir bisikleti belirlenen istasyona iade eder
    public boolean iadeEt(String bisikletKodu, int iadeIstasyonId) {
        if (bisikletKodu == null || bisikletKodu.equals("")) return false; // Kod boşsa iptal eder
        // Bu bisiklete ait en son aktif kiralama kaydını sondan başa doğru arar
        KiralamaHareketi hareket = null;
        List<KiralamaHareketi> tum = tumHareketleriGetir();
        for (int i = tum.size() - 1; i >= 0; i--) {
            KiralamaHareketi k = tum.get(i);
            if (bisikletKodu.equals(k.bisikletKodu) && k.aktifMi == true) {
                hareket = k; // Aktif hareketi buldu
                break; // Aramayı bitirir
            }
        }
        if (hareket == null) return false; // Aktif kiralama yoksa iade yapılamaz

        BisikletServisi bs = new BisikletServisi(); // Bisiklet servisini çağırır
        IstasyonServisi is = new IstasyonServisi(); // İstasyon servisini çağırır
        Bisiklet bisiklet = bs.kodIleGetir(bisikletKodu); // Bisikleti bulur
        if (bisiklet.id == -1) return false; // Bisiklet yoksa iptal eder
        if (!"Kirada".equals(bisiklet.durum)) return false; // Bisiklet kirada değilse iptal eder
        Istasyon istasyon = is.idIleGetir(iadeIstasyonId); // İade istasyonunu bulur
        if (istasyon.id == -1) return false; // İstasyon yoksa iptal eder
        if (istasyon.mevcutBisikletSayisi >= istasyon.kapasite) {
            return false; // İş kuralı: İstasyon doluysa bisiklet bırakılamaz
        }

        // İstasyonun mevcut bisiklet sayısını 1 artırır ve kaydeder
        istasyon.mevcutBisikletSayisi = istasyon.mevcutBisikletSayisi + 1;
        is.kaydet(istasyon);

        // Bisikleti tekrar "Müsait" yapar ve yeni istasyon ID'sini yazar
        bisiklet.durum = "Müsait";
        bisiklet.bulunduguIstasyonId = iadeIstasyonId;
        bs.kaydet(bisiklet);

        // Kiralama hareketini kapatır (iade istasyonunu yazar ve aktifMi = false yapar)
        hareket.iadeIstasyonId = iadeIstasyonId;
        hareket.aktifMi = false;
        kaydet(hareket);
        return true; // İade başarılı
    }
}