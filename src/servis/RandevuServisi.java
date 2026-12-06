package servis;

import model.Randevu;

import java.util.ArrayList;
import java.util.List;

public class RandevuServisi {
    private final List<Randevu> randevular = new ArrayList<>();
    private int sayac = 101;

    public RandevuServisi() {
        ornekRandevulariYukle();
    }

    private void ornekRandevulariYukle() {
        randevuEkle("24819203841", "Ayşe Karahan", 72, "0533 200 11 44", "Penisilin",
                "Kardiyoloji", "Uzm. Dr. Kerem Kaya", "06.12.2026 09:30", "Göğüs sıkışması ve tansiyon", "Onaylandı");
        randevuEkle("31928475610", "Miraç Özkan", 5, "0542 310 55 88", "Fıstık / Polen",
                "Çocuk Sağlığı ve Hastalıkları", "Uzm. Dr. Emre Yıldız", "06.12.2026 10:15", "Yüksek ateş ve öksürük", "Beklemede");
        randevuEkle("19283746502", "Hakan Tekin", 36, "0505 890 22 10", "Yok",
                "İç Hastalıkları (Dahiliye)", "Uzm. Dr. Bora Çelik", "06.12.2026 11:00", "Genel kontrol ve kan tahlili", "Onaylandı");
        randevuEkle("45678912301", "Zehra Aydın", 67, "0536 741 85 96", "Aspirin",
                "Ortopedi ve Travmatoloji", "Op. Dr. Deniz Aksoy", "06.12.2026 13:30", "Diz ağrısı ve eklem tutukluğu", "Beklemede");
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
        if (adSoyad == null || adSoyad.trim().length() < 2) {
            throw new IllegalArgumentException("Hasta Ad Soyad bilgisi en az 2 karakter olmalıdır.");
        }
        if (yas < 0 || yas > 125) {
            throw new IllegalArgumentException("Yaş değeri 0 ile 125 aralığında olmalıdır.");
        }
        if (tarihSaat == null || tarihSaat.trim().length() < 10) {
            throw new IllegalArgumentException("Lütfen geçerli bir randevu tarihi ve saati giriniz (Örn: 06.12.2026 14:00).");
        }
        if (sikayet == null || sikayet.trim().isEmpty()) {
            throw new IllegalArgumentException("Lütfen muayene şikayetini/notunu giriniz.");
        }

        String aciliyet = aciliyetHesapla(yas, sikayet);
        String alerjiTemiz = (alerji == null || alerji.trim().isEmpty()) ? "Yok" : alerji.trim();
        String telTemiz = (telefon == null || telefon.trim().isEmpty()) ? "Belirtilmedi" : telefon.trim();
        String no = "VC-" + (sayac++);

        Randevu yeni = new Randevu(no, tcTemiz, adSoyad.trim(), yas, telTemiz,
                alerjiTemiz, brans, doktorAdi, tarihSaat.trim(), sikayet.trim(), aciliyet, baslangicDurumu);
        randevular.add(0, yeni);
        return yeni;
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

    public boolean durumGuncelle(String randevuNo, String yeniDurum) {
        for (Randevu r : randevular) {
            if (r.getRandevuNo().equals(randevuNo)) {
                r.setDurum(yeniDurum);
                return true;
            }
        }
        return false;
    }

    public boolean randevuSil(String randevuNo) {
        for (int i = 0; i < randevular.size(); i++) {
            if (randevular.get(i).getRandevuNo().equals(randevuNo)) {
                randevular.remove(i);
                return true;
            }
        }
        return false;
    }

    public List<Randevu> getTumRandevular() {
        return randevular;
    }
}