package arayuz;

import Tasarimlar.ArkaPlanTasarimi;
import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import bilesenler.AcilirBildirim;
import bilesenler.DurumRozeti;
import bilesenler.GorselYukleyici;
import model.Kullanici;
import servis.KlinikServisi;
import servis.RandevuServisi;
import servis.VeriDeposu;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.Locale;

public class AnaPanel extends JFrame {
    private static final double MAX_MATARA_LITRE = 3.0;
    private static final double GUNLUK_HEDEF_LITRE = 2.0;
    private static final double ADIM_SU_LITRE = 0.25;

    // Hava durumu kullanıcı tarafından seçilir: {kategori (HavaSembolPanel ile aynı), öneri}
    private static final String[][] HAVA_SECENEKLERI = {
            {"Güneşli / Açık", "Güneşli havada güneşten korunun, öğle saatlerinde ağır efordan kaçının ve gün içinde su tüketimini artırın."},
            {"Parçalı Bulutlu", "Hava koşullarına uygun rahat kıyafetler seçin, gün içinde hafif hareket edin ve su içmeyi unutmayın."},
            {"Bulutlu / Kapalı", "Serin havada katmanlı giyinin, gün içinde su tüketimini ihmal etmeyin ve kısa yürüyüşlerde üşütmemeye dikkat edin."},
            {"Yağmurlu", "Yağışlı hava nedeniyle kaygan zeminlere dikkat edin, şemsiye/yağmurluk alın ve iç mekan aktivitelerini tercih edin."},
            {"Karlı", "Kar yağışı ve kaygan zemin ihtimaline karşı dikkatli olun; kalın giyinin ve gün içinde su tüketimini aksatmayın."},
            {"Fırtınalı", "Gök gürültülü havada açık alanlardan uzak durun, mümkünse iç mekanda kalın ve kaygan zeminlere dikkat edin."},
            {"Sisli", "Sisli havada görüş mesafesi azalabilir; açık alanda dikkatli olun ve hassasiyetiniz varsa tedbirli davranın."},
            {"Rüzgarlı / Hafif Soğuk", "Soğuk hava nedeniyle katmanlı giyinin, ısınmayı ihmal etmeyin ve yeterli sıvı tüketin."}
    };

    private final Kullanici aktifKullanici;
    private final KlinikServisi klinikServisi = new KlinikServisi();
    private final RandevuServisi randevuServisi = new RandevuServisi();

    private final CardLayout icerikLayout = new CardLayout();
    private final JPanel icerikPanel = new JPanel(icerikLayout);

    private JButton btnAnaEkran;
    private JButton btnRandevu;
    private JButton btnAkilliAsistan;
    private JButton btnDoktorlar;
    private JButton btnHaberler;
    private JButton btnIletisim;
    private JButton btnSikSorulanlar;
    private JButton btnIslemGecmisi;
    private JButton btnRaporlar;
    private JButton btnYoneticiTakvimi;
    private ButonTasarimi btnTema;
    private ButonTasarimi btnCikis;
    private JPanel yanMenuPanel;
    private JButton btnYorumlar;

    private DoktorlarPaneli doktorlarPaneli;
    private HaberlerPaneli haberlerPaneli;
    private IletisimPaneli iletisimPaneli;
    private SikSorulanSorularPaneli sikSorulanSorularPaneli;
    private IslemGecmisiPaneli islemGecmisiPaneli;
    private RaporPaneli raporPaneli;
    private RandevuHastaPaneli randevuPaneli;
    private AkilliAsistanPaneli akilliAsistanPaneli;
    private YorumlarPaneli yorumlarPaneli;
    private YoneticiTakvimPaneli yoneticiTakvimPaneli;

    private double boyCm = 165.0;
    private double kiloKg = 58.0;
    private double vkiDeger = 21.3;
    private double icilenSuLitre = 1.0;
    private double hedefSuLitre = GUNLUK_HEDEF_LITRE;
    private boolean ikiLitreBildirimiGosterildi = false;

    private JLabel lblUstBaslik;
    private JLabel lblMarkaAd;
    private JLabel lblVkiKartBaslik;
    private JLabel lblHavaKonum;
    private JLabel lblSuBaslik;
    private JLabel lblKullaniciBilgi;
    private DurumRozeti rozetRol;

    private KartPanelTasarimi kartGelis;
    private KartPanelTasarimi kartBoyKilo;
    private KartPanelTasarimi kartVkiUst;
    private KartPanelTasarimi rutinKart;
    private KartPanelTasarimi vkiKart;
    private KartPanelTasarimi havaKart;
    private KartPanelTasarimi suKart;
    private KartPanelTasarimi tahlilKart;

    private JLabel lblGelisBaslik;
    private JLabel lblBoyBaslik;
    private JLabel lblVkiBaslik;

    private JLabel lblGelisDeger;
    private JLabel lblBoyKiloDeger;
    private JLabel lblVkiUstDeger;

    private JLabel lblRutinBaslik;
    private JLabel lblRutinMetin;
    private JLabel lblTahlilBaslik;
    private JLabel lblTahlilAciklama;

    private VkiRadarPanel vkiRadarPanel;
    private JLabel lblVkiDurumEtiket;
    private JLabel lblVkiSayiAlt;
    private ButonTasarimi btnVkiHesaplaAc;

    private HavaSembolPanel havaSembolPanel;
    private JLabel lblHavaBaslik;
    private JLabel lblHavaOneri;
    private JComboBox<String> cmbHava;

    private MataraPanel mataraPanel;
    private JLabel lblSuOzet;
    private ButonTasarimi btnSuEkle;
    private ButonTasarimi btnSuCikar;

    public AnaPanel(Kullanici aktifKullanici) {
        this.aktifKullanici = aktifKullanici;
        vkiDeger = hesaplaVki(boyCm, kiloKg);

        setTitle("VitaCore Klinik Otomasyonu - " + rolTurkce(aktifKullanici.getRol()) + " Paneli");
        setSize(1280, 780);
        setMinimumSize(new Dimension(1060, 680));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ArkaPlanTasarimi anaZemin = new ArkaPlanTasarimi(true);
        anaZemin.setLayout(new BorderLayout(16, 14));
        anaZemin.setBorder(new EmptyBorder(14, 16, 14, 16));

        yanMenuPanel = yanMenuOlustur();
        anaZemin.add(yanMenuPanel, BorderLayout.WEST);

        JPanel sagAlan = new JPanel(new BorderLayout(12, 12));
        sagAlan.setOpaque(false);
        sagAlan.add(ustBaslikBarOlustur(), BorderLayout.NORTH);

        icerikPanel.setOpaque(false);
        icerikPanel.add(anaEkranOlustur(), "ANA");

        randevuPaneli = new RandevuHastaPaneli(aktifKullanici, randevuServisi, klinikServisi);
        doktorlarPaneli = new DoktorlarPaneli(aktifKullanici, klinikServisi);
        akilliAsistanPaneli = new AkilliAsistanPaneli(
                klinikServisi,
                () -> {
                    if (randevuPaneli != null && akilliAsistanPaneli.getOnerilenBrans() != null) {
                        randevuPaneli.onerilenBransiAyarla(akilliAsistanPaneli.getOnerilenBrans());
                    }
                    ekranGoster("RANDEVU", aktifKullanici.getRol().equalsIgnoreCase("Hasta") ? "Randevularım" : "Hasta & Randevu");
                },
                () -> {
                    if (doktorlarPaneli != null && akilliAsistanPaneli.getOnerilenBrans() != null) {
                        doktorlarPaneli.bransaGoreFiltrele(akilliAsistanPaneli.getOnerilenBrans());
                    }
                    ekranGoster("DOKTORLAR", "Doktorlar");
                }
        );
        haberlerPaneli = new HaberlerPaneli(aktifKullanici, klinikServisi);
        iletisimPaneli = iletisimPaneliOlustur();
        sikSorulanSorularPaneli = new SikSorulanSorularPaneli();
        islemGecmisiPaneli = new IslemGecmisiPaneli(aktifKullanici);
        raporPaneli = new RaporPaneli(aktifKullanici, randevuServisi);
        yorumlarPaneli = new YorumlarPaneli(aktifKullanici);
        icerikPanel.add(yorumlarPaneli, "YORUMLAR");

        icerikPanel.add(randevuPaneli, "RANDEVU");
        icerikPanel.add(akilliAsistanPaneli, "AKILLI_ASISTAN");
        icerikPanel.add(doktorlarPaneli, "DOKTORLAR");
        icerikPanel.add(haberlerPaneli, "HABERLER");
        if (iletisimPaneli != null) icerikPanel.add(iletisimPaneli, "ILETISIM");
        icerikPanel.add(sikSorulanSorularPaneli, "SSS");
        icerikPanel.add(islemGecmisiPaneli, "ISLEM_GECMISI");
        icerikPanel.add(raporPaneli, "RAPORLAR");

        if (yoneticiMi()) {
            yoneticiTakvimPaneli = new YoneticiTakvimPaneli(aktifKullanici);
            icerikPanel.add(yoneticiTakvimPaneli, "YONETICI_TAKVIMI");
        }

        sagAlan.add(icerikPanel, BorderLayout.CENTER);
        anaZemin.add(sagAlan, BorderLayout.CENTER);

        setContentPane(anaZemin);
        saglikVerileriniYukle();
        temaUygula();
        guncelleEkranVerileri();
    }

