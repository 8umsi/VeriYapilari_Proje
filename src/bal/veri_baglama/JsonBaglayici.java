/*
 * - Neden JSON ve Gson sectik?
 * - SQL gibi karmasik bir veritabani kurulumu gerektirmeden, verileri hafif 
 * - ve duzenli bir sekilde dosyalarda saklamak icin JSON kullandik.
 * - Metin tabanli oldugu icin dosyalari acip kontrol etmesi ve okumasi cok kolaydir.
 * - Gson kutuphanesi sayesinde Java nesnelerini tek satirda JSON'a, JSON'u da tekrar
 * - Java nesnesine cevirebiliyoruz (kod kalabaligini onluyor).
 * - Program kapansa bile verilerin kalici olmasini sagliyor ve projeyi baska bir bilgisayara
 * - tasimayi kolaylastiriyor.
 */

package bal.veri_baglama;

import com.google.gson.Gson; // Gson kutuphanesini ekliyoruz

// Nesneleri JSON'a ve JSON'dan nesneye ceviren yardimci sinif
public class JsonBaglayici {

    // Her seferinde yeni olusturmamak icin tek bir Gson nesnesi tanimladik
    private static final Gson gson = new Gson();

    // Verilen nesneyi JSON formatinda String'e cevirir
    public static String toJson(Object obj) {
        return gson.toJson(obj);
    }

    // JSON metnini belirtilen sinifin nesnesine geri cevirir
    public static <T> T fromJson(String json, Class<T> clazz) {
        return gson.fromJson(json, clazz);
    }
}