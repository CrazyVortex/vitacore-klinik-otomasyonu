package model;

public class DuyuruHaber {
    private String baslik;
    private String kategori;
    private String tarih;
    private String gorselDosyasi;
    private String ozet;
    private String detay;
    private String avantajDezavantaj;
    private String kaynakBilgisi;
    private String kaynakUrl;
    private String sonGuncellemeTarihi;

    public DuyuruHaber(String baslik, String kategori, String tarih, String gorselDosyasi,
                       String ozet, String detay, String avantajDezavantaj) {
        this(baslik, kategori, tarih, gorselDosyasi, ozet, detay, avantajDezavantaj,
                "Belirtilmedi", "Belirtilmedi");
    }

    public DuyuruHaber(String baslik, String kategori, String tarih, String gorselDosyasi,
                       String ozet, String detay, String avantajDezavantaj,
                       String kaynakBilgisi, String sonGuncellemeTarihi) {
        this(baslik, kategori, tarih, gorselDosyasi, ozet, detay, avantajDezavantaj,
                kaynakBilgisi, null, sonGuncellemeTarihi);
    }

    public DuyuruHaber(String baslik, String kategori, String tarih, String gorselDosyasi,
                       String ozet, String detay, String avantajDezavantaj,
                       String kaynakBilgisi, String kaynakUrl, String sonGuncellemeTarihi) {
        this.baslik = baslik;
        this.kategori = kategori;
        this.tarih = tarih;
        this.gorselDosyasi = gorselDosyasi;
        this.ozet = ozet;
        this.detay = detay;
        this.avantajDezavantaj = avantajDezavantaj;
        this.kaynakBilgisi = kaynakBilgisi;
        this.kaynakUrl = kaynakUrl;
        this.sonGuncellemeTarihi = sonGuncellemeTarihi;
    }

    public String getBaslik() { return baslik; }
    public String getKategori() { return kategori; }
    public String getTarih() { return tarih; }
    public String getGorselDosyasi() { return gorselDosyasi; }
    public String getOzet() { return ozet; }
    public String getDetay() { return detay; }
    public String getAvantajDezavantaj() { return avantajDezavantaj; }
    public String getKaynakBilgisi() { return kaynakBilgisi; }
    public String getKaynakUrl() { return kaynakUrl; }
    public String getSonGuncellemeTarihi() { return sonGuncellemeTarihi; }
}