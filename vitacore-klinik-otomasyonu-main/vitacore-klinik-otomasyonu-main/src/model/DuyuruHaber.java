package model;

public class DuyuruHaber {
    private String baslik;
    private String kategori;
    private String tarih;
    private String gorselDosyasi;
    private String ozet;
    private String detay;
    private String avantajDezavantaj;

    public DuyuruHaber(String baslik, String kategori, String tarih, String gorselDosyasi,
                       String ozet, String detay, String avantajDezavantaj) {
        this.baslik = baslik;
        this.kategori = kategori;
        this.tarih = tarih;
        this.gorselDosyasi = gorselDosyasi;
        this.ozet = ozet;
        this.detay = detay;
        this.avantajDezavantaj = avantajDezavantaj;
    }

    public String getBaslik() { return baslik; }
    public String getKategori() { return kategori; }
    public String getTarih() { return tarih; }
    public String getGorselDosyasi() { return gorselDosyasi; }
    public String getOzet() { return ozet; }
    public String getDetay() { return detay; }
    public String getAvantajDezavantaj() { return avantajDezavantaj; }
}