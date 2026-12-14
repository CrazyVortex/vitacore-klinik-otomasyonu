package servis;

import model.Doktor;
import model.DuyuruHaber;
import model.IletisimBilgisi;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KlinikServisi {
    private final List<Doktor> doktorlar = new ArrayList<>();
    private final List<DuyuruHaber> haberler = new ArrayList<>();
    private final List<IletisimBilgisi> mesajlar = VeriDeposu.veriGetir().getMesajlar();
    private final String[] klinikGorselleri = {"klinik_1.png", "klinik_2.png", "klinik_3.png"};

    public KlinikServisi() {
        varsayilanDoktorlariYukle();
        varsayilanHaberleriYukle();
        varsayilanMesajlariYukle();
    }

    private void varsayilanDoktorlariYukle() {
        // 1. Erkek
        doktorlar.add(new Doktor(
                "Kerem Kaya", "kerem.kaya", "1234",
                "Uzm. Dr.", "Kardiyoloji", "Poliklinik 101", true,
                "doktor_kerem.png",
                "İstanbul Üniversitesi Cerrahpaşa Tıp Fakültesi mezunu; kardiyoloji uzmanlığını tamamladı ve 10+ yıldır kalp sağlığı alanında çalışıyor.",
                "Dijital EKG İzleme Prototipi, Yapay Kalp & Dolaşım Destek Semineri ve Erken Tansiyon Tarama Projesi.",
                "Koroner arter hastalıkları, kalp ritim bozuklukları, kalp yetmezliği ve koruyucu kardiyoloji."
        ));
        // 2. Kız
        doktorlar.add(new Doktor(
                "Deniz Aksoy", "deniz.aksoy", "1234",
                "Uzm. Dr.", "Ortopedi ve Travmatoloji", "Poliklinik 302", true,
                "doktor_deniz.jpg",
                "Hacettepe Üniversitesi Tıp Fakültesi mezunu; ortopedi ve travmatoloji alanında eklem sağlığı, spor yaralanmaları ve rehabilitasyon üzerine çalışıyor.",
                "Eklem Hareket Analizi Protokolü, Duruş & Omurga Sağlığı Atölyesi ve Ameliyat Sonrası Hızlı Mobilizasyon Programı.",
                "Eklem ağrıları, menisküs ve bağ yaralanmaları, omurga/duruş bozuklukları ve ortopedik rehabilitasyon."
        ));
        // 3. Erkek
        doktorlar.add(new Doktor(
                "Emre Yıldız", "emre.yildiz", "1234",
                "Uzm. Dr.", "Çocuk Sağlığı ve Hastalıkları", "Poliklinik 201", false,
                "doktor_emre.jpg",
                "Pediatri alanında 8 yılı aşkın deneyimi; çocukluk çağı enfeksiyonları, alerjik hastalıklar ve büyüme-gelişme izlemi uzmanı.",
                "Çocukluk Dönemi Aşı Takibi Rehberi, Pediatrik Beslenme İzlem Sistemi ve Alerji Farkındalık Çalışması.",
                "Çocuk enfeksiyonları, atopik/alerjik reaksiyonlar, gelişim takibi ve koruyucu çocuk sağlığı."
        ));
        // 4. Kız (Yeni Bölüm: Nöroloji)
        doktorlar.add(new Doktor(
                "Selin Arslan", "selin.arslan", "1234",
                "Uzm. Dr.", "Nöroloji", "Poliklinik 401", true,
                "doktor_selin.jpg",
                "Ankara Üniversitesi Tıp Fakültesi mezunu; nöroloji uzmanlığını tamamladı ve baş ağrıları, uyku ve sinir sistemi sağlığı üzerine çalışıyor.",
                "Migren & Baş Ağrısı Günlüğü Protokolü, Uyku Hijyeni Danışmanlığı ve Nörolojik Muayene Rehberi.",
                "Migren ve gerilim tipi baş ağrıları, periferik sinir yakınmaları, uyku bozuklukları ve koruyucu nörolojik takip."
        ));
        // 5. Erkek (Yeni Bölüm: Dahiliye)
        doktorlar.add(new Doktor(
                "Burak Demir", "burak.demir", "1234",
                "Uzm. Dr.", "Dahiliye", "Poliklinik 105", true,
                "doktor_burak.jpg",
                "Marmara Üniversitesi Tıp Fakültesi mezunu; iç hastalıkları uzmanlığı ile metabolik sağlık, check-up ve kronik izlem alanında görev yapıyor.",
                "Metabolik Risk Tarama Programı, Kan & Vitamin Değerleri İzlem Kartı ve Koruyucu Check-Up Rehberi.",
                "Hipertansiyon, diyabet ve insülin direnci takibi, tiroit/vitamin eksiklikleri ve genel dahili değerlendirme."
        ));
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
