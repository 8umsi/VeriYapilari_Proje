package bal.servisler; // Bu dosya iş mantığı servislerinin bulunduğu pakettedir

// Gerekli varlık, veri erişim, JSON (Gson) ve liste kütüphanelerini ekler
import bal.varliklar.Bisiklet;
import bal.veri_baglama.JsonBaglayici;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import dal.JsonDosyaYoneticisi;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class BisikletServisi { // Bisikletlerle ilgili tüm iş mantığı ve CRUD işlemlerini yöneten sınıf
    private final JsonDosyaYoneticisi dosyaYoneticisi; // bisikletler.json dosyasına erişim sağlar
    private final Gson gson = new Gson(); // JSON dönüşümleri için Gson nesnesi

    // Yapıcı metod: Servis oluşunca "bisikletler.json" dosyasını bağlar
    public BisikletServisi() {
        this.dosyaYoneticisi = new JsonDosyaYoneticisi("bisikletler.json");
    }

    // Verilen nesneyi JSON metnine (String) çevirir
    public String nesnedenJsona(Object nesne) {
        return gson.toJson(nesne);
    }

    // JSON metnini tek bir Bisiklet nesnesine çevirir (boş alanları güvene alır)
    public Bisiklet jsondanNesneye(String json) {
        if (json == null || json.trim().equals("") || json.trim().equals("{}")) {
            return new Bisiklet(); // JSON boşsa varsayılan boş bisiklet döndürür
        }
        Bisiklet b = gson.fromJson(json, Bisiklet.class); // JSON'u Bisiklet nesnesine dönüştürür
        if (b == null) b = new Bisiklet(); // Dönüşüm null gelirse yeni nesne oluşturur
        if (b.bisikletKodu == null) b.bisikletKodu = ""; // Kod null ise boş metin yapar
        if (b.modelBilgisi == null) b.modelBilgisi = ""; // Model null ise boş metin yapar
        if (b.durum == null || b.durum.equals("")) b.durum = "Müsait"; // Durum boşsa "Müsait" atar
        return b; // Hazırlanan nesneyi döndürür
    }

    // JSON dizisini Bisiklet listesine (ArrayList) çevirir
    public List<Bisiklet> jsondanListeye(String json) {
        List<Bisiklet> liste = new ArrayList<Bisiklet>(); // Dönüş için boş liste oluşturur
        if (json == null || json.trim().equals("")) return liste; // JSON boşsa boş liste döner
        try {
            Type tip = new TypeToken<List<Bisiklet>>(){}.getType(); // Gson'a hedefin Bisiklet listesi olduğunu bildirir
            List<Bisiklet> parsed = gson.fromJson(json, tip); // JSON metnini listeye çevirir
            if (parsed != null) { // Liste başarıyla okunduysa
                for (Bisiklet b : parsed) { // Her bisikleti kontrol eder
                    if (b == null) continue; // Null eleman varsa atlar
                    if (b.bisikletKodu == null) b.bisikletKodu = ""; // Null alanları temizler
                    if (b.modelBilgisi == null) b.modelBilgisi = "";
                    if (b.durum == null || b.durum.equals("")) b.durum = "Müsait";
                    liste.add(b); // Temizlenmiş bisikleti listeye ekler
                }
            }
        } catch (Exception e) {
            // Hata olursa program çökmez, mevcut boş/dolu listeyi döner
        }
        return liste;
    }

    // Akıllı kayıt metodu: Bisikletin durumuna göre siler, yeni ekler veya günceller
    public boolean kaydet(Bisiklet bisiklet) {
        if (bisiklet == null) return false; // Nesne yoksa işlem yapmaz
        if (bisiklet.silindiMi == true) { // Silinmek isteniyorsa
            // İş kuralı: Bisiklet kiradaysa silinemez
            if ("Kirada".equals(bisiklet.durum)) {
                return false;
            }
            return dosyaYoneticisi.sil(bisiklet.id); // Kirada değilse dosyadan siler
        } else if (bisiklet.id == -1) { // ID -1 ise yeni kayıttır
            String json = nesnedenJsona(bisiklet); // JSON'a çevirir
            int yeniId = dosyaYoneticisi.ekle(json); // Dosyaya ekleyip yeni ID alır
            bisiklet.id = yeniId; // Yeni ID'yi nesneye yazar
            return yeniId >= 0; // Başarılıysa true döner
        } else { // Mevcut ID varsa güncelleme yapar
            String json = nesnedenJsona(bisiklet);
            return dosyaYoneticisi.guncelle(json);
        }
    }

    // Doğrudan yeni bisiklet ekler ve atanan ID'yi döndürür
    public int ekle(Bisiklet bisiklet) {
        String json = JsonBaglayici.toJson(bisiklet);
        int yeniId = dosyaYoneticisi.ekle(json);
        bisiklet.id = yeniId;
        return yeniId;
    }

    // Mevcut bisikleti günceller
    public boolean guncelle(Bisiklet bisiklet) {
        String json = JsonBaglayici.toJson(bisiklet);
        return dosyaYoneticisi.guncelle(json);
    }

    // Verilen ID'ye sahip bisikleti siler
    public boolean sil(int id) {
        return dosyaYoneticisi.sil(id);
    }

    // Tüm bisikletleri ham JSON metni olarak getirir
    public String tumunuGetir() {
        return dosyaYoneticisi.tumunuGetirJson();
    }

    // Tüm bisikletleri Java Listesi (List<Bisiklet>) olarak getirir
    public List<Bisiklet> tumBisikletleriGetir() {
        return jsondanListeye(dosyaYoneticisi.tumunuGetirJson());
    }

    // ID'ye göre bisikleti bulur ve JSON metni olarak döndürür
    public String getById(int id) {
        List<Bisiklet> liste = tumBisikletleriGetir();
        for (Bisiklet b : liste) {
            if (b.id == id) return nesnedenJsona(b); // Eşleşeni JSON yapıp döner
        }
        return "{}"; // Bulunamazsa boş JSON döner
    }

    // ID'ye göre bisikleti bulur ve Bisiklet nesnesi olarak döndürür
    public Bisiklet idIleGetir(int id) {
        List<Bisiklet> liste = tumBisikletleriGetir();
        for (Bisiklet b : liste) {
            if (b.id == id) return b; // Eşleşen nesneyi döner
        }
        return new Bisiklet(); // Bulunamazsa boş nesne döner
    }

    // Bisiklet koduna (ör: BSK-01) göre arama yapar ve nesneyi döndürür
    public Bisiklet kodIleGetir(String kod) {
        List<Bisiklet> liste = tumBisikletleriGetir();
        for (Bisiklet b : liste) {
            if (b.bisikletKodu != null && b.bisikletKodu.equals(kod)) return b; // Kod eşleşirse döner
        }
        return new Bisiklet(); // Bulunamazsa boş nesne döner
    }
}
