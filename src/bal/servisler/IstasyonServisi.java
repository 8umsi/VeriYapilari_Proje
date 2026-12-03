package bal.servisler; // Bu dosya iş mantığı servislerinin bulunduğu pakettedir

// Gerekli varlık, veri erişim, JSON (Gson) ve liste kütüphanelerini ekler
import bal.varliklar.Istasyon;
import bal.veri_baglama.JsonBaglayici;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import dal.JsonDosyaYoneticisi;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class IstasyonServisi { // İstasyonlarla ilgili tüm iş mantığı ve CRUD işlemlerini yöneten sınıf
    private final JsonDosyaYoneticisi dosyaYoneticisi; // istasyonlar.json dosyasına erişim sağlar
    private final Gson gson = new Gson(); // JSON dönüşümleri için Gson nesnesi

    // Yapıcı metod: Servis oluşunca "istasyonlar.json" dosyasını bağlar
    public IstasyonServisi() {
        this.dosyaYoneticisi = new JsonDosyaYoneticisi("istasyonlar.json");
    }

    // Verilen nesneyi JSON metnine (String) çevirir
    public String nesnedenJsona(Object nesne) {
        return gson.toJson(nesne);
    }

    // JSON metnini tek bir Istasyon nesnesine çevirir (boş alanları güvene alır)
    public Istasyon jsondanNesneye(String json) {
        if (json == null || json.trim().equals("") || json.trim().equals("{}")) {
            return new Istasyon(); // JSON boşsa varsayılan boş istasyon döndürür
        }
        Istasyon i = gson.fromJson(json, Istasyon.class); // JSON'u Istasyon nesnesine dönüştürür
        if (i == null) {
            i = new Istasyon(); // Dönüşüm null gelirse yeni nesne oluşturur
        }
        if (i.istasyonAdi == null) i.istasyonAdi = ""; // İstasyon adı null ise boş metin yapar
        return i; // Hazırlanan nesneyi döndürür
    }

    // JSON dizisini Istasyon listesine (ArrayList) çevirir
    public List<Istasyon> jsondanListeye(String json) {
        List<Istasyon> liste = new ArrayList<Istasyon>(); // Dönüş için boş liste oluşturur
        if (json == null || json.trim().equals("")) {
            return liste; // JSON boşsa boş liste döner
        }
        try {
            Type tip = new TypeToken<List<Istasyon>>(){}.getType(); // Gson'a hedefin Istasyon listesi olduğunu bildirir
            List<Istasyon> parsed = gson.fromJson(json, tip); // JSON metnini listeye çevirir
            if (parsed != null) { // Liste başarıyla okunduysa
                for (Istasyon i : parsed) { // Her istasyonu kontrol eder
                    if (i == null) continue; // Null eleman varsa atlar
                    if (i.istasyonAdi == null) i.istasyonAdi = ""; // Adı null ise temizler
                    liste.add(i); // Temizlenmiş istasyonu listeye ekler
                }
            }
        } catch (Exception e) {
            // JSON bozuksa program çökmez, boş liste döner
        }
        return liste;
    }

    // Akıllı kayıt metodu: İstasyonun durumuna göre siler, yeni ekler veya günceller
    public boolean kaydet(Istasyon istasyon) {
        if (istasyon == null) return false; // Nesne yoksa işlem yapmaz
        if (istasyon.silindiMi == true) { // Silinmek isteniyorsa
            // İş kuralı: İstasyonun içinde bisiklet varsa silinemez
            if (istasyon.mevcutBisikletSayisi > 0) {
                return false;
            }
            return dosyaYoneticisi.sil(istasyon.id); // İçinde bisiklet yoksa dosyadan siler
        } else if (istasyon.id == -1) { // ID -1 ise yeni kayıttır
            String json = nesnedenJsona(istasyon); // JSON'a çevirir
            int yeniId = dosyaYoneticisi.ekle(json); // Dosyaya ekleyip yeni ID alır
            istasyon.id = yeniId; // Yeni ID'yi nesneye yazar
            return yeniId >= 0; // Başarılıysa true döner
        } else { // Mevcut ID varsa güncelleme yapar
            String json = nesnedenJsona(istasyon);
            return dosyaYoneticisi.guncelle(json);
        }
    }

    // Doğrudan yeni istasyon ekler ve atanan ID'yi döndürür
    public int ekle(Istasyon istasyon) {
        String json = JsonBaglayici.toJson(istasyon);
        int yeniId = dosyaYoneticisi.ekle(json);
        istasyon.id = yeniId;
        return yeniId;
    }

    // Mevcut istasyonu günceller
    public boolean guncelle(Istasyon istasyon) {
        String json = JsonBaglayici.toJson(istasyon);
        return dosyaYoneticisi.guncelle(json);
    }

    // Verilen ID'ye sahip istasyonu siler
    public boolean sil(int id) {
        return dosyaYoneticisi.sil(id);
    }

    // Tüm istasyonları ham JSON metni olarak getirir
    public String tumunuGetir() {
        return dosyaYoneticisi.tumunuGetirJson();
    }

    // Tüm istasyonları Java Listesi (List<Istasyon>) olarak getirir
    public List<Istasyon> tumIstasyonlariGetir() {
        return jsondanListeye(dosyaYoneticisi.tumunuGetirJson());
    }

    // ID'ye göre istasyonu bulur ve JSON metni olarak döndürür
    public String getById(int id) {
        List<Istasyon> liste = tumIstasyonlariGetir();
        for (Istasyon i : liste) {
            if (i.id == id) {
                return nesnedenJsona(i); // Eşleşeni JSON yapıp döner
            }
        }
        return "{}"; // Bulunamazsa boş JSON döner
    }

    // ID'ye göre istasyonu bulur ve Istasyon nesnesi olarak döndürür
    public Istasyon idIleGetir(int id) {
        List<Istasyon> liste = tumIstasyonlariGetir();
        for (Istasyon i : liste) {
            if (i.id == id) return i; // Eşleşen nesneyi döner
        }
        return new Istasyon(); // Bulunamazsa boş nesne döner
    }
}