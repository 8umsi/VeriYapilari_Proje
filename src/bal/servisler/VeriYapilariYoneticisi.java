package bal.servisler; // Veri yapıları yönetim sınıfı bu pakette yer alır

import bal.varliklar.Bisiklet; // Bisiklet model sınıfı
import java.time.LocalTime; // Anlık sistem saatini almak için
import java.time.format.DateTimeFormatter; // Saati HH:mm:ss formatında yazmak için
import java.util.*; // HashMap, Queue, LinkedList, Stack, PriorityQueue ve List için

public class VeriYapilariYoneticisi { // Projede kullanılan 4 temel veri yapısını yöneten sınıf

    // 1. HashMap: Bisiklet koduna göre O(1) karmaşıklığında hızlı arama yapar
    private static final HashMap<String, Bisiklet> bisikletHaritasi = new HashMap<>();

    // 2. Queue (FIFO): Bakım kuyruğu, ilk eklenen bisiklet ilk işlenir
    private static final Queue<Bisiklet> bakimKuyrugu = new LinkedList<>();

    // 3. Stack (LIFO): Son işlemler geçmişi, en son yapılan işlem en üstte durur
    private static final Stack<String> sonIslemler = new Stack<>();

    // Saat biçimini tekrar oluşturmamak için sabit olarak tutuyoruz
    private static final DateTimeFormatter SAAT_FORMATI = DateTimeFormatter.ofPattern("HH:mm:ss");

    // --- HashMap ve Kuyruk Senkronizasyon Metotları ---

    // JSON'dan okunan güncel listeyle hem HashMap'i hem bakım kuyruğunu eşitler
    public static void haritayiGuncelle(List<Bisiklet> bisikletler) {
        bisikletHaritasi.clear(); // Eski harita kayıtlarını temizler
        if (bisikletler == null) return; // Liste boş gelirse hata vermeden çıkar

        for (Bisiklet b : bisikletler) { // Tüm bisikletleri sırayla gezer
            if (!b.silindiMi && b.bisikletKodu != null) { // Silinmemiş ve kodu olanları haritaya ekler
                bisikletHaritasi.put(b.bisikletKodu.trim().toUpperCase(), b); // Büyük harfe çevirip anahtar yapar
            }
        }
        bakimKuyrugunuSenkronizeEt(bisikletler); // Program açılışında ve yenilemede bakım kuyruğunu günceller
    }

    // Bisiklet kodunu HashMap içinden O(1) sürede bulup döndürür
    public static Bisiklet kodIleHizliAra(String kod) {
        if (kod == null) return null; // Kod null ise boş döner
        return bisikletHaritasi.get(kod.trim().toUpperCase()); // Haritadan direkt getirir
    }

    // --- Queue (Bakım Kuyruğu - FIFO) Metotları ---

    // Program açıldığında durumu "Bakımda" olan bisikletleri kuyruğa sırayla yükler
    private static void bakimKuyrugunuSenkronizeEt(List<Bisiklet> bisikletler) {
        Set<Integer> bakimdakiIdler = new HashSet<>(); // Şu an bakımda olan bisikletlerin ID'lerini tutar
        for (Bisiklet b : bisikletler) { // Güncel listede bakımda olanları toplar
            if (!b.silindiMi && "Bakımda".equalsIgnoreCase(b.durum)) {
                bakimdakiIdler.add(b.id);
            }
        }

        // Artık bakımda olmayan veya silinen bisikletleri FIFO sırasını bozmadan kuyruktan çıkarır
        bakimKuyrugu.removeIf(b -> !bakimdakiIdler.contains(b.id));

        // Dosyada "Bakımda" görünüp kuyrukta henüz bulunmayanları sıraya ekler
        for (Bisiklet b : bisikletler) {
            if (!b.silindiMi && "Bakımda".equalsIgnoreCase(b.durum) && !kuyruktaVarMi(b.id)) {
                bakimKuyrugu.offer(b); // Sessizce kuyruğun sonuna ekler
            }
        }
    }

