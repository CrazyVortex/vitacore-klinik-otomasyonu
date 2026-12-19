package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import bilesenler.AcilirBildirim;
import bilesenler.DurumRozeti;
import model.Doktor;
import model.Kullanici;
import servis.KlinikServisi;
import servis.KlinikServisi.BransYogunlukSatiri;
import servis.KlinikServisi.DoktorPerformansOzeti;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

public class DoktorlarPaneli extends JPanel {
    private static final String[] BRANS_LISTESI = {
            "Kardiyoloji",
            "Ortopedi ve Travmatoloji",
            "Çocuk Sağlığı ve Hastalıkları",
            "Nöroloji",
            "Dahiliye"
    };

    private static final DateTimeFormatter TARIH_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final Kullanici aktifKullanici;
    private final KlinikServisi klinikServisi;
    private final boolean yoneticiYetkili;

    private final CardLayout altSayfaLayout = new CardLayout();
    private final JPanel altSayfaPanel = new JPanel(altSayfaLayout);

    private final MetinKutusuTasarimi txtAra;
    private final JComboBox<String> cmbBrans;
    private final JComboBox<String> cmbDurumFiltre;
    private final JPanel kartListesi;
    private final JScrollPane scroll;
    private int sonGenislik = -1;

    private JComboBox<DoktorItem> cmbPerformansDoktor;
    private JLabel lblPerfToplamHasta;
    private JLabel lblPerfTamamlanan;
    private JLabel lblPerfIptal;
    private JLabel lblPerfGelecek;
    private JLabel lblPerfDegerlendirme;
    private JLabel lblPerfBransKarsilastirma;
    private PerformansGrafikPanel performansGrafikPanel;

    private JComboBox<String> cmbPeriyot;
    private MetinKutusuTasarimi txtBaslangicTarih;
    private MetinKutusuTasarimi txtBitisTarih;
    private JLabel lblEnYogunBrans;
    private JPanel bransListePanel;
    private BransYogunlukGrafikPanel bransGrafikPanel;

    private ButonTasarimi btnSekmeListe;
    private ButonTasarimi btnSekmePerformans;
    private ButonTasarimi btnSekmeYogunluk;
    private ButonTasarimi btnYeniDoktor;

    private static class DoktorItem {
        final Doktor doktor;

        DoktorItem(Doktor doktor) {
            this.doktor = doktor;
        }

        @Override
        public String toString() {
            return doktor.getUnvan() + " " + doktor.getAdSoyad() + " (" + doktor.getBrans() + ")";
        }
    }

    public DoktorlarPaneli(KlinikServisi klinikServisi) {
        this(null, klinikServisi);
    }

