package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.TemaYoneticisi;
import model.Kullanici;
import servis.RandevuServisi;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class RaporPaneli extends JPanel {
    private static final String TUM_HASTALAR = "Tüm Hastalar";
    private static final String TUM_GUNLER = "Tüm Günler";

    private static final String HASTA_1_AD = "Selin Demir";
    private static final String HASTA_2_AD = "Mert Arslan";

    // Gri tonu kesinlikle kullanılmıyor; canlı vurgu renkleri
    private static final Color RENK_MAVI_AZ = new Color(14, 165, 233);
    private static final Color RENK_YESIL_NORMAL = new Color(16, 185, 129);
    private static final Color RENK_KIRMIZI_FAZLA = new Color(239, 68, 68);
    private static final Color RENK_GUNCEL_ILAC = new Color(16, 185, 129);
    private static final Color RENK_ESKI_ILAC = new Color(139, 92, 246);
    private static final Color RENK_TURUNCU = new Color(245, 158, 11);

    private record TahlilOlcumu(
            String ad,
            double deger,
            double min,
            double max,
            String birim,
            String oneri
    ) { }

    private record GunlukTahlilKaydi(
            String hastaAdi,
            String tarih,
            String klinikNot,
            List<TahlilOlcumu> olcumler
    ) { }

    private record IlacKaydi(
            String ad,
            boolean guncelMi,
            String yazilmaTarihi,
            String kullanimSureci,
            String alinmaZamani,
            int kalanAdet,
            String neIseYarar,
            String uyariNotu
    ) { }

    private final Kullanici aktifKullanici;
    private final boolean yonetici;
    private final RandevuServisi randevuServisi;

    private final Map<String, List<GunlukTahlilKaydi>> hastaTahlilleri = new LinkedHashMap<>();
    private final Map<String, List<IlacKaydi>> hastaIlaclari = new LinkedHashMap<>();

    private final JLabel lblBaslik = new JLabel("Sağlık ve İlaç Takip Paneli");
    private final JLabel lblAltBilgi = new JLabel();
    private final JLabel lblHastaEtiket = new JLabel("Hasta:");
    private final JLabel lblGunEtiket = new JLabel("Tahlil Günü:");
    private final JComboBox<String> cmbHasta = new JComboBox<>();
    private final JComboBox<String> cmbGun = new JComboBox<>();
    private final ButonTasarimi btnSifirla = new ButonTasarimi("Filtreyi Sıfırla", TemaYoneticisi.anaVurgu());

    private final KartPanelTasarimi tahlilKart = new KartPanelTasarimi(new BorderLayout(8, 8));
    private final JLabel lblTahlilBaslik = new JLabel("Kan Tahlilleri & Grafik");
    private final JLabel lblTahlilKarsilastirma = new JLabel();
    private final JPanel tahlilGrafikListesi = new JPanel();
    private final JPanel renkVeOneriPanel = new JPanel(new BorderLayout(6, 6));
    private final JLabel lblRenkAciklama = new JLabel();
    private final JLabel lblOneriKutusu = new JLabel();
    private final KartPanelTasarimi oneriKart = new KartPanelTasarimi(new BorderLayout(6, 4));

    private final KartPanelTasarimi guncelIlacKart = new KartPanelTasarimi(new BorderLayout(6, 6));
    private final JLabel lblGuncelIlacBaslik = new JLabel("Şu An Kullandığım İlaçlar");
    private final JPanel guncelIlacListePanel = new JPanel();

    private final KartPanelTasarimi eskiIlacKart = new KartPanelTasarimi(new BorderLayout(6, 6));
    private final JLabel lblEskiIlacBaslik = new JLabel("Eski İlaçlarım");
    private final JPanel eskiIlacListePanel = new JPanel();

    private final ButonTasarimi btnIlaclarimiGor =
            new ButonTasarimi("İlaçlarımı Gör", TemaYoneticisi.morVurgu());

    private boolean filtreGuncelleniyor = false;
    private IlacKaydi seciliIlac = null;
    private final List<JPanel> ilacKutuListesi = new ArrayList<>();
    private final List<JLabel> tahlilEtiketListesi = new ArrayList<>();

    public RaporPaneli(RandevuServisi randevuServisi) {
        this(null, randevuServisi);
    }

    public RaporPaneli(Kullanici aktifKullanici, RandevuServisi randevuServisi) {
        this.aktifKullanici = aktifKullanici;
        this.randevuServisi = randevuServisi;
        this.yonetici = yoneticiMi(aktifKullanici);

        verileriHazirla();

        setLayout(new BorderLayout(10, 10));
        setOpaque(false);

        add(ustFiltrePaneliOlustur(), BorderLayout.NORTH);

        JPanel anaKapsayici = new JPanel();
        anaKapsayici.setLayout(new BoxLayout(anaKapsayici, BoxLayout.Y_AXIS));
        anaKapsayici.setOpaque(false);
        anaKapsayici.add(tahlilBolumuOlustur());
        anaKapsayici.add(Box.createVerticalStrut(10));
        anaKapsayici.add(ilacBolumuOlustur());

        JScrollPane sayfaKaydirma = new JScrollPane(anaKapsayici);
        sayfaKaydirma.setOpaque(false);
        sayfaKaydirma.getViewport().setOpaque(false);
        sayfaKaydirma.setBorder(null);
        sayfaKaydirma.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sayfaKaydirma.getVerticalScrollBar().setUnitIncrement(18);

        add(sayfaKaydirma, BorderLayout.CENTER);

        filtreSecenekleriniDoldur();
        verileriEkranaYansit();
        temaUygula();
    }

    public void panelYenile() {
        filtreSecenekleriniDoldur();
        verileriEkranaYansit();
        temaUygula();
    }

    private static boolean yoneticiMi(Kullanici k) {
        if (k == null || k.getRol() == null) return false;
        String r = k.getRol().trim();
        return r.equalsIgnoreCase("Yönetici") || r.equalsIgnoreCase("YONETICI");
    }

    private void verileriHazirla() {
        hastaTahlilleri.clear();
        hastaIlaclari.clear();

        // Hasta 1: Selin Demir (24 Yaş • Kadın • Öncelikli / Aciliyetli Takip) — 2 tahlil günü (15.11.2026 -> 28.11.2026)
        List<GunlukTahlilKaydi> selinTahlilleri = List.of(
                new GunlukTahlilKaydi(HASTA_1_AD, "28.11.2026",
                        "Selin Demir (24 yaş, Kadın) — 15.11.2026 sonrası iki haftalık kontrol / Dahiliye & Check-up.",
                        List.of(
                                new TahlilOlcumu("Hemoglobin (HGB)", 11.7, 12.0, 16.0, "g/dL",
                                        "Hemoglobin Demir Glukonat desteğiyle belirgin yükseldi; normal sınıra yaklaştı ancak hâlâ AZ."),
                                new TahlilOlcumu("Açlık Kan Şekeri", 90.0, 70.0, 100.0, "mg/dL",
                                        "Açlık kan şekeri NORMAL aralıkta. Tahlillere 8-10 saat aç geliniz."),
                                new TahlilOlcumu("LDL Kolesterol", 141.0, 0.0, 130.0, "mg/dL",
                                        "LDL kolesterol önceki yüksek değerine göre belirgin düştü; yağlı ve şekerli besinleri sınırlamaya devam ediniz."),
                                new TahlilOlcumu("Vitamin D", 21.6, 30.0, 100.0, "ng/mL",
                                        "Vitamin D Kolekalsiferol (D3) ile belirgin arttı; hâlâ AZ ama eksiklik derecesi azaldı."),
                                new TahlilOlcumu("Trigiserit", 112.0, 0.0, 150.0, "mg/dL",
                                        "Trigiserit NORMAL aralıkta; önceki tahlile göre daha düşük seyrediyor.")
                        )),
                new GunlukTahlilKaydi(HASTA_1_AD, "15.11.2026",
                        "Selin Demir — İlk Kasım tahlili (28.11.2026 ile karşılaştırma için).",
                        List.of(
                                new TahlilOlcumu("Hemoglobin (HGB)", 11.0, 12.0, 16.0, "g/dL",
                                        "Hemoglobin AZ; öncelikli kontrol kapsamında takip edilmelidir."),
                                new TahlilOlcumu("Açlık Kan Şekeri", 96.0, 70.0, 100.0, "mg/dL",
                                        "Açlık kan şekeri NORMAL aralıkta; tahlil öncesi 8-10 saat açlık önerilir."),
                                new TahlilOlcumu("LDL Kolesterol", 156.0, 0.0, 130.0, "mg/dL",
                                        "LDL kolesterol FAZLA; beslenme düzenine dikkat edilmelidir."),
                                new TahlilOlcumu("Vitamin D", 16.2, 30.0, 100.0, "ng/mL",
                                        "Vitamin D AZ; hekim önerisiyle düzenli takviye planlanmalıdır."),
                                new TahlilOlcumu("Trigiserit", 128.0, 0.0, 150.0, "mg/dL",
                                        "Trigiserit NORMAL aralıkta.")
                        ))
        );

        // Şu andan eskiye doğru sıralı (Selin Demir)
        List<IlacKaydi> selinIlaclari = List.of(
                new IlacKaydi("Kolekalsiferol (D3 Damla)", true, "28.11.2026",
                        "3 Ay (Devam Ediyor)", "Sabah / Öğle ana öğün sonrası", 18,
                        "Vitamin D eksikliğini gidermeye ve kemik/bağışıklık sağlığını desteklemeye yardımcı olur.",
                        "Yoğurt, ayran veya yoğun kalsiyumlu süt ürünleriyle aynı anda tüketmeyiniz; emilim dengesi için araya en az 2 saat koyunuz."),
                new IlacKaydi("Demir Glukonat Tablet", true, "15.11.2026",
                        "2 Ay (Devam Ediyor)", "Aç karnına veya C vitamini ile", 24,
                        "Demir depolarını destekleyerek kansızlık ve halsizlik şikayetlerinin azalmasına yardımcı olur.",
                        "Çay, kahve ve süt ürünleriyle aynı anda almayınız; mide hassasiyeti olursa hekiminize danışınız."),
                new IlacKaydi("Magnezyum Sitrat", false, "10.10.2026",
                        "1 Ay (Tamamlandı)", "Akşam yatmadan 1 saat önce", 0,
                        "Kas gevşemesi ve uyku kalitesinin desteklenmesi amacıyla kullanılmıştır.",
                        "Kür süresi tamamlandığı için kullanım sonlandırılmıştır; yeni kullanım için hekim görüşü alınız."),
                new IlacKaydi("B12 Destek Kapsülü", false, "18.09.2026",
                        "6 Hafta (Tamamlandı)", "Kahvaltı sonrası", 0,
                        "Sinir sistemi ve enerji metabolizmasının desteklenmesi için reçete edilmiştir.",
                        "Önceki dönem kaydıdır; güncel tahlil değerlerinize göre hekiminizle değerlendirebilirsiniz.")
        );

        // Hasta 2: Mert Arslan (46 Yaş • Erkek • Rutin & Destek Takip) — 2 tahlil günü (12.11.2026 -> 24.11.2026)
        List<GunlukTahlilKaydi> mertTahlilleri = List.of(
                new GunlukTahlilKaydi(HASTA_2_AD, "24.11.2026",
                        "Mert Arslan (46 yaş, Erkek) — 12.11.2026 sonrası iki haftalık kontrol tahlili.",
                        List.of(
                                new TahlilOlcumu("Hemoglobin (HGB)", 14.9, 13.5, 17.5, "g/dL",
                                        "Hemoglobin NORMAL aralıkta; rutin kontrol değerleri dengeli."),
                                new TahlilOlcumu("Açlık Kan Şekeri", 88.0, 70.0, 100.0, "mg/dL",
                                        "Açlık kan şekeri NORMAL aralıkta. Kontrol tahlillerine 8-10 saat aç geliniz."),
                                new TahlilOlcumu("LDL Kolesterol", 115.0, 0.0, 130.0, "mg/dL",
                                        "LDL kolesterol önceki tahlile göre belirgin düştü ve NORMAL aralıkta."),
                                new TahlilOlcumu("Vitamin D", 32.8, 30.0, 100.0, "ng/mL",
                                        "Vitamin D önceki tahlildeki eksiklikten sonra belirgin yükselerek NORMAL sınıra çıktı."),
                                new TahlilOlcumu("Trigiserit", 136.0, 0.0, 150.0, "mg/dL",
                                        "Trigiserit Omega-3 desteğiyle önceki yüksek değerinden belirgin düşerek NORMAL aralığa indi.")
                        )),
                new GunlukTahlilKaydi(HASTA_2_AD, "12.11.2026",
                        "Mert Arslan — İlk Kasım tahlili (24.11.2026 ile karşılaştırma için).",
                        List.of(
                                new TahlilOlcumu("Hemoglobin (HGB)", 14.6, 13.5, 17.5, "g/dL",
                                        "Hemoglobin NORMAL aralıkta."),
                                new TahlilOlcumu("Açlık Kan Şekeri", 92.0, 70.0, 100.0, "mg/dL",
                                        "Açlık kan şekeri NORMAL aralıkta."),
                                new TahlilOlcumu("LDL Kolesterol", 124.0, 0.0, 130.0, "mg/dL",
                                        "LDL kolesterol NORMAL aralıkta."),
                                new TahlilOlcumu("Vitamin D", 27.4, 30.0, 100.0, "ng/mL",
                                        "Vitamin D AZ; hekim önerisiyle düzenli destek ve güneş dengesi önerilir."),
                                new TahlilOlcumu("Trigiserit", 154.0, 0.0, 150.0, "mg/dL",
                                        "Trigiserit sınırın üzerinde (FAZLA); yağlı gıdaların azaltılması ve takibi önerilir.")
                        ))
        );

        // Şu andan eskiye doğru sıralı (Mert Arslan)
        List<IlacKaydi> mertIlaclari = List.of(
                new IlacKaydi("Omega-3 Balık Yağı Kapsülü", true, "24.11.2026",
                        "3 Ay (Rutin Devam)", "Akşam ana öğün sonrası", 28,
                        "Kardiyovasküler sağlığın ve lipid dengesinin rutin desteklenmesine yardımcı olur.",
                        "Ana öğünle birlikte alınması emilimi destekler; düzenli hekim kontrolünde kullanınız."),
                new IlacKaydi("Multivitamin Kompleks", true, "12.11.2026",
                        "2 Ay (Rutin Devam)", "Kahvaltı sonrası", 22,
                        "Günlük mikro besin ihtiyacının rutin takviye olarak desteklenmesini sağlar.",
                        "Dengeli öğünlerle birlikte tüketiniz; çay/kahve ile hemen peş peşe almayınız."),
                new IlacKaydi("D Vitamini Damla (Önceki Kür)", false, "05.09.2026",
                        "6 Hafta (Tamamlandı)", "Öğle yemeği sonrası", 0,
                        "Önceki dönemde mevsimsel destek amacıyla kullanılmıştır.",
                        "Kür tamamlanmıştır; güncel değerlerinize göre hekiminizle değerlendirebilirsiniz.")
        );

        hastaTahlilleri.put(HASTA_1_AD, selinTahlilleri);
        hastaIlaclari.put(HASTA_1_AD, selinIlaclari);

        hastaTahlilleri.put(HASTA_2_AD, mertTahlilleri);
        hastaIlaclari.put(HASTA_2_AD, mertIlaclari);

        if (!yonetici && aktifKullanici != null && aktifKullanici.getAdSoyad() != null && !aktifKullanici.getAdSoyad().isBlank()) {
            String ad = aktifKullanici.getAdSoyad().trim();
            if (!hastaTahlilleri.containsKey(ad)) {
                hastaTahlilleri.put(ad, selinTahlilleri);
            }
            if (!hastaIlaclari.containsKey(ad)) {
                hastaIlaclari.put(ad, selinIlaclari);
            }
        }
    }

    private JPanel ustFiltrePaneliOlustur() {
        KartPanelTasarimi ustKart = new KartPanelTasarimi(new BorderLayout(8, 6));
        ustKart.setBorder(new EmptyBorder(12, 14, 12, 14));
        ustKart.setOzelKenarlikRengi(TemaYoneticisi.anaVurgu());

        JPanel baslikAlani = new JPanel(new BorderLayout(4, 2));
        baslikAlani.setOpaque(false);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblAltBilgi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        baslikAlani.add(lblBaslik, BorderLayout.NORTH);
        baslikAlani.add(lblAltBilgi, BorderLayout.CENTER);

        JPanel filtreSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filtreSatiri.setOpaque(false);

        cmbHasta.setPreferredSize(new Dimension(210, 32));
        cmbHasta.addActionListener(e -> {
            if (!filtreGuncelleniyor) {
                gunSecenekleriniDoldur();
                verileriEkranaYansit();
            }
        });

        cmbGun.setPreferredSize(new Dimension(165, 32));
        cmbGun.addActionListener(e -> {
            if (!filtreGuncelleniyor) {
                verileriEkranaYansit();
            }
        });

        btnSifirla.addActionListener(e -> {
            filtreGuncelleniyor = true;
            if (yonetici) {
                cmbHasta.setSelectedItem(TUM_HASTALAR);
            } else if (aktifKullanici != null && aktifKullanici.getAdSoyad() != null && !aktifKullanici.getAdSoyad().isBlank()) {
                cmbHasta.setSelectedItem(aktifKullanici.getAdSoyad().trim());
            }
            gunSecenekleriniDoldur();
            cmbGun.setSelectedItem(TUM_GUNLER);
            filtreGuncelleniyor = false;
            verileriEkranaYansit();
        });

        if (yonetici) {
            filtreSatiri.add(lblHastaEtiket);
            filtreSatiri.add(cmbHasta);
        }
        filtreSatiri.add(lblGunEtiket);
        filtreSatiri.add(cmbGun);
        filtreSatiri.add(btnSifirla);

        ustKart.add(baslikAlani, BorderLayout.NORTH);
        ustKart.add(filtreSatiri, BorderLayout.SOUTH);
        return ustKart;
    }

    private Component tahlilBolumuOlustur() {
        tahlilKart.setBorder(new EmptyBorder(12, 14, 12, 14));
        tahlilKart.setOzelKenarlikRengi(TemaYoneticisi.anaVurgu());

        JPanel ustBilgi = new JPanel(new BorderLayout(4, 3));
        ustBilgi.setOpaque(false);
        lblTahlilBaslik.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTahlilKarsilastirma.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ustBilgi.add(lblTahlilBaslik, BorderLayout.NORTH);
        ustBilgi.add(lblTahlilKarsilastirma, BorderLayout.CENTER);

        tahlilGrafikListesi.setLayout(new BoxLayout(tahlilGrafikListesi, BoxLayout.Y_AXIS));
        tahlilGrafikListesi.setOpaque(false);

        lblRenkAciklama.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRenkAciklama.setText(
                "<html><span style='color:#0EA5E9'>■ Mavi: AZ</span> &nbsp;&nbsp;&nbsp; "
                        + "<span style='color:#10B981'>■ Yeşil: NORMAL</span> &nbsp;&nbsp;&nbsp; "
                        + "<span style='color:#EF4444'>■ Kırmızı: FAZLA</span></html>"
        );

        oneriKart.setBorder(new EmptyBorder(10, 12, 10, 12));
        oneriKart.setOzelKenarlikRengi(RENK_TURUNCU);
        lblOneriKutusu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        oneriKart.add(lblOneriKutusu, BorderLayout.CENTER);

        renkVeOneriPanel.setOpaque(false);
        renkVeOneriPanel.add(lblRenkAciklama, BorderLayout.NORTH);
        renkVeOneriPanel.add(oneriKart, BorderLayout.CENTER);

        tahlilKart.add(ustBilgi, BorderLayout.NORTH);
        tahlilKart.add(tahlilGrafikListesi, BorderLayout.CENTER);
        tahlilKart.add(renkVeOneriPanel, BorderLayout.SOUTH);

        return tahlilKart;
    }

    private Component ilacBolumuOlustur() {
        JPanel dikeyBolum = new JPanel();
        dikeyBolum.setLayout(new BoxLayout(dikeyBolum, BoxLayout.Y_AXIS));
        dikeyBolum.setOpaque(false);

        guncelIlacKart.setBorder(new EmptyBorder(12, 14, 12, 14));
        guncelIlacKart.setOzelKenarlikRengi(RENK_GUNCEL_ILAC);
        lblGuncelIlacBaslik.setFont(new Font("Segoe UI", Font.BOLD, 15));
        guncelIlacListePanel.setLayout(new BoxLayout(guncelIlacListePanel, BoxLayout.Y_AXIS));
        guncelIlacListePanel.setOpaque(false);
        guncelIlacKart.add(lblGuncelIlacBaslik, BorderLayout.NORTH);
        guncelIlacKart.add(guncelIlacListePanel, BorderLayout.CENTER);

        eskiIlacKart.setBorder(new EmptyBorder(12, 14, 12, 14));
        eskiIlacKart.setOzelKenarlikRengi(RENK_ESKI_ILAC);
        lblEskiIlacBaslik.setFont(new Font("Segoe UI", Font.BOLD, 15));
        eskiIlacListePanel.setLayout(new BoxLayout(eskiIlacListePanel, BoxLayout.Y_AXIS));
        eskiIlacListePanel.setOpaque(false);
        eskiIlacKart.add(lblEskiIlacBaslik, BorderLayout.NORTH);
        eskiIlacKart.add(eskiIlacListePanel, BorderLayout.CENTER);

        JPanel aksiyonSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        aksiyonSatiri.setOpaque(false);
        btnIlaclarimiGor.addActionListener(e -> ilaclarPenceresiniAc(seciliHastalarinIlaclari(), seciliIlac));
        aksiyonSatiri.add(btnIlaclarimiGor);

        dikeyBolum.add(guncelIlacKart);
        dikeyBolum.add(Box.createVerticalStrut(10));
        dikeyBolum.add(eskiIlacKart);
        dikeyBolum.add(Box.createVerticalStrut(8));
        dikeyBolum.add(aksiyonSatiri);

        return dikeyBolum;
    }

    private void ilaclarPenceresiniAc(List<IlacKaydi> ilaclar, IlacKaydi odaklanilanIlac) {
        Window ustPencere = SwingUtilities.getWindowAncestor(this);
        Frame sahipFrame = (ustPencere instanceof Frame f) ? f : null;

        JDialog pencere = new JDialog(sahipFrame, "İlaç Bilgileri (Şu Andan Eskiye Sıralı)", true);
        pencere.setSize(760, 620);
        pencere.setMinimumSize(new Dimension(560, 420));
        pencere.setLocationRelativeTo(this);
        pencere.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        KartPanelTasarimi anaKart = new KartPanelTasarimi(new BorderLayout(10, 10));
        anaKart.setBorder(new EmptyBorder(14, 16, 14, 16));
        anaKart.setOzelKenarlikRengi(TemaYoneticisi.morVurgu());

        JLabel pencereBaslik = new JLabel("İlaç Bilgileri — Şu Andan Eskiye Sıralı");
        pencereBaslik.setFont(new Font("Segoe UI", Font.BOLD, 17));
        pencereBaslik.setForeground(TemaYoneticisi.birincilMetin());

        JPanel listePanel = new JPanel();
        listePanel.setLayout(new BoxLayout(listePanel, BoxLayout.Y_AXIS));
        listePanel.setOpaque(false);

        if (ilaclar == null || ilaclar.isEmpty()) {
            JLabel bos = new JLabel("Gösterilecek ilaç bilgisi bulunmuyor.");
            bos.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            bos.setForeground(TemaYoneticisi.ikincilMetin());
            listePanel.add(bos);
        } else {
            int sira = 1;
            for (IlacKaydi ilac : ilaclar) {
                Color blokRengi = ilac.guncelMi() ? RENK_GUNCEL_ILAC : RENK_ESKI_ILAC;
                String durumEtiketi = ilac.guncelMi() ? "Güncel Kullanılan" : "Eski İlaç";
                String kalanMetni = ilac.guncelMi()
                        ? ilac.kalanAdet() + " adet"
                        : "Önceki dönem kaydı";

                boolean vurgulanan = odaklanilanIlac != null && odaklanilanIlac.equals(ilac);

                KartPanelTasarimi ilacBlok = new KartPanelTasarimi(new BorderLayout(4, 6));
                ilacBlok.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(blokRengi, vurgulanan ? 3 : 2, true),
                        new EmptyBorder(10, 14, 10, 14)
                ));
                ilacBlok.setOzelKenarlikRengi(blokRengi);

                JLabel lblIlacBaslik = new JLabel(sira + ". " + ilac.ad() + "  [" + durumEtiketi + "]");
                lblIlacBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14));
                lblIlacBaslik.setForeground(blokRengi);

                JLabel lblIlacDetay = new JLabel(
                        "<html><div style='line-height:1.6'>"
                                + "<b>Yazıldığı Tarih:</b> " + html(ilac.yazilmaTarihi()) + "<br>"
                                + "<b>Kullanım Süreci:</b> " + html(ilac.kullanimSureci()) + "<br>"
                                + "<b>Alınma Zamanı:</b> " + html(ilac.alinmaZamani()) + "<br>"
                                + "<b>Kalan Adet:</b> " + html(kalanMetni) + "<br>"
                                + "<b>Ne İşe Yarar:</b> " + html(ilac.neIseYarar()) + "<br>"
                                + "<b>Kullanım &amp; Dikkat Edilecekler:</b> " + html(ilac.uyariNotu())
                                + "</div></html>"
                );
                lblIlacDetay.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                lblIlacDetay.setForeground(TemaYoneticisi.birincilMetin());

                ilacBlok.add(lblIlacBaslik, BorderLayout.NORTH);
                ilacBlok.add(lblIlacDetay, BorderLayout.CENTER);

                listePanel.add(ilacBlok);
                if (sira < ilaclar.size()) {
                    listePanel.add(Box.createVerticalStrut(10));
                }
                sira++;
            }
        }

        JScrollPane kaydirma = new JScrollPane(listePanel);
        kaydirma.setOpaque(false);
        kaydirma.getViewport().setOpaque(false);
        kaydirma.setBorder(null);
        kaydirma.getVerticalScrollBar().setUnitIncrement(18);

        ButonTasarimi btnKapat = new ButonTasarimi("Kapat", TemaYoneticisi.anaVurgu());
        btnKapat.addActionListener(e -> pencere.dispose());

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        altPanel.setOpaque(false);
        altPanel.add(btnKapat);

        anaKart.add(pencereBaslik, BorderLayout.NORTH);
        anaKart.add(kaydirma, BorderLayout.CENTER);
        anaKart.add(altPanel, BorderLayout.SOUTH);

        pencere.setContentPane(anaKart);
        pencere.setVisible(true);
    }

    private void filtreSecenekleriniDoldur() {
        filtreGuncelleniyor = true;
        try {
            String oncekiHasta = (String) cmbHasta.getSelectedItem();
            cmbHasta.removeAllItems();

            if (yonetici) {
                cmbHasta.addItem(TUM_HASTALAR);
                for (String hasta : hastaTahlilleri.keySet()) {
                    cmbHasta.addItem(hasta);
                }
                if (oncekiHasta != null && (oncekiHasta.equals(TUM_HASTALAR) || hastaTahlilleri.containsKey(oncekiHasta))) {
                    cmbHasta.setSelectedItem(oncekiHasta);
                } else {
                    cmbHasta.setSelectedItem(TUM_HASTALAR);
                }
            } else {
                String hedefHasta = (aktifKullanici != null && aktifKullanici.getAdSoyad() != null && !aktifKullanici.getAdSoyad().isBlank())
                        ? aktifKullanici.getAdSoyad().trim()
                        : HASTA_1_AD;
                cmbHasta.addItem(hedefHasta);
                cmbHasta.setSelectedItem(hedefHasta);
            }
        } finally {
            filtreGuncelleniyor = false;
        }
        gunSecenekleriniDoldur();
    }

    private void gunSecenekleriniDoldur() {
        filtreGuncelleniyor = true;
        try {
            String oncekiGun = (String) cmbGun.getSelectedItem();
            cmbGun.removeAllItems();
            cmbGun.addItem(TUM_GUNLER);

            Set<String> gunler = new LinkedHashSet<>();
            for (GunlukTahlilKaydi k : seciliHastalarinTahlilleri()) {
                gunler.add(k.tarih());
            }
            for (String g : gunler) {
                cmbGun.addItem(g);
            }

            if (oncekiGun != null && (oncekiGun.equals(TUM_GUNLER) || gunler.contains(oncekiGun))) {
                cmbGun.setSelectedItem(oncekiGun);
            } else {
                cmbGun.setSelectedItem(TUM_GUNLER);
            }
        } finally {
            filtreGuncelleniyor = false;
        }
    }

    private List<GunlukTahlilKaydi> seciliHastalarinTahlilleri() {
        List<GunlukTahlilKaydi> sonuc = new ArrayList<>();
        String seciliHasta = (String) cmbHasta.getSelectedItem();

        if (yonetici && TUM_HASTALAR.equals(seciliHasta)) {
            for (List<GunlukTahlilKaydi> liste : hastaTahlilleri.values()) {
                sonuc.addAll(liste);
            }
            return sonuc;
        }

        String hedef = seciliHasta != null ? seciliHasta : HASTA_1_AD;
        return hastaTahlilleri.getOrDefault(hedef, List.of());
    }

    private List<IlacKaydi> seciliHastalarinIlaclari() {
        List<IlacKaydi> sonuc = new ArrayList<>();
        String seciliHasta = (String) cmbHasta.getSelectedItem();

        if (yonetici && TUM_HASTALAR.equals(seciliHasta)) {
            for (List<IlacKaydi> liste : hastaIlaclari.values()) {
                sonuc.addAll(liste);
            }
            return sonuc;
        }

        String hedef = seciliHasta != null ? seciliHasta : HASTA_1_AD;
        return hastaIlaclari.getOrDefault(hedef, List.of());
    }

    private void verileriEkranaYansit() {
        String seciliHasta = (String) cmbHasta.getSelectedItem();
        String seciliGun = (String) cmbGun.getSelectedItem();

        lblAltBilgi.setText(yonetici
                ? "Yönetici görünümü: Hasta (Selin Demir / Mert Arslan) ve tahlil günü seçerek filtreleyebilirsiniz."
                : "Hasta görünümü: Kasım ayı güncel ve önceki tahlilleriniz ile ilaç bilgilerinizi inceleyebilirsiniz.");

        List<GunlukTahlilKaydi> tumHastaTahlilleri = seciliHastalarinTahlilleri();
        List<GunlukTahlilKaydi> filtrelenenTahliller = new ArrayList<>();
        for (GunlukTahlilKaydi k : tumHastaTahlilleri) {
            if (seciliGun == null || TUM_GUNLER.equals(seciliGun) || k.tarih().equals(seciliGun)) {
                filtrelenenTahliller.add(k);
            }
        }

        tahlilGrafikListesi.removeAll();
        tahlilEtiketListesi.clear();
        Set<String> oneriler = new LinkedHashSet<>();

        if (filtrelenenTahliller.isEmpty()) {
            lblTahlilKarsilastirma.setText("Seçili filtreye uygun tahlil kaydı bulunamadı.");
            JLabel bos = new JLabel("Bu tarih/hasta seçimi için kayıt yok.");
            bos.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            bos.setForeground(TemaYoneticisi.ikincilMetin());
            tahlilEtiketListesi.add(bos);
            tahlilGrafikListesi.add(bos);
        } else {
            GunlukTahlilKaydi guncelKayit = filtrelenenTahliller.get(0);
            GunlukTahlilKaydi oncekiKayit = tumHastaTahlilleri.size() > 1 ? tumHastaTahlilleri.get(1) : null;

            String karsilastirmaNotu = (oncekiKayit != null && !yonetici)
                    ? "Güncel tahlil: <b>" + html(guncelKayit.tarih()) + "</b> • Önceki tahlil: <b>" + html(oncekiKayit.tarih()) + "</b>"
                    : "Gösterilen dönem: <b>" + filtrelenenTahliller.size() + "</b> • Seçili gün: <b>"
                    + html(seciliGun == null || TUM_GUNLER.equals(seciliGun) ? guncelKayit.tarih() : seciliGun) + "</b>";

            lblTahlilKarsilastirma.setText("<html>" + karsilastirmaNotu + " • " + html(guncelKayit.klinikNot()) + "</html>");

            for (GunlukTahlilKaydi kayit : filtrelenenTahliller) {
                String baslikMetni = yonetici && TUM_HASTALAR.equals(seciliHasta)
                        ? kayit.hastaAdi() + " — " + kayit.tarih()
                        : "Tahlil Tarihi: " + kayit.tarih();

                JLabel lblGun = new JLabel(baslikMetni);
                lblGun.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lblGun.setForeground(TemaYoneticisi.anaVurgu());
                lblGun.setBorder(new EmptyBorder(6, 0, 4, 0));
                tahlilGrafikListesi.add(lblGun);

                for (TahlilOlcumu olcum : kayit.olcumler()) {
                    tahlilGrafikListesi.add(sadeceGrafikSatiriOlustur(olcum));
                    tahlilGrafikListesi.add(Box.createVerticalStrut(6));
                    if (olcum.oneri() != null && !olcum.oneri().isBlank()) {
                        oneriler.add(olcum.ad() + ": " + olcum.oneri());
                    }
                }
            }
        }

        if (oneriler.isEmpty()) {
            lblOneriKutusu.setText("<html><b>Tetkik &amp; Eksik Değer Önerileri:</b> Ek uyarı bulunmuyor.</html>");
        } else {
            StringBuilder sb = new StringBuilder("<html><b>Tetkik &amp; Eksik Değer Önerileri:</b><br>");
            for (String o : oneriler) {
                sb.append("• ").append(html(o)).append("<br>");
            }
            sb.append("</html>");
            lblOneriKutusu.setText(sb.toString());
        }

        ilaclariListele(seciliHastalarinIlaclari(), yonetici && TUM_HASTALAR.equals(seciliHasta));
        temaUygula();
        revalidate();
        repaint();
    }

    private JPanel sadeceGrafikSatiriOlustur(TahlilOlcumu olcum) {
        Color renk;
        String durumEtiket;
        if (olcum.deger() < olcum.min()) {
            renk = RENK_MAVI_AZ;
            durumEtiket = "AZ";
        } else if (olcum.deger() > olcum.max()) {
            renk = RENK_KIRMIZI_FAZLA;
            durumEtiket = "FAZLA";
        } else {
            renk = RENK_YESIL_NORMAL;
            durumEtiket = "NORMAL";
        }

        double ustSinir = Math.max(olcum.max() * 1.25, olcum.deger() * 1.15);
        double oran = ustSinir <= 0 ? 0.5 : Math.max(0.14, Math.min(1.0, olcum.deger() / ustSinir));

        JPanel satir = new JPanel(new BorderLayout(10, 0));
        satir.setOpaque(false);
        satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));

        JLabel lblAd = new JLabel(String.format(Locale.US, "%s: %.1f %s", olcum.ad(), olcum.deger(), olcum.birim()));
        lblAd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAd.setForeground(TemaYoneticisi.birincilMetin());
        lblAd.setPreferredSize(new Dimension(235, 24));
        tahlilEtiketListesi.add(lblAd);

        JPanel bar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                Color zeminRenk = TemaYoneticisi.isKaranlikMod()
                        ? new Color(30, 58, 95)
                        : new Color(219, 234, 254);
                g2.setColor(zeminRenk);
                g2.fillRoundRect(0, 2, w, h - 4, 8, 8);

                int dolu = (int) Math.round(w * oran);
                g2.setColor(renk);
                g2.fillRoundRect(0, 2, dolu, h - 4, 8, 8);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.drawString(String.format(Locale.US, "%s  (%.1f - %.1f %s)",
                        durumEtiket, olcum.min(), olcum.max(), olcum.birim()), 10, h - 7);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(260, 24));

        satir.add(lblAd, BorderLayout.WEST);
        satir.add(bar, BorderLayout.CENTER);
        return satir;
    }

    private void ilaclariListele(List<IlacKaydi> ilaclar, boolean tumHastalarGorunuyor) {
        guncelIlacListePanel.removeAll();
        eskiIlacListePanel.removeAll();
        ilacKutuListesi.clear();

        IlacKaydi ilkIlac = null;

        for (IlacKaydi ilac : ilaclar) {
            if (ilkIlac == null) {
                ilkIlac = ilac;
            }
            JPanel kutu = ilacKutusuOlustur(ilac, tumHastalarGorunuyor);
            ilacKutuListesi.add(kutu);

            if (ilac.guncelMi()) {
                guncelIlacListePanel.add(kutu);
                guncelIlacListePanel.add(Box.createVerticalStrut(6));
            } else {
                eskiIlacListePanel.add(kutu);
                eskiIlacListePanel.add(Box.createVerticalStrut(6));
            }
        }

        if (guncelIlacListePanel.getComponentCount() == 0) {
            JLabel bos = new JLabel("Güncel kullanılan ilaç bulunmuyor.");
            bos.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            bos.setForeground(TemaYoneticisi.ikincilMetin());
            guncelIlacListePanel.add(bos);
        }

        if (eskiIlacListePanel.getComponentCount() == 0) {
            JLabel bos = new JLabel("Eski ilaç kaydı bulunmuyor.");
            bos.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            bos.setForeground(TemaYoneticisi.ikincilMetin());
            eskiIlacListePanel.add(bos);
        }

        if (seciliIlac == null || !ilaclar.contains(seciliIlac)) {
            seciliIlac = ilkIlac;
        }
    }

    private JPanel ilacKutusuOlustur(IlacKaydi ilac, boolean tumHastalarGorunuyor) {
        Color vurgu = ilac.guncelMi() ? RENK_GUNCEL_ILAC : RENK_ESKI_ILAC;

        JPanel kutu = new JPanel(new BorderLayout(4, 2));
        kutu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        kutu.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(vurgu, 2, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        kutu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        String baslikSatiri = ilac.guncelMi()
                ? ilac.ad() + "  •  Kalan: " + ilac.kalanAdet() + " adet"
                : ilac.ad() + "  •  Yazıldığı Tarih: " + ilac.yazilmaTarihi();

        String altSatir = ilac.guncelMi()
                ? "Alınma Zamanı: " + ilac.alinmaZamani() + " • Süreç: " + ilac.kullanimSureci()
                : "Kısa Bilgi: " + ilac.neIseYarar();

        if (tumHastalarGorunuyor) {
            altSatir = altSatir + " (" + seciliHastaEtiketi(ilac) + ")";
        }

        JLabel lblAd = new JLabel(baslikSatiri);
        lblAd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAd.setForeground(TemaYoneticisi.birincilMetin());

        JLabel lblAlt = new JLabel(altSatir);
        lblAlt.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblAlt.setForeground(vurgu);

        kutu.add(lblAd, BorderLayout.NORTH);
        kutu.add(lblAlt, BorderLayout.CENTER);

        MouseAdapter secimDinleyici = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                seciliIlac = ilac;
                ilacKutularininRenkleriniGuncelle();
                ilaclarPenceresiniAc(seciliHastalarinIlaclari(), ilac);
            }
        };
        kutu.addMouseListener(secimDinleyici);
        lblAd.addMouseListener(secimDinleyici);
        lblAlt.addMouseListener(secimDinleyici);

        kutu.putClientProperty("ilac", ilac);
        kutu.putClientProperty("vurgu", vurgu);
        return kutu;
    }

    private String seciliHastaEtiketi(IlacKaydi ilac) {
        for (Map.Entry<String, List<IlacKaydi>> entry : hastaIlaclari.entrySet()) {
            if (entry.getValue().contains(ilac)) {
                return entry.getKey();
            }
        }
        return "";
    }

    private void ilacKutularininRenkleriniGuncelle() {
        for (JPanel kutu : ilacKutuListesi) {
            IlacKaydi kayit = (IlacKaydi) kutu.getClientProperty("ilac");
            Color vurgu = (Color) kutu.getClientProperty("vurgu");
            boolean secili = kayit != null && kayit.equals(seciliIlac);

            if (secili) {
                kutu.setBackground(vurgu);
                for (Component c : kutu.getComponents()) {
                    if (c instanceof JLabel l) l.setForeground(Color.WHITE);
                }
            } else {
                kutu.setBackground(TemaYoneticisi.kartArkaPlan());
                Component[] comps = kutu.getComponents();
                if (comps.length > 0 && comps[0] instanceof JLabel l0) {
                    l0.setForeground(TemaYoneticisi.birincilMetin());
                }
                if (comps.length > 1 && comps[1] instanceof JLabel l1) {
                    l1.setForeground(vurgu);
                }
            }
        }
    }

    public void temaUygula() {
        Color metin = TemaYoneticisi.birincilMetin();
        Color ikincil = TemaYoneticisi.ikincilMetin();

        lblBaslik.setForeground(metin);
        lblAltBilgi.setForeground(ikincil);
        lblHastaEtiket.setForeground(metin);
        lblGunEtiket.setForeground(metin);

        cmbHasta.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbHasta.setForeground(metin);
        cmbGun.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbGun.setForeground(metin);

        lblTahlilBaslik.setForeground(metin);
        lblTahlilKarsilastirma.setForeground(ikincil);
        lblOneriKutusu.setForeground(metin);

        for (JLabel etiket : tahlilEtiketListesi) {
            if (etiket.getFont() != null && etiket.getFont().isItalic()) {
                etiket.setForeground(ikincil);
            } else {
                etiket.setForeground(metin);
            }
        }

        lblGuncelIlacBaslik.setForeground(RENK_GUNCEL_ILAC);
        lblEskiIlacBaslik.setForeground(RENK_ESKI_ILAC);

        ilacKutularininRenkleriniGuncelle();
        repaint();
    }

    private static String html(String metin) {
        if (metin == null) return "";
        return metin.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}