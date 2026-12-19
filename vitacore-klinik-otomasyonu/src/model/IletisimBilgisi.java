package model;

import java.io.Serializable;

public class IletisimBilgisi implements Serializable {
    private static final long serialVersionUID = 1L;
    private String gonderenAd;
    private String iletisimKanali;
    private String konu;
    private String mesaj;
    private String zaman;

    public IletisimBilgisi(String gonderenAd, String iletisimKanali, String konu, String mesaj, String zaman) {
        this.gonderenAd = gonderenAd;
        this.iletisimKanali = iletisimKanali;
        this.konu = konu;
        this.mesaj = mesaj;
        this.zaman = zaman;
    }

    public String getGonderenAd() { return gonderenAd; }
    public String getIletisimKanali() { return iletisimKanali; }
    public String getKonu() { return konu; }
    public String getMesaj() { return mesaj; }
    public String getZaman() { return zaman; }
}
