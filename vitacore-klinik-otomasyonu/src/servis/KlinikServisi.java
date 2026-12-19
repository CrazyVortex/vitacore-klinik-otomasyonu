package servis;

import model.Doktor;
import model.DuyuruHaber;
import model.IletisimBilgisi;
import model.Kullanici;
import model.Randevu;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class KlinikServisi {
    private static final DateTimeFormatter TARIH_SAAT_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter TARIH_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final List<Doktor> doktorlar = new ArrayList<>();
    private final List<DuyuruHaber> haberler = new ArrayList<>();
    private final List<IletisimBilgisi> mesajlar = VeriDeposu.veriGetir().getMesajlar();
    private final String[] klinikGorselleri = {"klinik_1.png", "klinik_2.png", "klinik_3.png"};

    public static class DoktorPerformansOzeti {
        public final String doktorAdSoyad;
        public final String unvan;
        public final String brans;
        public final String poliklinik;
        public final boolean aktifMusait;
        public final int toplamHasta;
        public final int tamamlananRandevu;
        public final int iptalEdilenRandevu;
        public final int gelecekRandevu;
        public final int toplamRandevu;
        public final int[] haftalikDagilim;
        public final int[] aylikHaftaDagilim;
        public final double bransOrtalamaRandevu;
        public final Double degerlendirmeOrtalamasi;
        public final int degerlendirmeAdedi;

        public DoktorPerformansOzeti(
                String doktorAdSoyad,
                String unvan,
                String brans,
                String poliklinik,
                boolean aktifMusait,
                int toplamHasta,
                int tamamlananRandevu,
                int iptalEdilenRandevu,
                int gelecekRandevu,
                int toplamRandevu,
                int[] haftalikDagilim,
                int[] aylikHaftaDagilim,
                double bransOrtalamaRandevu,
                Double degerlendirmeOrtalamasi,
                int degerlendirmeAdedi
        ) {
            this.doktorAdSoyad = doktorAdSoyad;
            this.unvan = unvan;
            this.brans = brans;
            this.poliklinik = poliklinik;
            this.aktifMusait = aktifMusait;
            this.toplamHasta = toplamHasta;
            this.tamamlananRandevu = tamamlananRandevu;
            this.iptalEdilenRandevu = iptalEdilenRandevu;
            this.gelecekRandevu = gelecekRandevu;
            this.toplamRandevu = toplamRandevu;
            this.haftalikDagilim = haftalikDagilim;
            this.aylikHaftaDagilim = aylikHaftaDagilim;
            this.bransOrtalamaRandevu = bransOrtalamaRandevu;
            this.degerlendirmeOrtalamasi = degerlendirmeOrtalamasi;
            this.degerlendirmeAdedi = degerlendirmeAdedi;
        }
    }

    public static class BransYogunlukSatiri {
        public final String brans;
        public final String poliklinikler;
        public final int doktorSayisi;
        public final int aktifDoktorSayisi;
        public final int toplamRandevu;
        public final int tamamlananRandevu;
        public final int bekleyenRandevu;
        public final int iptalRandevu;

        public BransYogunlukSatiri(
                String brans,
                String poliklinikler,
                int doktorSayisi,
                int aktifDoktorSayisi,
                int toplamRandevu,
                int tamamlananRandevu,
                int bekleyenRandevu,
                int iptalRandevu
        ) {
            this.brans = brans;
            this.poliklinikler = poliklinikler;
            this.doktorSayisi = doktorSayisi;
            this.aktifDoktorSayisi = aktifDoktorSayisi;
            this.toplamRandevu = toplamRandevu;
            this.tamamlananRandevu = tamamlananRandevu;
            this.bekleyenRandevu = bekleyenRandevu;
            this.iptalRandevu = iptalRandevu;
        }
    }

    public KlinikServisi() {
        varsayilanDoktorlariYukle();
        kayitliDoktorlariSenkronizeEt();
        varsayilanHaberleriYukle();
        varsayilanMesajlariYukle();
    }

    public static boolean yoneticiYetkisiVarMi(Kullanici kullanici) {
        if (kullanici == null || kullanici.getRol() == null) return false;
        String rol = kullanici.getRol().trim();
        return rol.equalsIgnoreCase("Yönetici") || rol.equalsIgnoreCase("YONETICI");
    }

    private void yoneticiKontrol(Kullanici kullanici) {
        if (!yoneticiYetkisiVarMi(kullanici)) {
            throw new SecurityException("Bu işlem yalnızca Yönetici yetkisine sahip kullanıcılar tarafından yapılabilir.");
        }
    }

    private void varsayilanDoktorlariYukle() {
        doktorlar.add(new Doktor(
                "Kerem Kaya", "kerem.kaya", "1234",
                "Uzm. Dr.", "Kardiyoloji", "Poliklinik 101", true,
                "doktor_kerem.png",
                "İstanbul Üniversitesi Cerrahpaşa Tıp Fakültesi mezunu; kardiyoloji uzmanlığını tamamladı ve 10+ yıldır kalp sağlığı alanında çalışıyor.",
                "Dijital EKG İzleme Prototipi, Yapay Kalp & Dolaşım Destek Semineri ve Erken Tansiyon Tarama Projesi.",
                "Koroner arter hastalıkları, kalp ritim bozuklukları, kalp yetmezliği ve koruyucu kardiyoloji."
        ));
        doktorlar.add(new Doktor(
                "Deniz Aksoy", "deniz.aksoy", "1234",
                "Uzm. Dr.", "Ortopedi ve Travmatoloji", "Poliklinik 302", true,
                "doktor_deniz.jpg",
                "Hacettepe Üniversitesi Tıp Fakültesi mezunu; ortopedi ve travmatoloji alanında eklem sağlığı, spor yaralanmaları ve rehabilitasyon üzerine çalışıyor.",
                "Eklem Hareket Analizi Protokolü, Duruş & Omurga Sağlığı Atölyesi ve Ameliyat Sonrası Hızlı Mobilizasyon Programı.",
                "Eklem ağrıları, menisküs ve bağ yaralanmaları, omurga/duruş bozuklukları ve ortopedik rehabilitasyon."
        ));
        doktorlar.add(new Doktor(
                "Emre Yıldız", "emre.yildiz", "1234",
                "Uzm. Dr.", "Çocuk Sağlığı ve Hastalıkları", "Poliklinik 201", false,
                "doktor_emre.jpg",
                "Pediatri alanında 8 yılı aşkın deneyimi; çocukluk çağı enfeksiyonları, alerjik hastalıklar ve büyüme-gelişme izlemi uzmanı.",
                "Çocukluk Dönemi Aşı Takibi Rehberi, Pediatrik Beslenme İzlem Sistemi ve Alerji Farkındalık Çalışması.",
                "Çocuk enfeksiyonları, atopik/alerjik reaksiyonlar, gelişim takibi ve koruyucu çocuk sağlığı."
        ));
        doktorlar.add(new Doktor(
                "Selin Arslan", "selin.arslan", "1234",
                "Uzm. Dr.", "Nöroloji", "Poliklinik 401", true,
                "doktor_selin.jpg",
                "Ankara Üniversitesi Tıp Fakültesi mezunu; nöroloji uzmanlığını tamamladı ve baş ağrıları, uyku ve sinir sistemi sağlığı üzerine çalışıyor.",
                "Migren & Baş Ağrısı Günlüğü Protokolü, Uyku Hijyeni Danışmanlığı ve Nörolojik Muayene Rehberi.",
                "Migren ve gerilim tipi baş ağrıları, periferik sinir yakınmaları, uyku bozuklukları ve koruyucu nörolojik takip."
        ));
        doktorlar.add(new Doktor(
                "Burak Demir", "burak.demir", "1234",
                "Uzm. Dr.", "Dahiliye", "Poliklinik 105", true,
                "doktor_burak.jpg",
                "Marmara Üniversitesi Tıp Fakültesi mezunu; iç hastalıkları uzmanlığı ile metabolik sağlık, check-up ve kronik izlem alanında görev yapıyor.",
                "Metabolik Risk Tarama Programı, Kan & Vitamin Değerleri İzlem Kartı ve Koruyucu Check-Up Rehberi.",
                "Hipertansiyon, diyabet ve insülin direnci takibi, tiroit/vitamin eksiklikleri ve genel dahili değerlendirme."
        ));
    }

    private void kayitliDoktorlariSenkronizeEt() {
        List<Kullanici> kullanicilar = VeriDeposu.veriGetir().getKullanicilar();
        boolean degisti = false;

        for (Kullanici k : kullanicilar) {
            if (k instanceof Doktor d) {
                Doktor mevcut = doktorBulKullaniciAdiVeyaAd(d.getKullaniciAdi(), d.getAdSoyad());
                if (mevcut == null) {
                    doktorlar.add(d);
                } else {
                    int idx = doktorlar.indexOf(mevcut);
                    doktorlar.set(idx, d);
                }
            }
        }

        for (Doktor d : doktorlar) {
            if (!kullanicilar.contains(d)) {
                kullanicilar.add(d);
                degisti = true;
            }
        }

        if (degisti) {
            VeriDeposu.kaydet();
        }
    }

    private Doktor doktorBulKullaniciAdiVeyaAd(String kullaniciAdi, String adSoyad) {
        for (Doktor d : doktorlar) {
            if (kullaniciAdi != null && d.getKullaniciAdi().equalsIgnoreCase(kullaniciAdi.trim())) {
                return d;
            }
            if (adSoyad != null && d.getAdSoyad().equalsIgnoreCase(adSoyad.trim())) {
                return d;
            }
        }
        return null;
    }

    public Doktor doktorEkle(
            Kullanici islemYapan,
            String adSoyad,
            String kullaniciAdi,
            String sifre,
            String unvan,
            String brans,
            String poliklinik,
            boolean musaitMi,
            String gorselDosyasi,
            String gecmisVeEgitim,
            String yetkinlikVeProjeler,
            String tedaviVeGelisimeler
    ) {
        yoneticiKontrol(islemYapan);
        if (kullaniciAdi == null || kullaniciAdi.trim().isEmpty()) {
            throw new IllegalArgumentException("Kullanıcı adı boş bırakılamaz.");
        }
        String temizKadi = kullaniciAdi.trim();
        for (Kullanici k : VeriDeposu.veriGetir().getKullanicilar()) {
            if (k.getKullaniciAdi().equalsIgnoreCase(temizKadi)) {
                throw new IllegalArgumentException("Bu kullanıcı adı zaten sistemde kayıtlı: " + temizKadi);
            }
        }

        String temizSifre = (sifre == null || sifre.trim().isEmpty()) ? "1234" : sifre.trim();
        Doktor yeniDoktor = new Doktor(
                adSoyad,
                temizKadi,
                temizSifre,
                (unvan == null || unvan.trim().isEmpty()) ? "Uzm. Dr." : unvan.trim(),
                (brans == null || brans.trim().isEmpty()) ? "Dahiliye" : brans.trim(),
                (poliklinik == null || poliklinik.trim().isEmpty()) ? "Poliklinik 101" : poliklinik.trim(),
                musaitMi,
                (gorselDosyasi == null || gorselDosyasi.trim().isEmpty()) ? "doktor_kerem.png" : gorselDosyasi.trim(),
                (gecmisVeEgitim == null || gecmisVeEgitim.trim().isEmpty()) ? "Klinik uzmanlık ve eğitim bilgileri güncelleniyor." : gecmisVeEgitim.trim(),
                (yetkinlikVeProjeler == null || yetkinlikVeProjeler.trim().isEmpty()) ? "Klinik takip ve hasta bilgilendirme çalışmaları." : yetkinlikVeProjeler.trim(),
                (tedaviVeGelisimeler == null || tedaviVeGelisimeler.trim().isEmpty()) ? "Branş içi muayene, tanı ve tedavi izlemi." : tedaviVeGelisimeler.trim()
        );

        doktorlar.add(yeniDoktor);
        VeriDeposu.veriGetir().getKullanicilar().add(yeniDoktor);
        VeriDeposu.kaydet();
        return yeniDoktor;
    }

    public void doktorGuncelle(
            Kullanici islemYapan,
            Doktor hedefDoktor,
            String adSoyad,
            String yeniSifreOpsiyonel,
            String unvan,
            String brans,
            String poliklinik,
            boolean musaitMi,
            String gorselDosyasi,
            String gecmisVeEgitim,
            String yetkinlikVeProjeler,
            String tedaviVeGelisimeler
    ) {
        yoneticiKontrol(islemYapan);
        if (hedefDoktor == null) {
            throw new IllegalArgumentException("Güncellenecek doktor bulunamadı.");
        }

        Doktor guncel = new Doktor(
                adSoyad,
                hedefDoktor.getKullaniciAdi(),
                (yeniSifreOpsiyonel != null && !yeniSifreOpsiyonel.trim().isEmpty()) ? yeniSifreOpsiyonel.trim() : "1234",
                (unvan == null || unvan.trim().isEmpty()) ? hedefDoktor.getUnvan() : unvan.trim(),
                (brans == null || brans.trim().isEmpty()) ? hedefDoktor.getBrans() : brans.trim(),
                (poliklinik == null || poliklinik.trim().isEmpty()) ? hedefDoktor.getPoliklinik() : poliklinik.trim(),
                musaitMi,
                (gorselDosyasi == null || gorselDosyasi.trim().isEmpty()) ? hedefDoktor.getGorselDosyasi() : gorselDosyasi.trim(),
                (gecmisVeEgitim == null || gecmisVeEgitim.trim().isEmpty()) ? hedefDoktor.getGecmisVeEgitim() : gecmisVeEgitim.trim(),
                (yetkinlikVeProjeler == null || yetkinlikVeProjeler.trim().isEmpty()) ? hedefDoktor.getYetkinlikVeProjeler() : yetkinlikVeProjeler.trim(),
                (tedaviVeGelisimeler == null || tedaviVeGelisimeler.trim().isEmpty()) ? hedefDoktor.getTedaviVeGelisimeler() : tedaviVeGelisimeler.trim()
        );

        int listeIdx = doktorlar.indexOf(hedefDoktor);
        if (listeIdx >= 0) {
            doktorlar.set(listeIdx, guncel);
        }

        List<Kullanici> kullanicilar = VeriDeposu.veriGetir().getKullanicilar();
        int kIdx = kullanicilar.indexOf(hedefDoktor);
        if (kIdx >= 0) {
            kullanicilar.set(kIdx, guncel);
        } else {
            kullanicilar.add(guncel);
        }

        VeriDeposu.kaydet();
    }

    public void doktorDurumDegistir(Kullanici islemYapan, Doktor doktor, boolean musaitMi) {
        yoneticiKontrol(islemYapan);
        if (doktor == null) return;
        doktor.setMusaitMi(musaitMi);
        VeriDeposu.kaydet();
    }

    public void doktorSil(Kullanici islemYapan, Doktor doktor) {
        yoneticiKontrol(islemYapan);
        if (doktor == null) return;
        doktorlar.remove(doktor);
        VeriDeposu.veriGetir().getKullanicilar().remove(doktor);
        VeriDeposu.kaydet();
    }

    public DoktorPerformansOzeti doktorPerformansiHesapla(Kullanici islemYapan, Doktor doktor) {
        yoneticiKontrol(islemYapan);
        if (doktor == null) {
            throw new IllegalArgumentException("Performansı hesaplanacak doktor seçilmelidir.");
        }

        List<Randevu> tumRandevular = VeriDeposu.veriGetir().getRandevular();
        Set<String> tekilHastalar = new LinkedHashSet<>();
        int tamamlanan = 0;
        int iptal = 0;
        int gelecek = 0;
        int toplam = 0;
        int[] haftalik = new int[7];
        int[] aylikHaftalar = new int[4];

        String docAd = doktor.getAdSoyad().trim().toLowerCase(Locale.ROOT);
        String docUnvanAd = (doktor.getUnvan() + " " + doktor.getAdSoyad()).trim().toLowerCase(Locale.ROOT);

        for (Randevu r : tumRandevular) {
            String rDoc = r.getDoktorAdi() == null ? "" : r.getDoktorAdi().trim().toLowerCase(Locale.ROOT);
            if (!rDoc.equals(docAd) && !rDoc.equals(docUnvanAd)) {
                continue;
            }
            toplam++;
            String hastaAnahtar = (r.getTcKimlik() != null && !r.getTcKimlik().isBlank())
                    ? r.getTcKimlik().trim()
                    : (r.getHastaAdSoyad() == null ? "" : r.getHastaAdSoyad().trim().toLowerCase(Locale.ROOT));
            if (!hastaAnahtar.isEmpty()) {
                tekilHastalar.add(hastaAnahtar);
            }

            String durum = r.getDurum() == null ? "" : r.getDurum().trim().toLowerCase(Locale.ROOT);
            if (durum.contains("tamam")) {
                tamamlanan++;
            } else if (durum.contains("iptal")) {
                iptal++;
            } else {
                gelecek++;
            }

            LocalDate tarih = tarihCoz(r.getTarihSaat());
            if (tarih != null) {
                int gunIndex = tarih.getDayOfWeek().getValue() - 1;
                haftalik[Math.max(0, Math.min(6, gunIndex))]++;

                int gunNo = tarih.getDayOfMonth();
                int haftaIdx = Math.min(3, Math.max(0, (gunNo - 1) / 7));
                aylikHaftalar[haftaIdx]++;
            }
        }

        int bransToplamRandevu = 0;
        int bransDoktorSayisi = 0;
        for (Doktor d : doktorlar) {
            if (d.getBrans().equalsIgnoreCase(doktor.getBrans())) {
                bransDoktorSayisi++;
                String dAd = d.getAdSoyad().trim().toLowerCase(Locale.ROOT);
                String dUnvanAd = (d.getUnvan() + " " + d.getAdSoyad()).trim().toLowerCase(Locale.ROOT);
                for (Randevu r : tumRandevular) {
                    String rDoc = r.getDoktorAdi() == null ? "" : r.getDoktorAdi().trim().toLowerCase(Locale.ROOT);
                    if (rDoc.equals(dAd) || rDoc.equals(dUnvanAd)) {
                        bransToplamRandevu++;
                    }
                }
            }
        }
        double bransOrtalama = bransDoktorSayisi == 0 ? 0.0 : (double) bransToplamRandevu / bransDoktorSayisi;

        Double degerlendirmeOrt = null;
        int degerlendirmeAdedi = 0;

        return new DoktorPerformansOzeti(
                doktor.getAdSoyad(),
                doktor.getUnvan(),
                doktor.getBrans(),
                doktor.getPoliklinik(),
                doktor.isMusaitMi(),
                tekilHastalar.size(),
                tamamlanan,
                iptal,
                gelecek,
                toplam,
                haftalik,
                aylikHaftalar,
                bransOrtalama,
                degerlendirmeOrt,
                degerlendirmeAdedi
        );
    }

    public List<BransYogunlukSatiri> bransYogunluguHesapla(
            Kullanici islemYapan,
            String periyot,
            LocalDate baslangicTarihi,
            LocalDate bitisTarihi
    ) {
        yoneticiKontrol(islemYapan);
        Map<String, List<Doktor>> bransDoktorlari = new LinkedHashMap<>();
        for (Doktor d : doktorlar) {
            bransDoktorlari.computeIfAbsent(d.getBrans(), k -> new ArrayList<>()).add(d);
        }

        List<Randevu> randevular = VeriDeposu.veriGetir().getRandevular();
        LocalDate bugun = LocalDate.now();
        LocalDate etkiliBaslangic = baslangicTarihi;
        LocalDate etkiliBitis = bitisTarihi;

        if (etkiliBaslangic == null && etkiliBitis == null) {
            String p = periyot == null ? "Haftalık" : periyot.trim();
            if ("Günlük".equalsIgnoreCase(p)) {
                etkiliBaslangic = bugun;
                etkiliBitis = bugun;
            } else if ("Aylık".equalsIgnoreCase(p)) {
                etkiliBaslangic = bugun.withDayOfMonth(1);
                etkiliBitis = bugun.withDayOfMonth(bugun.lengthOfMonth());
            } else {
                etkiliBaslangic = bugun.minusDays(6);
                etkiliBitis = bugun;
            }
        }

        List<BransYogunlukSatiri> sonuc = new ArrayList<>();
        for (Map.Entry<String, List<Doktor>> entry : bransDoktorlari.entrySet()) {
            String brans = entry.getKey();
            List<Doktor> dList = entry.getValue();

            int aktifDoc = 0;
            Set<String> polSet = new LinkedHashSet<>();
            for (Doktor d : dList) {
                if (d.isMusaitMi()) aktifDoc++;
                if (d.getPoliklinik() != null && !d.getPoliklinik().isBlank()) {
                    polSet.add(d.getPoliklinik().trim());
                }
            }

            int toplam = 0;
            int tamamlanan = 0;
            int bekleyen = 0;
            int iptal = 0;

            for (Randevu r : randevular) {
                String rBrans = r.getBrans() == null ? "" : r.getBrans().trim();
                if (!rBrans.equalsIgnoreCase(brans)) continue;

                LocalDate rTarih = tarihCoz(r.getTarihSaat());
                if (rTarih != null) {
                    if (etkiliBaslangic != null && rTarih.isBefore(etkiliBaslangic)) continue;
                    if (etkiliBitis != null && rTarih.isAfter(etkiliBitis)) continue;
                }

                toplam++;
                String durum = r.getDurum() == null ? "" : r.getDurum().trim().toLowerCase(Locale.ROOT);
                if (durum.contains("tamam")) {
                    tamamlanan++;
                } else if (durum.contains("iptal")) {
                    iptal++;
                } else {
                    bekleyen++;
                }
            }

            String polMetin = polSet.isEmpty() ? "-" : String.join(", ", polSet);
            sonuc.add(new BransYogunlukSatiri(
                    brans,
                    polMetin,
                    dList.size(),
                    aktifDoc,
                    toplam,
                    tamamlanan,
                    bekleyen,
                    iptal
            ));
        }

        sonuc.sort((a, b) -> Integer.compare(b.toplamRandevu, a.toplamRandevu));
        return sonuc;
    }

    private LocalDate tarihCoz(String hamTarih) {
        if (hamTarih == null || hamTarih.isBlank()) return null;
        String s = hamTarih.trim();
        try {
            return LocalDateTime.parse(s, TARIH_SAAT_FMT).toLocalDate();
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDate.parse(s, TARIH_FMT);
        } catch (DateTimeParseException ignored) {
        }
        if (s.length() >= 10) {
            try {
                return LocalDate.parse(s.substring(0, 10), TARIH_FMT);
            } catch (DateTimeParseException ignored) {
            }
            try {
                return LocalDate.parse(s.substring(0, 10));
            } catch (DateTimeParseException ignored) {
            }
        }
        return null;
    }

    private void varsayilanHaberleriYukle() {
        haberler.add(new DuyuruHaber(
                "Yeni Nesil Yapay Kalp Desteği ve Kardiyolojik Gelişmeler",
                "Tıp & Teknoloji",
                "05.12.2026",
                "haber_kalp.jpg",
                "İleri evre kalp yetmezliği vakalarında mekanik dolaşım destek sistemleri ve uzaktan telemetri takibi gündemde. Detay ve görsel için tıklayın.",
                "Yeni nesil yapay kalp destek cihazları ve sensörlü izlem sistemleri, dolaşım yükünü azaltarak hastaların günlük yaşam kalitesini artırmayı hedefler. "
                        + "Kardiyoloji ekiplerimiz, cihaz parametrelerinin düzenli kontrolü ve erken uyarı takibiyle komplikasyon riskini düşürmeye odaklanır.",
                "Avantajlar: Yaşam kalitesinde artış, düzenli veri takibi ve hastaneye acil yatışların azalması. "
                        + "Dezavantajlar: Yüksek maliyet, düzenli pil/cihaz bakımı gereksinimi ve enfeksiyon/pıhtı riskine karşı sıkı takip zorunluluğu.",
                "American Heart Association — Devices and Surgical Procedures to Treat Heart Failure",
                "https://www.heart.org/en/health-topics/heart-failure/treatment-options-for-heart-failure/devices-and-surgical-procedures-to-treat-heart-failure",
                "17.06.2025"
        ));
        haberler.add(new DuyuruHaber(
                "Yeni Hedefe Yönelik İlaç Tedavisi: Etki ve Olası Yan Etkiler",
                "İlaç & Sağlık Haberi",
                "03.12.2026",
                "haber_ilac.png",
                "Yeni nesil seçici ilaç moleküllerinin sağladığı klinik faydalar ve olası yan etki profilleri incelendi. Detaylı açıklama için tıklayın.",
                "Hedefe yönelik moleküller, sağlıklı dokulara verilen zararı sınırlayarak doğrudan hastalıklı mekanizmayı hedef alır. "
                        + "Tedavi sürecinde düzenli kan/biyokimya kontrolleri ve hekim doz ayarlaması büyük önem taşır.",
                "Avantajlar: Daha seçici etki mekanizması ve klasik tedavilere kıyasla daha hedefli klinik yanıt. "
                        + "Dezavantajlar: Kişiye göre değişen yan etkiler (bulantı, halsizlik, karaciğer/kan değerlerinde dalgalanma) ve düzenli laboratuvar takibi ihtiyacı.",
                "National Cancer Institute — Targeted Therapy for Cancer",
                "https://www.cancer.gov/about-cancer/treatment/types/targeted-therapies",
                "31.05.2022"
        ));
        haberler.add(new DuyuruHaber(
                "VitaCore'da Yeni Kardiyo-Metabolik Bölüm ve Sosyal Yardım Desteği",
                "Klinik Duyuru",
                "01.12.2026",
                "haber_klinik.png",
                "Kliniğimizde yeni muayene & tahlil birimi açıldı; ihtiyaç sahibi hastalar için tarama desteği başlatıldı. Detaylar için tıklayın.",
                "Kalp, damar ve metabolik sağlığı birlikte değerlendiren yeni birimimiz hasta kabulüne başladı. "
                        + "Ayrıca sosyal destek kriterlerini karşılayan başvurularda temel check-up ve tahlil danışmanlığı sağlanmaktadır.",
                "Avantajlar: Tek merkezde çok yönlü değerlendirme, hızlı tahlil yönlendirmesi ve sosyal tarama desteği. "
                        + "Dezavantajlar: Randevu yoğunluğu dönemlerinde sıra bekleme süresi oluşabilmesi ve ön kayıt belgelerinin eksiksiz gerekmesi.",
                "VitaCore demo duyurusu (kurum içi içerik)", null, "Belirtilmedi"
        ));
    }

    private void varsayilanMesajlariYukle() {
        if (!mesajlar.isEmpty()) return;
        String simdi = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        mesajlar.add(new IletisimBilgisi(
                "Sistem", "Hasta Danışma", "Hoş Geldiniz",
                "VitaCore danışma hattı aktiftir; randevu, tahlil ve poliklinik sorularınızı iletebilirsiniz.", simdi
        ));
        VeriDeposu.kaydet();
    }

    public List<Doktor> getDoktorlar() {
        return doktorlar;
    }

    public List<Doktor> doktorFiltrele(String arama, String brans) {
        String q = arama == null ? "" : arama.trim().toLowerCase(Locale.ROOT);
        List<Doktor> sonuc = new ArrayList<>();
        for (Doktor d : doktorlar) {
            boolean bransUygun = brans == null || brans.equals("Tümü") || d.getBrans().equalsIgnoreCase(brans);
            boolean aramaUygun = q.isEmpty()
                    || d.getAdSoyad().toLowerCase(Locale.ROOT).contains(q)
                    || d.getBrans().toLowerCase(Locale.ROOT).contains(q)
                    || d.getPoliklinik().toLowerCase(Locale.ROOT).contains(q);
            if (bransUygun && aramaUygun) {
                sonuc.add(d);
            }
        }
        return sonuc;
    }

    public List<DuyuruHaber> getHaberler() {
        return haberler;
    }

    public List<DuyuruHaber> haberFiltrele(String kategori, String arama) {
        String q = arama == null ? "" : arama.trim().toLowerCase(Locale.ROOT);
        List<DuyuruHaber> sonuc = new ArrayList<>();
        for (DuyuruHaber h : haberler) {
            boolean katUygun = kategori == null || kategori.equals("Tümü") || h.getKategori().equalsIgnoreCase(kategori);
            boolean aramaUygun = q.isEmpty()
                    || h.getBaslik().toLowerCase(Locale.ROOT).contains(q)
                    || h.getOzet().toLowerCase(Locale.ROOT).contains(q)
                    || h.getDetay().toLowerCase(Locale.ROOT).contains(q);
            if (katUygun && aramaUygun) {
                sonuc.add(h);
            }
        }
        return sonuc;
    }

    public String[] getKlinikGorselleri() {
        return klinikGorselleri;
    }

    public void mesajKaydet(String gonderen, String kanal, String konu, String mesaj) {
        if (mesaj == null || mesaj.trim().isEmpty()) {
            throw new IllegalArgumentException("Lütfen göndermek istediğiniz mesajı yazınız.");
        }
        String zaman = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        mesajlar.add(new IletisimBilgisi(
                gonderen == null || gonderen.isBlank() ? "Misafir" : gonderen.trim(),
                kanal,
                konu == null || konu.isBlank() ? "Genel Bilgi" : konu.trim(),
                mesaj.trim(),
                zaman
        ));
        VeriDeposu.kaydet();
    }

    public List<IletisimBilgisi> getMesajlar() {
        return mesajlar;
    }
}
