package servis;

import model.Hasta;
import model.Kullanici;
import model.Yonetici;

import java.util.List;
import java.util.Locale;

public class KimlikDogrulamaServisi {
    private static final List<Kullanici> kullanicilar = VeriDeposu.veriGetir().getKullanicilar();
    private Kullanici aktifKullanici;

    public KimlikDogrulamaServisi() {
        synchronized (kullanicilar) {
            boolean degisiklikOldu = false;

            for (int i = kullanicilar.size() - 1; i >= 0; i--) {
                Kullanici kullanici = kullanicilar.get(i);
                String rol = kullanici.getRol();
                if (!"Hasta".equalsIgnoreCase(rol) && !"Yönetici".equalsIgnoreCase(rol)) {
                    kullanicilar.remove(i);
                    degisiklikOldu = true;
                }
            }

            Hasta hasta1 = hastaBul("hasta1");
            if (hasta1 == null) {
                kullanicilar.add(new Hasta("Selin Demir", "hasta1", "1234", "10000000146",
                        24, "05321112233", "Penisilin",
                        "Hemoglobin: 11.4 g/dL (AZ) | Vitamin D: 18.5 ng/mL (AZ) | Açlık Kan Şekeri: 92 mg/dL (NORMAL)"));
                degisiklikOldu = true;
            } else {
                if (!"Selin Demir".equals(hasta1.getAdSoyad())) {
                    hasta1.setAdSoyad("Selin Demir");
                    degisiklikOldu = true;
                }
                if (!hasta1.sifreDogrula("1234")) {
                    hasta1.setSifre("1234");
                    degisiklikOldu = true;
                }
            }

            Hasta hasta2 = hastaBul("hasta2");
            if (hasta2 == null) {
                kullanicilar.add(new Hasta("Mert Arslan", "hasta2", "4321", "10000000152",
                        46, "05334445566", "Yok",
                        "Hemoglobin: 14.8 g/dL (NORMAL) | Vitamin D: 34.0 ng/mL (NORMAL) | Açlık Kan Şekeri: 89 mg/dL (NORMAL)"));
                degisiklikOldu = true;
            } else {
                if (!"Mert Arslan".equals(hasta2.getAdSoyad())) {
                    hasta2.setAdSoyad("Mert Arslan");
                    degisiklikOldu = true;
                }
                if (!hasta2.sifreDogrula("4321")) {
                    hasta2.setSifre("4321");
                    degisiklikOldu = true;
                }
            }

            Yonetici mevcutYonetici = yoneticiBul("yonetici");
            if (mevcutYonetici == null) {
                kullanicilar.add(new Yonetici("Yönetici", "yonetici", "123456", "Başhekimlik & Klinik Operasyon"));
                degisiklikOldu = true;
            } else {
                if (!"Yönetici".equals(mevcutYonetici.getAdSoyad())) {
                    mevcutYonetici.setAdSoyad("Yönetici");
                    degisiklikOldu = true;
                }
                if (!mevcutYonetici.sifreDogrula("123456")) {
                    mevcutYonetici.setSifre("123456");
                    degisiklikOldu = true;
                }
            }

            for (Kullanici k : kullanicilar) {
                if (k instanceof Yonetici && !"Yönetici".equals(k.getAdSoyad())) {
                    k.setAdSoyad("Yönetici");
                    degisiklikOldu = true;
                }
            }

            if (degisiklikOldu) {
                VeriDeposu.kaydet();
            }
        }
        this.aktifKullanici = kullanicilar.get(0);
    }

    private Hasta hastaBul(String kullaniciAdi) {
        for (Kullanici k : kullanicilar) {
            if (k instanceof Hasta && k.getKullaniciAdi().equalsIgnoreCase(kullaniciAdi)) {
                return (Hasta) k;
            }
        }
        return null;
    }

    private Yonetici yoneticiBul(String kullaniciAdi) {
        for (Kullanici k : kullanicilar) {
            if (k instanceof Yonetici && k.getKullaniciAdi().equalsIgnoreCase(kullaniciAdi)) {
                return (Yonetici) k;
            }
        }
        return null;
    }

