package model;

public class Hemsire extends Kullanici {
    private String servisBirimi;
    private String vardiya;

    public Hemsire(String adSoyad, String kullaniciAdi, String sifre, String servisBirimi, String vardiya) {
        super(adSoyad, kullaniciAdi, sifre, "Hemşire");
        this.servisBirimi = servisBirimi;
        this.vardiya = vardiya;
    }

    public String getServisBirimi() { return servisBirimi; }
    public String getVardiya() { return vardiya; }

    @Override
    public String yetkiOzeti() {
        return "Triaj/Aciliyet Takibi, Hasta Kayıt & Alerji Uyarı Görüntüleme, Randevu Listesi";
    }

    @Override
    public boolean panelErisimiVarMi(String panelAdi) {
        return !panelAdi.equals("Yönetim");
    }
}