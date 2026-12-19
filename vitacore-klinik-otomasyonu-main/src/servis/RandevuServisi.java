package servis;

import model.Randevu;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RandevuServisi {
    private static final DateTimeFormatter TARIH_SAAT_FORMATI = new DateTimeFormatterBuilder()
            .appendPattern("dd.MM.uuuu HH:mm")
            .toFormatter(Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TARIH_FORMATI = new DateTimeFormatterBuilder()
            .appendPattern("dd.MM.uuuu")
            .toFormatter(Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    private static final List<Randevu> randevular = VeriDeposu.veriGetir().getRandevular();
    private static int sayac = 101;

    public RandevuServisi() {
        synchronized (randevular) {
            if (randevular.isEmpty()) ornekRandevulariYukle();
            for (Randevu r : randevular) {
                try {
                    sayac = Math.max(sayac, Integer.parseInt(r.getRandevuNo().replace("VC-", "")) + 1);
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    private void ornekRandevulariYukle() {
        String yarin = LocalDate.now().plusDays(1).format(DateTimeFormatter.ofPattern("dd.MM.uuuu", Locale.ROOT));
        randevuEkle("10000000214", "Ayşe Karahan", 72, "05332001144", "Penisilin",
                "Kardiyoloji", "Uzm. Dr. Kerem Kaya", yarin + " 09:30", "Göğüs sıkışması ve tansiyon");
        randevuEkle("10000000382", "Miraç Özkan", 5, "05423105588", "Fıstık / Polen",
                "Çocuk Sağlığı ve Hastalıkları", "Uzm. Dr. Emre Yıldız", yarin + " 10:15", "Yüksek ateş ve öksürük");
        randevuEkle("10000000450", "Hakan Tekin", 36, "05058902210", "Yok",
                "Dahiliye", "Uzm. Dr. Burak Demir", yarin + " 11:00", "Genel kontrol ve kan tahlili");
        randevuEkle("10000000528", "Zehra Aydın", 67, "05367418596", "Aspirin",
                "Ortopedi ve Travmatoloji", "Uzm. Dr. Deniz Aksoy", yarin + " 13:30", "Diz ağrısı ve eklem tutukluğu");
        randevuEkle("10000000146", "Elif Demir", 29, "05321112233", "Penisilin",
                "Nöroloji", "Uzm. Dr. Selin Arslan", yarin + " 14:00", "Rutin kontrol");
    }

    public static String tcMaskele(String tc) {
        if (tc == null || tc.isEmpty()) return "***********";
        int uzunluk = Math.max(11, tc.replaceAll("\\D", "").length());
        return "*".repeat(uzunluk);
    }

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

    public static String yasGrubuEtiketi(int yas) {
        if (yas <= 12) return "Çocuk (" + yas + "y)";
        if (yas <= 49) return "Yetişkin (" + yas + "y)";
        if (yas <= 64) return "Orta Yaş (" + yas + "y)";
        return "İleri Yaş (" + yas + "y)";
    }

    public boolean acilHastalikMi(String sikayet) {
        if (sikayet == null || sikayet.isBlank()) return false;
        String s = sikayet.toLowerCase(new Locale("tr", "TR"));
        return s.contains("göğüs sıkışması") || s.contains("göğüs ağrısı") || s.contains("kalp sıkışması")
                || s.contains("nefes darlığı") || s.contains("solunum güçlüğü")
                || s.contains("bayılma") || s.contains("bilinç kaybı")
                || s.contains("felç") || s.contains("konuşma bozukluğu") || s.contains("uyuşma")
                || s.contains("yüksek ateş") || s.contains("kontrolsüz ateş")
                || s.contains("travma") || s.contains("kırık") || s.contains("kanama")
                || s.contains("şiddetli baş ağrısı") || s.contains("nöbet") || s.contains("acil");
    }

    public String aciliyetHesapla(int yas, String sikayet) {
        return acilHastalikMi(sikayet) ? "ACİL" : "NORMAL";
    }

    public Randevu randevuEkle(String tcKimlik, String adSoyad, int yas, String telefon,
                               String alerji, String brans, String doktorAdi,
                               String tarihSaat, String sikayet) {
        return randevuEkle(tcKimlik, adSoyad, yas, telefon, alerji, brans, doktorAdi, tarihSaat, sikayet, "Onaylandı");
    }

    public Randevu randevuEkle(String tcKimlik, String adSoyad, int yas, String telefon,
                               String alerji, String brans, String doktorAdi,
                               String tarihSaat, String sikayet, String baslangicDurumu) {
        String tcTemiz = tcKimlik == null ? "" : tcKimlik.replaceAll("\\D", "");
        if (tcTemiz.length() != 11) {
            throw new IllegalArgumentException("T.C. Kimlik Numarası zorunludur ve tam 11 haneli olmalıdır.");
        }
        if (!tcKimlikGecerliMi(tcTemiz)) {
            throw new IllegalArgumentException("T.C. Kimlik Numarası kontrol basamakları geçersiz.");
        }
        if (adSoyad == null || adSoyad.trim().length() < 2) {
            throw new IllegalArgumentException("Ad Soyad bilgisi zorunludur ve en az 2 karakter olmalıdır.");
        }
        if (brans == null || brans.isBlank()) {
            throw new IllegalArgumentException("Bölüm seçimi zorunludur.");
        }
        if (yas < 0 || yas > 125) {
            throw new IllegalArgumentException("Doğum tarihine göre hesaplanan yaş 0 ile 125 aralığında olmalıdır.");
        }
        String telefonRakamlar = telefon == null ? "" : telefon.replaceAll("\\D", "");
        if (!telefonRakamlar.matches("05\\d{9}")) {
            throw new IllegalArgumentException("Telefon numarası zorunludur ve 05XXXXXXXXX biçiminde 11 haneli olmalıdır.");
        }

        String tarihMetni = tarihSaat == null ? "" : tarihSaat.trim();
        if (tarihMetni.isEmpty()) {
            throw new IllegalArgumentException("Takvimden en az bir randevu günü seçmeniz zorunludur.");
        }

        LocalDateTime randevuZamani;
        boolean saatBelirtildi = tarihMetni.contains(" ");
        try {
            if (saatBelirtildi) {
                randevuZamani = LocalDateTime.parse(tarihMetni, TARIH_SAAT_FORMATI);
            } else {
                LocalDate gun = LocalDate.parse(tarihMetni, TARIH_FORMATI);
                randevuZamani = gun.atStartOfDay();
            }
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Randevu tarihi gg.aa.yyyy veya gg.aa.yyyy SS:dd biçiminde olmalıdır.");
        }

        if (saatBelirtildi) {
            if (!randevuZamani.isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("Randevu tarihi ve saati geçmişte olamaz.");
            }
        } else {
            if (randevuZamani.toLocalDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Geçmiş bir gün için randevu oluşturulamaz.");
            }
        }

        String doktorTemiz = (doktorAdi == null || doktorAdi.isBlank() || doktorAdi.equals("Seçilmedi (İsteğe Bağlı)"))
                ? bolumVarsayilanDoktoru(brans)
                : doktorAdi.trim();

        if (doktorTemiz != null && !doktorTemiz.isBlank()) {
            String beklenenBrans = doktorBransi(doktorTemiz);
            if (beklenenBrans != null && !beklenenBrans.equals(brans)) {
                throw new IllegalArgumentException("Seçilen doktor bu bölümde görev yapmıyor. Bölüme uygun doktoru seçin.");
            }
        }

        if (zamanDilimiDoluMu(doktorTemiz, tarihMetni, saatBelirtildi)) {
            throw new IllegalArgumentException("O zaman dilimine ait randevu bulunmaktadır, lütfen başka bir zaman dilimi seçin.");
        }

        String aciliyet = aciliyetHesapla(yas, sikayet);
        String sikayetTemiz = (sikayet == null || sikayet.trim().isEmpty()) ? "Belirtilmedi" : sikayet.trim();
        String alerjiTemiz = (alerji == null || alerji.trim().isEmpty()) ? "Yok" : alerji.trim();
        String telTemiz = telefonRakamlar;
        String gosterilecekTarih = saatBelirtildi
                ? randevuZamani.format(TARIH_SAAT_FORMATI)
                : randevuZamani.toLocalDate().format(TARIH_FORMATI) + " (Saat Seçilmedi)";
        String durumTemiz = (baslangicDurumu == null || baslangicDurumu.isBlank() || "Beklemede".equalsIgnoreCase(baslangicDurumu))
                ? "Onaylandı" : baslangicDurumu.trim();
        String no = "VC-" + (sayac++);

        Randevu yeni = new Randevu(no, tcTemiz, adSoyad.trim(), yas, telTemiz,
                alerjiTemiz, brans.trim(), doktorTemiz, gosterilecekTarih, sikayetTemiz, aciliyet, durumTemiz);
        randevular.add(0, yeni);
        VeriDeposu.kaydet();
        return yeni;
    }

    private boolean zamanDilimiDoluMu(String doktorAdi, String tarihMetni, boolean saatBelirtildi) {
        String secilenGunStr = tarihMetni.split("\\s+")[0];
        LocalTime secilenSaat = null;
        if (saatBelirtildi) {
            try {
                secilenSaat = LocalDateTime.parse(tarihMetni, TARIH_SAAT_FORMATI).toLocalTime();
            } catch (DateTimeParseException ignored) {
            }
        }

        for (Randevu mevcut : randevular) {
            if ("İptal Edildi".equalsIgnoreCase(mevcut.getDurum())) continue;
            boolean ayniDoktor = doktorAdi == null || doktorAdi.isBlank()
                    || mevcut.getDoktorAdi().equalsIgnoreCase(doktorAdi.trim());
            if (!ayniDoktor) continue;

            String mevcutTarihSaat = mevcut.getTarihSaat() == null ? "" : mevcut.getTarihSaat().trim();
            String mevcutGunStr = mevcutTarihSaat.split("\\s+")[0];
            if (!mevcutGunStr.equals(secilenGunStr)) continue;

            if (!saatBelirtildi) {
                return true;
            }

            try {
                LocalDateTime mevcutZaman = LocalDateTime.parse(mevcutTarihSaat, TARIH_SAAT_FORMATI);
                LocalDateTime adayZaman = LocalDateTime.parse(tarihMetni, TARIH_SAAT_FORMATI);
                if (mevcutZaman.toLocalTime().equals(secilenSaat)
                        || Math.abs(Duration.between(mevcutZaman, adayZaman).toMinutes()) < 30) {
                    return true;
                }
            } catch (DateTimeParseException ignored) {
                if (mevcutTarihSaat.equalsIgnoreCase(tarihMetni)) return true;
            }
        }
        return false;
    }

    public boolean randevuSaatiUygunMu(String doktorAdi, LocalDateTime zaman) {
        for (Randevu mevcut : randevular) {
            if (!mevcut.getDoktorAdi().equalsIgnoreCase(doktorAdi == null ? "" : doktorAdi.trim())
                    || "İptal Edildi".equalsIgnoreCase(mevcut.getDurum())) continue;
            try {
                LocalDateTime mevcutZaman = LocalDateTime.parse(mevcut.getTarihSaat(), TARIH_SAAT_FORMATI);
                if (Math.abs(Duration.between(mevcutZaman, zaman).toMinutes()) < 30) return false;
            } catch (DateTimeParseException ignored) {
            }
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
        if (ad.contains("deniz aksoy")) return "Ortopedi ve Travmatoloji";
        if (ad.contains("emre yıldız") || ad.contains("emre yildiz")) return "Çocuk Sağlığı ve Hastalıkları";
        if (ad.contains("selin arslan")) return "Nöroloji";
        if (ad.contains("burak demir")) return "Dahiliye";
        return null;
    }

    private String bolumVarsayilanDoktoru(String brans) {
        if (brans == null) return "Uzm. Dr. Kerem Kaya";
        return switch (brans) {
            case "Ortopedi ve Travmatoloji" -> "Uzm. Dr. Deniz Aksoy";
            case "Çocuk Sağlığı ve Hastalıkları" -> "Uzm. Dr. Emre Yıldız";
            case "Nöroloji" -> "Uzm. Dr. Selin Arslan";
            case "Dahiliye" -> "Uzm. Dr. Burak Demir";
            default -> "Uzm. Dr. Kerem Kaya";
        };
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