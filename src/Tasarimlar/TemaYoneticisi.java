package Tasarimlar;

import java.awt.Color;

public class TemaYoneticisi {
    private static boolean karanlikMod = true;

    public static boolean isKaranlikMod() {
        return karanlikMod;
    }

    public static void setKaranlikMod(boolean karanlik) {
        karanlikMod = karanlik;
    }

    public static void temaDegistir() {
        karanlikMod = !karanlikMod;
    }

    public static Color arkaPlanUst() {
        return karanlikMod ? new Color(10, 17, 30) : new Color(238, 244, 250);
    }

    public static Color arkaPlanAlt() {
        return karanlikMod ? new Color(16, 28, 48) : new Color(224, 235, 247);
    }

    public static Color yanMenuArkaPlan() {
        return karanlikMod ? new Color(13, 22, 38) : new Color(214, 228, 244);
    }

    public static Color kartArkaPlan() {
        return karanlikMod ? new Color(22, 35, 58) : Color.WHITE;
    }

    public static Color kartIkincil() {
        return karanlikMod ? new Color(28, 45, 74) : new Color(232, 241, 250);
    }

    public static Color kartKenarlik() {
        return karanlikMod ? new Color(56, 86, 130) : new Color(156, 182, 214);
    }

    public static Color pasifKenarlik() {
        return karanlikMod ? new Color(44, 68, 104) : new Color(175, 198, 226);
    }

    public static Color inputArkaPlan() {
        return karanlikMod ? new Color(15, 25, 43) : new Color(247, 250, 253);
    }

    public static Color placeholderRenk() {
        return karanlikMod ? new Color(165, 196, 232) : new Color(36, 56, 84);
    }

    // Gri ton kullanılmadan yüksek kontrastlı metin renkleri
    public static Color birincilMetin() {
        return karanlikMod ? Color.WHITE : new Color(12, 20, 34);
    }

    public static Color ikincilMetin() {
        return karanlikMod ? new Color(212, 232, 255) : new Color(20, 38, 64);
    }

    public static Color anaVurgu() {
        return karanlikMod ? new Color(37, 150, 255) : new Color(13, 110, 214);
    }

    public static Color morVurgu() {
        return karanlikMod ? new Color(148, 103, 255) : new Color(102, 51, 204);
    }

    /** Akıllı asistanı diğer menülerden ayıran lavanta vurgu rengi. */
    public static Color asistanVurgu() {
        return karanlikMod ? new Color(151, 119, 207) : new Color(126, 91, 173);
    }

    public static Color asistanBalon() {
        return karanlikMod ? new Color(53, 43, 76) : new Color(239, 231, 249);
    }

    public static Color basari() {
        return karanlikMod ? new Color(22, 185, 129) : new Color(14, 145, 98);
    }

    public static Color uyari() {
        return karanlikMod ? new Color(245, 158, 11) : new Color(196, 115, 0);
    }

    public static Color kritik() {
        return karanlikMod ? new Color(239, 68, 68) : new Color(198, 36, 48);
    }
}