    public DoktorlarPaneli(Kullanici aktifKullanici, KlinikServisi klinikServisi) {
        this.aktifKullanici = aktifKullanici;
        this.klinikServisi = klinikServisi;
        this.yoneticiYetkili = KlinikServisi.yoneticiYetkisiVarMi(aktifKullanici);

        setLayout(new BorderLayout(12, 12));
        setOpaque(false);

        txtAra = new MetinKutusuTasarimi("Doktor adı, branş veya poliklinik ara...");
        txtAra.setColumns(22);
        txtAra.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                kartlariYenile();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                kartlariYenile();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                kartlariYenile();
            }
        });

        cmbBrans = new JComboBox<>(new String[]{
                "Tümü",
                "Kardiyoloji",
                "Ortopedi ve Travmatoloji",
                "Çocuk Sağlığı ve Hastalıkları",
                "Nöroloji",
                "Dahiliye"
        });
        cmbBrans.addActionListener(e -> kartlariYenile());

        cmbDurumFiltre = new JComboBox<>(new String[]{"Tümü (Durum)", "Müsait / Aktif", "Poliklinikte / Pasif"});
        cmbDurumFiltre.addActionListener(e -> kartlariYenile());

        kartListesi = new JPanel();
        kartListesi.setLayout(new BoxLayout(kartListesi, BoxLayout.Y_AXIS));
        kartListesi.setOpaque(false);
        kartListesi.setBorder(new EmptyBorder(2, 2, 12, 8));

        scroll = new JScrollPane(kartListesi);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);

        JPanel doktorListeSayfasi = new JPanel(new BorderLayout(10, 10));
        doktorListeSayfasi.setOpaque(false);

        KartPanelTasarimi filtreKart = new KartPanelTasarimi(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtreKart.add(txtAra);
        filtreKart.add(cmbBrans);
        if (yoneticiYetkili) {
            filtreKart.add(cmbDurumFiltre);
            btnYeniDoktor = new ButonTasarimi("+ Yeni Doktor Ekle", TemaYoneticisi.basari());
            btnYeniDoktor.addActionListener(e -> doktorFormPenceresiAc(null));
            filtreKart.add(btnYeniDoktor);
        }

        doktorListeSayfasi.add(filtreKart, BorderLayout.NORTH);
        doktorListeSayfasi.add(scroll, BorderLayout.CENTER);

        altSayfaPanel.setOpaque(false);
        altSayfaPanel.add(doktorListeSayfasi, "LISTE");

        if (yoneticiYetkili) {
            add(yoneticiUstBarOlustur(), BorderLayout.NORTH);
            altSayfaPanel.add(performansPaneliOlustur(), "PERFORMANS");
            altSayfaPanel.add(bransYogunluguPaneliOlustur(), "YOGUNLUK");
        }

        add(altSayfaPanel, BorderLayout.CENTER);
        altSayfaLayout.show(altSayfaPanel, "LISTE");

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int yeniW = getWidth();
                if (Math.abs(yeniW - sonGenislik) > 12) {
                    sonGenislik = yeniW;
                    kartlariYenile();
                }
            }
        });

        kartlariYenile();
        if (yoneticiYetkili) {
            performansListesiniYenile();
            bransYogunlugunuYenile();
        }
        temaUygula();
    }

    private JPanel yoneticiUstBarOlustur() {
        KartPanelTasarimi bar = new KartPanelTasarimi(new BorderLayout(10, 0));
        bar.setBorder(new EmptyBorder(10, 14, 10, 14));
        bar.setOzelKenarlikRengi(TemaYoneticisi.morVurgu());

        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sol.setOpaque(false);

        btnSekmeListe = new ButonTasarimi("Doktor Yönetimi", TemaYoneticisi.morVurgu());
        btnSekmePerformans = new ButonTasarimi("Performans & İstatistik", TemaYoneticisi.anaVurgu());
        btnSekmeYogunluk = new ButonTasarimi("Branş Yoğunluğu", TemaYoneticisi.turkuazVurgu());

        btnSekmeListe.addActionListener(e -> {
            if (!yoneticiYetkili) return;
            altSayfaLayout.show(altSayfaPanel, "LISTE");
            kartlariYenile();
        });
        btnSekmePerformans.addActionListener(e -> {
            if (!yoneticiYetkili) return;
            performansListesiniYenile();
            altSayfaLayout.show(altSayfaPanel, "PERFORMANS");
        });
        btnSekmeYogunluk.addActionListener(e -> {
            if (!yoneticiYetkili) return;
            bransYogunlugunuYenile();
            altSayfaLayout.show(altSayfaPanel, "YOGUNLUK");
        });

        sol.add(btnSekmeListe);
        sol.add(btnSekmePerformans);
        sol.add(btnSekmeYogunluk);

        DurumRozeti rozet = new DurumRozeti("YÖNETİCİ KONTROLÜ", TemaYoneticisi.indigoVurgu());
        bar.add(sol, BorderLayout.WEST);
        bar.add(rozet, BorderLayout.EAST);
        return bar;
    }

    private JPanel performansPaneliOlustur() {
        JPanel ana = new JPanel(new BorderLayout(10, 10));
        ana.setOpaque(false);

        KartPanelTasarimi ustSecim = new KartPanelTasarimi(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JLabel lblSec = new JLabel("Doktor Seçin:");
        lblSec.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSec.setForeground(netMetinRengi());

        cmbPerformansDoktor = new JComboBox<>();
        cmbPerformansDoktor.addActionListener(e -> performansVerisiniGuncelle());

        ButonTasarimi btnYenile = new ButonTasarimi("Verileri Güncelle", TemaYoneticisi.anaVurgu());
        btnYenile.addActionListener(e -> performansVerisiniGuncelle());

        ustSecim.add(lblSec);
        ustSecim.add(cmbPerformansDoktor);
        ustSecim.add(btnYenile);

        JPanel metrikSatir = new JPanel(new GridLayout(1, 5, 10, 0));
        metrikSatir.setOpaque(false);
        metrikSatir.setPreferredSize(new Dimension(0, 92));

        lblPerfToplamHasta = yeniMetrikEtiketi();
        lblPerfTamamlanan = yeniMetrikEtiketi();
        lblPerfIptal = yeniMetrikEtiketi();
        lblPerfGelecek = yeniMetrikEtiketi();
        lblPerfDegerlendirme = yeniMetrikEtiketi();

        metrikSatir.add(metrikKartiOlustur("Toplam Hasta", lblPerfToplamHasta, TemaYoneticisi.anaVurgu()));
        metrikSatir.add(metrikKartiOlustur("Tamamlanan", lblPerfTamamlanan, TemaYoneticisi.basari()));
        metrikSatir.add(metrikKartiOlustur("İptal Edilen", lblPerfIptal, TemaYoneticisi.kritik()));
        metrikSatir.add(metrikKartiOlustur("Gelecek / Aktif", lblPerfGelecek, TemaYoneticisi.uyari()));
        metrikSatir.add(metrikKartiOlustur("Hasta Puanı", lblPerfDegerlendirme, TemaYoneticisi.morVurgu()));

        KartPanelTasarimi grafikKart = new KartPanelTasarimi(new BorderLayout(8, 8));
        grafikKart.setOzelKenarlikRengi(TemaYoneticisi.anaVurgu());

        lblPerfBransKarsilastirma = new JLabel("Branş ortalaması karşılaştırması yükleniyor...");
        lblPerfBransKarsilastirma.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPerfBransKarsilastirma.setForeground(netMetinRengi());

        performansGrafikPanel = new PerformansGrafikPanel();
        grafikKart.add(lblPerfBransKarsilastirma, BorderLayout.NORTH);
        grafikKart.add(performansGrafikPanel, BorderLayout.CENTER);

        JPanel orta = new JPanel(new BorderLayout(10, 10));
        orta.setOpaque(false);
        orta.add(metrikSatir, BorderLayout.NORTH);
        orta.add(grafikKart, BorderLayout.CENTER);

        ana.add(ustSecim, BorderLayout.NORTH);
        ana.add(orta, BorderLayout.CENTER);
        return ana;
    }

    private JPanel bransYogunluguPaneliOlustur() {
        JPanel ana = new JPanel(new BorderLayout(10, 10));
        ana.setOpaque(false);

        KartPanelTasarimi filtreKart = new KartPanelTasarimi(new FlowLayout(FlowLayout.LEFT, 10, 0));
        cmbPeriyot = new JComboBox<>(new String[]{"Günlük", "Haftalık", "Aylık"});
        cmbPeriyot.setSelectedItem("Haftalık");
        cmbPeriyot.addActionListener(e -> {
            txtBaslangicTarih.setText("");
            txtBitisTarih.setText("");
            bransYogunlugunuYenile();
        });

        txtBaslangicTarih = new MetinKutusuTasarimi("Başlangıç (gg.aa.yyyy)");
        txtBaslangicTarih.setColumns(13);

        txtBitisTarih = new MetinKutusuTasarimi("Bitiş (gg.aa.yyyy)");
        txtBitisTarih.setColumns(13);

        ButonTasarimi btnUygula = new ButonTasarimi("Tarih / Periyot Uygula", TemaYoneticisi.camgobegiVurgu());
        btnUygula.addActionListener(e -> bransYogunlugunuYenile());

        filtreKart.add(cmbPeriyot);
        filtreKart.add(txtBaslangicTarih);
        filtreKart.add(txtBitisTarih);
        filtreKart.add(btnUygula);

        KartPanelTasarimi ozetKart = new KartPanelTasarimi(new BorderLayout(8, 8));
        ozetKart.setOzelKenarlikRengi(TemaYoneticisi.morVurgu());

        lblEnYogunBrans = new JLabel("En yoğun branş analizi hazırlanıyor...");
        lblEnYogunBrans.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblEnYogunBrans.setForeground(netMetinRengi());

        bransGrafikPanel = new BransYogunlukGrafikPanel();
        bransGrafikPanel.setPreferredSize(new Dimension(0, 175));

        ozetKart.add(lblEnYogunBrans, BorderLayout.NORTH);
        ozetKart.add(bransGrafikPanel, BorderLayout.CENTER);

        bransListePanel = new JPanel();
        bransListePanel.setLayout(new BoxLayout(bransListePanel, BoxLayout.Y_AXIS));
        bransListePanel.setOpaque(false);

        JScrollPane bransScroll = new JScrollPane(bransListePanel);
        bransScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        bransScroll.setOpaque(false);
        bransScroll.getViewport().setOpaque(false);
        bransScroll.setBorder(null);

        JPanel altBolum = new JPanel(new BorderLayout(10, 10));
        altBolum.setOpaque(false);
        altBolum.add(ozetKart, BorderLayout.NORTH);
        altBolum.add(bransScroll, BorderLayout.CENTER);

        ana.add(filtreKart, BorderLayout.NORTH);
        ana.add(altBolum, BorderLayout.CENTER);
        return ana;
    }

    private JLabel yeniMetrikEtiketi() {
        JLabel lbl = new JLabel("0", SwingConstants.LEFT);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(netMetinRengi());
        return lbl;
    }

    private KartPanelTasarimi metrikKartiOlustur(String baslik, JLabel degerEtiketi, Color kenarRengi) {
        KartPanelTasarimi k = new KartPanelTasarimi(new BorderLayout(4, 4));
        k.setBorder(new EmptyBorder(10, 12, 10, 12));
        k.setOzelKenarlikRengi(kenarRengi);

        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblBaslik.setForeground(TemaYoneticisi.ikincilMetin());

        k.add(lblBaslik, BorderLayout.NORTH);
        k.add(degerEtiketi, BorderLayout.CENTER);
        return k;
    }

    private void performansListesiniYenile() {
        if (!yoneticiYetkili || cmbPerformansDoktor == null) return;
        Doktor onceki = (cmbPerformansDoktor.getSelectedItem() instanceof DoktorItem item) ? item.doktor : null;
        cmbPerformansDoktor.removeAllItems();
        DoktorItem secilecek = null;
        for (Doktor d : klinikServisi.getDoktorlar()) {
            DoktorItem item = new DoktorItem(d);
            cmbPerformansDoktor.addItem(item);
            if (onceki != null && d.getKullaniciAdi().equalsIgnoreCase(onceki.getKullaniciAdi())) {
                secilecek = item;
            }
        }
        if (secilecek != null) {
            cmbPerformansDoktor.setSelectedItem(secilecek);
        }
        performansVerisiniGuncelle();
    }

    private void performansVerisiniGuncelle() {
        if (!yoneticiYetkili || cmbPerformansDoktor == null) return;
        Object secili = cmbPerformansDoktor.getSelectedItem();
        if (!(secili instanceof DoktorItem item)) return;

        try {
            DoktorPerformansOzeti ozet = klinikServisi.doktorPerformansiHesapla(aktifKullanici, item.doktor);
            lblPerfToplamHasta.setText(String.valueOf(ozet.toplamHasta));
            lblPerfTamamlanan.setText(String.valueOf(ozet.tamamlananRandevu));
            lblPerfIptal.setText(String.valueOf(ozet.iptalEdilenRandevu));
            lblPerfGelecek.setText(String.valueOf(ozet.gelecekRandevu));

            if (ozet.degerlendirmeOrtalamasi != null && ozet.degerlendirmeAdedi > 0) {
                lblPerfDegerlendirme.setText(String.format(Locale.US, "%.1f / 5 (%d)", ozet.degerlendirmeOrtalamasi, ozet.degerlendirmeAdedi));
            } else {
                lblPerfDegerlendirme.setText("Kayıtlı Puan Yok");
            }

            String durumMetin = ozet.aktifMusait ? "Müsait / Aktif" : "Poliklinikte / Pasif";
            lblPerfBransKarsilastirma.setText(String.format(
                    Locale.US,
                    "%s %s (%s) • Durum: %s • Toplam Randevu: %d | Branş Başına Ortalama: %.1f randevu",
                    ozet.unvan,
                    ozet.doktorAdSoyad,
                    ozet.brans,
                    durumMetin,
                    ozet.toplamRandevu,
                    ozet.bransOrtalamaRandevu
            ));

            performansGrafikPanel.setVeri(ozet.haftalikDagilim, ozet.aylikHaftaDagilim);
            performansGrafikPanel.repaint();
        } catch (SecurityException ex) {
            AcilirBildirim.goster(this, "Yetki Hatası", ex.getMessage(), AcilirBildirim.Tur.HATA);
        }
    }

    private void bransYogunlugunuYenile() {
        if (!yoneticiYetkili || bransListePanel == null) return;

        LocalDate baslangic = null;
        LocalDate bitis = null;

        String basMetin = txtBaslangicTarih.getText().trim();
        String bitMetin = txtBitisTarih.getText().trim();

        try {
            if (!basMetin.isEmpty()) {
                baslangic = LocalDate.parse(basMetin, TARIH_FMT);
            }
            if (!bitMetin.isEmpty()) {
                bitis = LocalDate.parse(bitMetin, TARIH_FMT);
            }
            if (baslangic != null && bitis != null && bitis.isBefore(baslangic)) {
                AcilirBildirim.goster(this, "Tarih Aralığı Hatası", "Bitiş tarihi başlangıç tarihinden önce olamaz.", AcilirBildirim.Tur.UYARI);
                return;
            }
        } catch (DateTimeParseException ex) {
            AcilirBildirim.goster(this, "Tarih Formatı", "Tarihleri gg.aa.yyyy biçiminde giriniz (Örn: 14.12.2026).", AcilirBildirim.Tur.UYARI);
            return;
        }

        String periyot = (String) cmbPeriyot.getSelectedItem();
        List<BransYogunlukSatiri> satirlar = klinikServisi.bransYogunluguHesapla(aktifKullanici, periyot, baslangic, bitis);

        bransListePanel.removeAll();
        int toplamKlinikRandevu = 0;
        for (BransYogunlukSatiri s : satirlar) {
            toplamKlinikRandevu += s.toplamRandevu;
        }

        if (satirlar.isEmpty()) {
            lblEnYogunBrans.setText("Kayıtlı branş verisi bulunmuyor.");
        } else if (toplamKlinikRandevu == 0) {
            BransYogunlukSatiri ilk = satirlar.get(0);
            lblEnYogunBrans.setText("Seçilen dönemde randevu kaydı bulunmuyor • İlk Branş: " + ilk.brans + " (" + ilk.doktorSayisi + " doktor)");
        } else {
            BransYogunlukSatiri enYogun = satirlar.get(0);
            lblEnYogunBrans.setText(String.format(
                    Locale.US,
                    "En Yoğun Branş: %s (%s) — %d Randevu | Aktif/Toplam Doktor: %d/%d",
                    enYogun.brans,
                    enYogun.poliklinikler,
                    enYogun.toplamRandevu,
                    enYogun.aktifDoktorSayisi,
                    enYogun.doktorSayisi
            ));
        }

        for (int i = 0; i < satirlar.size(); i++) {
            BransYogunlukSatiri s = satirlar.get(i);
            KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(10, 4));
            kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
            kart.setOzelKenarlikRengi(i == 0 && s.toplamRandevu > 0 ? TemaYoneticisi.morVurgu() : TemaYoneticisi.anaVurgu());

            JLabel lblBransAd = new JLabel(s.brans + "  •  " + s.poliklinikler);
            lblBransAd.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblBransAd.setForeground(netMetinRengi());

            JLabel lblDetay = new JLabel(String.format(
                    Locale.US,
                    "Doktor: %d (%d aktif)   |   Randevu: %d toplam (%d tamamlandı, %d beklemede/onaylı, %d iptal)",
                    s.doktorSayisi,
                    s.aktifDoktorSayisi,
                    s.toplamRandevu,
                    s.tamamlananRandevu,
                    s.bekleyenRandevu,
                    s.iptalRandevu
            ));
            lblDetay.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblDetay.setForeground(TemaYoneticisi.ikincilMetin());

            kart.add(lblBransAd, BorderLayout.NORTH);
            kart.add(lblDetay, BorderLayout.CENTER);

            bransListePanel.add(kart);
            bransListePanel.add(Box.createVerticalStrut(8));
        }

        bransGrafikPanel.setSatirlar(satirlar);
        bransGrafikPanel.repaint();
        bransListePanel.revalidate();
        bransListePanel.repaint();
    }

    private void doktorFormPenceresiAc(Doktor mevcutDoktor) {
        if (!yoneticiYetkili) {
            AcilirBildirim.goster(this, "Yetki Hatası", "Doktor ekleme ve düzenleme yalnızca Yönetici içindir.", AcilirBildirim.Tur.HATA);
            return;
        }

        Window pencere = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = (pencere instanceof JFrame frame)
                ? new JDialog(frame, mevcutDoktor == null ? "Yeni Doktor Ekle" : "Doktor Bilgilerini Düzenle", true)
                : new JDialog();

        dialog.setSize(640, 620);
        dialog.setLocationRelativeTo(this);

        KartPanelTasarimi anaKart = new KartPanelTasarimi(new BorderLayout(12, 12));
        anaKart.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        MetinKutusuTasarimi txtAdSoyad = new MetinKutusuTasarimi("Ad Soyad (Örn: Ayşe Yılmaz)");
        MetinKutusuTasarimi txtKullaniciAdi = new MetinKutusuTasarimi("Kullanıcı Adı (Örn: ayse.yilmaz)");
        JPasswordField txtSifre = new JPasswordField();
        txtSifre.setBackground(TemaYoneticisi.inputArkaPlan());
        txtSifre.setForeground(netMetinRengi());

        JComboBox<String> cmbUnvan = new JComboBox<>(new String[]{"Uzm. Dr.", "Op. Dr.", "Doç. Dr.", "Prof. Dr.", "Dr."});
        cmbUnvan.setEditable(true);

        JComboBox<String> cmbFormBrans = new JComboBox<>(BRANS_LISTESI);
        cmbFormBrans.setEditable(true);

        MetinKutusuTasarimi txtPoliklinik = new MetinKutusuTasarimi("Poliklinik / Oda (Örn: Poliklinik 204)");
        MetinKutusuTasarimi txtGorsel = new MetinKutusuTasarimi("Görsel dosya adı veya tam yol");
        JCheckBox chkMusait = new JCheckBox("Aktif ve Randevuya Müsait");
        chkMusait.setOpaque(false);
        chkMusait.setForeground(netMetinRengi());

        JTextArea txtEgitim = new JTextArea(2, 30);
        JTextArea txtProjeler = new JTextArea(2, 30);
        JTextArea txtTedaviler = new JTextArea(2, 30);
        for (JTextArea area : new JTextArea[]{txtEgitim, txtProjeler, txtTedaviler}) {
            area.setBackground(TemaYoneticisi.inputArkaPlan());
            area.setForeground(netMetinRengi());
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
        }

        if (mevcutDoktor != null) {
            txtAdSoyad.setText(mevcutDoktor.getAdSoyad());
            txtKullaniciAdi.setText(mevcutDoktor.getKullaniciAdi());
            txtKullaniciAdi.setEditable(false);
            cmbUnvan.setSelectedItem(mevcutDoktor.getUnvan());
            cmbFormBrans.setSelectedItem(mevcutDoktor.getBrans());
            txtPoliklinik.setText(mevcutDoktor.getPoliklinik());
            txtGorsel.setText(mevcutDoktor.getGorselDosyasi());
            chkMusait.setSelected(mevcutDoktor.isMusaitMi());
            txtEgitim.setText(mevcutDoktor.getGecmisVeEgitim());
            txtProjeler.setText(mevcutDoktor.getYetkinlikVeProjeler());
            txtTedaviler.setText(mevcutDoktor.getTedaviVeGelisimeler());
        } else {
            txtGorsel.setText("doktor_kerem.png");
            chkMusait.setSelected(true);
        }

        ButonTasarimi btnGorselSec = new ButonTasarimi("Görsel Seç", TemaYoneticisi.anaVurgu());
        btnGorselSec.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("Görsel Dosyaları (PNG, JPG, JPEG)", "png", "jpg", "jpeg"));
            if (chooser.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                File secilen = chooser.getSelectedFile();
                txtGorsel.setText(secilen.getAbsolutePath());
            }
        });

        JPanel gorselSatir = new JPanel(new BorderLayout(8, 0));
        gorselSatir.setOpaque(false);
        gorselSatir.add(txtGorsel, BorderLayout.CENTER);
        gorselSatir.add(btnGorselSec, BorderLayout.EAST);

        form.add(alanSatiriOlustur("Ad Soyad:", txtAdSoyad));
        form.add(alanSatiriOlustur("Kullanıcı Adı:", txtKullaniciAdi));
        form.add(alanSatiriOlustur(mevcutDoktor == null ? "Şifre:" : "Yeni Şifre (Opsiyonel):", txtSifre));
        form.add(alanSatiriOlustur("Ünvan:", cmbUnvan));
        form.add(alanSatiriOlustur("Branş:", cmbFormBrans));
        form.add(alanSatiriOlustur("Poliklinik:", txtPoliklinik));
        form.add(alanSatiriOlustur("Fotoğraf / Görsel:", gorselSatir));
        form.add(alanSatiriOlustur("Çalışma Durumu:", chkMusait));
        form.add(alanSatiriOlustur("Geçmiş & Eğitim:", new JScrollPane(txtEgitim)));
        form.add(alanSatiriOlustur("Projeler & Yetkinlikler:", new JScrollPane(txtProjeler)));
        form.add(alanSatiriOlustur("Tedavi Alanları:", new JScrollPane(txtTedaviler)));

        JScrollPane scrollForm = new JScrollPane(form);
        scrollForm.setOpaque(false);
        scrollForm.getViewport().setOpaque(false);
        scrollForm.setBorder(null);

        JPanel altButonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        altButonlar.setOpaque(false);

        ButonTasarimi btnIptal = new ButonTasarimi("İptal", TemaYoneticisi.kritik());
        btnIptal.addActionListener(e -> dialog.dispose());

        ButonTasarimi btnKaydet = new ButonTasarimi("Kaydet", TemaYoneticisi.basari());
        btnKaydet.addActionListener(e -> {
            try {
                String adSoyad = txtAdSoyad.getText().trim();
                String kadi = txtKullaniciAdi.getText().trim();
                String sifre = new String(txtSifre.getPassword()).trim();
                String unvan = String.valueOf(cmbUnvan.getSelectedItem()).trim();
                String brans = String.valueOf(cmbFormBrans.getSelectedItem()).trim();
                String poliklinik = txtPoliklinik.getText().trim();
                String gorsel = txtGorsel.getText().trim();
                boolean musait = chkMusait.isSelected();

                if (mevcutDoktor == null) {
                    klinikServisi.doktorEkle(
                            aktifKullanici, adSoyad, kadi, sifre, unvan, brans, poliklinik,
                            musait, gorsel, txtEgitim.getText(), txtProjeler.getText(), txtTedaviler.getText()
                    );
                    AcilirBildirim.goster(this, "Doktor Eklendi", adSoyad + " sisteme kaydedildi.", AcilirBildirim.Tur.BASARI);
                } else {
                    klinikServisi.doktorGuncelle(
                            aktifKullanici, mevcutDoktor, adSoyad, sifre, unvan, brans, poliklinik,
                            musait, gorsel, txtEgitim.getText(), txtProjeler.getText(), txtTedaviler.getText()
                    );
                    AcilirBildirim.goster(this, "Doktor Güncellendi", adSoyad + " bilgileri güncellendi.", AcilirBildirim.Tur.BASARI);
                }

                dialog.dispose();
                kartlariYenile();
                performansListesiniYenile();
                bransYogunlugunuYenile();
            } catch (Exception ex) {
                AcilirBildirim.goster(dialog, "Kayıt Hatası", ex.getMessage(), AcilirBildirim.Tur.HATA);
            }
        });

        altButonlar.add(btnIptal);
        altButonlar.add(btnKaydet);

        anaKart.add(scrollForm, BorderLayout.CENTER);
        anaKart.add(altButonlar, BorderLayout.SOUTH);

        dialog.setContentPane(anaKart);
        dialog.setVisible(true);
    }

    private void doktorSilmeOnayiAc(Doktor doktor) {
        if (doktor == null) return;
        if (!yoneticiYetkili) {
            AcilirBildirim.goster(this, "Yetki Hatası", "Doktor silme işlemi yalnızca Yönetici içindir.", AcilirBildirim.Tur.HATA);
            return;
        }

        Window ustPencere = SwingUtilities.getWindowAncestor(this);
        JDialog pencere = (ustPencere instanceof JFrame frame)
                ? new JDialog(frame, "Doktor Silme Onayı", true)
                : new JDialog();

        pencere.setSize(530, 425);
        pencere.setMinimumSize(new Dimension(470, 390));
        pencere.setLocationRelativeTo(this);
        pencere.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        Color kritikRenk = TemaYoneticisi.kritik();
        Color uyariRenk = TemaYoneticisi.uyari();
        Color vurguRenk = TemaYoneticisi.morVurgu();
        Color metinRenk = netMetinRengi();
        Color ikincilRenk = TemaYoneticisi.ikincilMetin();

        KartPanelTasarimi anaKart = new KartPanelTasarimi(new BorderLayout(10, 10));
        anaKart.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(kritikRenk, 2, true),
                new EmptyBorder(14, 16, 14, 16)
        ));
        anaKart.setOzelKenarlikRengi(kritikRenk);

        JLabel lblBaslik = new JLabel("⚠ Doktor Kaydını Silme Onayı");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBaslik.setForeground(kritikRenk);

        KartPanelTasarimi uyariKutusu = new KartPanelTasarimi(new BorderLayout(4, 4));
        uyariKutusu.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(uyariRenk, 2, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        uyariKutusu.setOzelKenarlikRengi(uyariRenk);

        String doktorOzeti = htmlGuvenli(doktor.getUnvan() + " " + doktor.getAdSoyad())
                + " (" + htmlGuvenli(doktor.getBrans()) + " • " + htmlGuvenli(doktor.getPoliklinik()) + ")";

        JLabel lblUyariMetni = new JLabel(
                "<html><div style='line-height:1.45'>"
                        + "<b>" + doktorOzeti + "</b> kaydını kalıcı olarak silmek istediğinize emin misiniz?<br>"
                        + "Silme işleminden önce tekrar kontrol edin; geçici durumlarda önce <b>Pasife Al</b> seçeneğini düşünebilirsiniz."
                        + "</div></html>"
        );
        lblUyariMetni.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblUyariMetni.setForeground(metinRenk);
        uyariKutusu.add(lblUyariMetni, BorderLayout.CENTER);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);

        JLabel lblNeden = new JLabel("Silme Nedeni Seçin:");
        lblNeden.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblNeden.setForeground(metinRenk);
        lblNeden.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> cmbNeden = new JComboBox<>(new String[]{
                "Klinik / Branş Düzenlemesi",
                "Görevden Ayrılma / İstifa",
                "Poliklinik Değişikliği",
                "Hatalı veya Mükerrer Kayıt",
                "Diğer"
        });
        cmbNeden.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbNeden.setPreferredSize(new Dimension(430, 32));
        cmbNeden.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbNeden.setForeground(metinRenk);
        cmbNeden.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblNot = new JLabel("Silme Notu (İsteğe Bağlı):");
        lblNot.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblNot.setForeground(metinRenk);
        lblNot.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtNot = new JTextField();
        txtNot.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        txtNot.setPreferredSize(new Dimension(430, 32));
        txtNot.setBackground(TemaYoneticisi.inputArkaPlan());
        txtNot.setForeground(metinRenk);
        txtNot.setCaretColor(metinRenk);
        txtNot.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(vurguRenk, 2, true),
                new EmptyBorder(4, 8, 4, 8)
        ));
        txtNot.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox chkEminim = new JCheckBox("Bu doktoru silmek istediğime eminim ve kontrol ettim.");
        chkEminim.setFont(new Font("Segoe UI", Font.BOLD, 12));
        chkEminim.setForeground(kritikRenk);
        chkEminim.setOpaque(false);
        chkEminim.setFocusPainted(false);
        chkEminim.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblBilgiNotu = new JLabel("Lütfen devam etmeden önce neden seçip onay kutusunu işaretleyin.");
        lblBilgiNotu.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblBilgiNotu.setForeground(ikincilRenk);
        lblBilgiNotu.setAlignmentX(Component.LEFT_ALIGNMENT);

        formPanel.add(lblNeden);
        formPanel.add(Box.createVerticalStrut(4));
        formPanel.add(cmbNeden);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(lblNot);
        formPanel.add(Box.createVerticalStrut(4));
        formPanel.add(txtNot);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(chkEminim);
        formPanel.add(Box.createVerticalStrut(4));
        formPanel.add(lblBilgiNotu);

        ButonTasarimi btnVazgec = new ButonTasarimi("Vazgeç", vurguRenk);
        btnVazgec.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(vurguRenk, 2, true),
                new EmptyBorder(6, 14, 6, 14)
        ));
        btnVazgec.addActionListener(e -> pencere.dispose());

        ButonTasarimi btnOnaylaSil = new ButonTasarimi("Doktoru Sil", kritikRenk);
        btnOnaylaSil.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(kritikRenk, 2, true),
                new EmptyBorder(6, 14, 6, 14)
        ));
        btnOnaylaSil.addActionListener(e -> {
            if (!chkEminim.isSelected()) {
                lblBilgiNotu.setText("Silme işlemine devam etmek için 'eminim' onay kutusunu işaretlemelisiniz.");
                lblBilgiNotu.setForeground(kritikRenk);
                return;
            }
            String seciliNeden = String.valueOf(cmbNeden.getSelectedItem());
            String aciklamaNotu = txtNot.getText() == null ? "" : txtNot.getText().trim();
            try {
                klinikServisi.doktorSil(aktifKullanici, doktor);
                pencere.dispose();
                kartlariYenile();
                performansListesiniYenile();
                bransYogunlugunuYenile();
                String detay = aciklamaNotu.isEmpty()
                        ? doktor.getAdSoyad() + " silindi. (Neden: " + seciliNeden + ")"
                        : doktor.getAdSoyad() + " silindi. (Neden: " + seciliNeden + " • Not: " + aciklamaNotu + ")";
                AcilirBildirim.goster(this, "Kayıt Silindi", detay, AcilirBildirim.Tur.BILGI);
            } catch (Exception ex) {
                AcilirBildirim.goster(pencere, "İşlem Başarısız", ex.getMessage(), AcilirBildirim.Tur.HATA);
            }
        });

        JPanel butonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        butonPanel.setOpaque(false);
        butonPanel.add(btnVazgec);
        butonPanel.add(btnOnaylaSil);

        JPanel ustBolum = new JPanel(new BorderLayout(0, 8));
        ustBolum.setOpaque(false);
        ustBolum.add(lblBaslik, BorderLayout.NORTH);
        ustBolum.add(uyariKutusu, BorderLayout.CENTER);

        anaKart.add(ustBolum, BorderLayout.NORTH);
        anaKart.add(formPanel, BorderLayout.CENTER);
        anaKart.add(butonPanel, BorderLayout.SOUTH);

        pencere.setContentPane(anaKart);
        pencere.setVisible(true);
    }

    private static String htmlGuvenli(String metin) {
        if (metin == null) return "";
        return metin
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private JPanel alanSatiriOlustur(String etiket, Component bilesen) {
        JPanel p = new JPanel(new BorderLayout(8, 4));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 8, 0));

        JLabel lbl = new JLabel(etiket);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(netMetinRengi());
        lbl.setPreferredSize(new Dimension(150, 24));

        p.add(lbl, BorderLayout.WEST);
        p.add(bilesen, BorderLayout.CENTER);
        return p;
    }

    private Color netMetinRengi() {
        return TemaYoneticisi.isKaranlikMod() ? Color.WHITE : new Color(12, 20, 34);
    }

    private Color vurguEtiketRengi() {
        return TemaYoneticisi.isKaranlikMod() ? new Color(125, 211, 252) : TemaYoneticisi.anaVurgu();
    }

    private int metinGenisligi() {
        int viewportW = (scroll != null && scroll.getViewport().getWidth() > 0)
                ? scroll.getViewport().getWidth()
                : getWidth();
        return Math.max(240, viewportW - 245);
    }

    private void kartlariYenile() {
        kartListesi.removeAll();
        int mw = metinGenisligi();
        Color metinRenk = netMetinRengi();
        Color vurguRenk = vurguEtiketRengi();

        List<Doktor> liste = klinikServisi.doktorFiltrele(txtAra.getText(), (String) cmbBrans.getSelectedItem());
        String durumSecim = (String) cmbDurumFiltre.getSelectedItem();

        for (Doktor d : liste) {
            if (yoneticiYetkili && durumSecim != null) {
                if ("Müsait / Aktif".equals(durumSecim) && !d.isMusaitMi()) continue;
                if ("Poliklinikte / Pasif".equals(durumSecim) && d.isMusaitMi()) continue;
            }

            KartPanelTasarimi k = new KartPanelTasarimi(new BorderLayout(16, 8));
            k.setMaximumSize(new Dimension(Integer.MAX_VALUE, 265));

            JLabel lblFoto = new JLabel(AnaPanel.htmlImgEtiketi(d.getGorselDosyasi(), 165, 200, "DR"), SwingConstants.CENTER);
            lblFoto.setPreferredSize(new Dimension(170, 205));

            JPanel bilgiPanel = new JPanel();
            bilgiPanel.setLayout(new BoxLayout(bilgiPanel, BoxLayout.Y_AXIS));
            bilgiPanel.setOpaque(false);

            JLabel lblAd = new JLabel(d.getUnvan() + " " + d.getAdSoyad());
            lblAd.setFont(new Font("Segoe UI", Font.BOLD, 16));
            lblAd.setForeground(metinRenk);
            lblAd.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblBrans = new JLabel(d.getBrans() + "  •  " + d.getPoliklinik());
            lblBrans.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblBrans.setForeground(vurguRenk);
            lblBrans.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblGecmis = new JLabel(
                    "<html><div style='width:" + mw + "px; margin-top:4px; line-height:1.45'>"
                            + d.getGecmisVeEgitim() + "</div></html>"
            );
            lblGecmis.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblGecmis.setForeground(metinRenk);
            lblGecmis.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblTedavi = new JLabel(
                    "<html><div style='width:" + mw + "px; margin-top:4px; line-height:1.45'>"
                            + "<b>Tedavi Alanları:</b> " + d.getTedaviVeGelisimeler() + "</div></html>"
            );
            lblTedavi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblTedavi.setForeground(metinRenk);
            lblTedavi.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel altSatir = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            altSatir.setOpaque(false);
            altSatir.setAlignmentX(Component.LEFT_ALIGNMENT);

            DurumRozeti rozet = new DurumRozeti(
                    d.isMusaitMi() ? "Müsait" : "Poliklinikte",
                    d.isMusaitMi() ? TemaYoneticisi.basari() : TemaYoneticisi.uyari()
            );
            ButonTasarimi btnDetay = new ButonTasarimi("Özgeçmiş, Projeler & Tedaviler", TemaYoneticisi.morVurgu());
            btnDetay.addActionListener(e -> doktorDetayPenceresiAc(d));

            altSatir.add(rozet);
            altSatir.add(btnDetay);

            if (yoneticiYetkili) {
                ButonTasarimi btnDuzenle = new ButonTasarimi("Düzenle", TemaYoneticisi.anaVurgu());
                btnDuzenle.addActionListener(e -> doktorFormPenceresiAc(d));

                ButonTasarimi btnPasifAktif = new ButonTasarimi(
                        d.isMusaitMi() ? "Pasife Al" : "Aktife Al",
                        d.isMusaitMi() ? TemaYoneticisi.uyari() : TemaYoneticisi.basari()
                );
                btnPasifAktif.addActionListener(e -> {
                    klinikServisi.doktorDurumDegistir(aktifKullanici, d, !d.isMusaitMi());
                    kartlariYenile();
                    performansVerisiniGuncelle();
                    bransYogunlugunuYenile();
                });

                ButonTasarimi btnSil = new ButonTasarimi("Sil", TemaYoneticisi.kritik());
                btnSil.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(TemaYoneticisi.kritik(), 2, true),
                        new EmptyBorder(4, 10, 4, 10)
                ));
                btnSil.addActionListener(e -> doktorSilmeOnayiAc(d));

                altSatir.add(btnDuzenle);
                altSatir.add(btnPasifAktif);
                altSatir.add(btnSil);
            }

            bilgiPanel.add(lblAd);
            bilgiPanel.add(lblBrans);
            bilgiPanel.add(lblGecmis);
            bilgiPanel.add(lblTedavi);
            bilgiPanel.add(Box.createVerticalStrut(4));
            bilgiPanel.add(altSatir);

            k.add(lblFoto, BorderLayout.WEST);
            k.add(bilgiPanel, BorderLayout.CENTER);

            MouseAdapter acmaDinleyicisi = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    doktorDetayPenceresiAc(d);
                }
            };
            k.addMouseListener(acmaDinleyicisi);
            bilgiPanel.addMouseListener(acmaDinleyicisi);
            lblFoto.addMouseListener(acmaDinleyicisi);

            kartListesi.add(k);
            kartListesi.add(Box.createVerticalStrut(12));
        }
        kartListesi.revalidate();
        kartListesi.repaint();
    }

    private void doktorDetayPenceresiAc(Doktor d) {
        Window pencere = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = (pencere instanceof JFrame frame)
                ? new JDialog(frame, d.getUnvan() + " " + d.getAdSoyad(), true)
                : new JDialog();

        dialog.setSize(760, 500);
        dialog.setLocationRelativeTo(this);

        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(18, 12));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblFoto = new JLabel(AnaPanel.htmlImgEtiketi(d.getGorselDosyasi(), 185, 230, "DR"), SwingConstants.CENTER);
        lblFoto.setPreferredSize(new Dimension(190, 235));

        JLabel lblBaslik = new JLabel(d.getUnvan() + " " + d.getAdSoyad() + "  —  " + d.getBrans());
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBaslik.setForeground(vurguEtiketRengi());

        String hexRenk = TemaYoneticisi.isKaranlikMod() ? "#FFFFFF" : "#0C1422";
        JLabel lblDetay = new JLabel(
                "<html><div style='width:460px; color:" + hexRenk + "; line-height:1.6'>"
                        + "<b>Poliklinik:</b> " + d.getPoliklinik() + "<br><br>"
                        + "<b>Geçmiş & Eğitim:</b> " + d.getGecmisVeEgitim() + "<br><br>"
                        + "<b>Yetkinlikler & Projeler:</b> " + d.getYetkinlikVeProjeler() + "<br><br>"
                        + "<b>Tedavi Edilen Hastalıklar & Gelişmeler:</b> " + d.getTedaviVeGelisimeler()
                        + "</div></html>"
        );
        lblDetay.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDetay.setForeground(netMetinRengi());

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        alt.setOpaque(false);
        ButonTasarimi btnKapat = new ButonTasarimi("Kapat", TemaYoneticisi.anaVurgu());
        btnKapat.addActionListener(e -> dialog.dispose());
        alt.add(btnKapat);

        kart.add(lblBaslik, BorderLayout.NORTH);
        kart.add(lblFoto, BorderLayout.WEST);
        kart.add(lblDetay, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);

        dialog.setContentPane(kart);
        dialog.setVisible(true);
    }

    public void bransaGoreFiltrele(String brans) {
        if (brans == null || brans.isBlank()) return;
        for (int i = 0; i < cmbBrans.getItemCount(); i++) {
            if (cmbBrans.getItemAt(i).equalsIgnoreCase(brans)) {
                txtAra.setText("");
                cmbBrans.setSelectedIndex(i);
                altSayfaLayout.show(altSayfaPanel, "LISTE");
                kartlariYenile();
                return;
            }
        }
        cmbBrans.setSelectedItem("Tümü");
        txtAra.setText(brans);
        altSayfaLayout.show(altSayfaPanel, "LISTE");
        kartlariYenile();
    }

    public void temaUygula() {
        txtAra.temaUygula();
        cmbBrans.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbBrans.setForeground(netMetinRengi());
        cmbDurumFiltre.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbDurumFiltre.setForeground(netMetinRengi());
        if (cmbPerformansDoktor != null) {
            cmbPerformansDoktor.setBackground(TemaYoneticisi.inputArkaPlan());
            cmbPerformansDoktor.setForeground(netMetinRengi());
        }
        if (cmbPeriyot != null) {
            cmbPeriyot.setBackground(TemaYoneticisi.inputArkaPlan());
            cmbPeriyot.setForeground(netMetinRengi());
        }
        if (txtBaslangicTarih != null) txtBaslangicTarih.temaUygula();
        if (txtBitisTarih != null) txtBitisTarih.temaUygula();

        Color metin = netMetinRengi();
        Color ikincil = TemaYoneticisi.ikincilMetin();
        for (JLabel lbl : new JLabel[]{
                lblPerfToplamHasta, lblPerfTamamlanan, lblPerfIptal, lblPerfGelecek, lblPerfDegerlendirme
        }) {
            if (lbl != null) {
                lbl.setForeground(metin);
                if (lbl.getParent() != null) {
                    for (Component c : lbl.getParent().getComponents()) {
                        if (c instanceof JLabel baslik && c != lbl) {
                            baslik.setForeground(ikincil);
                        }
                    }
                }
            }
        }
        if (lblPerfBransKarsilastirma != null) {
            lblPerfBransKarsilastirma.setForeground(metin);
        }
        if (lblEnYogunBrans != null) {
            lblEnYogunBrans.setForeground(metin);
        }

        kartlariYenile();
        if (yoneticiYetkili) {
            performansVerisiniGuncelle();
            bransYogunlugunuYenile();
        }
    }

    private static class PerformansGrafikPanel extends JPanel {
        private int[] haftalik = new int[7];
        private int[] aylik = new int[4];

        PerformansGrafikPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(0, 190));
        }

        void setVeri(int[] haftalik, int[] aylik) {
            this.haftalik = haftalik != null ? haftalik : new int[7];
            this.aylik = aylik != null ? aylik : new int[4];
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            String[] gunler = {"Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"};

            int maxVal = 1;
            for (int v : haftalik) maxVal = Math.max(maxVal, v);
            for (int v : aylik) maxVal = Math.max(maxVal, v);

            int solW = (int) (w * 0.58);
            int barAlanH = Math.max(50, h - 55);
            int slotW = Math.max(24, (solW - 40) / 7);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(TemaYoneticisi.birincilMetin());
            g2.drawString("Haftalık Randevu Dağılımı", 14, 18);

            for (int i = 0; i < 7; i++) {
                int x = 16 + i * slotW;
                int barH = (int) Math.round(((double) haftalik[i] / maxVal) * (barAlanH - 22));
                int y = 32 + (barAlanH - 22) - barH;

                g2.setColor(TemaYoneticisi.kartIkincil());
                g2.fillRoundRect(x, 32, Math.max(12, slotW - 10), barAlanH - 22, 6, 6);

                g2.setColor(TemaYoneticisi.anaVurgu());
                g2.fillRoundRect(x, y, Math.max(12, slotW - 10), barH, 6, 6);

                g2.setColor(TemaYoneticisi.birincilMetin());
                g2.drawString(String.valueOf(haftalik[i]), x + 2, Math.max(28, y - 3));
                g2.drawString(gunler[i], x, h - 10);
            }

            int sagX = solW + 16;
            int sagW = Math.max(120, w - sagX - 14);
            g2.drawString("Aylık Hafta Dağılımı (1-4. Hafta)", sagX, 18);

            String[] haftalar = {"H1", "H2", "H3", "H4"};
            int hSlot = Math.max(24, (sagW - 16) / 4);
            for (int i = 0; i < 4; i++) {
                int x = sagX + i * hSlot;
                int barH = (int) Math.round(((double) aylik[i] / maxVal) * (barAlanH - 22));
                int y = 32 + (barAlanH - 22) - barH;

                g2.setColor(TemaYoneticisi.kartIkincil());
                g2.fillRoundRect(x, 32, Math.max(14, hSlot - 10), barAlanH - 22, 6, 6);

                g2.setColor(TemaYoneticisi.morVurgu());
                g2.fillRoundRect(x, y, Math.max(14, hSlot - 10), barH, 6, 6);

                g2.setColor(TemaYoneticisi.birincilMetin());
                g2.drawString(String.valueOf(aylik[i]), x + 2, Math.max(28, y - 3));
                g2.drawString(haftalar[i], x + 2, h - 10);
            }

            g2.setColor(TemaYoneticisi.kartKenarlik());
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawLine(solW + 4, 14, solW + 4, h - 10);

            g2.dispose();
        }
    }

    private static class BransYogunlukGrafikPanel extends JPanel {
        private List<BransYogunlukSatiri> satirlar = List.of();

        BransYogunlukGrafikPanel() {
            setOpaque(false);
        }

        void setSatirlar(List<BransYogunlukSatiri> satirlar) {
            this.satirlar = satirlar != null ? satirlar : List.of();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            if (satirlar.isEmpty()) {
                g2.dispose();
                return;
            }

            int maxRandevu = 1;
            for (BransYogunlukSatiri s : satirlar) {
                maxRandevu = Math.max(maxRandevu, s.toplamRandevu);
            }

            int n = satirlar.size();
            int barAlanH = Math.max(48, h - 46);
            int slotW = Math.max(36, (w - 28) / n);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            for (int i = 0; i < n; i++) {
                BransYogunlukSatiri s = satirlar.get(i);
                int x = 14 + i * slotW;
                int barH = (int) Math.round(((double) s.toplamRandevu / maxRandevu) * (barAlanH - 18));
                int y = 20 + (barAlanH - 18) - barH;

                g2.setColor(TemaYoneticisi.kartIkincil());
                g2.fillRoundRect(x, 20, Math.max(18, slotW - 14), barAlanH - 18, 6, 6);

                g2.setColor(i == 0 && s.toplamRandevu > 0 ? TemaYoneticisi.morVurgu() : TemaYoneticisi.basari());
                g2.fillRoundRect(x, y, Math.max(18, slotW - 14), barH, 6, 6);

                g2.setColor(TemaYoneticisi.birincilMetin());
                g2.drawString(String.valueOf(s.toplamRandevu), x + 4, Math.max(16, y - 3));

                String kisaAd = s.brans.length() > 11 ? s.brans.substring(0, 11) + "." : s.brans;
                g2.drawString(kisaAd, x, h - 8);
            }

            g2.dispose();
        }
    }
}
