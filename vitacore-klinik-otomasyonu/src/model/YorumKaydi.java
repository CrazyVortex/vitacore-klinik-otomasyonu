package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public final class YorumKaydi implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String ad;
    private final int yildiz;
    private final String memnuniyet;
    private final String stickerBaslik;
    private final String stickerIfadesi;
    private final String stickerDosyaAdi;
    private final boolean stickerGorselMi;
    private final boolean stickerBosMu;
    private final String yorumMetni;
    private final LocalDateTime tarihSaat;
    private final String sahibiKullaniciAdi;

    public YorumKaydi(String ad, int yildiz, String memnuniyet, String stickerBaslik,
                      String stickerIfadesi, String stickerDosyaAdi, boolean stickerGorselMi,
                      boolean stickerBosMu, String yorumMetni, LocalDateTime tarihSaat) {
        this(ad, yildiz, memnuniyet, stickerBaslik, stickerIfadesi, stickerDosyaAdi,
                stickerGorselMi, stickerBosMu, yorumMetni, tarihSaat, null);
    }

    public YorumKaydi(String ad, int yildiz, String memnuniyet, String stickerBaslik,
                      String stickerIfadesi, String stickerDosyaAdi, boolean stickerGorselMi,
                      boolean stickerBosMu, String yorumMetni, LocalDateTime tarihSaat,
                      String sahibiKullaniciAdi) {
        this.ad = ad;
        this.yildiz = yildiz;
        this.memnuniyet = memnuniyet;
        this.stickerBaslik = stickerBaslik;
        this.stickerIfadesi = stickerIfadesi;
        this.stickerDosyaAdi = stickerDosyaAdi;
        this.stickerGorselMi = stickerGorselMi;
        this.stickerBosMu = stickerBosMu;
        this.yorumMetni = yorumMetni;
        this.tarihSaat = tarihSaat;
        this.sahibiKullaniciAdi = sahibiKullaniciAdi;
    }

    public String getAd() { return ad; }
    public int getYildiz() { return yildiz; }
    public String getMemnuniyet() { return memnuniyet; }
    public String getStickerBaslik() { return stickerBaslik; }
    public String getStickerIfadesi() { return stickerIfadesi; }
    public String getStickerDosyaAdi() { return stickerDosyaAdi; }
    public boolean isStickerGorselMi() { return stickerGorselMi; }
    public boolean isStickerBosMu() { return stickerBosMu; }
    public String getYorumMetni() { return yorumMetni; }
    public LocalDateTime getTarihSaat() { return tarihSaat; }
    public String getSahibiKullaniciAdi() { return sahibiKullaniciAdi; }
}
