package servis;

import model.Doktor;
import model.Hasta;
import model.Hemsire;
import model.Kullanici;
import model.Yonetici;

import java.util.ArrayList;
import java.util.List;

public class KimlikDogrulamaServisi {
    private final List<Kullanici> kullanicilar = new ArrayList<>();
    private Kullanici aktifKullanici;

    public KimlikDogrulamaServisi() {
        kullanicilar.add(new Hasta("Elif Demir", "hasta", "1234", "12345678901",
                29, "0532 111 22 33", "Penisilin",
                "Hemogram: Normal | Vitamin D: 28 ng/mL (Normal) | Açlık Kan Şekeri: 92 mg/dL"));
        kullanicilar.add(new Doktor("Kerem Kaya", "doktor", "1234", "Uzm. Dr.", "Kardiyoloji",
                "Poliklinik 101", true, "doktor_kerem.png",
                "İstanbul Tıp Fakültesi mezunu; 11 yıllık klinik ve girişimsel kardiyoloji deneyimi.",
                "Yapay Zeka Destekli EKG Triaj Projesi ve Erken Aritmi Takip Modülü yürütücüsü.",
                "Hipertansiyon, kalp yetmezliği, ritim bozuklukları ve koroner arter takibi."));
        kullanicilar.add(new Hemsire("Merve Yılmaz", "hemsire", "1234", "Dahiliye & Acil Triaj", "Gündüz Vardiyası"));
        kullanicilar.add(new Yonetici("Selin Arslan", "yonetici", "1234", "Başhekimlik & Klinik Operasyon"));
        this.aktifKullanici = kullanicilar.get(0);
    }

    public Kullanici girisYap(String rol, String adSoyadGirdisi, String girilenSifre) {
        String sifreTemiz = girilenSifre == null ? "" : girilenSifre.trim();
        if (sifreTemiz.isEmpty()) {
            throw new IllegalArgumentException("Lütfen seçtiğiniz rol için şifrenizi giriniz.");
        }

        // Yönetici için varsayılan şifre kontrolü ("1234" veya "admin123")
        if ("Yönetici".equals(rol)) {
            if (!sifreTemiz.equals("1234") && !sifreTemiz.equals("admin123")) {
                throw new IllegalArgumentException("Yönetici şifresi hatalı! (İpucu: 1234 veya 'Şifremi Unuttum' ile sıfırlayabilirsiniz.)");
            }
        } else if (sifreTemiz.length() < 4) {
            throw new IllegalArgumentException("Şifre en az 4 karakter olmalıdır.");
        }

        String adTemiz = (adSoyadGirdisi == null || adSoyadGirdisi.trim().isEmpty())
                ? varsayilanAd(rol)
                : adSoyadGirdisi.trim();

        switch (rol) {
            case "Hasta":
                aktifKullanici = new Hasta(adTemiz, "hasta_oturum", sifreTemiz, "98765432109",
                        34, "0555 444 33 22", "Penisilin / Polen",
                        "Hemogram (WBC/RBC/HGB): Referans Aralığında | CRP: 1.8 mg/L | HbA1c: %5.3");
                break;
            case "Doktor":
                aktifKullanici = new Doktor(adTemiz, "doktor_oturum", sifreTemiz, "Uzm. Dr.",
                        "İç Hastalıkları", "Poliklinik 204", true, "doktor_kerem.png",
                        "9 yıllık dahiliye ve klinik tanı deneyimi; metabolik ve endokrin vaka takibi.",
                        "Klinik Alerji & İlaç Etkileşimi Kontrol Listesi çalışması.",
                        "Tiroid bozuklukları, diyabet regülasyonu, anemi ve enfeksiyon takibi.");
                break;
            case "Hemşire":
                aktifKullanici = new Hemsire(adTemiz, "hemsire_oturum", sifreTemiz, "Klinik Servis", "Aktif Vardiya");
                break;
            case "Yönetici":
                aktifKullanici = new Yonetici(adTemiz, "yonetici_oturum", sifreTemiz, "Klinik Yönetimi");
                break;
            default:
                throw new IllegalArgumentException("Geçersiz kullanıcı rolü seçildi.");
        }
        return aktifKullanici;
    }

    public String sifreHatirlatmaBilgisi(String rol) {
        switch (rol) {
            case "Yönetici":
                return "Yönetici hesabı için varsayılan giriş şifresi: <b>1234</b> (veya <b>admin123</b>). Güvenlik için giriş sonrası yeni şifre belirleyebilirsiniz.";
            case "Doktor":
                return "Doktor paneli için test şifresi: <b>1234</b>.";
            case "Hemşire":
                return "Hemşire triaj paneli için test şifresi: <b>1234</b>.";
            default:
                return "Hasta paneli için test şifresi: <b>1234</b>.";
        }
    }

    private String varsayilanAd(String rol) {
        switch (rol) {
            case "Doktor": return "Kerem Kaya";
            case "Hemşire": return "Merve Yılmaz";
            case "Yönetici": return "Selin Arslan";
            default: return "Azra İrem";
        }
    }

    public Kullanici getAktifKullanici() {
        return aktifKullanici;
    }
}