package model;

public class Yonetici extends Kullanici {
    private String departman;

    public Yonetici(String adSoyad, String kullaniciAdi, String sifre, String departman) {
        super(adSoyad, kullaniciAdi, sifre, "Yönetici");
        this.departman = departman;
    }

    public String getDepartman() { return departman; }

    @Override
    public String yetkiOzeti() {
        return "Tüm Klinik Panelleri, Randevu Onay/İptal/Silme, Duyuru ve Sistem Yönetimi";
    }

    @Override
    public boolean panelErisimiVarMi(String panelAdi) {
        return true;
    }
}