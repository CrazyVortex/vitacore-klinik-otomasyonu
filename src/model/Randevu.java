package model;

import Tasarimlar.TemaYoneticisi;
import java.awt.Color;
import java.io.Serializable;

public class Randevu implements Serializable {
    private static final long serialVersionUID = 1L;
    private String randevuNo;
    private String tcKimlik;
    private String hastaAdSoyad;
    private int hastaYas;
    private String telefon;
    private String alerji;
    private String brans;
    private String doktorAdi;
    private String tarihSaat;
    private String sikayet;
    private String aciliyetSeviyesi; // KRİTİK, YÜKSEK, ORTA, NORMAL
    private String durum;           // Onaylandı, Beklemede, Tamamlandı
    private String tani = "";
    private String muayeneNotu = "";
    private String tedaviPlani = "";
    private String muayeneYapan = "";
    private String muayeneTarihi = "";

    public Randevu(String randevuNo, String tcKimlik, String hastaAdSoyad, int hastaYas,
                   String telefon, String alerji, String brans, String doktorAdi,
                   String tarihSaat, String sikayet, String aciliyetSeviyesi, String durum) {
        this.randevuNo = randevuNo;
        this.tcKimlik = tcKimlik;
        this.hastaAdSoyad = hastaAdSoyad;
        this.hastaYas = hastaYas;
        this.telefon = telefon;
        this.alerji = alerji;
        this.brans = brans;
        this.doktorAdi = doktorAdi;
        this.tarihSaat = tarihSaat;
        this.sikayet = sikayet;
        this.aciliyetSeviyesi = aciliyetSeviyesi;
        this.durum = durum;
    }

    public String getRandevuNo() { return randevuNo; }
    public String getTcKimlik() { return tcKimlik; }
    public String getHastaAdSoyad() { return hastaAdSoyad; }
    public int getHastaYas() { return hastaYas; }
    public String getTelefon() { return telefon; }
    public String getAlerji() { return alerji; }
    public String getBrans() { return brans; }
    public String getDoktorAdi() { return doktorAdi; }
    public String getTarihSaat() { return tarihSaat; }
    public String getSikayet() { return sikayet; }
    public String getAciliyetSeviyesi() { return aciliyetSeviyesi; }
    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }
    public String getTani() { return tani; }
    public String getMuayeneNotu() { return muayeneNotu; }
    public String getTedaviPlani() { return tedaviPlani; }
    public String getMuayeneYapan() { return muayeneYapan; }
    public String getMuayeneTarihi() { return muayeneTarihi; }
    public boolean muayeneKaydiVarMi() { return !tani.isBlank() || !muayeneNotu.isBlank(); }

    public void muayeneBilgileriniAyarla(String tani, String muayeneNotu, String tedaviPlani,
                                         String muayeneYapan, String muayeneTarihi) {
        this.tani = tani == null ? "" : tani.trim();
        this.muayeneNotu = muayeneNotu == null ? "" : muayeneNotu.trim();
        this.tedaviPlani = tedaviPlani == null ? "" : tedaviPlani.trim();
        this.muayeneYapan = muayeneYapan == null ? "" : muayeneYapan.trim();
        this.muayeneTarihi = muayeneTarihi == null ? "" : muayeneTarihi.trim();
    }

    public boolean alerjiVarMi() {
        return alerji != null
                && !alerji.trim().isEmpty()
                && !alerji.equalsIgnoreCase("Yok")
                && !alerji.equalsIgnoreCase("Alerji Yok");
    }

    public Color aciliyetRengi() {
        if (aciliyetSeviyesi.startsWith("KRİTİK") || aciliyetSeviyesi.startsWith("YÜKSEK")) {
            return TemaYoneticisi.kritik();
        } else if (aciliyetSeviyesi.startsWith("ORTA")) {
            return TemaYoneticisi.uyari();
        } else {
            return TemaYoneticisi.basari();
        }
    }
}
