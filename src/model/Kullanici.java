package model;

public abstract class Kullanici {
    private String adSoyad;
    private String kullaniciAdi;
    private String sifre;
    private String rol;

    public Kullanici(String adSoyad, String kullaniciAdi, String sifre, String rol) {
        setAdSoyad(adSoyad);
        setKullaniciAdi(kullaniciAdi);
        this.sifre = sifre;
        this.rol = rol;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        if (adSoyad == null || adSoyad.trim().isEmpty()) {
            throw new IllegalArgumentException("Ad Soyad alanı boş bırakılamaz.");
        }
        this.adSoyad = adSoyad.trim();
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        if (kullaniciAdi == null || kullaniciAdi.trim().isEmpty()) {
            throw new IllegalArgumentException("Kullanıcı adı boş olamaz.");
        }
        this.kullaniciAdi = kullaniciAdi.trim();
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        if (sifre == null || sifre.trim().length() < 4) {
            throw new IllegalArgumentException("Şifre en az 4 karakter olmalıdır.");
        }
        this.sifre = sifre.trim();
    }

    public boolean sifreDogrula(String girilenSifre) {
        if (sifre == null || sifre.isEmpty()) {
            return true;
        }
        return sifre.equals(girilenSifre);
    }

    public String getRol() {
        return rol;
    }

    public abstract String yetkiOzeti();

    public abstract boolean panelErisimiVarMi(String panelAdi);
}