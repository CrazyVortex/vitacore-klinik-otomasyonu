package model;

public class Hasta extends Kullanici {
    private String tcKimlik;
    private int yas;
    private String telefon;
    private String alerjiBilgisi;
    private String tahlilOzeti;

    public Hasta(String adSoyad, String kullaniciAdi, String sifre, String tcKimlik,
                 int yas, String telefon, String alerjiBilgisi, String tahlilOzeti) {
        super(adSoyad, kullaniciAdi, sifre, "Hasta");
        setTcKimlik(tcKimlik);
        setYas(yas);
        setTelefon(telefon);
        setAlerjiBilgisi(alerjiBilgisi);
        this.tahlilOzeti = tahlilOzeti;
    }

    public String getTcKimlik() { return tcKimlik; }

    public void setTcKimlik(String tcKimlik) {
        String temiz = tcKimlik == null ? "" : tcKimlik.replaceAll("\\D", "");
        if (temiz.length() != 11) {
            throw new IllegalArgumentException("T.C. Kimlik Numarası 11 haneli olmalıdır.");
        }
        this.tcKimlik = temiz;
    }

    public int getYas() { return yas; }

    public void setYas(int yas) {
        if (yas < 0 || yas > 125) {
            throw new IllegalArgumentException("Yaş değeri 0 ile 125 arasında olmalıdır.");
        }
        this.yas = yas;
    }

    public String getTelefon() { return telefon; }

    public void setTelefon(String telefon) {
        this.telefon = (telefon == null || telefon.trim().isEmpty()) ? "Belirtilmedi" : telefon.trim();
    }

    public String getAlerjiBilgisi() { return alerjiBilgisi; }

    public void setAlerjiBilgisi(String alerjiBilgisi) {
        this.alerjiBilgisi = (alerjiBilgisi == null || alerjiBilgisi.trim().isEmpty()) ? "Yok" : alerjiBilgisi.trim();
    }

    public String getTahlilOzeti() { return tahlilOzeti; }

    @Override
    public String yetkiOzeti() {
        return "Hasta Kaydı, Randevu Oluşturma, Tahlil Sonuçları, Alerji/Durum Takibi";
    }

    @Override
    public boolean panelErisimiVarMi(String panelAdi) {
        return panelAdi.equals("Ana Ekran")
                || panelAdi.equals("Hasta & Randevu")
                || panelAdi.equals("Doktorlar")
                || panelAdi.equals("Haberler")
                || panelAdi.equals("İletişim");
    }
}
