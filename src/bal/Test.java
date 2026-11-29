package bal;

import java.util.ArrayList;
import bal.varliklar.Bisiklet;
import bal.veri_baglama.JsonBaglayici;

public class Test {
    public static void main(String[] args) {
        // 1. JSON metninden Bisiklet nesnesi olusturma (fromJson testi)
        String ornekJson = "{\"id\":1,\"bisikletKodu\":\"BSK-01\",\"modelBilgisi\":\"Dag Bisikleti\",\"durum\":\"Musait\",\"bulunduguIstasyonId\":10,\"kiralanmaSayisi\":0,\"silindiMi\":false}";
        Bisiklet b1 = JsonBaglayici.fromJson(ornekJson, Bisiklet.class);

        // 2. Dinamik veri yapisi (ArrayList) testi
        ArrayList<Bisiklet> bisikletListesi = new ArrayList<>();
        bisikletListesi.add(b1);

        // 3. Listeyi JSON formatina cevirme (toJson testi)
        String listeJson = JsonBaglayici.toJson(bisikletListesi);

        System.out.println("Listedeki bisiklet sayisi: " + bisikletListesi.size());
        System.out.println("JSON Ciktisi: " + listeJson);
    }
}