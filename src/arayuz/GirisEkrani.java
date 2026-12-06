package arayuz;

import Tasarimlar.ArkaPlanTasarimi;
import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import bilesenler.AcilirBildirim;
import bilesenler.GorselYukleyici;
import model.Kullanici;
import servis.KimlikDogrulamaServisi;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GirisEkrani extends JFrame {
    private final KimlikDogrulamaServisi dogrulamaServisi = new KimlikDogrulamaServisi();
    private String seciliRolKod = "HASTA";

    private JLabel lblLogo;
    private JLabel lblMarkaBaslik;
    private JLabel lblMarkaAlt;
    private JLabel lblRolBaslik;
    private JLabel lblSifreBaslik;
    private JPasswordField txtSifre;
    private JButton btnGoz;
    private JButton btnSifreUnuttum;
    private ButonTasarimi btnTema;
    private ButonTasarimi btnGiris;
    private KompaktRolKarti[] rolKartlari;

    public GirisEkrani() {
        setTitle("VitaCore Klinik Otomasyonu - Giriş");
        setSize(820, 520);
        setMinimumSize(new Dimension(740, 490));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ArkaPlanTasarimi arkaPlan = new ArkaPlanTasarimi(true);
        arkaPlan.setLayout(new BorderLayout(14, 14));
        arkaPlan.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel ustBar = new JPanel(new BorderLayout());
        ustBar.setOpaque(false);

        JLabel lblUstBaslik = new JLabel("VitaCore Sağlık & Klinik Portalı");
        lblUstBaslik.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUstBaslik.setForeground(TemaYoneticisi.birincilMetin());

        btnTema = new ButonTasarimi(
                TemaYoneticisi.isKaranlikMod() ? "Açık Mod" : "Koyu Mod",
                TemaYoneticisi.morVurgu()
        );
        btnTema.addActionListener(e -> {
            TemaYoneticisi.temaDegistir();
            temaUygula();
            repaint();
        });

        ustBar.add(lblUstBaslik, BorderLayout.WEST);
        ustBar.add(btnTema, BorderLayout.EAST);

        KartPanelTasarimi anaKart = new KartPanelTasarimi(new BorderLayout(12, 12));
        anaKart.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel markaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        markaPanel.setOpaque(false);

        lblLogo = new JLabel(GorselYukleyici.ikonYukle("logo.png", 56, 56, "VC"));
        markaPanel.add(lblLogo);

        JPanel markaYazi = new JPanel();
        markaYazi.setLayout(new BoxLayout(markaYazi, BoxLayout.Y_AXIS));
        markaYazi.setOpaque(false);

        lblMarkaBaslik = new JLabel("VitaCore Klinik");
        lblMarkaBaslik.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblMarkaBaslik.setAlignmentX(LEFT_ALIGNMENT);

        lblMarkaAlt = new JLabel("Akıllı Klinik, Hasta Kayıt, Randevu & Sağlık Takip Sistemi");
        lblMarkaAlt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblMarkaAlt.setAlignmentX(LEFT_ALIGNMENT);

        markaYazi.add(lblMarkaBaslik);
        markaYazi.add(Box.createVerticalStrut(2));
        markaYazi.add(lblMarkaAlt);
        markaPanel.add(markaYazi);

        JPanel ortaPanel = new JPanel(new BorderLayout(0, 6));
        ortaPanel.setOpaque(false);

        lblRolBaslik = new JLabel("Giriş / Kayıt Rolünü Seçiniz");
        lblRolBaslik.setFont(new Font("Segoe UI", Font.BOLD, 13));
        ortaPanel.add(lblRolBaslik, BorderLayout.NORTH);

        JPanel rollerSatir = new JPanel(new GridLayout(1, 4, 10, 0));
        rollerSatir.setOpaque(false);
        rollerSatir.setPreferredSize(new Dimension(0, 68));
        rollerSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        // {kod, servisRolAdi, gorunenEtiket, renkHex}
        String[][] roller = {
                {"HASTA", "Hasta", "Hasta", "#10B981"},
                {"DOKTOR", "Doktor", "Doktor", "#0EA5E9"},
                {"HEMSIRE", "Hemşire", "Hemşire", "#8B5CF6"},
                {"YONETICI", "Yönetici", "Yönetici", "#F59E0B"}
        };

        rolKartlari = new KompaktRolKarti[roller.length];
        for (int i = 0; i < roller.length; i++) {
            final String kod = roller[i][0];
            KompaktRolKarti kart = new KompaktRolKarti(
                    kod,
                    roller[i][1],
                    roller[i][2],
                    Color.decode(roller[i][3])
            );
            kart.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    seciliRolKod = kod;
                    rolSeciminiGuncelle();
                }
            });
            rolKartlari[i] = kart;
            rollerSatir.add(kart);
        }

        JPanel ortaSarmalayici = new JPanel(new BorderLayout());
        ortaSarmalayici.setOpaque(false);
        ortaSarmalayici.add(rollerSatir, BorderLayout.NORTH);
        ortaPanel.add(ortaSarmalayici, BorderLayout.CENTER);

        JPanel altPanel = new JPanel();
        altPanel.setLayout(new BoxLayout(altPanel, BoxLayout.Y_AXIS));
        altPanel.setOpaque(false);

        lblSifreBaslik = new JLabel("Güvenlik Şifresi");
        lblSifreBaslik.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSifreBaslik.setAlignmentX(LEFT_ALIGNMENT);

        JPanel sifreSatir = new JPanel(new BorderLayout(8, 0));
        sifreSatir.setOpaque(false);
        sifreSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        sifreSatir.setAlignmentX(LEFT_ALIGNMENT);

        txtSifre = new JPasswordField();
        txtSifre.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtSifre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaYoneticisi.kartKenarlik(), 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        txtSifre.addActionListener(e -> girisYap());

        btnGoz = new JButton("Göster");
        btnGoz.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnGoz.setFocusPainted(false);
        btnGoz.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnGoz.addActionListener(e -> {
            if (txtSifre.getEchoChar() == (char) 0) {
                txtSifre.setEchoChar('•');
                btnGoz.setText("Göster");
            } else {
                txtSifre.setEchoChar((char) 0);
                btnGoz.setText("Gizle");
            }
        });

        sifreSatir.add(txtSifre, BorderLayout.CENTER);
        sifreSatir.add(btnGoz, BorderLayout.EAST);

        JPanel yardimSatir = new JPanel(new BorderLayout());
        yardimSatir.setOpaque(false);
        yardimSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        yardimSatir.setAlignmentX(LEFT_ALIGNMENT);

        btnSifreUnuttum = new JButton("Şifremi Unuttum");
        btnSifreUnuttum.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSifreUnuttum.setBorderPainted(false);
        btnSifreUnuttum.setContentAreaFilled(false);
        btnSifreUnuttum.setFocusPainted(false);
        btnSifreUnuttum.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSifreUnuttum.addActionListener(e -> sifreUnuttumPenceresiAc());

        yardimSatir.add(btnSifreUnuttum, BorderLayout.WEST);

        btnGiris = new ButonTasarimi("Panele Giriş Yap", TemaYoneticisi.basari());
        btnGiris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnGiris.setAlignmentX(LEFT_ALIGNMENT);
        btnGiris.addActionListener(e -> girisYap());

        altPanel.add(lblSifreBaslik);
        altPanel.add(Box.createVerticalStrut(5));
        altPanel.add(sifreSatir);
        altPanel.add(Box.createVerticalStrut(3));
        altPanel.add(yardimSatir);
        altPanel.add(Box.createVerticalStrut(8));
        altPanel.add(btnGiris);

        anaKart.add(markaPanel, BorderLayout.NORTH);
        anaKart.add(ortaPanel, BorderLayout.CENTER);
        anaKart.add(altPanel, BorderLayout.SOUTH);

        arkaPlan.add(ustBar, BorderLayout.NORTH);
        arkaPlan.add(anaKart, BorderLayout.CENTER);

        setContentPane(arkaPlan);
        temaUygula();
        rolSeciminiGuncelle();
    }

    private String seciliServisRolu() {
        for (KompaktRolKarti kart : rolKartlari) {
            if (kart.getKod().equals(seciliRolKod)) {
                return kart.getServisRolu();
            }
        }
        return "Hasta";
    }

    private void sifreUnuttumPenceresiAc() {
        String servisRolu = seciliServisRolu();
        JDialog dialog = new JDialog(this, "Şifre Sıfırlama Talebi", true);
        dialog.setSize(440, 250);
        dialog.setLocationRelativeTo(this);

        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(12, 12));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblBaslik = new JLabel("Şifre Hatırlatma / Sıfırlama");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBaslik.setForeground(TemaYoneticisi.birincilMetin());

        JLabel lblAciklama = new JLabel(
                "<html><div style='width:370px; line-height:1.5'>Seçili rol (<b>" + servisRolu
                        + "</b>) için sıfırlama veya hatırlatma talebi oluşturabilirsiniz.</div></html>"
        );
        lblAciklama.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblAciklama.setForeground(TemaYoneticisi.ikincilMetin());

        MetinKutusuTasarimi txtBilgi = new MetinKutusuTasarimi("E-posta, telefon veya kullanıcı adı...");
        txtBilgi.temaUygula();

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        alt.setOpaque(false);

        ButonTasarimi btnGonder = new ButonTasarimi("Talep Gönder", TemaYoneticisi.anaVurgu());
        btnGonder.addActionListener(e -> {
            String hatirlatma = dogrulamaServisi.sifreHatirlatmaBilgisi(servisRolu)
                    .replaceAll("<[^>]*>", "");
            dialog.dispose();
            AcilirBildirim.goster(
                    this,
                    "Hatırlatma Bilgisi",
                    hatirlatma,
                    AcilirBildirim.Tur.BILGI
            );
        });

        ButonTasarimi btnKapat = new ButonTasarimi("Kapat", TemaYoneticisi.morVurgu());
        btnKapat.addActionListener(e -> dialog.dispose());

        alt.add(btnKapat);
        alt.add(btnGonder);

        kart.add(lblBaslik, BorderLayout.NORTH);
        kart.add(lblAciklama, BorderLayout.CENTER);

        JPanel merkezAlt = new JPanel(new BorderLayout(0, 10));
        merkezAlt.setOpaque(false);
        merkezAlt.add(txtBilgi, BorderLayout.CENTER);
        merkezAlt.add(alt, BorderLayout.SOUTH);
        kart.add(merkezAlt, BorderLayout.SOUTH);

        dialog.setContentPane(kart);
        dialog.setVisible(true);
    }

    private void girisYap() {
        String sifre = new String(txtSifre.getPassword());
        try {
            Kullanici kullanici = dogrulamaServisi.girisYap(seciliServisRolu(), "", sifre);
            AnaPanel anaPanel = new AnaPanel(kullanici);
            anaPanel.setVisible(true);
            dispose();
        } catch (IllegalArgumentException ex) {
            AcilirBildirim.goster(
                    this,
                    "Giriş Başarısız",
                    ex.getMessage(),
                    AcilirBildirim.Tur.HATA
            );
        }
    }

    private void rolSeciminiGuncelle() {
        for (KompaktRolKarti kart : rolKartlari) {
            kart.setSecili(kart.getKod().equals(seciliRolKod));
        }
    }

    private void temaUygula() {
        btnTema.setText(TemaYoneticisi.isKaranlikMod() ? "Açık Mod" : "Koyu Mod");
        Color metin = TemaYoneticisi.birincilMetin();
        Color ikincil = TemaYoneticisi.ikincilMetin();

        lblMarkaBaslik.setForeground(metin);
        lblMarkaAlt.setForeground(ikincil);
        lblRolBaslik.setForeground(metin);
        lblSifreBaslik.setForeground(metin);

        txtSifre.setBackground(TemaYoneticisi.inputArkaPlan());
        txtSifre.setForeground(metin);
        txtSifre.setCaretColor(metin);
        txtSifre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaYoneticisi.kartKenarlik(), 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));

        btnGoz.setBackground(TemaYoneticisi.kartIkincil());
        btnGoz.setForeground(metin);

        btnSifreUnuttum.setForeground(
                TemaYoneticisi.isKaranlikMod() ? new Color(125, 211, 252) : TemaYoneticisi.anaVurgu()
        );

        if (rolKartlari != null) {
            for (KompaktRolKarti kart : rolKartlari) {
                kart.repaint();
            }
        }
        revalidate();
        repaint();
    }

    private static class KompaktRolKarti extends JPanel {
        private final String kod;
        private final String servisRolu;
        private final String etiket;
        private final Color vurguRengi;
        private final JLabel lblAd;
        private boolean secili;

        KompaktRolKarti(String kod, String servisRolu, String etiket, Color vurguRengi) {
            this.kod = kod;
            this.servisRolu = servisRolu;
            this.etiket = etiket;
            this.vurguRengi = vurguRengi;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setLayout(new GridBagLayout());
            setBorder(new EmptyBorder(8, 8, 8, 8));

            lblAd = new JLabel(etiket, SwingConstants.CENTER);
            lblAd.setFont(new Font("Segoe UI", Font.BOLD, 14));
            add(lblAd);
        }

        String getKod() {
            return kod;
        }

        String getServisRolu() {
            return servisRolu;
        }

        void setSecili(boolean secili) {
            this.secili = secili;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            Color zemin = secili ? vurguRengi : TemaYoneticisi.kartIkincil();
            Color cerceve = secili ? TemaYoneticisi.birincilMetin() : vurguRengi;

            g2.setColor(zemin);
            g2.fillRoundRect(0, 0, w, h, 12, 12);

            g2.setColor(vurguRengi);
            g2.fillRoundRect(0, 0, w, 5, 12, 12);

            g2.setColor(cerceve);
            g2.setStroke(new BasicStroke(secili ? 2.2f : 1.5f));
            g2.drawRoundRect(1, 1, w - 2, h - 2, 12, 12);

            lblAd.setForeground(secili ? Color.WHITE : TemaYoneticisi.birincilMetin());

            g2.dispose();
            super.paintComponent(g);
        }
    }
}