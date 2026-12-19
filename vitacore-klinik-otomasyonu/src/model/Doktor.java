package model;

public class Doktor extends Kullanici {
    private String unvan;
    private String brans;
    private String poliklinik;
    private boolean musaitMi;
    private String gorselDosyasi;
    private String gecmisVeEgitim;
    private String yetkinlikVeProjeler;
    private String tedaviVeGelisimeler;

    public Doktor(String adSoyad, String kullaniciAdi, String sifre, String unvan, String brans,
                  String poliklinik, boolean musaitMi, String gorselDosyasi,
                  String gecmisVeEgitim, String yetkinlikVeProjeler, String tedaviVeGelisimeler) {
        super(adSoyad, kullaniciAdi, sifre, "Doktor");
        this.unvan = unvan;
        this.brans = brans;
        this.poliklinik = poliklinik;
        this.musaitMi = musaitMi;
        this.gorselDosyasi = gorselDosyasi;
        this.gecmisVeEgitim = gecmisVeEgitim;
        this.yetkinlikVeProjeler = yetkinlikVeProjeler;
        this.tedaviVeGelisimeler = tedaviVeGelisimeler;
    }

    public String getUnvan() { return unvan; }
    public String getBrans() { return brans; }
    public String getPoliklinik() { return poliklinik; }
    public boolean isMusaitMi() { return musaitMi; }
    public void setMusaitMi(boolean musaitMi) { this.musaitMi = musaitMi; }
    public String getGorselDosyasi() { return gorselDosyasi; }
    public String getGecmisVeEgitim() { return gecmisVeEgitim; }
    public String getYetkinlikVeProjeler() { return yetkinlikVeProjeler; }
    public String getTedaviVeGelisimeler() { return tedaviVeGelisimeler; }

    @Override
    public String yetkiOzeti() {
        return "Randevu İnceleme, Hasta Alerji/Aciliyet Kontrolü, Poliklinik & Tahlil Değerlendirme";
    }

    @Override
    public boolean panelErisimiVarMi(String panelAdi) {
        return !panelAdi.equals("Yönetim");
    }
}