    public Kullanici girisYap(String rol, String kullaniciAdi, String girilenSifre) {
        String sifreTemiz = girilenSifre == null ? "" : girilenSifre.trim();
        if (rol == null || (!rol.equalsIgnoreCase("Hasta") && !rol.equalsIgnoreCase("Yönetici"))) {
            throw new IllegalArgumentException("Bu rol için giriş yapılamaz.");
        }
        if (sifreTemiz.isEmpty()) {
            throw new IllegalArgumentException("Lütfen güvenlik şifresini girin.");
        }

        boolean hastaRolu = rol.equalsIgnoreCase("Hasta");
        for (Kullanici kullanici : kullanicilar) {
            boolean kullaniciHastaMi = kullanici instanceof Hasta;
            if (kullaniciHastaMi == hastaRolu && kullanici.sifreDogrula(sifreTemiz)) {
                aktifKullanici = kullanici;
                return kullanici;
            }
        }

        if (hastaRolu) {
            throw new IllegalArgumentException(
                    "Seçili rol Hasta; yönetici şifresi veya geçersiz şifre ile hasta paneline giriş yapılamaz."
            );
        } else {
            throw new IllegalArgumentException(
                    "Seçili rol Yönetici; hasta şifresi veya geçersiz şifre ile yönetici girişi yapılamaz."
            );
        }
    }

    public Hasta hastaKaydet(String adSoyad, String kullaniciAdi, String sifre, String tcKimlik,
                             int yas, String telefon, String alerjiBilgisi) {
        String temizAd = adSoyad == null ? "" : adSoyad.trim();
        if (temizAd.length() < 3) {
            throw new IllegalArgumentException("Ad soyad en az 3 karakter olmalıdır.");
        }
        String temizKullaniciAdi = kullaniciAdi == null ? "" : kullaniciAdi.trim();
        if (!temizKullaniciAdi.matches("[\\p{L}\\p{N}._-]{3,32}")) {
            throw new IllegalArgumentException("Kullanıcı adı 3-32 karakter olmalı; harf, sayı, nokta, tire veya alt çizgi içermelidir.");
        }
        if (sifre == null || sifre.trim().length() < 4) {
            throw new IllegalArgumentException("Şifre en az 4 karakter olmalıdır.");
        }
        if (yas < 0 || yas > 125) {
            throw new IllegalArgumentException("Yaş 0 ile 125 arasında olmalıdır.");
        }
        String temizTc = tcKimlik == null ? "" : tcKimlik.replaceAll("\\D", "");
        if (temizTc.length() != 11) {
            throw new IllegalArgumentException("T.C. kimlik numarası 11 haneli olmalıdır.");
        }
        if (!RandevuServisi.tcKimlikGecerliMi(temizTc)) {
            throw new IllegalArgumentException("T.C. kimlik numarasının kontrol basamakları geçersiz.");
        }
        String temizTelefon = telefon == null ? "" : telefon.replaceAll("\\D", "");
        if (temizTelefon.length() != 11 || !temizTelefon.startsWith("0")) {
            throw new IllegalArgumentException("Telefon numarası 0 ile başlayan 11 haneli olmalıdır.");
        }
        for (Kullanici mevcut : kullanicilar) {
            if (mevcut.getKullaniciAdi().toLowerCase(Locale.ROOT)
                    .equals(temizKullaniciAdi.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Bu kullanıcı adı zaten kullanılıyor.");
            }
            if (mevcut instanceof Hasta && ((Hasta) mevcut).getTcKimlik().equals(temizTc)) {
                throw new IllegalArgumentException("Bu T.C. kimlik numarasıyla kayıtlı bir hesap zaten var.");
            }
        }
        Hasta hasta = new Hasta(temizAd, temizKullaniciAdi, sifre.trim(), temizTc,
                yas, temizTelefon, alerjiBilgisi, "Henüz tahlil sonucu eklenmedi.");
        kullanicilar.add(hasta);
        VeriDeposu.kaydet();
        return hasta;
    }

    public void sifreGuncelle(String rol, String kullaniciAdi, String dogrulamaBilgisi,
                              String ekDogrulama, String yeniSifre) {
        if (yeniSifre == null || yeniSifre.trim().length() < 4) {
            throw new IllegalArgumentException("Yeni şifre en az 4 karakter olmalıdır.");
        }
        String temizAd = kullaniciAdi == null ? "" : kullaniciAdi.trim();
        for (Kullanici kullanici : kullanicilar) {
            boolean adEslesti = kullanici.getKullaniciAdi().equalsIgnoreCase(temizAd)
                    || kullanici.getAdSoyad().equalsIgnoreCase(temizAd);
            if (kullanici.getRol().equalsIgnoreCase(rol) && adEslesti) {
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
                return "Yönetici hesabı için varsayılan giriş şifresi: <b>123456</b>.";
            default:
                return "Hasta 1 şifresi: <b>1234</b> • Hasta 2 şifresi: <b>4321</b>.";
        }
    }

    public Kullanici getAktifKullanici() {
        return aktifKullanici;
    }
}