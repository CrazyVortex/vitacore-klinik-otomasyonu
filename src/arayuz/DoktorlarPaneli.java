package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import bilesenler.DurumRozeti;
import model.Doktor;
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
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class DoktorlarPaneli extends JPanel {
    private final KlinikServisi klinikServisi;
    private final MetinKutusuTasarimi txtAra;
    private final JComboBox<String> cmbBrans;
    private final JPanel kartListesi;
    private final JScrollPane scroll;
    private int sonGenislik = -1;

    public DoktorlarPaneli(KlinikServisi klinikServisi) {
        this.klinikServisi = klinikServisi;
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);

        KartPanelTasarimi ustKart = new KartPanelTasarimi(new FlowLayout(FlowLayout.LEFT, 10, 0));
        txtAra = new MetinKutusuTasarimi("Doktor adı, branş veya poliklinik ara...");
        txtAra.setColumns(24);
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

        ustKart.add(txtAra);
        ustKart.add(cmbBrans);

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

        add(ustKart, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        kartlariYenile();
        temaUygula();
    }

    public DoktorlarPaneli(Kullanici aktifKullanici, KlinikServisi klinikServisi) {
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
        return Math.max(240, viewportW - 245);
    }

    private void kartlariYenile() {
        kartListesi.removeAll();
        int mw = metinGenisligi();
        Color metinRenk = netMetinRengi();
        Color vurguRenk = vurguEtiketRengi();

        List<Doktor> liste = klinikServisi.doktorFiltrele(txtAra.getText(), (String) cmbBrans.getSelectedItem());
        for (Doktor d : liste) {
            KartPanelTasarimi k = new KartPanelTasarimi(new BorderLayout(16, 8));
            k.setMaximumSize(new Dimension(Integer.MAX_VALUE, 255));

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
        JDialog dialog = (pencere instanceof JFrame)
                ? new JDialog((JFrame) pencere, d.getUnvan() + " " + d.getAdSoyad(), true)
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
                kartlariYenile();
                return;
            }
        }
        cmbBrans.setSelectedItem("Tümü");
        txtAra.setText(brans);
        kartlariYenile();
    }

    public void temaUygula() {
        txtAra.temaUygula();
        cmbBrans.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbBrans.setForeground(netMetinRengi());
        kartlariYenile();
    }
}