    // Aynı ID'ye sahip bisikletin kuyruğa iki kez girmesini engeller
    private static boolean kuyruktaVarMi(int bisikletId) {
        for (Bisiklet b : bakimKuyrugu) { // Kuyruktaki elemanları kontrol eder
            if (b.id == bisikletId) return true; // Aynı ID varsa true döner
        }
        return false; // Kuyrukta yoksa false döner
    }

    // Seçilen bisikleti bakım kuyruğunun sonuna ekler (Enqueue)
    public static void bakimKuyrugunaEkle(Bisiklet b) {
        if (b != null && !kuyruktaVarMi(b.id)) { // Kuyrukta zaten yoksa ekler
            bakimKuyrugu.offer(b); // FIFO kuralıyla sıranın sonuna alır
            islemEkle("Bakım kuyruğuna eklendi: " + b.bisikletKodu); // Stack geçmişine kaydeder
        }
    }

    // Kuyruğun başındaki ilk bisikleti çıkarıp döndürür (Dequeue - FIFO)
    public static Bisiklet siradakiBakimiAl() {
        Bisiklet b = bakimKuyrugu.poll(); // İlk giren bisikleti kuyruktan çeker
        if (b != null) { // Kuyruk boş değilse işlem geçmişine yazar
            islemEkle("Bakımı tamamlandı (FIFO): " + b.bisikletKodu);
        }
        return b; // Çıkarılan bisikleti geri döndürür
    }

    // Arayüzde listelemek için aktif bakım kuyruğunu döndürür
    public static Queue<Bisiklet> bakimKuyrugunuGetir() {
        return bakimKuyrugu; // Mevcut Queue nesnesini verir
    }

    // --- Stack (İşlem Geçmişi - LIFO) Metotları ---

    // Yapılan işlemi saat bilgisiyle birlikte Stack'in en üstüne ekler (Push)
    public static void islemEkle(String mesaj) {
        if (mesaj == null || mesaj.trim().isEmpty()) return; // Boş mesaj gelirse eklemez
        String temiz = mesaj.trim(); // Kenar boşluklarını siler
        if (temiz.startsWith("[")) { // Mesajda saat zaten varsa ikinci kez eklemez
            sonIslemler.push(temiz);
        } else { // Saat yoksa anlık saati başına ekleyip yığına atar
            String saat = LocalTime.now().format(SAAT_FORMATI);
            sonIslemler.push("[" + saat + "] " + temiz);
        }
    }

    // Stack içindeki işlemleri en yeniden en eskiye (LIFO) doğru listeler
    public static List<String> sonIslemleriGetir() {
        List<String> liste = new ArrayList<>(); // Arayüze dönecek liste
        for (int i = sonIslemler.size() - 1; i >= 0; i--) { // Yığının tepesinden tabanına doğru okur
            liste.add(sonIslemler.get(i)); // İşlemi listeye ekler
        }
        return liste; // Ters sıralı (LIFO) listeyi döndürür
    }

    // --- PriorityQueue (Max-Heap) Metodu ---

    // 4. PriorityQueue: Bisikletleri kiralanma sayısına göre büyükten küçüğe sıralar
    public static List<Bisiklet> enCokKiralananlariGetir(List<Bisiklet> bisikletler) {
        PriorityQueue<Bisiklet> pq = new PriorityQueue<>( // Kiralanma sayısı fazla olana öncelik verir
            (b1, b2) -> Integer.compare(b2.kiralanmaSayisi, b1.kiralanmaSayisi)
        );
        for (Bisiklet b : bisikletler) { // Silinmemiş tüm bisikletleri Max-Heap'e ekler
            if (!b.silindiMi) {
                pq.offer(b);
            }
        }
        List<Bisiklet> siraliListe = new ArrayList<>(); // Sıralı sonuç listesi
        while (!pq.isEmpty()) { // En yüksek öncelikten başlayarak tek tek çeker
            siraliListe.add(pq.poll());
        }
        return siraliListe; // Çoktan aza sıralı bisiklet listesini döndürür
    }
}