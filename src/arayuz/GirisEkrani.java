package arayuz;

import Tasarimlar.ArkaPlanTasarimi;
import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import bilesenler.AcilirBildirim;
import bilesenler.GorselYukleyici;
import bilesenler.MaskeliMetinKutusu;
import model.Kullanici;
import servis.KimlikDogrulamaServisi;
import servis.IslemGecmisiServisi;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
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
    private static final String YONETICI_KULLANICI_ADI = "yonetici"; // yönetici ekranda kullanıcı adı girmez
    private String seciliRolKod = "HASTA";

    private JLabel lblLogo;
    private JLabel lblMarkaBaslik;
    private JLabel lblMarkaAlt;
    private JLabel lblUstBaslik;
    private JLabel lblRolBaslik;
    private JLabel lblKullaniciBaslik;
    private JLabel lblSifreBaslik;
    private MetinKutusuTasarimi txtKullaniciAdi;
    private JPasswordField txtSifre;
    private JButton btnGoz;
    private JButton btnSifreUnuttum;
    private JButton btnKayitOl;
    private ButonTasarimi btnTema;
    private ButonTasarimi btnGiris;
    private KompaktRolKarti[] rolKartlari;

    public GirisEkrani() {
        setTitle("VitaCore Klinik Otomasyonu - Giriş");
        setSize(840, 550);
        setMinimumSize(new Dimension(760, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ArkaPlanTasarimi arkaPlan = new ArkaPlanTasarimi(true);
        arkaPlan.setLayout(new BorderLayout(14, 14));
        arkaPlan.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel ustBar = new JPanel(new BorderLayout());
        ustBar.setOpaque(false);

        lblUstBaslik = new JLabel("VitaCore Sağlık & Klinik Portalı");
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

        JPanel ortaPanel = new JPanel();
        ortaPanel.setLayout(new BoxLayout(ortaPanel, BoxLayout.Y_AXIS));
        ortaPanel.setOpaque(false);

        lblRolBaslik = new JLabel("Giriş / Kayıt Rolünü Seçiniz");
        lblRolBaslik.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblRolBaslik.setAlignmentX(LEFT_ALIGNMENT);
        ortaPanel.add(lblRolBaslik);
        ortaPanel.add(Box.createVerticalStrut(10));

        JPanel rollerSatir = new JPanel(new GridLayout(1, 2, 12, 0));
        rollerSatir.setOpaque(false);
        rollerSatir.setPreferredSize(new Dimension(0, 76));
        rollerSatir.setMinimumSize(new Dimension(0, 76));
        rollerSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
        rollerSatir.setAlignmentX(LEFT_ALIGNMENT);

        // {kod, servisRolAdi, gorunenEtiket, renkHex}
        String[][] roller = {
                {"HASTA", "Hasta", "Hasta", "#10B981"},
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
            MouseAdapter rolSecici = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    rolSec(kod);
                }
            };
            kart.addMouseListener(rolSecici);
            kart.lblAd.addMouseListener(rolSecici);
            rolKartlari[i] = kart;
            rollerSatir.add(kart);
        }
        ortaPanel.add(rollerSatir);

        JPanel altPanel = new JPanel();
        altPanel.setLayout(new BoxLayout(altPanel, BoxLayout.Y_AXIS));
        altPanel.setOpaque(false);

        lblKullaniciBaslik = new JLabel("Kullanıcı Adı");
        lblKullaniciBaslik.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblKullaniciBaslik.setAlignmentX(LEFT_ALIGNMENT);
        txtKullaniciAdi = new MetinKutusuTasarimi("Kullanıcı adınızı girin");
        txtKullaniciAdi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtKullaniciAdi.setAlignmentX(LEFT_ALIGNMENT);
        txtKullaniciAdi.addActionListener(e -> txtSifre.requestFocusInWindow());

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

        btnKayitOl = new JButton("Kayıt Ol");
        btnKayitOl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnKayitOl.setBorderPainted(false);
        btnKayitOl.setContentAreaFilled(false);
        btnKayitOl.setFocusPainted(false);
        btnKayitOl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnKayitOl.addActionListener(e -> kayitPenceresiAc());

        yardimSatir.add(btnSifreUnuttum, BorderLayout.WEST);
        yardimSatir.add(btnKayitOl, BorderLayout.EAST);

        btnGiris = new ButonTasarimi("Panele Giriş Yap", TemaYoneticisi.basari());
        btnGiris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnGiris.setAlignmentX(LEFT_ALIGNMENT);
        btnGiris.addActionListener(e -> girisYap());

        altPanel.add(lblKullaniciBaslik);
        altPanel.add(Box.createVerticalStrut(4));
        altPanel.add(txtKullaniciAdi);
        altPanel.add(Box.createVerticalStrut(6));
        altPanel.add(lblSifreBaslik);
        altPanel.add(Box.createVerticalStrut(5));
        altPanel.add(sifreSatir);
        altPanel.add(Box.createVerticalStrut(3));
        altPanel.add(yardimSatir);
        altPanel.add(Box.createVerticalStrut(8));
        altPanel.add(btnGiris);

        JPanel girisIcerik = new JPanel();
        girisIcerik.setLayout(new BoxLayout(girisIcerik, BoxLayout.Y_AXIS));
        girisIcerik.setOpaque(false);
        girisIcerik.add(ortaPanel);
        girisIcerik.add(Box.createVerticalStrut(16));
        girisIcerik.add(altPanel);

        anaKart.add(markaPanel, BorderLayout.NORTH);
        anaKart.add(girisIcerik, BorderLayout.CENTER);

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

    private boolean yoneticiSecili() {
        return "Yönetici".equals(seciliServisRolu());
    }

    // Yönetici için sabit kullanıcı adı, hasta için kutuya yazılan değer
    private String girisKullaniciAdi() {
        return yoneticiSecili() ? YONETICI_KULLANICI_ADI : txtKullaniciAdi.getText();
    }

    private void sifreUnuttumPenceresiAc() {
        String servisRolu = seciliServisRolu();
        JDialog dialog = new JDialog(this, "Yeni Şifre Belirle", true);
        dialog.setSize(490, 350);
        dialog.setLocationRelativeTo(this);

        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(12, 12));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblBaslik = new JLabel("" + servisRolu + " hesabı için yeni şifre belirleyin");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBaslik.setForeground(TemaYoneticisi.birincilMetin());

        boolean hastaHesabi = "Hasta".equalsIgnoreCase(servisRolu);
        JLabel lblAciklama = new JLabel(hastaHesabi
                ? "Hesabınızı T.C. kimlik numaranızla doğrulayıp yeni şifre belirleyin."
                : "Hesabınızı mevcut şifrenizle doğrulayıp yeni şifre belirleyin.");
        lblAciklama.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblAciklama.setForeground(TemaYoneticisi.ikincilMetin());

        MetinKutusuTasarimi txtBilgi = new MetinKutusuTasarimi("Kullanıcı adı");
        txtBilgi.setText(girisKullaniciAdi().trim());
        txtBilgi.temaUygula();
        JTextField txtDogrulama;
        JTextField txtEkDogrulama;
        if (hastaHesabi) {
            MaskeliMetinKutusu tcAlani = new MaskeliMetinKutusu(MaskeliMetinKutusu.MaskeTuru.TC_KIMLIK, "11 haneli T.C.");
            tcAlani.temaUygula();
            txtDogrulama = tcAlani;
            MaskeliMetinKutusu telefonAlani = new MaskeliMetinKutusu(MaskeliMetinKutusu.MaskeTuru.TELEFON, "11 haneli telefon");
            telefonAlani.temaUygula();
            txtEkDogrulama = telefonAlani;
        } else {
            JPasswordField mevcutSifre = new JPasswordField();
            temaUygulaAlan(mevcutSifre);
            txtDogrulama = mevcutSifre;
            txtEkDogrulama = null;
        }
        JPasswordField txtYeniSifre = new JPasswordField();
        JPasswordField txtYeniSifreTekrar = new JPasswordField();
        temaUygulaAlan(txtYeniSifre);
        temaUygulaAlan(txtYeniSifreTekrar);

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        alt.setOpaque(false);

        ButonTasarimi btnGonder = new ButonTasarimi("Şifreyi Güncelle", TemaYoneticisi.anaVurgu());
        btnGonder.addActionListener(e -> {
            String yeniSifre = new String(txtYeniSifre.getPassword());
            if (!yeniSifre.equals(new String(txtYeniSifreTekrar.getPassword()))) {
                AcilirBildirim.goster(dialog, "Şifreler Eşleşmiyor", "İki şifre alanına aynı değeri yazın.", AcilirBildirim.Tur.UYARI);
                return;
            }
            try {
                String dogrulama = txtDogrulama instanceof JPasswordField
                        ? new String(((JPasswordField) txtDogrulama).getPassword()) : txtDogrulama.getText();
                String ekDogrulama = txtEkDogrulama == null ? "" : txtEkDogrulama.getText();
                dogrulamaServisi.sifreGuncelle(servisRolu, txtBilgi.getText(), dogrulama, ekDogrulama, yeniSifre);
                IslemGecmisiServisi.kaydet(txtBilgi.getText().trim(), servisRolu,
                        "Hesap şifresi güncellendi", "-");
                dialog.dispose();
                AcilirBildirim.goster(this, "Şifre Güncellendi", "Yeni şifrenizle giriş yapabilirsiniz.", AcilirBildirim.Tur.BASARI);
            } catch (IllegalArgumentException ex) {
                AcilirBildirim.goster(dialog, "Şifre Güncellenemedi", ex.getMessage(), AcilirBildirim.Tur.HATA);
            }
        });

        ButonTasarimi btnKapat = new ButonTasarimi("Kapat", TemaYoneticisi.morVurgu());
        btnKapat.addActionListener(e -> dialog.dispose());

        alt.add(btnKapat);
        alt.add(btnGonder);

        kart.add(lblBaslik, BorderLayout.NORTH);
        kart.add(lblAciklama, BorderLayout.CENTER);

        JPanel sifreFormu = new JPanel(new GridLayout(hastaHesabi ? 5 : 3, 2, 8, 8));
        sifreFormu.setOpaque(false);
        String dogrulamaEtiketi = hastaHesabi ? "T.C. Kimlik No" : "Mevcut şifre";
        String[] formEtiketleri = hastaHesabi
                ? new String[]{"Kullanıcı adı", dogrulamaEtiketi, "Kayıtlı telefon", "Yeni şifre", "Şifre tekrar"}
                : new String[]{dogrulamaEtiketi, "Yeni şifre", "Şifre tekrar"};
        for (String etiket : formEtiketleri) {
            JLabel lbl = new JLabel(etiket);
            lbl.setForeground(TemaYoneticisi.birincilMetin());
            sifreFormu.add(lbl);
            if (etiket.equals("Kullanıcı adı")) sifreFormu.add(txtBilgi);
            else if (etiket.equals(dogrulamaEtiketi)) sifreFormu.add(txtDogrulama);
            else if (etiket.equals("Kayıtlı telefon")) sifreFormu.add(txtEkDogrulama);
            else if (etiket.equals("Yeni şifre")) sifreFormu.add(txtYeniSifre);
            else sifreFormu.add(txtYeniSifreTekrar);
        }
        JPanel merkezAlt = new JPanel(new BorderLayout(0, 10));
        merkezAlt.setOpaque(false);
        merkezAlt.add(sifreFormu, BorderLayout.CENTER);
        merkezAlt.add(alt, BorderLayout.SOUTH);
        kart.add(merkezAlt, BorderLayout.SOUTH);

        dialog.setContentPane(kart);
        dialog.setVisible(true);
    }

    private void temaUygulaAlan(JPasswordField alan) {
        alan.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        alan.setBackground(TemaYoneticisi.inputArkaPlan());
        alan.setForeground(TemaYoneticisi.birincilMetin());
        alan.setCaretColor(TemaYoneticisi.birincilMetin());
    }

    private void kayitPenceresiAc() {
        if (!"Hasta".equals(seciliServisRolu())) {
            AcilirBildirim.goster(this, "Hasta Kaydı", "Yeni hesap kaydı yalnızca hasta rolü için açılabilir.", AcilirBildirim.Tur.BILGI);
            return;
        }
        JDialog dialog = new JDialog(this, "Hasta Hesabı Oluştur", true);
        dialog.setSize(520, 490);
        dialog.setLocationRelativeTo(this);
        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(10, 10));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));
        JLabel baslik = new JLabel("Yeni Hasta Kaydı");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        baslik.setForeground(TemaYoneticisi.birincilMetin());

        String[] etiketler = {"Ad Soyad", "Kullanıcı Adı", "T.C. Kimlik No", "Yaş", "Telefon", "Alerji (isteğe bağlı)", "Şifre", "Şifre (tekrar)"};
        JTextField[] alanlar = new JTextField[etiketler.length];
        JPanel form = new JPanel(new GridLayout(etiketler.length, 2, 8, 8));
        form.setOpaque(false);
        for (int i = 0; i < etiketler.length; i++) {
            JLabel etiket = new JLabel(etiketler[i]);
            etiket.setForeground(TemaYoneticisi.birincilMetin());
            form.add(etiket);
            if (i >= 6) {
                alanlar[i] = new JPasswordField();
                temaUygulaAlan((JPasswordField) alanlar[i]);
            } else if (i == 2) {
                alanlar[i] = new MaskeliMetinKutusu(MaskeliMetinKutusu.MaskeTuru.TC_KIMLIK, "11 hane");
                ((MaskeliMetinKutusu) alanlar[i]).temaUygula();
            } else if (i == 3) {
                alanlar[i] = new MaskeliMetinKutusu(MaskeliMetinKutusu.MaskeTuru.SADECE_SAYI, "Yaş");
                ((MaskeliMetinKutusu) alanlar[i]).temaUygula();
            } else if (i == 4) {
                alanlar[i] = new MaskeliMetinKutusu(MaskeliMetinKutusu.MaskeTuru.TELEFON, "11 hane");
                ((MaskeliMetinKutusu) alanlar[i]).temaUygula();
            } else {
                alanlar[i] = new MetinKutusuTasarimi(etiketler[i]);
                ((MetinKutusuTasarimi) alanlar[i]).temaUygula();
            }
            form.add(alanlar[i]);
        }

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        alt.setOpaque(false);
        ButonTasarimi vazgec = new ButonTasarimi("Vazgeç", TemaYoneticisi.kritik());
        vazgec.addActionListener(e -> dialog.dispose());
        ButonTasarimi olustur = new ButonTasarimi("Hesap Oluştur", TemaYoneticisi.basari());
        olustur.addActionListener(e -> {
            try {
                String sifre = alanlar[6].getText();
                if (!sifre.equals(alanlar[7].getText())) {
                    alanlar[7].requestFocusInWindow();
                    throw new IllegalArgumentException("Şifre alanları eşleşmiyor.");
                }
                int yas = Integer.parseInt(alanlar[3].getText().trim());
                dogrulamaServisi.hastaKaydet(alanlar[0].getText(), alanlar[1].getText(), sifre,
                        alanlar[2].getText(), yas, alanlar[4].getText(), alanlar[5].getText());
                IslemGecmisiServisi.kaydet(alanlar[0].getText().trim(), "Hasta",
                        "Hasta hesabı oluşturuldu", "-");
                txtKullaniciAdi.setText(alanlar[1].getText().trim());
                txtSifre.setText(sifre);
                dialog.dispose();
                AcilirBildirim.goster(this, "Kayıt Başarılı", "Hesabınız oluşturuldu. Giriş Yap düğmesine basın.", AcilirBildirim.Tur.BASARI);
            } catch (NumberFormatException ex) {
                alanlar[3].requestFocusInWindow();
                AcilirBildirim.goster(dialog, "Yaş Geçersiz", "Yaş alanına geçerli bir sayı girin.", AcilirBildirim.Tur.UYARI);
            } catch (IllegalArgumentException ex) {
                AcilirBildirim.goster(dialog, "Kayıt Oluşturulamadı", ex.getMessage(), AcilirBildirim.Tur.HATA);
            }
        });
        alt.add(vazgec);
        alt.add(olustur);
        kart.add(baslik, BorderLayout.NORTH);
        kart.add(form, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);
        dialog.setContentPane(kart);
        dialog.setVisible(true);
    }

    private void girisYap() {
        char[] sifreKarakterleri = txtSifre.getPassword();
        try {
            String sifre = new String(sifreKarakterleri);
            Kullanici kullanici = dogrulamaServisi.girisYap(seciliServisRolu(), girisKullaniciAdi(), sifre);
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
        } finally {
            java.util.Arrays.fill(sifreKarakterleri, '\0');
            txtSifre.setText("");
        }
    }

    private void rolSec(String kod) {
        seciliRolKod = kod;
        rolSeciminiGuncelle();
    }

    private void rolSeciminiGuncelle() {
        boolean eslesmeVar = false;
        for (KompaktRolKarti kart : rolKartlari) {
            boolean secili = kart.getKod().equals(seciliRolKod);
            kart.setSecili(secili);
            if (secili) {
                eslesmeVar = true;
            }
        }
        if (!eslesmeVar && rolKartlari.length > 0) {
            seciliRolKod = rolKartlari[0].getKod();
            rolKartlari[0].setSecili(true);
        }

        String yeniRol = seciliServisRolu();
        String mevcutAd = txtKullaniciAdi.getText().trim();
        if (mevcutAd.isEmpty() || mevcutAd.equalsIgnoreCase("hasta") || mevcutAd.equalsIgnoreCase("yonetici")) {
            txtKullaniciAdi.setText(yeniRol.equals("Hasta") ? "hasta" : "yonetici");
        }
        boolean hastaSecili = yeniRol.equals("Hasta");
        lblKullaniciBaslik.setVisible(hastaSecili);
        txtKullaniciAdi.setVisible(hastaSecili);
        if (!hastaSecili) {
            txtSifre.requestFocusInWindow();
        }
        btnKayitOl.setVisible(hastaSecili);
        btnSifreUnuttum.setText(yeniRol.equals("Hasta") ? "Şifremi Unuttum" : "Şifre Değiştir");
    }

    private void temaUygula() {
        btnTema.setText(TemaYoneticisi.isKaranlikMod() ? "Açık Mod" : "Koyu Mod");
        Color metin = TemaYoneticisi.birincilMetin();
        Color ikincil = TemaYoneticisi.ikincilMetin();

        lblMarkaBaslik.setForeground(metin);
        lblMarkaAlt.setForeground(ikincil);
        lblUstBaslik.setForeground(metin);
        lblRolBaslik.setForeground(metin);
        lblKullaniciBaslik.setForeground(metin);
        lblSifreBaslik.setForeground(metin);
        txtKullaniciAdi.temaUygula();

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
        btnKayitOl.setForeground(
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
                setBorder(new EmptyBorder(8, 12, 8, 12));
                setPreferredSize(new Dimension(280, 76));

                lblAd = new JLabel(etiket, SwingConstants.CENTER);
                lblAd.setFont(new Font("Segoe UI", Font.BOLD, 16));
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
            super.paintComponent(g);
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
        }
    }
}