    private String anahtarOncesi() {
        String kadi = (aktifKullanici != null && aktifKullanici.getKullaniciAdi() != null && !aktifKullanici.getKullaniciAdi().isBlank())
                ? aktifKullanici.getKullaniciAdi().trim().toLowerCase(Locale.ROOT)
                : "varsayilan";
        return "anapanel_" + kadi + "_";
    }

    private void saglikVerileriniYukle() {
        String p = anahtarOncesi();
        try {
            boyCm = Double.parseDouble(VeriDeposu.ayarGetir(p + "boy_cm", "165.0").replace(',', '.'));
        } catch (NumberFormatException ignored) {
            boyCm = 165.0;
        }
        try {
            kiloKg = Double.parseDouble(VeriDeposu.ayarGetir(p + "kilo_kg", "58.0").replace(',', '.'));
        } catch (NumberFormatException ignored) {
            kiloKg = 58.0;
        }
        vkiDeger = hesaplaVki(boyCm, kiloKg);

        try {
            double kayitliSu = Double.parseDouble(VeriDeposu.ayarGetir(p + "su_litre", "1.0").replace(',', '.'));
            icilenSuLitre = Math.max(0.0, Math.min(MAX_MATARA_LITRE, Math.round(kayitliSu * 100.0) / 100.0));
        } catch (NumberFormatException ignored) {
            icilenSuLitre = 1.0;
        }

        ikiLitreBildirimiGosterildi = icilenSuLitre >= hedefSuLitre - 1e-6;

        String kayitliHava = VeriDeposu.ayarGetir(p + "hava", HAVA_SECENEKLERI[0][0]);
        if (cmbHava != null) {
            cmbHava.setSelectedItem(kayitliHava);
        }
        havaSec(kayitliHava);
    }

    private void saglikVerileriniKaydet() {
        String p = anahtarOncesi();
        VeriDeposu.ayarKaydet(p + "boy_cm", String.format(Locale.US, "%.1f", boyCm));
        VeriDeposu.ayarKaydet(p + "kilo_kg", String.format(Locale.US, "%.1f", kiloKg));
        VeriDeposu.ayarKaydet(p + "vki", String.format(Locale.US, "%.1f", vkiDeger));
        VeriDeposu.ayarKaydet(p + "su_litre", String.format(Locale.US, "%.2f", icilenSuLitre));
        if (cmbHava != null && cmbHava.getSelectedItem() != null) {
            VeriDeposu.ayarKaydet(p + "hava", cmbHava.getSelectedItem().toString());
        }
    }

    private boolean yoneticiMi() {
        return aktifKullanici != null
                && ("Yönetici".equalsIgnoreCase(aktifKullanici.getRol())
                || "YONETICI".equalsIgnoreCase(aktifKullanici.getRol()));
    }

    private IletisimPaneli iletisimPaneliOlustur() {
        try {
            return IletisimPaneli.class.getConstructor(Kullanici.class, KlinikServisi.class)
                    .newInstance(aktifKullanici, klinikServisi);
        } catch (Throwable t1) {
            try {
                return IletisimPaneli.class.getConstructor(KlinikServisi.class)
                        .newInstance(klinikServisi);
            } catch (Throwable t2) {
                return null;
            }
        }
    }

    static String htmlImgEtiketi(String dosyaAdi, int genislik, int yukseklik, String yedekYazi) {
        String[] adayYollar = {
                "src/images/" + dosyaAdi,
                "images/" + dosyaAdi,
                "out/production/VitaCoreKlinik/images/" + dosyaAdi,
                "out/production/VitaCoreKlinik/" + dosyaAdi
        };
        for (String yol : adayYollar) {
            File f = new File(yol);
            if (f.exists() && f.isFile()) {
                String uri = f.toURI().toString();
                return "<html><img src='" + uri + "' width='" + genislik + "' height='" + yukseklik + "'/></html>";
            }
        }
        return "<html><div style='width:" + genislik + "px; height:" + yukseklik
                + "px; display:flex; align-items:center; justify-content:center; font-weight:bold'>"
                + yedekYazi + "</div></html>";
    }

