package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import bilesenler.AcilirBildirim;
import bilesenler.DurumRozeti;
import bilesenler.GorselYukleyici;
import model.Kullanici;
import servis.KlinikServisi;
import servis.IslemGecmisiServisi;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Locale;

public class IletisimPaneli extends JPanel {
    private final Kullanici aktifKullanici;
    private final KlinikServisi klinikServisi;

    private static final String[] KLINIK_GORSELLER = {"klinik_1.png", "klinik_2.png", "klinik_3.png"};
    private int gorselIndex = 0;

    private KartPanelTasarimi solKart;
    private KartPanelTasarimi sagKart;
    private JLabel lblKlinikGorsel;
    private JLabel lblGorselSayac;
    private JLabel lblIletisimBilgi;
    private JLabel lblSagBaslik;
    private JLabel lblAktifOturum;
    private DurumRozeti rozetRol;
    private MetinKutusuTasarimi txtKonu;
    private JComboBox<String> cmbBirim;
    private JTextArea txtMesaj;
    private JScrollPane mesajScroll;
    private ButonTasarimi btnGonder;

    public IletisimPaneli(Kullanici aktifKullanici, KlinikServisi klinikServisi) {
        this.aktifKullanici = aktifKullanici;
        this.klinikServisi = klinikServisi;

        setLayout(new BorderLayout(12, 12));
        setOpaque(false);

        solKart = new KartPanelTasarimi(new BorderLayout(10, 10));
        solKart.setBorder(new EmptyBorder(16, 18, 16, 18));

        lblKlinikGorsel = new JLabel(GorselYukleyici.ikonYukle(KLINIK_GORSELLER[0], 300, 170, "VitaCore Klinik"));
        lblKlinikGorsel.setHorizontalAlignment(JLabel.CENTER);
        lblKlinikGorsel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lblKlinikGorsel.setToolTipText("Tam boyutta görüntülemek için tıklayın");
        lblKlinikGorsel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    klinikGorseliniBuyut();
                }
            }
        });

        JPanel gorselAlt = new JPanel(new BorderLayout());
        gorselAlt.setOpaque(false);
        lblGorselSayac = new JLabel("Görsel 1 / " + KLINIK_GORSELLER.length);
        lblGorselSayac.setFont(new Font("Segoe UI", Font.BOLD, 12));

        ButonTasarimi btnBuyut = new ButonTasarimi("Büyüt", TemaYoneticisi.anaVurgu());
        btnBuyut.setPreferredSize(new Dimension(76, 30));
        btnBuyut.addActionListener(e -> klinikGorseliniBuyut());

        ButonTasarimi btnDegistir = new ButonTasarimi("Diğer Görsel", TemaYoneticisi.anaVurgu());
        btnDegistir.setPreferredSize(new Dimension(122, 30));
        btnDegistir.addActionListener(e -> {
            gorselIndex = (gorselIndex + 1) % KLINIK_GORSELLER.length;
            gorseliYenile();
        });

        JPanel gorselDugmeleri = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 4, 0));
        gorselDugmeleri.setOpaque(false);
        gorselDugmeleri.add(btnBuyut);
        gorselDugmeleri.add(btnDegistir);
        gorselAlt.add(lblGorselSayac, BorderLayout.WEST);
        gorselAlt.add(gorselDugmeleri, BorderLayout.EAST);

        JPanel gorselKutusu = new JPanel(new BorderLayout(6, 6));
        gorselKutusu.setOpaque(false);
        gorselKutusu.setPreferredSize(new Dimension(300, 205));
        gorselKutusu.add(lblKlinikGorsel, BorderLayout.CENTER);
        gorselKutusu.add(gorselAlt, BorderLayout.SOUTH);

        lblIletisimBilgi = new JLabel(
                "<html><b>VitaCore Klinik İletişim Merkezi</b><br>"
                        + "Adres: Sağlık Caddesi No: 24, Ataşehir / İstanbul<br>"
                        + "Danışma: 0 (216) 555 01 90 | Acil Triaj: 0 (216) 555 01 12<br>"
                        + "E-Posta: iletisim@vitacoreklinik.com<br>"
                        + "Çalışma Saatleri: Hafta İçi 08:00 - 20:00 | Cumartesi 09:00 - 15:00</html>"
        );
        lblIletisimBilgi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblIletisimBilgi.setVerticalAlignment(JLabel.TOP);

        solKart.add(gorselKutusu, BorderLayout.NORTH);
        solKart.add(lblIletisimBilgi, BorderLayout.CENTER);

        sagKart = new KartPanelTasarimi(new BorderLayout(10, 10));
        sagKart.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel sagUst = new JPanel();
        sagUst.setLayout(new BoxLayout(sagUst, BoxLayout.Y_AXIS));
        sagUst.setOpaque(false);

        lblSagBaslik = new JLabel("Klinik Danışma & Mesaj Gönder");
        lblSagBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSagBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel oturumSatir = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        oturumSatir.setOpaque(false);
        oturumSatir.setAlignmentX(Component.LEFT_ALIGNMENT);

        rozetRol = new DurumRozeti(aktifKullanici.getRol().toUpperCase(Locale.ROOT), TemaYoneticisi.anaVurgu());
        lblAktifOturum = new JLabel("Gönderen: " + aktifKullanici.getAdSoyad());
        lblAktifOturum.setFont(new Font("Segoe UI", Font.BOLD, 12));

        oturumSatir.add(rozetRol);
        oturumSatir.add(lblAktifOturum);

        sagUst.add(lblSagBaslik);
        sagUst.add(Box.createVerticalStrut(6));
        sagUst.add(oturumSatir);

        JPanel formKutu = new JPanel(new BorderLayout(8, 8));
        formKutu.setOpaque(false);

        JPanel ustAlanlar = new JPanel(new GridLayout(2, 1, 8, 8));
        ustAlanlar.setOpaque(false);
        txtKonu = new MetinKutusuTasarimi("Mesaj Konusu (Örn: Randevu / Tahlil / Danışma)");
        cmbBirim = new JComboBox<>(new String[]{
                "Hasta Danışma", "Randevu Koordinasyonu", "Laboratuvar & Tahlil Birimi", "Klinik Destek"
        });
        ustAlanlar.add(txtKonu);
        ustAlanlar.add(cmbBirim);

        txtMesaj = new JTextArea();
        txtMesaj.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtMesaj.setLineWrap(true);
        txtMesaj.setWrapStyleWord(true);
        txtMesaj.setBorder(new EmptyBorder(10, 12, 10, 12));

        mesajScroll = new JScrollPane(txtMesaj);
        mesajScroll.setBorder(BorderFactory.createLineBorder(TemaYoneticisi.kartKenarlik(), 1, true));

        formKutu.add(ustAlanlar, BorderLayout.NORTH);
        formKutu.add(mesajScroll, BorderLayout.CENTER);

        btnGonder = new ButonTasarimi("Mesajı İlet", TemaYoneticisi.basari());
        btnGonder.setPreferredSize(new Dimension(160, 40));
        btnGonder.addActionListener(e -> mesajGonder());

        sagKart.add(sagUst, BorderLayout.NORTH);
        sagKart.add(formKutu, BorderLayout.CENTER);
        sagKart.add(btnGonder, BorderLayout.SOUTH);

        JPanel anaGrid = new JPanel(new GridLayout(1, 2, 12, 12));
        anaGrid.setOpaque(false);
        anaGrid.add(solKart);
        anaGrid.add(sagKart);

        JScrollPane scroll = new JScrollPane(anaGrid);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        add(scroll, BorderLayout.CENTER);
        temaUygula();
    }

    private void gorseliYenile() {
        String dosya = KLINIK_GORSELLER[gorselIndex];
        lblKlinikGorsel.setIcon(GorselYukleyici.ikonYukle(dosya, 300, 170, "VitaCore Klinik"));
        lblGorselSayac.setText("Görsel " + (gorselIndex + 1) + " / " + KLINIK_GORSELLER.length);
    }

    private void klinikGorseliniBuyut() {
        String dosya = KLINIK_GORSELLER[gorselIndex];
        Rectangle ekranSinirlari = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        ImageIcon orijinal = GorselYukleyici.ekranaSigdirIkonYukle(dosya,
                Math.max(1, ekranSinirlari.width - 80),
                Math.max(1, ekranSinirlari.height - 120));
        if (orijinal == null || orijinal.getIconWidth() <= 0 || orijinal.getIconHeight() <= 0) {
            AcilirBildirim.goster(this, "Görsel Açılmadı",
                    "Klinik görseli okunamadı.", AcilirBildirim.Tur.HATA);
            return;
        }

        Frame sahip = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog pencere = new JDialog(sahip, "Klinik Görünüm " + (gorselIndex + 1), true);
        JLabel lblOrijinal = new JLabel(orijinal);
        lblOrijinal.setHorizontalAlignment(JLabel.CENTER);
        JScrollPane kaydirma = new JScrollPane(lblOrijinal);
        kaydirma.setBorder(null);
        pencere.add(kaydirma, BorderLayout.CENTER);

        int genislik = Math.min(ekranSinirlari.width, Math.max(420, orijinal.getIconWidth() + 40));
        int yukseklik = Math.min(ekranSinirlari.height, Math.max(320, orijinal.getIconHeight() + 80));
        pencere.setMinimumSize(new Dimension(Math.min(360, ekranSinirlari.width),
                Math.min(260, ekranSinirlari.height)));
        pencere.setSize(genislik, yukseklik);
        pencere.setLocationRelativeTo(this);
        pencere.setVisible(true);
    }

    private void mesajGonder() {
        String konu = txtKonu.getText().trim();
        String icerik = txtMesaj.getText().trim();
        if (konu.isEmpty() || icerik.isEmpty()) {
            AcilirBildirim.goster(this, "Eksik Bilgi", "Lütfen mesaj konusunu ve içeriğini yazınız.", AcilirBildirim.Tur.UYARI);
            return;
        }
        try {
            klinikServisi.mesajKaydet(aktifKullanici.getAdSoyad(),
                    String.valueOf(cmbBirim.getSelectedItem()), konu, icerik);
        } catch (IllegalArgumentException ex) {
            AcilirBildirim.goster(this, "Mesaj Gönderilemedi", ex.getMessage(), AcilirBildirim.Tur.UYARI);
            return;
        }
        IslemGecmisiServisi.kaydet(aktifKullanici.getAdSoyad(), aktifKullanici.getRol(),
                "İletişim mesajı gönderildi", "-");
        txtKonu.setText("");
        txtMesaj.setText("");
        AcilirBildirim.goster(
                this,
                "Mesaj İletildi",
                "Mesajınız " + cmbBirim.getSelectedItem() + " birimine başarıyla gönderildi.",
                AcilirBildirim.Tur.BASARI
        );
    }

    public void temaUygula() {
        Color metin = TemaYoneticisi.birincilMetin();
        Color ikincil = TemaYoneticisi.ikincilMetin();

        lblGorselSayac.setForeground(metin);
        lblIletisimBilgi.setForeground(ikincil);
        lblSagBaslik.setForeground(metin);
        lblAktifOturum.setForeground(ikincil);

        txtKonu.temaUygula();
        cmbBirim.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbBirim.setForeground(metin);

        txtMesaj.setBackground(TemaYoneticisi.inputArkaPlan());
        txtMesaj.setForeground(metin);
        txtMesaj.setCaretColor(metin);

        gorseliYenile();
        solKart.repaint();
        sagKart.repaint();
    }
}
