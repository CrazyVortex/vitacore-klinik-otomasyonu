package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import bilesenler.DurumRozeti;
import model.DuyuruHaber;
import model.Kullanici;
import servis.KlinikServisi;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.util.List;

public class HaberlerPaneli extends JPanel {
    private final KlinikServisi klinikServisi;
    private final JComboBox<String> cmbKategori;
    private final MetinKutusuTasarimi txtAra;
    private final JPanel listePanel;
    private final JScrollPane scroll;
    private int sonGenislik = -1;

    public HaberlerPaneli(KlinikServisi klinikServisi) {
        this.klinikServisi = klinikServisi;
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);

        KartPanelTasarimi ust = new KartPanelTasarimi(new FlowLayout(FlowLayout.LEFT, 10, 0));
        cmbKategori = new JComboBox<>(new String[]{"Tümü", "Tıp & Teknoloji", "İlaç & Sağlık Haberi", "Klinik Duyuru"});
        cmbKategori.addActionListener(e -> listele());

        txtAra = new MetinKutusuTasarimi("Haber, ilaç veya duyuru ara...");
        txtAra.setColumns(24);
        txtAra.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                listele();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                listele();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                listele();
            }
        });

        ust.add(cmbKategori);
        ust.add(txtAra);

        listePanel = new JPanel();
        listePanel.setLayout(new BoxLayout(listePanel, BoxLayout.Y_AXIS));
        listePanel.setOpaque(false);
        listePanel.setBorder(new EmptyBorder(2, 2, 12, 8));

        scroll = new JScrollPane(listePanel);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int yeniW = getWidth();
                if (Math.abs(yeniW - sonGenislik) > 12) {
                    sonGenislik = yeniW;
                    listele();
                }
            }
        });

        add(ust, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        listele();
        temaUygula();
    }

    public HaberlerPaneli(Kullanici aktifKullanici, KlinikServisi klinikServisi) {
        this(klinikServisi);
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
        return Math.max(220, viewportW - 275);
    }

    private int gorselGenisligi() {
        int viewportW = (scroll != null && scroll.getViewport().getWidth() > 0)
                ? scroll.getViewport().getWidth()
                : getWidth();
        return viewportW < 760 ? 160 : 210;
    }

    private int gorselYuksekligi() {
        int viewportW = (scroll != null && scroll.getViewport().getWidth() > 0)
                ? scroll.getViewport().getWidth()
                : getWidth();
        return viewportW < 760 ? 125 : 155;
    }

    private void listele() {
        listePanel.removeAll();
        int mw = metinGenisligi();
        int gw = gorselGenisligi();
        int gh = gorselYuksekligi();
        Color metinRenk = netMetinRengi();

        List<DuyuruHaber> liste = klinikServisi.haberFiltrele((String) cmbKategori.getSelectedItem(), txtAra.getText());
        for (DuyuruHaber h : liste) {
            KartPanelTasarimi k = new KartPanelTasarimi(new BorderLayout(14, 8));
            k.setMaximumSize(new Dimension(Integer.MAX_VALUE, Math.max(gh + 76, 205)));

            JLabel lblGorsel = new JLabel(AnaPanel.htmlImgEtiketi(h.getGorselDosyasi(), gw, gh, "HABER"), SwingConstants.CENTER);
            lblGorsel.setPreferredSize(new Dimension(gw + 8, gh + 8));

            JPanel sagIcerik = new JPanel();
            sagIcerik.setLayout(new BoxLayout(sagIcerik, BoxLayout.Y_AXIS));
            sagIcerik.setOpaque(false);

            JPanel baslikSatir = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            baslikSatir.setOpaque(false);
            baslikSatir.setAlignmentX(Component.LEFT_ALIGNMENT);

            DurumRozeti rozet = new DurumRozeti(h.getKategori(), TemaYoneticisi.anaVurgu());
            JLabel lblTarih = new JLabel(h.getTarih());
            lblTarih.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lblTarih.setForeground(vurguEtiketRengi());

            baslikSatir.add(rozet);
            baslikSatir.add(lblTarih);

            JLabel lblBaslik = new JLabel(
                    "<html><div style='width:" + mw + "px; margin-top:4px; line-height:1.35'>"
                            + h.getBaslik() + "</div></html>"
            );
            lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblBaslik.setForeground(metinRenk);
            lblBaslik.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblOzet = new JLabel(
                    "<html><div style='width:" + mw + "px; margin-top:4px; line-height:1.45'>"
                            + h.getOzet() + "</div></html>"
            );
            lblOzet.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            lblOzet.setForeground(metinRenk);
            lblOzet.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel altSatir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
            altSatir.setOpaque(false);
            altSatir.setAlignmentX(Component.LEFT_ALIGNMENT);

            ButonTasarimi btnDetay = new ButonTasarimi("Detayı Aç", TemaYoneticisi.basari());
            btnDetay.addActionListener(e -> haberDetayiPenceresiAc(h));
            altSatir.add(btnDetay);

            sagIcerik.add(baslikSatir);
            sagIcerik.add(lblBaslik);
            sagIcerik.add(lblOzet);
            sagIcerik.add(Box.createVerticalGlue());
            sagIcerik.add(altSatir);

            k.add(lblGorsel, BorderLayout.WEST);
            k.add(sagIcerik, BorderLayout.CENTER);

            MouseAdapter acmaDinleyicisi = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    haberDetayiPenceresiAc(h);
                }
            };
            k.addMouseListener(acmaDinleyicisi);
            sagIcerik.addMouseListener(acmaDinleyicisi);
            lblGorsel.addMouseListener(acmaDinleyicisi);

            listePanel.add(k);
            listePanel.add(Box.createVerticalStrut(12));
        }
        listePanel.revalidate();
        listePanel.repaint();
    }

    private void haberDetayiPenceresiAc(DuyuruHaber h) {
        Window pencere = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = (pencere instanceof JFrame)
                ? new JDialog((JFrame) pencere, h.getBaslik(), true)
                : new JDialog();

        dialog.setSize(780, 500);
        dialog.setLocationRelativeTo(this);

        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(18, 12));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblBaslik = new JLabel(h.getBaslik());
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBaslik.setForeground(vurguEtiketRengi());

        JLabel lblGorsel = new JLabel(AnaPanel.htmlImgEtiketi(h.getGorselDosyasi(), 230, 185, "HABER"), SwingConstants.CENTER);
        lblGorsel.setPreferredSize(new Dimension(235, 190));

        String hexRenk = TemaYoneticisi.isKaranlikMod() ? "#FFFFFF" : "#0C1422";
        JLabel lblMetin = new JLabel(
                "<html><div style='width:460px; color:" + hexRenk + "; line-height:1.6'>"
                        + "<b>Kategori & yayın tarihi:</b> " + h.getKategori() + " (" + h.getTarih() + ")<br><br>"
                        + "<b>İlgili kaynak:</b> " + h.getKaynakBilgisi() + "<br>"
                        + "<b>Kaynak sayfası güncellemesi:</b> " + h.getSonGuncellemeTarihi() + "<br><br>"
                        + "<b>Özet:</b> " + h.getOzet() + "<br><br>"
                        + "<b>Detaylı Açıklama:</b> " + h.getDetay() + "<br><br>"
                        + "<b>Avantaj & Dezavantaj Analizi:</b> " + h.getAvantajDezavantaj()
                        + "</div></html>"
        );
        lblMetin.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMetin.setForeground(netMetinRengi());

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        alt.setOpaque(false);
        ButonTasarimi btnKaynak = new ButonTasarimi("İlgili Kaynağı Aç", TemaYoneticisi.basari());
        btnKaynak.setToolTipText("Bu içerikle ilgili doğrulanmış kaynak sayfasını açar.");
        btnKaynak.addActionListener(e -> webSayfasiniAc(h.getKaynakUrl(), h.getKaynakBilgisi()));
        btnKaynak.setVisible(h.getKaynakUrl() != null && !h.getKaynakUrl().isBlank());
        ButonTasarimi btnWho = new ButonTasarimi("WHO'da Güncel Sağlık Haberleri", TemaYoneticisi.asistanVurgu());
        btnWho.setToolTipText("Dünya Sağlık Örgütü'nün resmî haber sayfasını tarayıcıda açar.");
        btnWho.addActionListener(e -> whoHaberleriniAc());
        ButonTasarimi btnKapat = new ButonTasarimi("Kapat", TemaYoneticisi.anaVurgu());
        btnKapat.addActionListener(e -> dialog.dispose());
        if (btnKaynak.isVisible()) alt.add(btnKaynak);
        alt.add(btnWho);
        alt.add(btnKapat);

        kart.add(lblBaslik, BorderLayout.NORTH);
        kart.add(lblGorsel, BorderLayout.WEST);
        kart.add(lblMetin, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);

        dialog.setContentPane(kart);
        dialog.setVisible(true);
    }

    private void whoHaberleriniAc() {
        webSayfasiniAc("https://www.who.int/news-room/", "WHO haber odası");
    }

    private void webSayfasiniAc(String url, String sayfaAdi) {
        try {
            if (!Desktop.isDesktopSupported()) {
                throw new UnsupportedOperationException("Bu cihazda varsayılan tarayıcı açılamıyor.");
            }
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this,
                    sayfaAdi + " açılamadı. İnternet bağlantınızı ve varsayılan tarayıcı ayarınızı kontrol edin.\n" + ex.getMessage(),
                    "Bağlantı açılamadı", javax.swing.JOptionPane.WARNING_MESSAGE);
        }
    }

    public void temaUygula() {
        txtAra.temaUygula();
        cmbKategori.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbKategori.setForeground(netMetinRengi());
        listele();
    }
}