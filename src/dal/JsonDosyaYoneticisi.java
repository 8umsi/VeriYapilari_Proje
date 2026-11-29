// DAL (Veri Erişim Katmanı) paketini belirtir.
package dal;

// JSON işlemleri için Gson kütüphanesi sınıflarını içe aktarır.
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
// Dosya okuma/yazma, yol yönetimi ve UTF-8 karakter kodlaması için Java kütüphanelerini içe aktarır.
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * JsonDosyaYoneticisi sınıfı - JSON dosyaları üzerinde temel CRUD (Ekle, Oku, Güncelle, Sil) işlemlerini yönetir.
 * Kullanım: Yeni bir JsonDosyaYoneticisi("istasyonlar.json") oluşturulduğunda,
 * dosya proje kök dizinindeki "data" klasöründe aranır; yoksa otomatik olarak "[]" (boş dizi) ile oluşturulur.
 */
public class JsonDosyaYoneticisi {

    // İşlem yapılacak JSON dosyasının sabit (final) dosya yolunu tutar
    private final Path dosyaYolu;

    // JSON dizilerini metne çevirmek için kullanılan Gson nesnesi
    private final Gson gson = new Gson();

    // Kurucu metot (Constructor) - data klasörünü ve hedef JSON dosyasını hazırlar
    public JsonDosyaYoneticisi(String dosyaAdi) {
        // Proje kök dizininde "data" klasör yolunu tanımlar
        Path dataKlasor = Path.of("data");
        try {
            // "data" klasörü mevcut değilse otomatik olarak oluşturur
            Files.createDirectories(dataKlasor);
        } catch (IOException e) {
            // Klasör oluşturulamazsa çalışma zamanı hatası fırlatır
            throw new RuntimeException("Data klasörü oluşturulamadı", e);
        }

        // Klasör yolu ile dosya adını birleştirir (Örn: data/istasyonlar.json)
        this.dosyaYolu = dataKlasor.resolve(dosyaAdi);

        // Hedef JSON dosyası henüz yoksa oluşturur
        if (!Files.exists(this.dosyaYolu)) {
            try {
                // Dosyayı UTF-8 kodlamasıyla ve boş JSON dizisi ("[]") içeriğiyle oluşturur
                Files.writeString(this.dosyaYolu, "[]", StandardCharsets.UTF_8, StandardOpenOption.CREATE);
            } catch (IOException e) {
                // Dosya oluşturulamazsa hata fırlatır
                throw new RuntimeException("JSON dosyası oluşturulamadı: " + dosyaAdi, e);
            }
        }
    }

    // Dosyadaki tüm JSON içeriğini ham metin (String) olarak okur ve döndürür
    public String tumunuGetirJson() {
        try {
            // Dosyanın tamamını UTF-8 formatında okur
            return Files.readString(this.dosyaYolu, StandardCharsets.UTF_8);
        } catch (IOException e) {
            // Okuma hatası olursa çalışma zamanı hatası fırlatır
            throw new RuntimeException("JSON dosyası okunamadı", e);
        }
    }

    // Dosyaya yeni bir kayıt ekler ve otomatik olarak (en büyük id + 1) atar
    public int ekle(String jsonVeri) {
        // Mevcut JSON dosyasını dizi (JsonArray) olarak okur
        JsonArray dizi = readJsonArray();

        // Mevcut kayıtlar içindeki en büyük id'yi bulmak için başlangıç değeri -1 atanır
        int enBuyukId = -1;
        // Dizideki her bir JSON elemanını tek tek gezer
        for (JsonElement el : dizi) {
            // Elemanı JSON nesnesine (JsonObject) dönüştürür
            JsonObject obj = el.getAsJsonObject();
            // Nesnenin içinde "id" alanı varsa kontrol eder
            if (obj.has("id")) {
                // Mevcut nesnenin id değerini tam sayı olarak alır
                int cur = obj.get("id").getAsInt();
                // Eğer bu id şu ana kadar bulunandan büyükse enBuyukId güncellenir
                if (cur > enBuyukId) {
                    enBuyukId = cur;
                }
            }
        }

        // Yeni kayıt için bir sonraki id numarasını hesaplar
        int yeniId = enBuyukId + 1;
        // Parametre olarak gelen JSON metnini JsonObject'e çevirir
        JsonObject yeniObj = JsonParser.parseString(jsonVeri).getAsJsonObject();
        // Yeni hesaplanan id değerini nesneye "id" özelliği olarak ekler
        yeniObj.addProperty("id", yeniId);
        // Yeni nesneyi JSON dizisinin sonuna ekler
        dizi.add(yeniObj);
        // Güncellenmiş diziyi tekrar dosyaya yazar
        writeJsonArray(dizi);

        // Atanan yeni id değerini çağırana geri döndürür
        return yeniId;
    }