    private JPanel yanMenuOlustur() {
        KartPanelTasarimi menu = new KartPanelTasarimi(new BorderLayout(8, 12));
        menu.setPreferredSize(new Dimension(225, 0));
        menu.setBorder(new EmptyBorder(16, 14, 16, 14));

        JPanel ustMarka = new JPanel();
        ustMarka.setLayout(new BoxLayout(ustMarka, BoxLayout.Y_AXIS));
        ustMarka.setOpaque(false);

        JLabel lblLogo = new JLabel(htmlImgEtiketi("logo.png", 84, 84, "VC"), SwingConstants.CENTER);
        if (lblLogo.getText().isEmpty()) {
            lblLogo.setIcon(GorselYukleyici.ikonYukle("logo.png", 84, 84, "VC"));
        }
        lblLogo.setAlignmentX(CENTER_ALIGNMENT);

        lblMarkaAd = new JLabel("VitaCore Klinik");
        lblMarkaAd.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblMarkaAd.setForeground(TemaYoneticisi.birincilMetin());
        lblMarkaAd.setAlignmentX(CENTER_ALIGNMENT);

        ustMarka.add(lblLogo);
        ustMarka.add(Box.createVerticalStrut(6));
        ustMarka.add(lblMarkaAd);

        JPanel butonlar = new JPanel();
        butonlar.setLayout(new GridLayout(0, 1, 0, 4));
        butonlar.setOpaque(false);

        btnAnaEkran = menuButonuOlustur("Ana Ekran", TemaYoneticisi.basari());
        btnRandevu = menuButonuOlustur(
                aktifKullanici.getRol().equalsIgnoreCase("Hasta") ? "Randevularım" : "Hasta & Randevu",
                TemaYoneticisi.anaVurgu());
        btnAkilliAsistan = menuButonuOlustur("Akıllı Asistan", TemaYoneticisi.asistanVurgu());
        btnAkilliAsistan.setToolTipText("İnternet gerektirmeden şikâyetiniz için poliklinik bilgisi alın.");
        btnDoktorlar = menuButonuOlustur("Doktorlar", TemaYoneticisi.morVurgu());
        btnHaberler = menuButonuOlustur("Haberler", TemaYoneticisi.uyari());
        btnIletisim = menuButonuOlustur("İletişim", TemaYoneticisi.turkuazVurgu());
        btnSikSorulanlar = menuButonuOlustur("Sık Sorulanlar", TemaYoneticisi.indigoVurgu());
        btnIslemGecmisi = menuButonuOlustur("İşlem Geçmişi", TemaYoneticisi.mercanVurgu());
        btnRaporlar = menuButonuOlustur("Sağlık ve İlaç Takibi", TemaYoneticisi.turuncuVurgu());
        btnYorumlar = menuButonuOlustur("Yorumlar", TemaYoneticisi.camgobegiVurgu());
        btnYorumlar.addActionListener(e -> {
            yorumlarPaneli.panelYenile();
            ekranGoster("YORUMLAR", "Yorumlar");
        });

        btnAnaEkran.addActionListener(e -> ekranGoster("ANA", "Ana Ekran"));
        btnRandevu.addActionListener(e -> ekranGoster("RANDEVU", aktifKullanici.getRol().equalsIgnoreCase("Hasta") ? "Randevularım" : "Hasta & Randevu"));
        btnAkilliAsistan.addActionListener(e -> ekranGoster("AKILLI_ASISTAN", "Akıllı Sağlık Asistanı"));
        btnDoktorlar.addActionListener(e -> ekranGoster("DOKTORLAR", "Doktorlar"));
        btnHaberler.addActionListener(e -> ekranGoster("HABERLER", "Haberler"));
        btnIletisim.addActionListener(e -> ekranGoster("ILETISIM", "İletişim"));
        btnSikSorulanlar.addActionListener(e -> ekranGoster("SSS", "Sık Sorulan Sorular"));
        btnIslemGecmisi.addActionListener(e -> {
            islemGecmisiPaneli.kayitlariYukle();
            ekranGoster("ISLEM_GECMISI", "İşlem Geçmişi");
        });
        btnRaporlar.addActionListener(e -> {
            raporPaneli.panelYenile();
            ekranGoster("RAPORLAR", "Sağlık ve İlaç Takibi");
        });

        butonlar.add(btnAnaEkran);
        butonlar.add(btnRandevu);
        butonlar.add(btnAkilliAsistan);
        butonlar.add(btnRaporlar);
        butonlar.add(btnIslemGecmisi);
        butonlar.add(btnDoktorlar);
        butonlar.add(btnYorumlar);
        butonlar.add(btnHaberler);
        butonlar.add(btnSikSorulanlar);
        butonlar.add(btnIletisim);

        if (yoneticiMi()) {
            btnYoneticiTakvimi = menuButonuOlustur("Yönetici Takvimi", TemaYoneticisi.takvimVurgu());
            btnYoneticiTakvimi.addActionListener(e -> {
                if (yoneticiTakvimPaneli != null) {
                    yoneticiTakvimPaneli.temaUygula();
                }
                ekranGoster("YONETICI_TAKVIMI", "Yönetici Takvimi");
            });
            butonlar.add(btnYoneticiTakvimi);
        }

        btnCikis = new ButonTasarimi("Rol Değiştir / Çıkış", TemaYoneticisi.kritik());
        btnCikis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnCikis.addActionListener(e -> {
            new GirisEkrani().setVisible(true);
            dispose();
        });

        menu.add(ustMarka, BorderLayout.NORTH);
        menu.add(butonlar, BorderLayout.CENTER);
        menu.add(btnCikis, BorderLayout.SOUTH);
        return menu;
    }

    private JButton menuButonuOlustur(String metin, Color renk) {
        ButonTasarimi b = new ButonTasarimi(metin, renk);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        return b;
    }

    private void ekranGoster(String kartAdi, String baslik) {
        icerikLayout.show(icerikPanel, kartAdi);
        lblUstBaslik.setText(baslik);
    }

