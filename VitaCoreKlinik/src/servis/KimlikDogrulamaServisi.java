package servis;

import model.Doktor;
import model.Hasta;
import model.Hemsire;
import model.Kullanici;
import model.Yonetici;
import java.util.Locale;

import java.util.ArrayList;
import java.util.List;

public class KimlikDogrulamaServisi {
    private static final List<Kullanici> kullanicilar = VeriDeposu.veriGetir().getKullanicilar();
    private Kullanici aktifKullanici;

    public KimlikDogrulamaServisi() {
        synchronized (kullanicilar) {
            if (kullanicilar.isEmpty()) {
        kullanicilar.add(new Hasta("Elif Demir", "hasta", "1234", "10000000146",
                29, "0532 111 22 33", "Penisilin",
                "Hemogram: Normal | Vitamin D: 28 ng/mL (Normal) | Açlık Kan Şekeri: 92 mg/dL"));
        kullanicilar.add(new Doktor("Kerem Kaya", "doktor", "1234", "Uzm. Dr.", "Kardiyoloji",
                "Poliklinik 101", true, "doktor_kerem.png",
                "İstanbul Tıp Fakültesi mezunu; 11 yıllık klinik ve girişimsel kardiyoloji deneyimi.",
                "Yapay Zeka Destekli EKG Triaj Projesi ve Erken Aritmi Takip Modülü yürütücüsü.",
                "Hipertansiyon, kalp yetmezliği, ritim bozuklukları ve koroner arter takibi."));
        kullanicilar.add(new Hemsire("Merve Yılmaz", "hemsire", "1234", "Dahiliye & Acil Triaj", "Gündüz Vardiyası"));
        kullanicilar.add(new Yonetici("Selin Arslan", "yonetici", "1234", "Başhekimlik & Klinik Operasyon"));
                VeriDeposu.kaydet();
            }
        }
        this.aktifKullanici = kullanicilar.get(0);
    }

    public Kullanici girisYap(String rol, String kullaniciAdi, String girilenSifre) {
        String sifreTemiz = girilenSifre == null ? "" : girilenSifre.trim();
        String adTemiz = kullaniciAdi == null ? "" : kullaniciAdi.trim();
        if (adTemiz.isEmpty() || sifreTemiz.isEmpty()) {
            throw new IllegalArgumentException("Kullanıcı adı ve şifre alanlarını doldurun.");
        }
        for (Kullanici kullanici : kullanicilar) {
            boolean rolUyuyor = kullanici.getRol().equalsIgnoreCase(rol);
            boolean adUyuyor = kullanici.getKullaniciAdi().equalsIgnoreCase(adTemiz);
            boolean sifreUyuyor = kullanici.sifreDogrula(sifreTemiz);
            if (rolUyuyor && adUyuyor && sifreUyuyor) {
                aktifKullanici = kullanici;
                return kullanici;
            }
        }
        throw new IllegalArgumentException("Kullanıcı adı, rol veya şifre hatalı.");
    }

    public Hasta hastaKaydet(String adSoyad, String kullaniciAdi, String sifre, String tcKimlik,
                             int yas, String telefon, String alerjiBilgisi) {
        if (adSoyad == null || adSoyad.trim().length() < 3) {
            throw new IllegalArgumentException("Ad soyad en az 3 karakter olmalıdır.");
        }
        if (kullaniciAdi == null || kullaniciAdi.trim().length() < 3) {
            throw new IllegalArgumentException("Kullanıcı adı en az 3 karakter olmalıdır.");
        }
        if (sifre == null || sifre.trim().length() < 4) {
            throw new IllegalArgumentException("Şifre en az 4 karakter olmalıdır.");
        }
        String temizTc = tcKimlik == null ? "" : tcKimlik.replaceAll("\\D", "");
        if (temizTc.length() != 11) {
            throw new IllegalArgumentException("T.C. kimlik numarası 11 haneli olmalıdır.");
        }
        if (!RandevuServisi.tcKimlikGecerliMi(temizTc)) {
            throw new IllegalArgumentException("T.C. kimlik numarasının kontrol basamakları geçersiz.");
        }
        String temizTelefon = telefon == null ? "" : telefon.replaceAll("\\D", "");
        if (temizTelefon.length() != 11) {
            throw new IllegalArgumentException("Telefon numarası 11 haneli olmalıdır.");
        }
        for (Kullanici mevcut : kullanicilar) {
            if (mevcut.getKullaniciAdi().toLowerCase(Locale.ROOT)
                    .equals(kullaniciAdi.trim().toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Bu kullanıcı adı zaten kullanılıyor.");
            }
            if (mevcut instanceof Hasta && ((Hasta) mevcut).getTcKimlik().equals(temizTc)) {
                throw new IllegalArgumentException("Bu T.C. kimlik numarasıyla kayıtlı bir hesap zaten var.");
            }
        }
        Hasta hasta = new Hasta(adSoyad, kullaniciAdi.trim(), sifre.trim(), temizTc,
                yas, telefon, alerjiBilgisi, "Henüz tahlil sonucu eklenmedi.");
        kullanicilar.add(hasta);
        VeriDeposu.kaydet();
        return hasta;
    }

    public void sifreGuncelle(String rol, String kullaniciAdi, String dogrulamaBilgisi,
                              String ekDogrulama, String yeniSifre) {
        if (yeniSifre == null || yeniSifre.trim().length() < 4) {
            throw new IllegalArgumentException("Yeni şifre en az 4 karakter olmalıdır.");
        }
        for (Kullanici kullanici : kullanicilar) {
            if (kullanici.getRol().equalsIgnoreCase(rol)
                    && kullanici.getKullaniciAdi().equalsIgnoreCase(kullaniciAdi == null ? "" : kullaniciAdi.trim())) {
                boolean dogrulandi;
                if (kullanici instanceof Hasta) {
                    String girilenTc = dogrulamaBilgisi == null ? "" : dogrulamaBilgisi.replaceAll("\\D", "");
                    String girilenTelefon = ekDogrulama == null ? "" : ekDogrulama.replaceAll("\\D", "");
                    Hasta hasta = (Hasta) kullanici;
                    String kayitliTelefon = hasta.getTelefon().replaceAll("\\D", "");
                    dogrulandi = hasta.getTcKimlik().equals(girilenTc)
                            && !kayitliTelefon.isEmpty() && kayitliTelefon.equals(girilenTelefon);
                } else {
                    dogrulandi = kullanici.sifreDogrula(dogrulamaBilgisi == null ? "" : dogrulamaBilgisi);
                }
                if (!dogrulandi) {
                    throw new IllegalArgumentException(kullanici instanceof Hasta
                            ? "T.C. kimlik numarası veya kayıtlı telefon hesapla eşleşmiyor."
                            : "Mevcut şifre doğrulanamadı.");
                }
                kullanici.setSifre(yeniSifre);
                VeriDeposu.kaydet();
                return;
            }
        }
        throw new IllegalArgumentException("Bu rolde kullanıcı bulunamadı. Kullanıcı adını kontrol edin.");
    }

    public String sifreHatirlatmaBilgisi(String rol) {
        switch (rol) {
            case "Yönetici":
                return "Yönetici hesabı için varsayılan giriş şifresi: <b>1234</b>.";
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