    // Var olan bir kaydı içindeki id değerine göre bulur ve günceller
    public boolean guncelle(String jsonVeri) {
        // Güncellenecek JSON metnini JsonObject'e çevirir
        JsonObject guncelObj = JsonParser.parseString(jsonVeri).getAsJsonObject();

        // Eğer gelen veride "id" alanı yoksa güncelleme yapılamaz, false döner
        if (!guncelObj.has("id")) {
            return false;
        }

        // Güncellenecek kaydın hedef id numarasını alır
        int hedefId = guncelObj.get("id").getAsInt();
        // Dosyadaki mevcut tüm kayıtları dizi olarak okur
        JsonArray dizi = readJsonArray();
        // Kaydın bulunup bulunmadığını takip eden bayrak (flag)
        boolean bulundu = false;

        // Dizideki tüm kayıtları indeksle dolaşır
        for (int i = 0; i < dizi.size(); i++) {
            // Sıradaki elemanı JsonObject olarak alır
            JsonObject obj = dizi.get(i).getAsJsonObject();
            // Kaydın id'si hedefId ile eşleşiyorsa günceller
            if (obj.has("id") && obj.get("id").getAsInt() == hedefId) {
                // Eski nesneyi yenisiyle (guncelObj) değiştirir
                dizi.set(i, guncelObj);
                bulundu = true; // Kayıt bulundu olarak işaretler
                break; // Eşleşme bulunduğu için döngüden çıkar
            }
        }

        // Kayıt bulunup değiştirildiyse güncel diziyi dosyaya yazar
        if (bulundu) {
            writeJsonArray(dizi);
        }
        // Güncelleme başarılıysa true, değilse false döndürür
        return bulundu;
    }

    // Belirtilen id değerine sahip kaydı JSON dosyasından tamamen siler
    public boolean sil(int id) {
        // Dosyadaki mevcut tüm kayıtları dizi olarak okur
        JsonArray dizi = readJsonArray();
        // Silme işleminin gerçekleşip gerçekleşmediğini takip eder
        boolean silindi = false;

        // Dizideki tüm kayıtları indeksle dolaşır
        for (int i = 0; i < dizi.size(); i++) {
            // Sıradaki elemanı JsonObject olarak alır
            JsonObject obj = dizi.get(i).getAsJsonObject();
            // Kaydın id'si silinecek id ile eşleşiyorsa listeden çıkarır
            if (obj.has("id") && obj.get("id").getAsInt() == id) {
                dizi.remove(i); // Kaydı diziden siler
                silindi = true; // Silindi olarak işaretler
                break; // Eşleşme bulunduğu için döngüden çıkar
            }
        }

        // Silme işlemi yapıldıysa güncel diziyi dosyaya yazar
        if (silindi) {
            writeJsonArray(dizi);
        }
        // Silme başarılıysa true, kayıt bulunamazsa false döndürür
        return silindi;
    }

    // ==================== YARDIMCI METOTLAR ====================

    // JSON dosyasını UTF-8 ile okur ve JsonArray formatına dönüştürür (sadece sınıf içi kullanılır)
    private JsonArray readJsonArray() {
        try {
            // Dosya içeriğini UTF-8 formatında metin olarak okur
            String icerik = Files.readString(this.dosyaYolu, StandardCharsets.UTF_8);
            // Metni Gson ile genel bir JsonElement nesnesine ayrıştırır (parse)
            JsonElement element = JsonParser.parseString(icerik);
            // Eğer okunan içerik geçerli bir JSON dizisi ise dizi olarak döndürür
            if (element.isJsonArray()) {
                return element.getAsJsonArray();
            } else {
                // Dosya formatı bozuksa hata vermek yerine boş bir JsonArray döndürür
                return new JsonArray();
            }
        } catch (IOException e) {
            // Okuma sırasında hata oluşursa çalışma zamanı hatası fırlatır
            throw new RuntimeException("JSON dosyası okunamadı", e);
        }
    }

    // Verilen JsonArray nesnesini UTF-8 ile dosyanın üzerine yazar (eski içeriği tamamen temizler)
    private void writeJsonArray(JsonArray dizi) {
        try {
            // JsonArray nesnesini Gson kullanarak JSON metnine çevirir
            String json = gson.toJson(dizi);
            // Yeni JSON metnini eski içeriğin üzerine (TRUNCATE_EXISTING) UTF-8 ile yazar
            Files.writeString(this.dosyaYolu, json, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            // Yazma sırasında hata oluşursa çalışma zamanı hatası fırlatır
            throw new RuntimeException("JSON dosyası yazılamadı", e);
        }
    }
}