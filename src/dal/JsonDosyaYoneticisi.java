package dal; // Bu dosya veri erişim katmanı (dal) paketindedir

// JSON işlemleri için Gson ve dosya okuma/yazma için Java kütüphaneleri
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class JsonDosyaYoneticisi { // JSON dosyalarında CRUD (ekle, oku, güncelle, sil) işlemlerini yapar
    private final Path dosyaYolu; // Dosyanın yolu (ör: data/istasyonlar.json)
    private final Gson gson = new Gson(); // JSON dönüşümü için Gson nesnesi

    // Yapıcı metod (Constructor): Dosya adını alır, klasör ve dosya yoksa oluşturur
    public JsonDosyaYoneticisi(String dosyaAdi) {
        Path dataKlasor = Path.of("data"); // "data" klasörünü hedefler
        try {
            Files.createDirectories(dataKlasor); // Klasör yoksa oluşturur
        } catch (IOException e) {
            throw new RuntimeException("Data klasoru olusturulamadi", e); // Hata fırlatır
        }
        this.dosyaYolu = dataKlasor.resolve(dosyaAdi); // Klasör ile dosya adını birleştirir
        if (!Files.exists(this.dosyaYolu)) { // Dosya henüz yoksa
            try {
                // İçinde boş JSON dizisi "[]" olacak şekilde dosyayı oluşturur
                Files.writeString(this.dosyaYolu, "[]", StandardCharsets.UTF_8, StandardOpenOption.CREATE);
            } catch (IOException e) {
                throw new RuntimeException("Json dosyasi olusturulamadi: " + dosyaAdi, e);
            }
        }
    }

    // Dosyadaki tüm JSON içeriğini String olarak döndürür
    public String tumunuGetirJson() {
        try {
            return Files.readString(this.dosyaYolu, StandardCharsets.UTF_8); // Dosyayı okur
        } catch (IOException e) {
            throw new RuntimeException("Json dosyasi okunamadi", e);
        }
    }

    // Yeni kayıt ekler ve otomatik olarak artan ID atar
    public int ekle(String jsonVeri) {
        JsonArray dizi = readJsonArray(); // Mevcut listeyi dosyadan okur
        int enBuyukId = -1; // En büyük ID'yi bulmak için başlangıç değeri
        for (JsonElement el : dizi) { // Tüm kayıtları gezer
            JsonObject obj = el.getAsJsonObject(); // Elemanı JSON nesnesine çevirir
            if (obj.has("id")) { // ID alanı varsa
                int cur = obj.get("id").getAsInt(); // ID değerini alır
                if (cur > enBuyukId) { // Daha büyükse günceller
                    enBuyukId = cur;
                }
            }
        }
        int yeniId = enBuyukId + 1; // Yeni ID'yi belirler
        JsonObject yeniObj = JsonParser.parseString(jsonVeri).getAsJsonObject(); // Gelen veriyi JSON nesnesi yapar
        yeniObj.addProperty("id", yeniId); // Yeni ID'yi nesneye ekler
        dizi.add(yeniObj); // Nesneyi listeye ekler
        writeJsonArray(dizi); // Güncel listeyi dosyaya kaydeder
        return yeniId; // Atanan ID'yi döndürür
    }

    // Mevcut bir kaydı ID'sine göre günceller
    public boolean guncelle(String jsonVeri) {
        JsonObject guncelObj = JsonParser.parseString(jsonVeri).getAsJsonObject(); // Gelen veriyi JSON nesnesi yapar
        if (!guncelObj.has("id")) { // ID yoksa güncelleme yapamaz
            return false;
        }
        int hedefId = guncelObj.get("id").getAsInt(); // Güncellenecek ID'yi alır
        JsonArray dizi = readJsonArray(); // Mevcut listeyi okur
        boolean bulundu = false; // Kayıt bulundu mu kontrolü
        for (int i = 0; i < dizi.size(); i++) { // Listede arar
            JsonObject obj = dizi.get(i).getAsJsonObject();
            if (obj.has("id") && obj.get("id").getAsInt() == hedefId) { // ID eşleşirse
                dizi.set(i, guncelObj); // Eski kaydı yenisiyle değiştirir
                bulundu = true;
                break; // Aramayı bitirir
            }
        }
        if (bulundu) {
            writeJsonArray(dizi); // Değişikliği dosyaya yazar
        }
        return bulundu; // Başarılıysa true döner
    }

    // Verilen ID'ye sahip kaydı dosyadan siler
    public boolean sil(int id) {
        JsonArray dizi = readJsonArray(); // Mevcut listeyi okur
        boolean silindi = false; // Silindi mi kontrolü
        for (int i = 0; i < dizi.size(); i++) { // Listede arar
            JsonObject obj = dizi.get(i).getAsJsonObject();
            if (obj.has("id") && obj.get("id").getAsInt() == id) { // ID eşleşirse
                dizi.remove(i); // Kaydı listeden siler
                silindi = true;
                break; // Aramayı bitirir
            }
        }
        if (silindi) {
            writeJsonArray(dizi); // Güncel listeyi dosyaya yazar
        }
        return silindi; // Silindiyse true döner
    }

    // Yardımcı metod: Dosyayı okuyup JsonArray olarak döndürür
    private JsonArray readJsonArray() {
        try {
            String icerik = Files.readString(this.dosyaYolu, StandardCharsets.UTF_8); // Dosyayı okur
            JsonElement element = JsonParser.parseString(icerik); // Metni JSON'a çevirir
            if (element.isJsonArray()) { // Geçerli bir dizi ise döndürür
                return element.getAsJsonArray();
            } else {
                return new JsonArray(); // Dosya bozuksa boş dizi döndürür
            }
        } catch (IOException e) {
            throw new RuntimeException("Json dosyasi okunamadi", e);
        }
    }

    // Yardımcı metod: JsonArray listesini dosyanın üzerine yazar
    private void writeJsonArray(JsonArray dizi) {
        try {
            String json = gson.toJson(dizi); // Diziyi JSON metnine çevirir
            // Eski içeriği temizleyip (TRUNCATE_EXISTING) yenisini yazar
            Files.writeString(this.dosyaYolu, json, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Json dosyasi yazilamadi", e);
        }
    }
}