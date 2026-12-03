package bal.servisler; // Bu dosya iş mantığı servislerinin bulunduğu pakettedir

// Gerekli varlık, veri erişim, JSON (Gson) ve liste kütüphanelerini ekler
import bal.varliklar.Kullanici;
import bal.veri_baglama.JsonBaglayici;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import dal.JsonDosyaYoneticisi;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class KullaniciServisi { // Kullanıcılarla ilgili tüm iş mantığı ve CRUD işlemlerini yöneten sınıf
    private final JsonDosyaYoneticisi dosyaYoneticisi; // kullanicilar.json dosyasına erişim sağlar
    private final Gson gson = new Gson(); // JSON dönüşümleri için Gson nesnesi

    // Yapıcı metod: Servis oluşunca "kullanicilar.json" dosyasını bağlar
    public KullaniciServisi() {
        this.dosyaYoneticisi = new JsonDosyaYoneticisi("kullanicilar.json");
    }

    // Verilen nesneyi JSON metnine (String) çevirir
    public String nesnedenJsona(Object nesne) {
        return gson.toJson(nesne);
    }

    // JSON metnini tek bir Kullanici nesnesine çevirir (boş alanları güvene alır)
    public Kullanici jsondanNesneye(String json) {
        if (json == null || json.trim().equals("") || json.trim().equals("{}")) {
            return new Kullanici(); // JSON boşsa varsayılan boş kullanıcı döndürür
        }
        Kullanici k = gson.fromJson(json, Kullanici.class); // JSON'u Kullanici nesnesine dönüştürür
        if (k == null) k = new Kullanici(); // Dönüşüm null gelirse yeni nesne oluşturur
        if (k.adSoyad == null) k.adSoyad = ""; // Ad soyad null ise boş metin yapar
        if (k.telefon == null) k.telefon = ""; // Telefon null ise boş metin yapar
        return k; // Hazırlanan nesneyi döndürür
    }

    // JSON dizisini Kullanici listesine (ArrayList) çevirir
    public List<Kullanici> jsondanListeye(String json) {
        List<Kullanici> liste = new ArrayList<Kullanici>(); // Dönüş için boş liste oluşturur
        if (json == null || json.trim().equals("")) return liste; // JSON boşsa boş liste döner
        try {
            Type tip = new TypeToken<List<Kullanici>>(){}.getType(); // Gson'a hedefin Kullanici listesi olduğunu bildirir
            List<Kullanici> parsed = gson.fromJson(json, tip); // JSON metnini listeye çevirir
            if (parsed != null) { // Liste başarıyla okunduysa
                for (Kullanici k : parsed) { // Her kullanıcıyı kontrol eder
                    if (k == null) continue; // Null eleman varsa atlar
                    if (k.adSoyad == null) k.adSoyad = ""; // Null alanları temizler
                    if (k.telefon == null) k.telefon = "";
                    liste.add(k); // Temizlenmiş kullanıcıyı listeye ekler
                }
            }
        } catch (Exception e) {
            // Hata olursa program çökmez, mevcut boş/dolu listeyi döner
        }
        return liste;
    }

    // Akıllı kayıt metodu: Kullanıcının durumuna göre siler, yeni ekler veya günceller
    public boolean kaydet(Kullanici kullanici) {
        if (kullanici == null) return false; // Nesne yoksa işlem yapmaz
        if (kullanici.silindiMi == true) { // Silinmek isteniyorsa
            return dosyaYoneticisi.sil(kullanici.id); // Dosyadan siler
        } else if (kullanici.id == -1) { // ID -1 ise yeni kayıttır
            String json = nesnedenJsona(kullanici); // JSON'a çevirir
            int yeniId = dosyaYoneticisi.ekle(json); // Dosyaya ekleyip yeni ID alır
            kullanici.id = yeniId; // Yeni ID'yi nesneye yazar
            return yeniId >= 0; // Başarılıysa true döner
        } else { // Mevcut ID varsa güncelleme yapar
            String json = nesnedenJsona(kullanici);
            return dosyaYoneticisi.guncelle(json);
        }
    }

    // Doğrudan yeni kullanıcı ekler ve atanan ID'yi döndürür
    public int ekle(Kullanici kullanici) {
        String json = JsonBaglayici.toJson(kullanici);
        int yeniId = dosyaYoneticisi.ekle(json);
        kullanici.id = yeniId;
        return yeniId;
    }

    // Mevcut kullanıcıyı günceller
    public boolean guncelle(Kullanici kullanici) {
        String json = JsonBaglayici.toJson(kullanici);
        return dosyaYoneticisi.guncelle(json);
    }

    // Verilen ID'ye sahip kullanıcıyı siler
    public boolean sil(int id) {
        return dosyaYoneticisi.sil(id);
    }

    // Tüm kullanıcıları ham JSON metni olarak getirir
    public String tumunuGetir() {
        return dosyaYoneticisi.tumunuGetirJson();
    }

    // Tüm kullanıcıları Java Listesi (List<Kullanici>) olarak getirir
    public List<Kullanici> tumKullanicilariGetir() {
        return jsondanListeye(dosyaYoneticisi.tumunuGetirJson());
    }

    // ID'ye göre kullanıcıyı bulur ve JSON metni olarak döndürür
    public String getById(int id) {
        List<Kullanici> liste = tumKullanicilariGetir();
        for (Kullanici k : liste) {
            if (k.id == id) return nesnedenJsona(k); // Eşleşeni JSON yapıp döner
        }
        return "{}"; // Bulunamazsa boş JSON döner
    }

    // ID'ye göre kullanıcıyı bulur ve Kullanici nesnesi olarak döndürür
    public Kullanici idIleGetir(int id) {
        List<Kullanici> liste = tumKullanicilariGetir();
        for (Kullanici k : liste) {
            if (k.id == id) return k; // Eşleşen nesneyi döner
        }
        return new Kullanici(); // Bulunamazsa boş nesne döner
    }
}