package servis;

import model.IslemKaydi;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class IslemGecmisiServisi {
    private static final List<IslemKaydi> KAYITLAR = VeriDeposu.veriGetir().getIslemKayitlari();
    private static final int MAKSIMUM_KAYIT = 1000;

    private IslemGecmisiServisi() { }

    public static synchronized void kaydet(String kullanici, String rol, String islem, String kayitNo) {
        KAYITLAR.add(0, new IslemKaydi(LocalDateTime.now(),
                degerVeya(kullanici, "Bilinmeyen kullanıcı"),
                degerVeya(rol, "Bilinmeyen rol"),
                degerVeya(islem, "İşlem"),
                degerVeya(kayitNo, "-")));
        if (KAYITLAR.size() > MAKSIMUM_KAYIT) {
            KAYITLAR.subList(MAKSIMUM_KAYIT, KAYITLAR.size()).clear();
        }
        VeriDeposu.kaydet();
    }

    public static synchronized void kayitlariTemizle() {
        KAYITLAR.clear();
        VeriDeposu.kaydet();
    }

    public static synchronized List<IslemKaydi> tumKayitlariGetir() {
        return Collections.unmodifiableList(new ArrayList<>(KAYITLAR));
    }

    private static String degerVeya(String deger, String yedek) {
        return deger == null || deger.isBlank() ? yedek : deger.trim();
    }
}