    private JPanel ustBaslikBarOlustur() {
        KartPanelTasarimi bar = new KartPanelTasarimi(new BorderLayout(12, 0));
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));

        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        sol.setOpaque(false);

        lblUstBaslik = new JLabel("Ana Ekran");
        lblUstBaslik.setFont(new Font("Segoe UI", Font.BOLD, 18));

        String rolMetni = rolTurkce(aktifKullanici.getRol());
        rozetRol = new DurumRozeti(rolMetni, TemaYoneticisi.anaVurgu());

        lblKullaniciBilgi = new JLabel(aktifKullanici.getAdSoyad());
        lblKullaniciBilgi.setFont(new Font("Segoe UI", Font.BOLD, 13));

        sol.add(lblUstBaslik);
        sol.add(rozetRol);
        if (aktifKullanici.getAdSoyad() != null
                && !aktifKullanici.getAdSoyad().isBlank()
                && !aktifKullanici.getAdSoyad().equalsIgnoreCase(aktifKullanici.getRol())
                && !aktifKullanici.getAdSoyad().equalsIgnoreCase(rolMetni)) {
            sol.add(lblKullaniciBilgi);
        }

        btnTema = new ButonTasarimi(
                TemaYoneticisi.isKaranlikMod() ? "Açık Mod" : "Koyu Mod",
                TemaYoneticisi.morVurgu()
        );
        btnTema.addActionListener(e -> {
            TemaYoneticisi.temaDegistir();
            temaUygula();
            repaint();
        });

        bar.add(sol, BorderLayout.WEST);
        bar.add(btnTema, BorderLayout.EAST);
        return bar;
    }

    private JScrollPane anaEkranOlustur() {
        JPanel icerik = new JPanel();
        icerik.setLayout(new BoxLayout(icerik, BoxLayout.Y_AXIS));
        icerik.setOpaque(false);
        icerik.setBorder(new EmptyBorder(4, 8, 12, 10));

        JPanel ozetSatir = new JPanel(new GridLayout(1, 3, 16, 0));
        ozetSatir.setOpaque(false);
        ozetSatir.setBorder(new EmptyBorder(2, 6, 2, 6));
        ozetSatir.setPreferredSize(new Dimension(0, 100));
        ozetSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));

        kartGelis = new KartPanelTasarimi(new BorderLayout(4, 4));
        kartGelis.setBorder(new EmptyBorder(10, 16, 10, 16));
        kartGelis.setOzelKenarlikRengi(TemaYoneticisi.anaVurgu());
        lblGelisBaslik = new JLabel("Son Klinik Geliş");
        lblGelisBaslik.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblGelisDeger = new JLabel();
        lblGelisDeger.setFont(new Font("Segoe UI", Font.BOLD, 14));
        kartGelis.add(lblGelisBaslik, BorderLayout.NORTH);
        kartGelis.add(lblGelisDeger, BorderLayout.CENTER);

        kartBoyKilo = new KartPanelTasarimi(new BorderLayout(4, 4));
        kartBoyKilo.setBorder(new EmptyBorder(10, 16, 10, 16));
        kartBoyKilo.setOzelKenarlikRengi(TemaYoneticisi.morVurgu());
        lblBoyBaslik = new JLabel("Boy / Kilo");
        lblBoyBaslik.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblBoyKiloDeger = new JLabel();
        lblBoyKiloDeger.setFont(new Font("Segoe UI", Font.BOLD, 14));
        kartBoyKilo.add(lblBoyBaslik, BorderLayout.NORTH);
        kartBoyKilo.add(lblBoyKiloDeger, BorderLayout.CENTER);

        kartVkiUst = new KartPanelTasarimi(new BorderLayout(4, 4));
        kartVkiUst.setBorder(new EmptyBorder(10, 16, 10, 16));
        kartVkiUst.setOzelKenarlikRengi(TemaYoneticisi.basari());
        lblVkiBaslik = new JLabel("Vücut Kitle İndeksi (VKİ)");
        lblVkiBaslik.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblVkiUstDeger = new JLabel();
        lblVkiUstDeger.setFont(new Font("Segoe UI", Font.BOLD, 14));
        kartVkiUst.add(lblVkiBaslik, BorderLayout.NORTH);
        kartVkiUst.add(lblVkiUstDeger, BorderLayout.CENTER);

        ozetSatir.add(kartGelis);
        ozetSatir.add(kartBoyKilo);
        ozetSatir.add(kartVkiUst);

        rutinKart = new KartPanelTasarimi(new BorderLayout(6, 6));
        rutinKart.setOzelKenarlikRengi(TemaYoneticisi.basari());
        rutinKart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        lblRutinBaslik = new JLabel("Hoş geldiniz, " + aktifKullanici.getAdSoyad() + " • Günlük Rutin & Sağlık Panosu");
        lblRutinBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14));

        lblRutinMetin = new JLabel();
        lblRutinMetin.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        rutinKart.add(lblRutinBaslik, BorderLayout.NORTH);
        rutinKart.add(lblRutinMetin, BorderLayout.CENTER);

        JPanel aracSatir = new JPanel(new GridLayout(1, 3, 12, 0));
        aracSatir.setOpaque(false);
        aracSatir.setPreferredSize(new Dimension(0, 320));
        aracSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));

        vkiKart = new KartPanelTasarimi(new BorderLayout(8, 8));
        vkiKart.setOzelKenarlikRengi(TemaYoneticisi.anaVurgu());

        lblVkiKartBaslik = new JLabel("VKİ Radar Göstergesi");
        lblVkiKartBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblVkiKartBaslik.setForeground(TemaYoneticisi.birincilMetin());

        vkiRadarPanel = new VkiRadarPanel();

        JPanel vkiAltBilgi = new JPanel();
        vkiAltBilgi.setLayout(new BoxLayout(vkiAltBilgi, BoxLayout.Y_AXIS));
        vkiAltBilgi.setOpaque(false);

        lblVkiDurumEtiket = new JLabel("", SwingConstants.CENTER);
        lblVkiDurumEtiket.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblVkiDurumEtiket.setAlignmentX(CENTER_ALIGNMENT);

        lblVkiSayiAlt = new JLabel("", SwingConstants.CENTER);
        lblVkiSayiAlt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblVkiSayiAlt.setAlignmentX(CENTER_ALIGNMENT);

        btnVkiHesaplaAc = new ButonTasarimi("VKİ Hesapla", TemaYoneticisi.anaVurgu());
        btnVkiHesaplaAc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnVkiHesaplaAc.setAlignmentX(CENTER_ALIGNMENT);
        btnVkiHesaplaAc.addActionListener(e -> vkiHesaplamaPenceresiAc());

        vkiAltBilgi.add(lblVkiDurumEtiket);
        vkiAltBilgi.add(Box.createVerticalStrut(2));
        vkiAltBilgi.add(lblVkiSayiAlt);
        vkiAltBilgi.add(Box.createVerticalStrut(8));
        vkiAltBilgi.add(btnVkiHesaplaAc);

        vkiKart.add(lblVkiKartBaslik, BorderLayout.NORTH);
        vkiKart.add(vkiRadarPanel, BorderLayout.CENTER);
        vkiKart.add(vkiAltBilgi, BorderLayout.SOUTH);

        havaKart = new KartPanelTasarimi(new BorderLayout(8, 8));
        havaKart.setOzelKenarlikRengi(TemaYoneticisi.uyari());

        JPanel havaUst = new JPanel(new BorderLayout(8, 0));
        havaUst.setOpaque(false);

        havaSembolPanel = new HavaSembolPanel();
        havaSembolPanel.setPreferredSize(new Dimension(88, 88));

        lblHavaBaslik = new JLabel("Hava Durumu");
        lblHavaBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14));

        havaUst.add(havaSembolPanel, BorderLayout.WEST);
        havaUst.add(lblHavaBaslik, BorderLayout.CENTER);

        lblHavaOneri = new JLabel("<html><div style='line-height:1.45'> </div></html>");
        lblHavaOneri.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        lblHavaKonum = new JLabel("Hava durumunu seçin:");
        lblHavaKonum.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblHavaKonum.setForeground(TemaYoneticisi.ikincilMetin());

        String[] havaAdlari = new String[HAVA_SECENEKLERI.length];
        for (int i = 0; i < HAVA_SECENEKLERI.length; i++) {
            havaAdlari[i] = HAVA_SECENEKLERI[i][0];
        }
        cmbHava = new JComboBox<>(havaAdlari);
        cmbHava.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbHava.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cmbHava.addActionListener(e -> {
            havaSec((String) cmbHava.getSelectedItem());
            saglikVerileriniKaydet();
        });

        JPanel havaSecimSatiri = new JPanel(new BorderLayout(8, 0));
        havaSecimSatiri.setOpaque(false);
        havaSecimSatiri.add(lblHavaKonum, BorderLayout.WEST);
        havaSecimSatiri.add(cmbHava, BorderLayout.CENTER);

        havaKart.add(havaUst, BorderLayout.NORTH);
        havaKart.add(lblHavaOneri, BorderLayout.CENTER);
        havaKart.add(havaSecimSatiri, BorderLayout.SOUTH);
        havaSec((String) cmbHava.getSelectedItem());

        suKart = new KartPanelTasarimi(new BorderLayout(8, 8));
        suKart.setOzelKenarlikRengi(new Color(14, 165, 233));

        lblSuBaslik = new JLabel("Günlük Su Matarası Takibi");
        lblSuBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSuBaslik.setForeground(TemaYoneticisi.birincilMetin());

        JPanel suOrta = new JPanel(new BorderLayout(8, 0));
        suOrta.setOpaque(false);

        mataraPanel = new MataraPanel();
        mataraPanel.setPreferredSize(new Dimension(136, 190));

        lblSuOzet = new JLabel();
        lblSuOzet.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        suOrta.add(mataraPanel, BorderLayout.WEST);
        suOrta.add(lblSuOzet, BorderLayout.CENTER);

        JPanel suButonlar = new JPanel(new GridLayout(1, 2, 8, 0));
        suButonlar.setOpaque(false);

        btnSuEkle = new ButonTasarimi("+ 0.25 L Ekle", TemaYoneticisi.basari());
        btnSuEkle.addActionListener(e -> suMiktariniDegistir(ADIM_SU_LITRE));

        btnSuCikar = new ButonTasarimi("- 0.25 L Çıkar", TemaYoneticisi.uyari());
        btnSuCikar.addActionListener(e -> suMiktariniDegistir(-ADIM_SU_LITRE));

        suButonlar.add(btnSuEkle);
        suButonlar.add(btnSuCikar);

        suKart.add(lblSuBaslik, BorderLayout.NORTH);
        suKart.add(suOrta, BorderLayout.CENTER);
        suKart.add(suButonlar, BorderLayout.SOUTH);

        aracSatir.add(vkiKart);
        aracSatir.add(havaKart);
        aracSatir.add(suKart);

        tahlilKart = new KartPanelTasarimi(new BorderLayout(8, 4));
        tahlilKart.setOzelKenarlikRengi(TemaYoneticisi.morVurgu());
        tahlilKart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 102));
        tahlilKart.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel tahlilUst = new JPanel(new BorderLayout(8, 0));
        tahlilUst.setOpaque(false);

        lblTahlilBaslik = new JLabel("Tahlil Sonuçları & Klinik Referans Özeti");
        lblTahlilBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14));

        ButonTasarimi btnTahlilAc = new ButonTasarimi("Tahlil Panelini Aç", TemaYoneticisi.morVurgu());
        btnTahlilAc.addActionListener(e -> tahlilDetayPenceresiAc());

        tahlilUst.add(lblTahlilBaslik, BorderLayout.WEST);
        tahlilUst.add(btnTahlilAc, BorderLayout.EAST);

        lblTahlilAciklama = new JLabel(
                "<html><div style='line-height:1.4'>Tahlil sonuçlarınızı ve fazla/az değer uyarılarınızı renkli grafiklerle "
                        + "incelemek için <b>Tahlil Panelini Aç</b> butonuna tıklayınız.</div></html>"
        );
        lblTahlilAciklama.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        MouseAdapter tahlilAcDinleyici = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                tahlilDetayPenceresiAc();
            }
        };
        tahlilKart.addMouseListener(tahlilAcDinleyici);
        lblTahlilAciklama.addMouseListener(tahlilAcDinleyici);

        tahlilKart.add(tahlilUst, BorderLayout.NORTH);
        tahlilKart.add(lblTahlilAciklama, BorderLayout.CENTER);

        icerik.add(ozetSatir);
        icerik.add(Box.createVerticalStrut(12));
        icerik.add(rutinKart);
        icerik.add(Box.createVerticalStrut(12));
        icerik.add(aracSatir);
        icerik.add(Box.createVerticalStrut(12));
        icerik.add(tahlilKart);

        JScrollPane scroll = new JScrollPane(icerik);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        return scroll;
    }

    private void havaSec(String kategori) {
        for (String[] secenek : HAVA_SECENEKLERI) {
            if (secenek[0].equals(kategori)) {
                lblHavaBaslik.setText(secenek[0]);
                lblHavaOneri.setText("<html><div style='line-height:1.45'>" + secenek[1] + "</div></html>");
                havaSembolPanel.setDurum(secenek[0]);
                havaSembolPanel.repaint();
                return;
            }
        }
    }

    private Object[][] ornekTahlilVerileri() {
        return new Object[][]{
                {"Hemoglobin (HGB)", 11.4, 12.0, 16.0, "g/dL", "Hemoglobin değeriniz AZ; halsizlik/kansızlık yönünden dikkat edin."},
                {"Açlık Kan Şekeri", 92.0, 70.0, 100.0, "mg/dL", "Açlık kan şekeriniz NORMAL referans aralığında."},
                {"LDL Kolesterol", 148.0, 0.0, 130.0, "mg/dL", "LDL kolesterolünüz FAZLA; yağlı ve şekerli gıdalara lütfen dikkat edin."},
                {"Vitamin D", 18.5, 30.0, 100.0, "ng/mL", "Vitamin D düzeyiniz AZ; doktor kontrolünde takviye değerlendiriniz."},
                {"Trigiserit", 115.0, 0.0, 150.0, "mg/dL", "Trigiserit değeriniz NORMAL aralıkta."}
        };
    }

    private JPanel tahlilGrafikPaneliOlustur() {
        JPanel liste = new JPanel();
        liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
        liste.setOpaque(false);

        for (Object[] t : ornekTahlilVerileri()) {
            liste.add(tahlilSatiriOlustur(
                    (String) t[0],
                    (double) t[1],
                    (double) t[2],
                    (double) t[3],
                    (String) t[4],
                    (String) t[5]
            ));
            liste.add(Box.createVerticalStrut(10));
        }
        return liste;
    }

    private JPanel tahlilSatiriOlustur(
            String ad,
            double deger,
            double min,
            double max,
            String birim,
            String mesaj
    ) {
        Color durumRengi;
        Color durumMetinRengi;
        String durumEtiketi;
        if (deger < min) {
            durumRengi = new Color(56, 189, 248);
            durumMetinRengi = TemaYoneticisi.durumTurkuazMetin();
            durumEtiketi = "AZ";
        } else if (deger > max) {
            durumRengi = new Color(239, 68, 68);
            durumMetinRengi = TemaYoneticisi.durumKirmiziMetin();
            durumEtiketi = "FAZLA";
        } else {
            durumRengi = new Color(16, 185, 129);
            durumMetinRengi = TemaYoneticisi.durumYesilMetin();
            durumEtiketi = "NORMAL";
        }

        double ustSinir = Math.max(max * 1.25, deger * 1.15);
        double oran = ustSinir <= 0 ? 0.5 : Math.max(0.10, Math.min(1.0, deger / ustSinir));

        JPanel satir = new JPanel(new BorderLayout(8, 3));
        satir.setOpaque(false);

        JLabel lblAd = new JLabel(ad + ": " + deger + " " + birim);
        lblAd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAd.setForeground(TemaYoneticisi.birincilMetin());
        lblAd.setPreferredSize(new Dimension(185, 20));

        JPanel bar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                g2.setColor(TemaYoneticisi.kartIkincil());
                g2.fillRoundRect(0, 2, w, h - 4, 8, 8);

                int dolu = (int) Math.round(w * oran);
                g2.setColor(durumRengi);
                g2.fillRoundRect(0, 2, dolu, h - 4, 8, 8);

                g2.setColor(TemaYoneticisi.kontrastliMetin(durumRengi));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g2.drawString(durumEtiketi + " (" + min + "-" + max + " " + birim + ")", 8, h - 5);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(230, 20));

        JLabel lblUyari = new JLabel(mesaj);
        lblUyari.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblUyari.setForeground(durumMetinRengi);

        JPanel ustKisim = new JPanel(new BorderLayout(8, 0));
        ustKisim.setOpaque(false);
        ustKisim.add(lblAd, BorderLayout.WEST);
        ustKisim.add(bar, BorderLayout.CENTER);

        satir.add(ustKisim, BorderLayout.CENTER);
        satir.add(lblUyari, BorderLayout.SOUTH);
        return satir;
    }

    private void tahlilDetayPenceresiAc() {
        JDialog dialog = new JDialog(this, "Tahlil Sonuçları & Değerlendirme Paneli", true);
        dialog.setSize(760, 460);
        dialog.setLocationRelativeTo(this);

        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(12, 12));
        kart.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblBaslik = new JLabel("Tahlil Sonuçları — Fazla / Az / Normal Grafik Analizi");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBaslik.setForeground(TemaYoneticisi.birincilMetin());

        JScrollPane scroll = new JScrollPane(tahlilGrafikPaneliOlustur());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);

        ButonTasarimi btnKapat = new ButonTasarimi("Kapat", TemaYoneticisi.anaVurgu());
        btnKapat.addActionListener(e -> dialog.dispose());

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        alt.setOpaque(false);
        alt.add(btnKapat);

        kart.add(lblBaslik, BorderLayout.NORTH);
        kart.add(scroll, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);

        dialog.setContentPane(kart);
        dialog.setVisible(true);
    }

    private void vkiHesaplamaPenceresiAc() {
        JDialog dialog = new JDialog(this, "Vücut Kitle İndeksi (VKİ) Hesapla", true);
        dialog.setSize(420, 270);
        dialog.setLocationRelativeTo(this);

        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(12, 12));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblBaslik = new JLabel("Boy ve Kilo Bilgilerini Giriniz");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBaslik.setForeground(TemaYoneticisi.birincilMetin());

        JPanel form = new JPanel(new GridLayout(2, 2, 10, 10));
        form.setOpaque(false);

        JLabel lblBoy = new JLabel("Boy (cm):");
        lblBoy.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblBoy.setForeground(TemaYoneticisi.birincilMetin());

        MetinKutusuTasarimi txtBoy = new MetinKutusuTasarimi("Örn: 165");
        txtBoy.setText(String.format(Locale.US, "%.1f", boyCm));
        txtBoy.temaUygula();

        JLabel lblKilo = new JLabel("Kilo (kg):");
        lblKilo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblKilo.setForeground(TemaYoneticisi.birincilMetin());

        MetinKutusuTasarimi txtKilo = new MetinKutusuTasarimi("Örn: 58");
        txtKilo.setText(String.format(Locale.US, "%.1f", kiloKg));
        txtKilo.temaUygula();

        form.add(lblBoy);
        form.add(txtBoy);
        form.add(lblKilo);
        form.add(txtKilo);

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        alt.setOpaque(false);

        ButonTasarimi btnHesapla = new ButonTasarimi("Hesapla ve Uygula", TemaYoneticisi.basari());
        btnHesapla.addActionListener(e -> {
            try {
                double yeniBoy = Double.parseDouble(txtBoy.getText().trim().replace(',', '.'));
                double yeniKilo = Double.parseDouble(txtKilo.getText().trim().replace(',', '.'));
                if (yeniBoy < 80 || yeniBoy > 250 || yeniKilo < 20 || yeniKilo > 300) {
                    AcilirBildirim.goster(
                            dialog,
                            "Geçersiz Değer",
                            "Lütfen geçerli bir boy (80-250 cm) ve kilo (20-300 kg) giriniz.",
                            AcilirBildirim.Tur.UYARI
                    );
                    return;
                }
                boyCm = yeniBoy;
                kiloKg = yeniKilo;
                vkiDeger = hesaplaVki(boyCm, kiloKg);
                hedefSuLitre = GUNLUK_HEDEF_LITRE;
                if (icilenSuLitre > MAX_MATARA_LITRE) {
                    icilenSuLitre = MAX_MATARA_LITRE;
                }
                guncelleEkranVerileri();
                dialog.dispose();
                AcilirBildirim.goster(
                        this,
                        "VKİ Güncellendi",
                        String.format(Locale.US, "Güncel VKİ değeriniz: %.1f (%s)", vkiDeger, vkiKategori(vkiDeger)),
                        vkiRengi(vkiDeger)
                );
            } catch (NumberFormatException ex) {
                AcilirBildirim.goster(
                        dialog,
                        "Hatalı Giriş",
                        "Boy ve kilo alanlarına sayısal değer giriniz.",
                        AcilirBildirim.Tur.HATA
                );
            }
        });

        ButonTasarimi btnIptal = new ButonTasarimi("İptal", TemaYoneticisi.kritik());
        btnIptal.addActionListener(e -> dialog.dispose());

        alt.add(btnIptal);
        alt.add(btnHesapla);

        kart.add(lblBaslik, BorderLayout.NORTH);
        kart.add(form, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);

        dialog.setContentPane(kart);
        dialog.setVisible(true);
    }

    private void suMiktariniDegistir(double fark) {
        double onceki = icilenSuLitre;
        double yeniMiktar = Math.round((onceki + fark) * 100.0) / 100.0;

        if (yeniMiktar < 0.0) {
            icilenSuLitre = 0.0;
            ikiLitreBildirimiGosterildi = false;
            AcilirBildirim.goster(
                    this,
                    "Matara Boş",
                    "Su miktarı 0.00 L altına düşemez.",
                    AcilirBildirim.Tur.BILGI
            );
            guncelleEkranVerileri();
            return;
        }

        if (fark > 0 && onceki >= MAX_MATARA_LITRE - 1e-6) {
            AcilirBildirim.goster(
                    this,
                    "Matara Kapasitesi Dolu (3.00 L)",
                    "3.00 L matara kapasitesine ulaştınız; 3.00 litreden fazla su eklenemez.",
                    AcilirBildirim.Tur.UYARI
            );
            return;
        }

        if (yeniMiktar > MAX_MATARA_LITRE) {
            yeniMiktar = MAX_MATARA_LITRE;
        }

        icilenSuLitre = yeniMiktar;

        if (icilenSuLitre < hedefSuLitre - 1e-6) {
            ikiLitreBildirimiGosterildi = false;
        }

        if (fark > 0
                && onceki < hedefSuLitre - 1e-6
                && icilenSuLitre >= hedefSuLitre - 1e-6
                && !ikiLitreBildirimiGosterildi) {
            ikiLitreBildirimiGosterildi = true;
            AcilirBildirim.goster(
                    this,
                    "Günlük İhtiyacınız Karşılandı",
                    String.format(
                            Locale.US,
                            "%.2f L günlük ihtiyacınız karşılandı! Dilerseniz %.2f L matara sınırına kadar ekstra su ekleyebilirsiniz.",
                            hedefSuLitre,
                            MAX_MATARA_LITRE
                    ),
                    AcilirBildirim.Tur.BILGI
            );
        } else if (fark > 0 && icilenSuLitre >= MAX_MATARA_LITRE - 1e-6) {
            AcilirBildirim.goster(
                    this,
                    "Maksimum Matara Sınırı (3.00 L)",
                    "3.00 L matara kapasitesine ulaştınız; bundan fazla ekleme yapılamaz.",
                    AcilirBildirim.Tur.UYARI
            );
        }

        guncelleEkranVerileri();
    }

    private void guncelleEkranVerileri() {
        String kategori = vkiKategori(vkiDeger);
        Color vkiRenk = vkiRengi(vkiDeger);

        lblGelisDeger.setText("06.12.2026 • Dahiliye & Check-Up");
        lblBoyKiloDeger.setText(String.format(Locale.US, "%.1f cm • %.1f kg", boyCm, kiloKg));
        lblVkiUstDeger.setText(String.format(Locale.US, "%.1f • %s", vkiDeger, kategori));

        kartVkiUst.setOzelKenarlikRengi(vkiRenk);

        lblRutinMetin.setText(
                "<html><div style='line-height:1.45'>Bugünkü Hatırlatıcı: Vitamin D3 ve Omega-3 takviyenizi "
                        + "öğün sonrası almayı unutmayınız; günlük su hedefiniz <b>"
                        + String.format(Locale.US, "%.2f L", hedefSuLitre)
                        + "</b>'dir (Matara kapasitesi: <b>3.00 L</b>).</div></html>"
        );

        vkiRadarPanel.setVkiDeger(vkiDeger);
        vkiRadarPanel.repaint();

        lblVkiDurumEtiket.setText(kategori);
        lblVkiDurumEtiket.setForeground(vkiRenk);
        lblVkiSayiAlt.setText(String.format(Locale.US, "Güncel VKİ: %.1f kg/m²", vkiDeger));

        mataraPanel.setDegerler(icilenSuLitre, hedefSuLitre, MAX_MATARA_LITRE);
        mataraPanel.repaint();

        double kalanHedefLitre = Math.max(0.0, hedefSuLitre - icilenSuLitre);
        double ekstraLitre = Math.max(0.0, icilenSuLitre - hedefSuLitre);
        int icilenBardak = (int) Math.round(icilenSuLitre / ADIM_SU_LITRE);
        int hedefBardak = (int) Math.round(hedefSuLitre / ADIM_SU_LITRE);

        String durumSatiri = icilenSuLitre >= hedefSuLitre - 1e-6
                ? "<span style='color:#10B981'><b>Günlük 2.00 L Hedef Karşılandı</b></span> (Ekstra: +"
                + String.format(Locale.US, "%.2f L", ekstraLitre) + ")"
                : "<b>Hedefe Kalan:</b> " + String.format(Locale.US, "%.2f L", kalanHedefLitre);

        lblSuOzet.setText(
                "<html><div style='line-height:1.5'>"
                        + "<b>Günlük Hedef:</b> " + String.format(Locale.US, "%.2f L", hedefSuLitre) + " (" + hedefBardak + " x 0.25L)<br>"
                        + "<b>İçilen:</b> " + String.format(Locale.US, "%.2f L", icilenSuLitre) + " (" + icilenBardak + " x 0.25L)<br>"
                        + durumSatiri + "<br>"
                        + "<b>Matara Ölçeği:</b> 0.00 – 3.00 L"
                        + "</div></html>"
        );

        int azSayisi = 0;
        int fazlaSayisi = 0;
        int normalSayisi = 0;
        for (Object[] t : ornekTahlilVerileri()) {
            double d = (double) t[1];
            double min = (double) t[2];
            double max = (double) t[3];
            if (d < min) azSayisi++;
            else if (d > max) fazlaSayisi++;
            else normalSayisi++;
        }

        lblTahlilAciklama.setText(
                "<html><div style='line-height:1.4'>"
                        + "<b>Güncel Tahlil Özeti:</b> " + normalSayisi + " Normal, "
                        + azSayisi + " Az (HGB, Vitamin D), "
                        + fazlaSayisi + " Fazla (LDL Kolesterol) • "
                        + "Detaylı grafik ve öneriler için <b>Tahlil Panelini Aç</b> butonuna tıklayınız."
                        + "</div></html>"
        );

        saglikVerileriniKaydet();
    }

    private double hesaplaVki(double boy, double kilo) {
        double metre = boy / 100.0;
        return Math.round((kilo / (metre * metre)) * 10.0) / 10.0;
    }

    private String vkiKategori(double vki) {
        if (vki < 18.5) return "Zayıf";
        if (vki < 25.0) return "Normal";
        if (vki < 30.0) return "Hafif Kilolu";
        return "Obez";
    }

    private Color vkiRengi(double vki) {
        if (vki < 18.5) return TemaYoneticisi.anaVurgu();
        if (vki < 25.0) return TemaYoneticisi.basari();
        if (vki < 30.0) return TemaYoneticisi.uyari();
        return TemaYoneticisi.kritik();
    }

    private String rolTurkce(String rol) {
        if (rol == null) return "";
        String r = rol.trim().toLowerCase(new Locale("tr", "TR"));
        if (r.contains("yönetici") || r.contains("yonetici") || r.equals("admin")) {
            return "Yönetici";
        }
        if (r.contains("hasta")) {
            return "Hasta";
        }
        return rol;
    }

    private void temaUygula() {
        btnTema.setText(TemaYoneticisi.isKaranlikMod() ? "Açık Mod" : "Koyu Mod");
        Color metin = TemaYoneticisi.birincilMetin();
        Color ikincil = TemaYoneticisi.ikincilMetin();
        Color vurgu = TemaYoneticisi.isKaranlikMod() ? new Color(125, 211, 252) : TemaYoneticisi.anaVurgu();

        if (kartGelis != null) kartGelis.setOzelArkaPlanRengi(TemaYoneticisi.panelMavi());
        if (kartBoyKilo != null) kartBoyKilo.setOzelArkaPlanRengi(TemaYoneticisi.panelLavanta());
        if (kartVkiUst != null) kartVkiUst.setOzelArkaPlanRengi(TemaYoneticisi.panelNane());
        if (rutinKart != null) rutinKart.setOzelArkaPlanRengi(TemaYoneticisi.panelGulKurusu());
        if (vkiKart != null) vkiKart.setOzelArkaPlanRengi(TemaYoneticisi.panelTurkuaz());
        if (havaKart != null) havaKart.setOzelArkaPlanRengi(TemaYoneticisi.panelAmber());
        if (suKart != null) suKart.setOzelArkaPlanRengi(TemaYoneticisi.panelDenizYesili());
        if (tahlilKart != null) tahlilKart.setOzelArkaPlanRengi(TemaYoneticisi.panelIndigo());

        lblUstBaslik.setForeground(metin);
        lblMarkaAd.setForeground(metin);
        lblVkiKartBaslik.setForeground(metin);
        lblHavaKonum.setForeground(ikincil);
        if (cmbHava != null) {
            cmbHava.setBackground(TemaYoneticisi.inputArkaPlan());
            cmbHava.setForeground(metin);
        }
        lblSuBaslik.setForeground(metin);
        lblKullaniciBilgi.setForeground(vurgu);

        lblGelisBaslik.setForeground(ikincil);
        lblBoyBaslik.setForeground(ikincil);
        lblVkiBaslik.setForeground(ikincil);

        lblGelisDeger.setForeground(metin);
        lblBoyKiloDeger.setForeground(metin);
        lblVkiUstDeger.setForeground(metin);
        lblVkiSayiAlt.setForeground(TemaYoneticisi.isKaranlikMod() ? Color.WHITE : ikincil);
        lblRutinBaslik.setForeground(metin);
        lblRutinMetin.setForeground(metin);
        lblHavaBaslik.setForeground(metin);
        lblHavaOneri.setForeground(metin);
        lblSuOzet.setForeground(metin);
        lblTahlilBaslik.setForeground(metin);
        lblTahlilAciklama.setForeground(metin);

        if (btnAkilliAsistan instanceof ButonTasarimi) {
            ((ButonTasarimi) btnAkilliAsistan).setTemelRenk(TemaYoneticisi.asistanVurgu());
        }
        menuButonRenginiAyarla(btnAnaEkran, TemaYoneticisi.basari());
        menuButonRenginiAyarla(btnRandevu, TemaYoneticisi.anaVurgu());
        menuButonRenginiAyarla(btnDoktorlar, TemaYoneticisi.morVurgu());
        menuButonRenginiAyarla(btnHaberler, TemaYoneticisi.uyari());
        menuButonRenginiAyarla(btnIletisim, TemaYoneticisi.turkuazVurgu());
        menuButonRenginiAyarla(btnSikSorulanlar, TemaYoneticisi.indigoVurgu());
        menuButonRenginiAyarla(btnIslemGecmisi, TemaYoneticisi.mercanVurgu());
        menuButonRenginiAyarla(btnRaporlar, TemaYoneticisi.turuncuVurgu());
        menuButonRenginiAyarla(btnYorumlar, TemaYoneticisi.camgobegiVurgu());
        menuButonRenginiAyarla(btnYoneticiTakvimi, TemaYoneticisi.takvimVurgu());
        if (doktorlarPaneli != null) doktorlarPaneli.temaUygula();
        if (haberlerPaneli != null) haberlerPaneli.temaUygula();
        if (sikSorulanSorularPaneli != null) sikSorulanSorularPaneli.temaUygula();
        if (islemGecmisiPaneli != null) islemGecmisiPaneli.temaUygula();
        if (raporPaneli != null) raporPaneli.temaUygula();
        if (iletisimPaneli != null) {
            iletisimPaneli.temaUygula();
        }
        if (randevuPaneli != null) {
            randevuPaneli.temaUygula();
        }
        if (akilliAsistanPaneli != null) akilliAsistanPaneli.temaUygula();
        if (yorumlarPaneli != null) yorumlarPaneli.temaUygula();
        if (yoneticiTakvimPaneli != null) yoneticiTakvimPaneli.temaUygula();

        revalidate();
        repaint();
    }

    private void menuButonRenginiAyarla(JButton buton, Color renk) {
        if (buton instanceof ButonTasarimi) {
            ((ButonTasarimi) buton).setTemelRenk(renk);
        }
    }

    private static class VkiRadarPanel extends JPanel {
        private double vki = 21.3;

        VkiRadarPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(220, 125));
        }

        void setVkiDeger(double vki) {
            this.vki = vki;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int cap = Math.min(w - 32, (h - 14) * 2);
            cap = Math.max(110, cap);

            int x = (w - cap) / 2;
            int y = h - 10 - cap / 2;
            int kalinlik = 16;

            g2.setStroke(new BasicStroke(kalinlik, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));

            int zayifSiniri = vkiAciDerecesi(18.5);
            int normalSiniri = vkiAciDerecesi(25.0);
            int fazlaSiniri = vkiAciDerecesi(30.0);

            g2.setColor(TemaYoneticisi.anaVurgu());
            g2.drawArc(x, y, cap, cap, zayifSiniri, 180 - zayifSiniri);

            g2.setColor(TemaYoneticisi.basari());
            g2.drawArc(x, y, cap, cap, normalSiniri, zayifSiniri - normalSiniri);

            g2.setColor(TemaYoneticisi.uyari());
            g2.drawArc(x, y, cap, cap, fazlaSiniri, normalSiniri - fazlaSiniri);

            g2.setColor(TemaYoneticisi.kritik());
            g2.drawArc(x, y, cap, cap, 0, fazlaSiniri);

            double oran = Math.max(0.0, Math.min(1.0, (vki - 14.0) / 26.0));
            double aciDeg = 180.0 - (oran * 180.0);
            double aciRad = Math.toRadians(aciDeg);

            int cx = x + cap / 2;
            int cy = y + cap / 2;
            int ibreUzunluk = cap / 2 - 6;

            int ix = cx + (int) Math.round(Math.cos(aciRad) * ibreUzunluk);
            int iy = cy - (int) Math.round(Math.sin(aciRad) * ibreUzunluk);

            g2.setColor(TemaYoneticisi.birincilMetin());
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx, cy, ix, iy);

            g2.setColor(TemaYoneticisi.morVurgu());
            g2.fillOval(cx - 6, cy - 6, 12, 12);

            g2.dispose();
        }

        private int vkiAciDerecesi(double deger) {
            double oran = Math.max(0.0, Math.min(1.0, (deger - 14.0) / 26.0));
            return (int) Math.round(180.0 - oran * 180.0);
        }
    }

    private static class HavaSembolPanel extends JPanel {
        private String durum = "Güneşli / Açık";

        HavaSembolPanel() {
            setOpaque(false);
        }

        void setDurum(String durum) {
            this.durum = durum;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int cx = w / 2;
            int cy = h / 2;

            if (durum.startsWith("Güneşli")) {
                int r = Math.min(w, h) / 4;
                g2.setColor(new Color(245, 158, 11));
                g2.fillOval(cx - r, cy - r, r * 2, r * 2);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = 0; i < 8; i++) {
                    double aci = Math.toRadians(i * 45.0);
                    int x1 = cx + (int) Math.round(Math.cos(aci) * (r + 3));
                    int y1 = cy + (int) Math.round(Math.sin(aci) * (r + 3));
                    int x2 = cx + (int) Math.round(Math.cos(aci) * (r + 8));
                    int y2 = cy + (int) Math.round(Math.sin(aci) * (r + 8));
                    g2.drawLine(x1, y1, x2, y2);
                }
            } else if (durum.startsWith("Parçalı")) {
                g2.setColor(new Color(245, 158, 11));
                g2.fillOval(cx - 20, cy - 22, 25, 25);
                bulutCiz(g2, cx - 5, cy + 1, new Color(203, 213, 225));
            } else if (durum.startsWith("Bulutlu")) {
                bulutCiz(g2, cx, cy - 2, new Color(148, 163, 184));
            } else if (durum.startsWith("Yağmurlu")) {
                bulutCiz(g2, cx, cy - 5, new Color(148, 163, 184));
                g2.setColor(new Color(56, 189, 248));
                yagmurCiz(g2, cx, cy + 14);
            } else if (durum.startsWith("Karlı")) {
                bulutCiz(g2, cx, cy - 7, new Color(148, 163, 184));
                g2.setColor(new Color(96, 165, 250));
                for (int i = -1; i <= 1; i++) g2.fillOval(cx + i * 13 - 3, cy + 13, 6, 6);
            } else if (durum.startsWith("Fırtınalı")) {
                bulutCiz(g2, cx, cy - 7, new Color(100, 116, 139));
                g2.setColor(new Color(250, 204, 21));
                int[] xs = {cx + 2, cx - 5, cx + 1, cx - 2, cx + 9, cx + 3};
                int[] ys = {cy + 8, cy + 18, cy + 18, cy + 29, cy + 15, cy + 15};
                g2.fillPolygon(xs, ys, xs.length);
            } else if (durum.startsWith("Sisli")) {
                g2.setColor(new Color(148, 163, 184));
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = -1; i <= 1; i++) g2.drawLine(cx - 24, cy + i * 10, cx + 24, cy + i * 10);
            } else {
                g2.setColor(new Color(129, 140, 248));
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx - 24, cy - 8, cx + 22, cy - 8);
                g2.drawLine(cx - 17, cy + 2, cx + 20, cy + 2);
                g2.drawLine(cx - 22, cy + 12, cx + 12, cy + 12);
            }

            g2.dispose();
        }

        private void bulutCiz(Graphics2D g2, int cx, int cy, Color renk) {
            g2.setColor(renk);
            g2.fillRoundRect(cx - 25, cy - 1, 50, 20, 16, 16);
            g2.fillOval(cx - 16, cy - 14, 24, 25);
            g2.fillOval(cx - 2, cy - 19, 28, 29);
        }

        private void yagmurCiz(Graphics2D g2, int cx, int cy) {
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(cx - 17, cy, cx - 20, cy + 9);
            g2.drawLine(cx, cy, cx - 3, cy + 9);
            g2.drawLine(cx + 17, cy, cx + 14, cy + 9);
        }
    }

    private static class MataraPanel extends JPanel {
        private double icilen = 1.0;
        private double hedef = 2.0;
        private double kapasite = 3.0;

        MataraPanel() {
            setOpaque(false);
        }

        void setDegerler(double icilen, double hedef, double kapasite) {
            this.icilen = icilen;
            this.hedef = hedef;
            this.kapasite = kapasite;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int h = getHeight();

            int kapakGen = 26;
            int kapakYuk = 12;
            int mataraX = 14;
            int mataraY = 22;
            int mataraW = 54;
            int mataraH = Math.max(80, h - mataraY - 12);

            g2.setColor(TemaYoneticisi.morVurgu());
            g2.fillRoundRect(mataraX + (mataraW - kapakGen) / 2, mataraY - kapakYuk + 2, kapakGen, kapakYuk, 6, 6);

            double oran = Math.max(0.0, Math.min(1.0, icilen / kapasite));
            int doluH = (int) Math.round((mataraH - 4) * oran);
            int doluY = mataraY + mataraH - 2 - doluH;

            g2.setColor(icilen >= hedef - 1e-6 ? new Color(16, 185, 129) : new Color(14, 165, 233));
            g2.fillRoundRect(mataraX + 2, doluY, mataraW - 4, Math.max(0, doluH), 12, 12);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            int adimSayisi = (int) Math.round(kapasite / 0.25);
            for (int i = 1; i <= adimSayisi; i++) {
                double litre = i * 0.25;
                double seviyeOran = litre / kapasite;
                int cizgiY = mataraY + mataraH - (int) Math.round(mataraH * seviyeOran);

                boolean ikiLitreHedef = Math.abs(litre - hedef) < 1e-6;
                boolean yarimLitre = Math.abs((litre * 2.0) - Math.round(litre * 2.0)) < 1e-6;

                if (ikiLitreHedef) {
                    g2.setColor(new Color(245, 158, 11));
                    g2.setStroke(new BasicStroke(2.2f));
                    g2.drawLine(mataraX - 4, cizgiY, mataraX + mataraW + 4, cizgiY);
                } else if (yarimLitre) {
                    g2.setColor(TemaYoneticisi.birincilMetin());
                    g2.setStroke(new BasicStroke(1.3f));
                    g2.drawLine(mataraX + 3, cizgiY, mataraX + mataraW - 3, cizgiY);
                } else {
                    g2.setColor(TemaYoneticisi.ikincilMetin());
                    g2.setStroke(new BasicStroke(1.0f));
                    g2.drawLine(mataraX + 6, cizgiY, mataraX + mataraW - 6, cizgiY);
                }

                if (Math.abs(litre - 3.0) < 1e-6
                        || Math.abs(litre - 2.0) < 1e-6
                        || Math.abs(litre - 1.5) < 1e-6
                        || Math.abs(litre - 1.0) < 1e-6) {
                    g2.setColor(ikiLitreHedef ? TemaYoneticisi.durumAltinMetin() : TemaYoneticisi.birincilMetin());
                    g2.drawString(String.format(Locale.US, "%.1fL", litre), mataraX + mataraW + 8, cizgiY + 4);
                }
            }

            g2.setColor(TemaYoneticisi.kartKenarlik());
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(mataraX, mataraY, mataraW, mataraH, 14, 14);

            g2.dispose();
        }
    }
}