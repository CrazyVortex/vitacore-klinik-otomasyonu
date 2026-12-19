package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.TemaYoneticisi;
import bilesenler.AcilirBildirim;
import model.Kullanici;
import model.Randevu;
import servis.RandevuServisi;
import servis.VeriDeposu;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.lang.reflect.Method;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class YoneticiTakvimPaneli extends JPanel {
    private static final Locale TR = new Locale("tr", "TR");
    private static final DateTimeFormatter GUN_BASLIK_FORMAT = DateTimeFormatter.ofPattern("dd MMMM yyyy, EEEE", TR);

    // Gri içermeyen canlı renk paleti
    private static final Color RENK_MAVI = new Color(37, 99, 235);
    private static final Color RENK_TURKUAZ = new Color(6, 182, 212);
    private static final Color RENK_MOR = new Color(124, 58, 237);
    private static final Color RENK_ZUMRUT = new Color(16, 185, 129);
    private static final Color RENK_TURUNCU = new Color(234, 88, 12);
    private static final Color RENK_MERCAN = new Color(225, 29, 72);
    private static final Color RENK_ALTIN = new Color(245, 158, 11);

    private final Kullanici aktifKullanici;
    private final RandevuServisi randevuServisi = new RandevuServisi();

    private YearMonth aktifAy;
    private LocalDate seciliGun;

    private JLabel lblAyYil;
    private JComboBox<Integer> cmbYil;
    private JPanel takvimIzgaraPaneli;

    private JLabel lblDetayGunBaslik;
    private JLabel lblDetayOzelGun;
    private JPanel gunRandevuListesiPaneli;
    private JScrollPane listeScroll;
    private JTextArea txtDetayRapor;
    private JScrollPane raporScroll;
    private JTextArea txtYoneticiNotu;
    private JScrollPane notScroll;
    private JPanel lejantPaneli;
    private JSplitPane takvimDetayBolmesi;
    private final List<JLabel> haftaGunEtiketleri = new ArrayList<>();

    private final Map<String, String> ozelGunler = ozelGunleriOlustur();
    private final Map<LocalDate, String> yoneticiNotlari = ornekYoneticiNotlariniOlustur();
    private final List<TakvimKaydi> ekKayitlar = ornekTakvimKayitlariniOlustur();

    public YoneticiTakvimPaneli(Kullanici aktifKullanici) {
        this.aktifKullanici = aktifKullanici;
        this.aktifAy = YearMonth.now();
        this.seciliGun = LocalDate.now();

        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        setBorder(new EmptyBorder(10, 14, 10, 14));

        add(ustTakvimBarOlustur(), BorderLayout.NORTH);
        add(anaTakvimVeDetayOlustur(), BorderLayout.CENTER);
        add(altLejantOlustur(), BorderLayout.SOUTH);

        takvimiCiz();
        gunDetayiniGuncelle();
        temaUygula();
    }

    private JPanel ustTakvimBarOlustur() {
        KartPanelTasarimi bar = new KartPanelTasarimi(new BorderLayout(12, 0));
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));

        JPanel solGezinme = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        solGezinme.setOpaque(false);

        ButonTasarimi btnOncekiYil = new ButonTasarimi("<< Yıl", RENK_MAVI);
        btnOncekiYil.addActionListener(e -> {
            aktifAy = aktifAy.minusYears(1);
            yilSeciciSenkronla();
            takvimiCiz();
        });

        ButonTasarimi btnOncekiAy = new ButonTasarimi("< Ay", RENK_MOR);
        btnOncekiAy.addActionListener(e -> {
            aktifAy = aktifAy.minusMonths(1);
            yilSeciciSenkronla();
            takvimiCiz();
        });

        lblAyYil = new JLabel("", SwingConstants.CENTER);
        lblAyYil.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblAyYil.setPreferredSize(new Dimension(175, 34));

        ButonTasarimi btnSonrakiAy = new ButonTasarimi("Ay >", RENK_MOR);
        btnSonrakiAy.addActionListener(e -> {
            aktifAy = aktifAy.plusMonths(1);
            yilSeciciSenkronla();
            takvimiCiz();
        });

        ButonTasarimi btnSonrakiYil = new ButonTasarimi("Yıl >>", RENK_MAVI);
        btnSonrakiYil.addActionListener(e -> {
            aktifAy = aktifAy.plusYears(1);
            yilSeciciSenkronla();
            takvimiCiz();
        });

        solGezinme.add(btnOncekiYil);
        solGezinme.add(btnOncekiAy);
        solGezinme.add(lblAyYil);
        solGezinme.add(btnSonrakiAy);
        solGezinme.add(btnSonrakiYil);

        JPanel sagSecim = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sagSecim.setOpaque(false);

        JLabel lblYilSec = new JLabel("Yıl:");
        lblYilSec.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblYilSec.setForeground(TemaYoneticisi.birincilMetin());

        int temelYil = Math.max(2024, LocalDate.now().getYear() - 3);
        Integer[] yillar = new Integer[11];
        for (int i = 0; i < yillar.length; i++) {
            yillar[i] = temelYil + i;
        }
        cmbYil = new JComboBox<>(yillar);
        cmbYil.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cmbYil.setPreferredSize(new Dimension(92, 34));
        cmbYil.addActionListener(e -> {
            Object secilen = cmbYil.getSelectedItem();
            if (secilen instanceof Integer) {
                int yil = (Integer) secilen;
                if (aktifAy.getYear() != yil) {
                    aktifAy = YearMonth.of(yil, aktifAy.getMonthValue());
                    takvimiCiz();
                }
            }
        });

        sagSecim.add(lblYilSec);
        sagSecim.add(cmbYil);

        bar.add(solGezinme, BorderLayout.WEST);
        bar.add(sagSecim, BorderLayout.EAST);

        yilSeciciSenkronla();
        return bar;
    }

    private Component anaTakvimVeDetayOlustur() {
        JPanel anaPanel = new JPanel(new BorderLayout(12, 0));
        anaPanel.setOpaque(false);

        KartPanelTasarimi takvimKart = new KartPanelTasarimi(new BorderLayout(8, 8));
        takvimKart.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel gunBaslikSatiri = new JPanel(new GridLayout(1, 7, 8, 0));
        gunBaslikSatiri.setOpaque(false);
        String[] gunler = {"Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar"};
        haftaGunEtiketleri.clear();
        for (int i = 0; i < gunler.length; i++) {
            JLabel lbl = new JLabel(gunler[i], SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            haftaGunEtiketleri.add(lbl);
            gunBaslikSatiri.add(lbl);
        }

        takvimIzgaraPaneli = new JPanel(new GridLayout(6, 7, 8, 8));
        takvimIzgaraPaneli.setOpaque(false);

        takvimKart.add(gunBaslikSatiri, BorderLayout.NORTH);
        takvimKart.add(takvimIzgaraPaneli, BorderLayout.CENTER);

        KartPanelTasarimi detayKart = new KartPanelTasarimi(new BorderLayout(8, 8));
        detayKart.setPreferredSize(new Dimension(340, 0));
        detayKart.setMinimumSize(new Dimension(290, 0));
        takvimKart.setMinimumSize(new Dimension(420, 0));
        detayKart.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel detayUst = new JPanel();
        detayUst.setLayout(new BoxLayout(detayUst, BoxLayout.Y_AXIS));
        detayUst.setOpaque(false);

        lblDetayGunBaslik = new JLabel();
        lblDetayGunBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblDetayGunBaslik.setAlignmentX(LEFT_ALIGNMENT);

        lblDetayOzelGun = new JLabel();
        lblDetayOzelGun.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDetayOzelGun.setAlignmentX(LEFT_ALIGNMENT);

        detayUst.add(lblDetayGunBaslik);
        detayUst.add(Box.createVerticalStrut(4));
        detayUst.add(lblDetayOzelGun);

        gunRandevuListesiPaneli = new JPanel();
        gunRandevuListesiPaneli.setLayout(new BoxLayout(gunRandevuListesiPaneli, BoxLayout.Y_AXIS));
        gunRandevuListesiPaneli.setOpaque(false);

        listeScroll = new JScrollPane(gunRandevuListesiPaneli);
        listeScroll.setOpaque(false);
        listeScroll.getViewport().setOpaque(false);
        listeScroll.setBorder(gunlukRandevuKenarligiOlustur());

        txtDetayRapor = new JTextArea(4, 20);
        txtDetayRapor.setEditable(false);
        txtDetayRapor.setLineWrap(true);
        txtDetayRapor.setWrapStyleWord(true);
        txtDetayRapor.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        raporScroll = new JScrollPane(txtDetayRapor);
        raporScroll.setPreferredSize(new Dimension(0, 96));
        raporScroll.setBorder(raporKenarligiOlustur());

        JPanel yoneticiNotPaneli = new JPanel(new BorderLayout(0, 6));
        yoneticiNotPaneli.setOpaque(false);

        txtYoneticiNotu = new JTextArea(3, 20);
        txtYoneticiNotu.setLineWrap(true);
        txtYoneticiNotu.setWrapStyleWord(true);
        txtYoneticiNotu.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        notScroll = new JScrollPane(txtYoneticiNotu);
        notScroll.setPreferredSize(new Dimension(0, 82));
        notScroll.setBorder(yoneticiNotKenarligiOlustur());

        JPanel notButonSatiri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        notButonSatiri.setOpaque(false);

        ButonTasarimi btnNotTemizle = new ButonTasarimi("Notu Sil", RENK_MERCAN);
        btnNotTemizle.addActionListener(e -> {
            boolean oncekiVarMi = yoneticiNotlari.containsKey(seciliGun);
            yoneticiNotlari.remove(seciliGun);
            txtYoneticiNotu.setText("");
            takvimiCiz();
            gunDetayiniGuncelle();
            AcilirBildirim.goster(
                    this,
                    oncekiVarMi ? "Not Silindi" : "Bilgi",
                    oncekiVarMi
                            ? seciliGun.format(GUN_BASLIK_FORMAT) + " tarihli yönetici notu silindi."
                            : "Bu tarih için silinecek kayıtlı bir yönetici notu bulunmuyor.",
                    oncekiVarMi ? AcilirBildirim.Tur.BILGI : AcilirBildirim.Tur.UYARI
            );
        });

        ButonTasarimi btnNotKaydet = new ButonTasarimi("Notu Kaydet", RENK_ZUMRUT);
        btnNotKaydet.addActionListener(e -> {
            String metin = txtYoneticiNotu.getText().trim();
            if (metin.isEmpty()) {
                yoneticiNotlari.remove(seciliGun);
                takvimiCiz();
                gunDetayiniGuncelle();
                AcilirBildirim.goster(
                        this,
                        "Not Boş",
                        "Kaydetmek için lütfen bir yönetici notu yazınız.",
                        AcilirBildirim.Tur.UYARI
                );
                return;
            }
            yoneticiNotlari.put(seciliGun, metin);
            takvimiCiz();
            gunDetayiniGuncelle();
            AcilirBildirim.goster(
                    this,
                    "Notunuz Kaydedildi",
                    seciliGun.format(GUN_BASLIK_FORMAT) + " tarihi için yönetici notunuz kaydedildi.",
                    AcilirBildirim.Tur.BASARI
            );
        });

        notButonSatiri.add(btnNotTemizle);
        notButonSatiri.add(btnNotKaydet);

        yoneticiNotPaneli.add(notScroll, BorderLayout.CENTER);
        yoneticiNotPaneli.add(notButonSatiri, BorderLayout.SOUTH);

        JPanel detayAltGrup = new JPanel(new BorderLayout(0, 8));
        detayAltGrup.setOpaque(false);
        detayAltGrup.add(listeScroll, BorderLayout.CENTER);

        JPanel altBirlesik = new JPanel(new BorderLayout(0, 8));
        altBirlesik.setOpaque(false);
        altBirlesik.add(raporScroll, BorderLayout.NORTH);
        altBirlesik.add(yoneticiNotPaneli, BorderLayout.SOUTH);

        detayAltGrup.add(altBirlesik, BorderLayout.SOUTH);

        detayKart.add(detayUst, BorderLayout.NORTH);
        detayKart.add(detayAltGrup, BorderLayout.CENTER);

        takvimDetayBolmesi = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, takvimKart, detayKart);
        takvimDetayBolmesi.setBorder(null);
        takvimDetayBolmesi.setOpaque(false);
        takvimDetayBolmesi.setContinuousLayout(true);
        takvimDetayBolmesi.setOneTouchExpandable(true);
        takvimDetayBolmesi.setDividerSize(8);
        takvimDetayBolmesi.setResizeWeight(0.66);
        takvimDetayBolmesi.setDividerLocation(0.66);
        anaPanel.add(takvimDetayBolmesi, BorderLayout.CENTER);
        return anaPanel;
    }

    private JPanel altLejantOlustur() {
        lejantPaneli = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 4));
        lejantPaneli.setOpaque(false);

        lejantPaneli.add(lejantKutusu(RENK_ZUMRUT, "Raporlu Gün"));
        lejantPaneli.add(lejantKutusu(RENK_TURUNCU, "Randevulu Gün"));
        lejantPaneli.add(lejantKutusu(RENK_ALTIN, "Yönetici Notlu Gün"));
        lejantPaneli.add(lejantKutusu(RENK_MERCAN, "Resmî / Millî Bayram"));
        lejantPaneli.add(lejantKutusu(RENK_MOR, "Özel Gün"));
        lejantPaneli.add(lejantKutusu(RENK_MAVI, "Seçili Gün"));

        return lejantPaneli;
    }

    private JPanel lejantKutusu(Color renk, String yazi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);

        JPanel kutu = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(renk);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 6, 6);
                g2.dispose();
            }
        };
        kutu.setOpaque(false);
        kutu.setPreferredSize(new Dimension(18, 18));

        JLabel lbl = new JLabel(yazi);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(TemaYoneticisi.birincilMetin());

        p.add(kutu);
        p.add(lbl);
        return p;
    }

    private javax.swing.border.Border gunlukRandevuKenarligiOlustur() {
        return BorderFactory.createTitledBorder(
                new LineBorder(RENK_TURKUAZ, 2, true),
                "Günlük Randevular",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 12),
                TemaYoneticisi.durumTurkuazMetin()
        );
    }

    private javax.swing.border.Border raporKenarligiOlustur() {
        return BorderFactory.createTitledBorder(
                new LineBorder(RENK_MOR, 2, true),
                "Rapor Bilgisi",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 12),
                TemaYoneticisi.kontrastliMetin(TemaYoneticisi.kartArkaPlan())
        );
    }

    private javax.swing.border.Border yoneticiNotKenarligiOlustur() {
        return BorderFactory.createTitledBorder(
                new LineBorder(RENK_ALTIN, 2, true),
                "Yönetici Notu",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 12),
                TemaYoneticisi.kontrastliMetin(TemaYoneticisi.kartArkaPlan())
        );
    }

    private void yilSeciciSenkronla() {
        if (cmbYil != null && !Integer.valueOf(aktifAy.getYear()).equals(cmbYil.getSelectedItem())) {
            cmbYil.setSelectedItem(aktifAy.getYear());
        }
    }

    private Map<LocalDate, List<TakvimKaydi>> kayitlariGuneGoreGrupla() {
        Map<LocalDate, List<TakvimKaydi>> harita = new HashMap<>();
        List<TakvimKaydi> tum = tumKayitlariTopla();
        tum.sort(Comparator.comparing((TakvimKaydi k) -> k.tarih)
                .thenComparing(k -> k.saat == null ? "" : k.saat));
        for (TakvimKaydi k : tum) {
            if (k.tarih != null) {
                harita.computeIfAbsent(k.tarih, x -> new ArrayList<>()).add(k);
            }
        }
        return harita;
    }

    private void takvimiCiz() {
        takvimIzgaraPaneli.removeAll();
        String ayAdi = aktifAy.getMonth().getDisplayName(TextStyle.FULL, TR);
        lblAyYil.setText(ayAdi.substring(0, 1).toUpperCase(TR) + ayAdi.substring(1) + " " + aktifAy.getYear());

        Map<LocalDate, List<TakvimKaydi>> gunKayitlari = kayitlariGuneGoreGrupla();
        LocalDate ayBasi = aktifAy.atDay(1);
        int bosluk = (ayBasi.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue() + 7) % 7;
        int gunSayisi = aktifAy.lengthOfMonth();
        boolean karanlik = TemaYoneticisi.isKaranlikMod();

        for (int i = 0; i < 42; i++) {
            int gunNo = i - bosluk + 1;
            if (gunNo < 1 || gunNo > gunSayisi) {
                JPanel bos = new JPanel();
                bos.setOpaque(true);
                bos.setBackground(karanlik ? new Color(15, 23, 42) : new Color(240, 249, 255));
                bos.setBorder(new LineBorder(RENK_TURKUAZ, 1, true));
                takvimIzgaraPaneli.add(bos);
                continue;
            }

            LocalDate tarih = aktifAy.atDay(gunNo);
            List<TakvimKaydi> oGun = gunKayitlari.getOrDefault(tarih, List.of());
            String ozelGun = ozelGunBul(tarih);
            boolean resmiBayram = resmiBayramMi(tarih);
            boolean raporVar = oGun.stream().anyMatch(k -> k.raporVar);
            boolean dolu = !oGun.isEmpty();
            boolean notVar = yoneticiNotlari.containsKey(tarih) && !yoneticiNotlari.get(tarih).isBlank();
            boolean secili = tarih.equals(seciliGun);

            Color cizgiRengi;
            int cizgiKalinligi;
            Color zemin;

            if (secili) {
                cizgiRengi = RENK_MAVI;
                cizgiKalinligi = 3;
                zemin = karanlik ? new Color(30, 64, 175) : new Color(219, 234, 254);
            } else if (raporVar) {
                cizgiRengi = RENK_ZUMRUT;
                cizgiKalinligi = 3;
                zemin = karanlik ? new Color(6, 78, 59) : new Color(209, 250, 229);
            } else if (dolu) {
                cizgiRengi = RENK_TURUNCU;
                cizgiKalinligi = 3;
                zemin = karanlik ? new Color(124, 45, 18) : new Color(255, 237, 213);
            } else if (notVar) {
                cizgiRengi = RENK_ALTIN;
                cizgiKalinligi = 3;
                zemin = karanlik ? new Color(120, 53, 15) : new Color(254, 243, 199);
            } else if (resmiBayram) {
                cizgiRengi = RENK_MERCAN;
                cizgiKalinligi = 3;
                zemin = karanlik ? new Color(136, 19, 55) : new Color(255, 228, 230);
            } else if (ozelGun != null) {
                cizgiRengi = RENK_MOR;
                cizgiKalinligi = 3;
                zemin = karanlik ? new Color(76, 29, 149) : new Color(237, 233, 254);
            } else {
                cizgiRengi = RENK_TURKUAZ;
                cizgiKalinligi = 1;
                zemin = karanlik ? new Color(15, 23, 42) : new Color(248, 250, 252);
            }

            JPanel kutu = new JPanel(new BorderLayout());
            kutu.setOpaque(true);
            kutu.setBackground(zemin);
            kutu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            kutu.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(cizgiRengi, cizgiKalinligi, true),
                    new EmptyBorder(6, 8, 6, 8)
            ));

            JLabel lblGun = new JLabel(String.valueOf(gunNo), SwingConstants.CENTER);
            lblGun.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblGun.setForeground(TemaYoneticisi.kontrastliMetin(zemin));

            kutu.add(lblGun, BorderLayout.CENTER);

            kutu.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    seciliGun = tarih;
                    takvimiCiz();
                    gunDetayiniGuncelle();
                }
            });

            takvimIzgaraPaneli.add(kutu);
        }

        takvimIzgaraPaneli.revalidate();
        takvimIzgaraPaneli.repaint();
    }

    private void gunDetayiniGuncelle() {
        lblDetayGunBaslik.setText(seciliGun.format(GUN_BASLIK_FORMAT));
        lblDetayGunBaslik.setForeground(TemaYoneticisi.birincilMetin());

        String ozelGun = ozelGunBul(seciliGun);
        if (ozelGun != null) {
            lblDetayOzelGun.setText(ozelGun);
            lblDetayOzelGun.setForeground(resmiBayramMi(seciliGun)
                    ? TemaYoneticisi.durumKirmiziMetin() : TemaYoneticisi.durumMorMetin());
        } else {
            lblDetayOzelGun.setText("Normal Klinik Günü");
            lblDetayOzelGun.setForeground(TemaYoneticisi.durumTurkuazMetin());
        }

        String kayitliNot = yoneticiNotlari.getOrDefault(seciliGun, "");
        if (txtYoneticiNotu != null) {
            txtYoneticiNotu.setText(kayitliNot);
        }

        gunRandevuListesiPaneli.removeAll();
        List<TakvimKaydi> gunKayitlari = kayitlariGuneGoreGrupla().getOrDefault(seciliGun, List.of());

        if (gunKayitlari.isEmpty()) {
            JLabel bos = new JLabel("Bu gün için randevu kaydı bulunmuyor.");
            bos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            bos.setForeground(TemaYoneticisi.ikincilMetin());
            bos.setBorder(new EmptyBorder(10, 8, 10, 8));
            gunRandevuListesiPaneli.add(bos);
            txtDetayRapor.setText("Bu güne ait rapor kaydı bulunmuyor.");
        } else {
            for (TakvimKaydi k : gunKayitlari) {
                JPanel kart = new JPanel(new BorderLayout(4, 3));
                kart.setOpaque(true);
                kart.setBackground(TemaYoneticisi.kartIkincil());
                kart.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                kart.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(k.raporVar ? RENK_ZUMRUT : RENK_TURUNCU, 2, true),
                        new EmptyBorder(8, 10, 8, 10)
                ));
                kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

                JLabel lblSaatBolum = new JLabel(k.saat + " • " + k.bolum);
                lblSaatBolum.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lblSaatBolum.setForeground(TemaYoneticisi.birincilMetin());

                JLabel lblDoktorHasta = new JLabel(k.doktor + " — Hasta: " + k.hasta);
                lblDoktorHasta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                lblDoktorHasta.setForeground(k.raporVar
                        ? TemaYoneticisi.durumYesilMetin() : TemaYoneticisi.durumTuruncuMetin());

                kart.add(lblSaatBolum, BorderLayout.NORTH);
                kart.add(lblDoktorHasta, BorderLayout.SOUTH);

                kart.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        txtDetayRapor.setText(kaydiMetneCevir(k));
                    }
                });

                gunRandevuListesiPaneli.add(kart);
                gunRandevuListesiPaneli.add(Box.createVerticalStrut(6));
            }

            TakvimKaydi ilk = gunKayitlari.get(0);
            txtDetayRapor.setText(kaydiMetneCevir(ilk));
        }

        gunRandevuListesiPaneli.revalidate();
        gunRandevuListesiPaneli.repaint();
    }

    private String kaydiMetneCevir(TakvimKaydi k) {
        return "Saat: " + k.saat
                + "\nBölüm: " + k.bolum
                + "\nDoktor: " + k.doktor
                + "\nHasta: " + k.hasta
                + "\n\n" + k.raporOzet;
    }

    public void temaUygula() {
        Color metin = TemaYoneticisi.birincilMetin();
        Color zemin = TemaYoneticisi.inputArkaPlan();
        Color alanMetni = TemaYoneticisi.kontrastliMetin(zemin);
        Color secimMetni = TemaYoneticisi.kontrastliMetin(TemaYoneticisi.anaVurgu());

        if (lblAyYil != null) lblAyYil.setForeground(metin);
        if (lblDetayGunBaslik != null) lblDetayGunBaslik.setForeground(metin);
        for (int i = 0; i < haftaGunEtiketleri.size(); i++) {
            haftaGunEtiketleri.get(i).setForeground(i >= 5
                    ? TemaYoneticisi.durumKirmiziMetin() : TemaYoneticisi.durumTurkuazMetin());
        }
        if (listeScroll != null) listeScroll.setBorder(gunlukRandevuKenarligiOlustur());
        if (raporScroll != null) raporScroll.setBorder(raporKenarligiOlustur());
        if (notScroll != null) notScroll.setBorder(yoneticiNotKenarligiOlustur());
        if (cmbYil != null) {
            cmbYil.setBackground(TemaYoneticisi.inputArkaPlan());
            cmbYil.setForeground(metin);
        }

        if (listeScroll != null) {
            listeScroll.getViewport().setBackground(zemin);
        }
        metinAlaniTemasiUygula(txtDetayRapor, raporScroll, zemin, alanMetni, metin, secimMetni);
        metinAlaniTemasiUygula(txtYoneticiNotu, notScroll, zemin, alanMetni, metin, secimMetni);
        if (takvimDetayBolmesi != null) {
            takvimDetayBolmesi.setBackground(TemaYoneticisi.kartArkaPlan());
        }

        takvimiCiz();
        gunDetayiniGuncelle();
    }

    private void metinAlaniTemasiUygula(JTextArea alan, JScrollPane kaydirma,
                                        Color zemin, Color metin, Color imlec, Color secimMetni) {
        if (alan == null || kaydirma == null) return;

        alan.setOpaque(true);
        alan.setBackground(zemin);
        alan.setForeground(metin);
        alan.setCaretColor(imlec);
        alan.setSelectionColor(TemaYoneticisi.anaVurgu());
        alan.setSelectedTextColor(secimMetni);
        alan.setBorder(new EmptyBorder(8, 10, 8, 10));

        kaydirma.setOpaque(false);
        kaydirma.setBackground(TemaYoneticisi.kartArkaPlan());
        kaydirma.setViewportBorder(null);
        kaydirma.getViewport().setOpaque(true);
        kaydirma.getViewport().setBackground(zemin);
        kaydirma.getVerticalScrollBar().setBackground(zemin);
        kaydirma.getHorizontalScrollBar().setBackground(zemin);
    }

    private List<TakvimKaydi> tumKayitlariTopla() {
        List<TakvimKaydi> liste = new ArrayList<>(ekKayitlar);
        List<Randevu> randevular = randevulariGuvenliAl();

        for (Randevu rnd : randevular) {
            LocalDate tarih = nesnedenTarihAl(rnd);
            if (tarih == null) tarih = LocalDate.now();
            String saat = nesnedenMetinAl(rnd, "getSaat", "getRandevuSaati", "getSlot");
            if (saat.isEmpty()) saat = "10:30";
            String bolum = nesnedenMetinAl(rnd, "getBolum", "getPoliklinik", "getBrans");
            if (bolum.isEmpty()) bolum = "Poliklinik";
            String doktor = nesnedenMetinAl(rnd, "getDoktorAdi", "getDoktor");
            if (doktor.isEmpty()) doktor = "Dr. Uzman Hekim";
            String hasta = nesnedenMetinAl(rnd, "getHastaAdi", "getHasta", "getKullaniciAdi");
            if (hasta.isEmpty()) hasta = "Randevulu Hasta";
            String raporMetni = nesnedenMetinAl(rnd, "getRapor", "getRaporOzeti", "getTani", "getNot", "getDurum", "getAciklama");
            boolean raporVar = !raporMetni.isEmpty()
                    && !raporMetni.toLowerCase(TR).contains("beklen");
            if (raporMetni.isEmpty()) {
                raporMetni = "Bu randevu için henüz rapor kaydı girilmedi.";
            }

            liste.add(new TakvimKaydi(tarih, saat, bolum, doktor, hasta, raporVar, raporMetni));
        }

        return liste;
    }

    private List<TakvimKaydi> ornekTakvimKayitlariniOlustur() {
        LocalDate bugun = LocalDate.now();
        List<TakvimKaydi> kayitlar = new ArrayList<>();
        kayitlar.add(new TakvimKaydi(
                bugun,
                "09:30",
                "Kardiyoloji",
                "Uzm. Dr. Selin Kaya",
                "Deniz Demir",
                true,
                "EKG ve ekokardiyografi raporu onaylandı; rutin kontrol önerildi."
        ));
        kayitlar.add(new TakvimKaydi(
                bugun.plusDays(2),
                "11:00",
                "Dahiliye",
                "Uzm. Dr. Mert Yıldız",
                "Ece Arslan",
                false,
                "Kan tahlili sonuçları bekleniyor."
        ));
        kayitlar.add(new TakvimKaydi(
                bugun.plusDays(4),
                "14:15",
                "Göz Hastalıkları",
                "Op. Dr. Kerem Aydın",
                "Caner Koç",
                true,
                "Göz tansiyonu ölçümü tamamlandı ve muayene raporu eklendi."
        ));
        kayitlar.add(new TakvimKaydi(
                bugun.plusDays(6),
                "10:15",
                "Nöroloji",
                "Uzm. Dr. Defne Çelik",
                "Elif Şahin",
                false,
                "Poliklinik muayene randevusu planlandı."
        ));
        kayitlar.add(new TakvimKaydi(
                bugun.plusDays(9),
                "15:30",
                "Ortopedi",
                "Op. Dr. Burak Özdemir",
                "Merve Korkmaz",
                true,
                "Fizik tedavi değerlendirme raporu sisteme işlendi."
        ));
        return kayitlar;
    }

    private Map<LocalDate, String> ornekYoneticiNotlariniOlustur() {
        LocalDate bugun = LocalDate.now();
        Map<LocalDate, String> notlar = new HashMap<>();
        notlar.put(bugun.plusDays(1), "Sabah poliklinik vardiya planı kontrol edilecek.");
        notlar.put(bugun.plusDays(5), "Haftalık klinik malzeme ve laboratuvar stok sayımı yapılacak.");
        notlar.put(bugun.plusDays(11), "Doktor izin ve nöbet listesi onaylanacak.");
        return notlar;
    }

    private List<Randevu> randevulariGuvenliAl() {
        List<Randevu> sonuc = new ArrayList<>();
        try {
            Object d = nesnedenInvoke(randevuServisi, "tumRandevulariGetir", "randevulariGetir", "getRandevular");
            if (d instanceof Collection<?>) {
                for (Object o : (Collection<?>) d) {
                    if (o instanceof Randevu) sonuc.add((Randevu) o);
                }
            }
        } catch (Exception ignored) {
        }
        if (sonuc.isEmpty()) {
            try {
                Object depo = VeriDeposu.veriGetir();
                Object d = nesnedenInvoke(depo, "getRandevular", "randevulariGetir");
                if (d instanceof Collection<?>) {
                    for (Object o : (Collection<?>) d) {
                        if (o instanceof Randevu) sonuc.add((Randevu) o);
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return sonuc;
    }

    private Object nesnedenInvoke(Object hedef, String... metodAdlari) {
        if (hedef == null) return null;
        for (String ad : metodAdlari) {
            try {
                Method m = hedef.getClass().getMethod(ad);
                return m.invoke(hedef);
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private String nesnedenMetinAl(Object hedef, String... metodAdlari) {
        Object val = nesnedenInvoke(hedef, metodAdlari);
        return val == null ? "" : val.toString().trim();
    }

    private LocalDate nesnedenTarihAl(Object hedef) {
        Object val = nesnedenInvoke(hedef, "getTarih", "getRandevuTarihi", "getOlusturmaTarihi");
        if (val instanceof LocalDate) return (LocalDate) val;
        if (val != null) {
            try {
                String s = val.toString().trim();
                if (s.length() >= 10) {
                    return LocalDate.parse(s.substring(0, 10));
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private String ozelGunBul(LocalDate tarih) {
        if (tarih == null) return null;
        String ayGun = String.format("%02d-%02d", tarih.getMonthValue(), tarih.getDayOfMonth());
        return ozelGunler.get(ayGun);
    }

    private boolean resmiBayramMi(LocalDate tarih) {
        if (tarih == null) return false;
        String ayGun = String.format("%02d-%02d", tarih.getMonthValue(), tarih.getDayOfMonth());
        return "01-01".equals(ayGun)
                || "04-23".equals(ayGun)
                || "05-01".equals(ayGun)
                || "05-19".equals(ayGun)
                || "07-15".equals(ayGun)
                || "08-30".equals(ayGun)
                || "10-29".equals(ayGun);
    }

    private static Map<String, String> ozelGunleriOlustur() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("01-01", "Yılbaşı Tatili");
        map.put("04-07", "Dünya Sağlık Günü");
        map.put("04-23", "23 Nisan Ulusal Egemenlik ve Çocuk Bayramı");
        map.put("05-01", "Emek ve Dayanışma Günü");
        map.put("05-19", "19 Mayıs Atatürk'ü Anma, Gençlik ve Spor Bayramı");
        map.put("07-15", "15 Temmuz Demokrasi ve Millî Birlik Günü");
        map.put("08-30", "30 Ağustos Zafer Bayramı");
        map.put("10-29", "29 Ekim Cumhuriyet Bayramı");
        map.put("11-14", "Dünya Diyabet Günü");
        map.put("12-01", "Dünya AIDS Günü");
        return map;
    }

    private static class TakvimKaydi {
        final LocalDate tarih;
        final String saat;
        final String bolum;
        final String doktor;
        final String hasta;
        final boolean raporVar;
        final String raporOzet;

        TakvimKaydi(LocalDate tarih, String saat, String bolum, String doktor, String hasta, boolean raporVar, String raporOzet) {
            this.tarih = tarih;
            this.saat = saat;
            this.bolum = bolum;
            this.doktor = doktor;
            this.hasta = hasta;
            this.raporVar = raporVar;
            this.raporOzet = raporOzet;
        }
    }
}