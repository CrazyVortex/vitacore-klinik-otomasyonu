package servis;

import model.Randevu;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.time.Duration;

public class RandevuServisi {
    private static final DateTimeFormatter TARIH_SAAT_FORMATI = new DateTimeFormatterBuilder()
            .appendPattern("dd.MM.uuuu HH:mm")
            .toFormatter(Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);
    private static final List<Randevu> randevular = VeriDeposu.veriGetir().getRandevular();
    private static int sayac = 101;

    public RandevuServisi() {
        synchronized (randevular) {
            if (randevular.isEmpty()) ornekRandevulariYukle();
            for (Randevu r : randevular) {
                try { sayac = Math.max(sayac, Integer.parseInt(r.getRandevuNo().replace("VC-", "")) + 1); }
                catch (NumberFormatException ignored) { }
            }
        }
    }

    private void ornekRandevulariYukle() {
        String yarin = LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("dd.MM.uuuu", Locale.ROOT));
        randevuEkle("10000000214", "Ayşe Karahan", 72, "0533 200 11 44", "Penisilin",
                "Kardiyoloji", "Uzm. Dr. Kerem Kaya", yarin + " 09:30", "Göğüs sıkışması ve tansiyon", "Onaylandı");
        randevuEkle("10000000382", "Miraç Özkan", 5, "0542 310 55 88", "Fıstık / Polen",
                "Çocuk Sağlığı ve Hastalıkları", "Uzm. Dr. Emre Yıldız", yarin + " 10:15", "Yüksek ateş ve öksürük", "Beklemede");
        randevuEkle("10000000450", "Hakan Tekin", 36, "0505 890 22 10", "Yok",
                "İç Hastalıkları (Dahiliye)", "Uzm. Dr. Bora Çelik", yarin + " 11:00", "Genel kontrol ve kan tahlili", "Onaylandı");
        randevuEkle("10000000528", "Zehra Aydın", 67, "0536 741 85 96", "Aspirin",
                "Ortopedi ve Travmatoloji", "Op. Dr. Deniz Aksoy", yarin + " 13:30", "Diz ağrısı ve eklem tutukluğu", "Beklemede");
        randevuEkle("10000000146", "Elif Demir", 29, "0532 111 22 33", "Penisilin",
                "Kardiyoloji", "Uzm. Dr. Kerem Kaya", yarin + " 14:00", "Rutin kontrol", "Onaylandı");
    }

    /**
     * T.C. Kimlik Numarasını tamamen yıldızlar (***********).
     */
    public static String tcMaskele(String tc) {
        if (tc == null || tc.isEmpty()) return "***********";
        int uzunluk = Math.max(11, tc.replaceAll("\\D", "").length());
        return "*".repeat(uzunluk);
    }

    /**
     * Ad ve Soyad metnindeki her kelimenin ilk harfini açık bırakır, kalan harfleri yıldızlar.
     * Örn: "Zehra Aydın" -> "Z**** A****"
     */
    public static String adSoyadMaskele(String adSoyad) {
        if (adSoyad == null || adSoyad.trim().isEmpty()) return "***";
        String[] kelimeler = adSoyad.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kelimeler.length; i++) {
            String k = kelimeler[i];
            if (!k.isEmpty()) {
                sb.append(Character.toUpperCase(k.charAt(0)));
                if (k.length() > 1) {
                    sb.append("*".repeat(k.length() - 1));
                }
            }
            if (i < kelimeler.length - 1) {
                sb.append(" ");
            }
        }
        return sb.toString();
    }

    /**
     * Yaşa göre yaş grubu etiketi döndürür.
     */
    public static String yasGrubuEtiketi(int yas) {
        if (yas <= 12) return "Çocuk (" + yas + "y)";
        if (yas <= 49) return "Yetişkin (" + yas + "y)";
        if (yas <= 64) return "Orta Yaş (" + yas + "y)";
        return "İleri Yaş (" + yas + "y)";
    }

    public String aciliyetHesapla(int yas, String sikayet) {
        String s = sikayet == null ? "" : sikayet.toLowerCase();
        boolean acilBelirti = s.contains("göğüs") || s.contains("nefes") || s.contains("bayıl")
                || s.contains("kanama") || s.contains("acil") || s.contains("felç") || s.contains("yüksek ateş");

        if (acilBelirti || yas <= 3 || yas >= 75) {
            return "KRİTİK";
        } else if ((yas >= 4 && yas <= 12) || (yas >= 65 && yas <= 74)) {
            return "YÜKSEK";
        } else if ((yas >= 13 && yas <= 17) || (yas >= 50 && yas <= 64)) {
            return "ORTA";
        } else {
            return "NORMAL";
        }
    }

    public Randevu randevuEkle(String tcKimlik, String adSoyad, int yas, String telefon,
                               String alerji, String brans, String doktorAdi,
                               String tarihSaat, String sikayet, String baslangicDurumu) {
        String tcTemiz = tcKimlik == null ? "" : tcKimlik.replaceAll("\\D", "");
        if (tcTemiz.length() != 11) {
            throw new IllegalArgumentException("T.C. Kimlik Numarası tam 11 haneli olmalıdır.");
        }
        if (!tcKimlikGecerliMi(tcTemiz)) {
            throw new IllegalArgumentException("T.C. Kimlik Numarası kontrol basamakları geçersiz.");
        }
        if (adSoyad == null || adSoyad.trim().length() < 2) {
            throw new IllegalArgumentException("Hasta Ad Soyad bilgisi en az 2 karakter olmalıdır.");
        }
        if (yas < 0 || yas > 125) {
            throw new IllegalArgumentException("Yaş değeri 0 ile 125 aralığında olmalıdır.");
        }
        LocalDateTime randevuZamani;
        try {
            randevuZamani = LocalDateTime.parse(tarihSaat == null ? "" : tarihSaat.trim(), TARIH_SAAT_FORMATI);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Randevu tarihi gg.aa.yyyy SS:dd biçiminde ve geçerli bir tarih olmalıdır (Örn: 07.12.2026 14:00).");
        }
        if (!randevuZamani.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Randevu tarihi ve saati geçmişte olamaz.");
        }
        if (sikayet == null || sikayet.trim().isEmpty()) {
            throw new IllegalArgumentException("Lütfen muayene şikayetini/notunu giriniz.");
        }
        String telefonRakamlar = telefon == null ? "" : telefon.replaceAll("\\D", "");
        if (!telefonRakamlar.isEmpty() && !telefonRakamlar.equals("Belirtilmedi") && telefonRakamlar.length() != 11) {
            throw new IllegalArgumentException("Telefon numarası girildiyse 11 haneli olmalıdır.");
        }
        if (brans == null || brans.isBlank() || doktorAdi == null || doktorAdi.isBlank()) {
            throw new IllegalArgumentException("Branş ve doktor seçimi zorunludur.");
        }
        String beklenenBrans = doktorBransi(doktorAdi);
        if (beklenenBrans == null || !beklenenBrans.equals(brans)) {
            throw new IllegalArgumentException("Seçilen doktor bu branşta görev yapmıyor. Branşa uygun doktoru seçin.");
        }
        if (!randevuSaatiUygunMu(doktorAdi, randevuZamani)) {
            throw new IllegalArgumentException("Bu doktorun seçilen saate 30 dakika içinde başka bir randevusu var.");
        }

        String aciliyet = aciliyetHesapla(yas, sikayet);
        String alerjiTemiz = (alerji == null || alerji.trim().isEmpty()) ? "Yok" : alerji.trim();
        String telTemiz = (telefon == null || telefon.trim().isEmpty()) ? "Belirtilmedi" : telefon.trim();
        String no = "VC-" + (sayac++);

        Randevu yeni = new Randevu(no, tcTemiz, adSoyad.trim(), yas, telTemiz,
                alerjiTemiz, brans, doktorAdi, tarihSaat.trim(), sikayet.trim(), aciliyet, baslangicDurumu);
        randevular.add(0, yeni);
        VeriDeposu.kaydet();
        return yeni;
    }

    public boolean randevuSaatiUygunMu(String doktorAdi, LocalDateTime zaman) {
        for (Randevu mevcut : randevular) {
            if (!mevcut.getDoktorAdi().equalsIgnoreCase(doktorAdi == null ? "" : doktorAdi.trim())
                    || "İptal Edildi".equalsIgnoreCase(mevcut.getDurum())) continue;
            try {
                LocalDateTime mevcutZaman = LocalDateTime.parse(mevcut.getTarihSaat(), TARIH_SAAT_FORMATI);
                if (Math.abs(Duration.between(mevcutZaman, zaman).toMinutes()) < 30) return false;
            } catch (DateTimeParseException ignored) { }
        }
        return true;
    }

    public List<String> uygunSaatleriGetir(String doktorAdi, LocalDate tarih) {
        List<String> saatler = new ArrayList<>();
        for (int dakika = 9 * 60; dakika <= 17 * 60 - 30; dakika += 30) {
            LocalDateTime zaman = tarih.atTime(dakika / 60, dakika % 60);
            if (zaman.isAfter(LocalDateTime.now()) && randevuSaatiUygunMu(doktorAdi, zaman)) {
                saatler.add(String.format(Locale.ROOT, "%02d:%02d", dakika / 60, dakika % 60));
            }
        }
        return saatler;
    }

    public static boolean tcKimlikGecerliMi(String tc) {
        if (tc == null || !tc.matches("[1-9][0-9]{10}")) return false;
        int tekler = 0;
        int ciftler = 0;
        for (int i = 0; i < 9; i++) {
            int rakam = tc.charAt(i) - '0';
            if (i % 2 == 0) tekler += rakam;
            else ciftler += rakam;
        }
        int onuncu = ((tekler * 7) - ciftler) % 10;
        if (onuncu < 0) onuncu += 10;
        int ilkOnToplam = 0;
        for (int i = 0; i < 10; i++) ilkOnToplam += tc.charAt(i) - '0';
        return onuncu == tc.charAt(9) - '0'
                && ilkOnToplam % 10 == tc.charAt(10) - '0';
    }

    private String doktorBransi(String doktorAdi) {
        if (doktorAdi == null) return null;
        String ad = doktorAdi.toLowerCase(Locale.ROOT);
        if (ad.contains("kerem kaya")) return "Kardiyoloji";
        if (ad.contains("emre yıldız") || ad.contains("emre yildiz")) return "Çocuk Sağlığı ve Hastalıkları";
        if (ad.contains("bora çelik") || ad.contains("bora celik")) return "İç Hastalıkları (Dahiliye)";
        if (ad.contains("deniz aksoy")) return "Ortopedi ve Travmatoloji";
        return null;
    }

    public List<Randevu> filtrele(String aramaMetni, String brans, String aciliyetFiltresi, boolean sadeceAlerjili) {
        List<Randevu> liste = new ArrayList<>();
        String q = aramaMetni == null ? "" : aramaMetni.trim().toLowerCase();

        for (Randevu r : randevular) {
            boolean bransUygun = brans == null || brans.equals("Tümü") || r.getBrans().equalsIgnoreCase(brans);
            boolean acilUygun = aciliyetFiltresi == null || aciliyetFiltresi.equals("Tümü")
                    || r.getAciliyetSeviyesi().equalsIgnoreCase(aciliyetFiltresi);
            boolean alerjiUygun = !sadeceAlerjili || r.alerjiVarMi();
            boolean aramaUygun = q.isEmpty()
                    || r.getHastaAdSoyad().toLowerCase().contains(q)
                    || r.getTcKimlik().contains(q)
                    || r.getDoktorAdi().toLowerCase().contains(q)
                    || r.getSikayet().toLowerCase().contains(q);

            if (bransUygun && acilUygun && alerjiUygun && aramaUygun) {
                liste.add(r);
            }
        }
        return liste;
    }

    public static List<Randevu> yaklasanlariFiltrele(List<Randevu> kayitlar, LocalDateTime suAn) {
        if (kayitlar == null || suAn == null) {
            throw new IllegalArgumentException("Randevu listesi ve kontrol zamanı gereklidir.");
        }
        List<Randevu> sonuc = new ArrayList<>();
        for (Randevu randevu : kayitlar) {
            if ("İptal Edildi".equalsIgnoreCase(randevu.getDurum())
                    || "Tamamlandı".equalsIgnoreCase(randevu.getDurum())) continue;
            try {
                LocalDateTime zaman = LocalDateTime.parse(randevu.getTarihSaat(), TARIH_SAAT_FORMATI);
                if (zaman.isAfter(suAn)) sonuc.add(randevu);
            } catch (DateTimeParseException ignored) {
                // Geçersiz tarihli kayıtlar yaklaşan randevu olarak sunulmaz.
            }
        }
        return sonuc;
    }

    public boolean durumGuncelle(String randevuNo, String yeniDurum) {
        for (Randevu r : randevular) {
            if (r.getRandevuNo().equals(randevuNo)) {
                r.setDurum(yeniDurum);
                VeriDeposu.kaydet();
                return true;
            }
        }
        return false;
    }

    public Randevu randevuBul(String randevuNo) {
        for (Randevu randevu : randevular) {
            if (randevu.getRandevuNo().equals(randevuNo)) return randevu;
        }
        return null;
    }

    public boolean muayeneKaydet(String randevuNo, String tani, String muayeneNotu,
                                 String tedaviPlani, String muayeneYapan) {
        if (tani == null || tani.isBlank()) {
            throw new IllegalArgumentException("Tanı alanı boş bırakılamaz.");
        }
        if (muayeneNotu == null || muayeneNotu.isBlank()) {
            throw new IllegalArgumentException("Muayene bulgularını girin.");
        }
        Randevu randevu = randevuBul(randevuNo);
        if (randevu == null) return false;
        String zaman = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        randevu.muayeneBilgileriniAyarla(tani, muayeneNotu, tedaviPlani, muayeneYapan, zaman);
        randevu.setDurum("Tamamlandı");
        VeriDeposu.kaydet();
        return true;
    }

    public boolean randevuSil(String randevuNo) {
        for (int i = 0; i < randevular.size(); i++) {
            if (randevular.get(i).getRandevuNo().equals(randevuNo)) {
                randevular.remove(i);
                VeriDeposu.kaydet();
                return true;
            }
        }
        return false;
    }

    public List<Randevu> getTumRandevular() {
        return new ArrayList<>(randevular);
    }
}
