package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** SQLite veritabanındaki sürümlü ana veri kümesi. */
public final class UygulamaVerisi implements Serializable {
    private static final long serialVersionUID = 1L;
    private final List<Kullanici> kullanicilar = new ArrayList<>();
    private final List<Randevu> randevular = new ArrayList<>();
    private final List<IletisimBilgisi> mesajlar = new ArrayList<>();
    private final List<IslemKaydi> islemKayitlari = new ArrayList<>();
    private final List<YorumKaydi> yorumlar = new ArrayList<>();
    private boolean yorumlarBaslangicYuklendi;

    public List<Kullanici> getKullanicilar() { return kullanicilar; }
    public List<Randevu> getRandevular() { return randevular; }
    public List<IletisimBilgisi> getMesajlar() { return mesajlar; }
    public List<IslemKaydi> getIslemKayitlari() { return islemKayitlari; }
    public List<YorumKaydi> getYorumlar() { return yorumlar; }
    public boolean isYorumlarBaslangicYuklendi() { return yorumlarBaslangicYuklendi; }
    public void yorumlarBaslangicYuklendi() { yorumlarBaslangicYuklendi = true; }
}
