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

    /** Düğme/rozet gibi renkli zeminlerde beyaz veya koyu yazıdan kontrastı yüksek olanı seçer. */
    public static Color kontrastliMetin(Color zemin) {
        if (zemin == null) return birincilMetin();
        Color koyu = new Color(15, 23, 42);
        double l = goreliParlaklik(zemin);
        double beyazOrani = 1.05 / (l + 0.05);
        double koyuOrani = (l + 0.05) / (goreliParlaklik(koyu) + 0.05);
        return beyazOrani >= koyuOrani ? Color.WHITE : koyu;
    }

    private static double goreliParlaklik(Color renk) {
        double r = dogrusalRenk(renk.getRed() / 255.0);
        double g = dogrusalRenk(renk.getGreen() / 255.0);
        double b = dogrusalRenk(renk.getBlue() / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double dogrusalRenk(double kanal) {
        return kanal <= 0.04045 ? kanal / 12.92 : Math.pow((kanal + 0.055) / 1.055, 2.4);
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

    public static Color turkuazVurgu() {
        return karanlikMod ? new Color(8, 126, 145) : new Color(14, 116, 144);
    }

    public static Color indigoVurgu() {
        return karanlikMod ? new Color(79, 70, 229) : new Color(67, 56, 202);
    }

    public static Color mercanVurgu() {
        return karanlikMod ? new Color(190, 24, 93) : new Color(157, 23, 77);
    }

    public static Color turuncuVurgu() {
        return karanlikMod ? new Color(194, 65, 12) : new Color(154, 52, 18);
    }

    public static Color camgobegiVurgu() {
        return karanlikMod ? new Color(8, 112, 132) : new Color(9, 94, 112);
    }

    public static Color takvimVurgu() {
        return karanlikMod ? new Color(30, 94, 160) : new Color(29, 78, 140);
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

    // Ana ekrandaki sağlık kartları: aynı ana temayı koruyan, birbirinden ayrışan yumuşak yüzey tonları.
    public static Color panelMavi() {
        return karanlikMod ? new Color(24, 46, 72) : new Color(235, 244, 255);
    }

    public static Color panelLavanta() {
        return karanlikMod ? new Color(48, 39, 70) : new Color(244, 237, 252);
    }

    public static Color panelNane() {
        return karanlikMod ? new Color(25, 54, 48) : new Color(234, 247, 239);
    }

    public static Color panelGulKurusu() {
        return karanlikMod ? new Color(61, 40, 52) : new Color(252, 238, 244);
    }

    public static Color panelTurkuaz() {
        return karanlikMod ? new Color(22, 51, 63) : new Color(232, 247, 250);
    }

    public static Color panelAmber() {
        return karanlikMod ? new Color(64, 47, 29) : new Color(255, 245, 229);
    }

    public static Color panelDenizYesili() {
        return karanlikMod ? new Color(24, 58, 58) : new Color(230, 247, 244);
    }

    public static Color panelIndigo() {
        return karanlikMod ? new Color(34, 43, 69) : new Color(238, 241, 253);
    }

    /** Asistan alt bilgisinde griye kaçmadan yeterli metin kontrastı sağlar. */
    public static Color asistanAltMetin() {
        return karanlikMod ? new Color(218, 226, 241) : new Color(58, 67, 86);
    }

    /** Koyu zeminde lavanta aksiyon metninin de rahat okunmasını sağlar. */
    public static Color asistanAksiyonMetni() {
        return karanlikMod ? new Color(218, 198, 255) : new Color(104, 74, 151);
    }

    // Durum metinleri, hem kendi kart zeminlerinde hem de açık/koyu temada
    // küçük puntolarda okunabilir kalacak şekilde ayrı tonlar kullanır.
    public static Color durumMaviMetin() {
        return karanlikMod ? new Color(147, 197, 253) : new Color(29, 78, 216);
    }

    public static Color durumYesilMetin() {
        return karanlikMod ? new Color(134, 239, 172) : new Color(22, 101, 52);
    }

    public static Color durumTuruncuMetin() {
        return karanlikMod ? new Color(253, 186, 116) : new Color(154, 52, 18);
    }

    public static Color durumKirmiziMetin() {
        return karanlikMod ? new Color(253, 164, 175) : new Color(159, 18, 57);
    }

    public static Color durumAltinMetin() {
        return karanlikMod ? new Color(253, 230, 138) : new Color(146, 64, 14);
    }

    public static Color durumMorMetin() {
        return karanlikMod ? new Color(196, 181, 253) : new Color(91, 33, 182);
    }

    public static Color durumTurkuazMetin() {
        return karanlikMod ? new Color(103, 232, 249) : new Color(14, 116, 144);
    }
}