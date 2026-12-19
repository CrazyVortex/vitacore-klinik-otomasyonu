package arayuz;

import javax.swing.SwingConstants;
import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import model.IslemKaydi;
import model.Kullanici;
import servis.IslemGecmisiServisi;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class IslemGecmisiPaneli extends JPanel {
    private static final String TUMU_SECENEGI = "Tüm Kullanıcılar";
    private static final String HASTA_1_AD = "Selin Demir";
    private static final String HASTA_2_AD = "Mert Arslan";

    private final Kullanici aktifKullanici;
    private final boolean yonetici;
    private final DefaultTableModel model;
    private final JTable tablo;
    private final JScrollPane kaydirma;
    private final JLabel baslik;
    private final JLabel durum;

    private JPanel filtrePaneli;
    private JLabel lblKullaniciFiltre;
    private JComboBox<String> cmbKullanici;
    private JLabel lblRolFiltre;
    private JComboBox<String> cmbRol;
    private JLabel lblArama;
    private MetinKutusuTasarimi txtArama;

    private boolean filtreGuncelleniyor = false;

    public IslemGecmisiPaneli(Kullanici aktifKullanici) {
        this.aktifKullanici = aktifKullanici;
        this.yonetici = yoneticiMi(aktifKullanici);

        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(10, 10));

        JPanel ust = new JPanel(new BorderLayout(10, 0));
        ust.setOpaque(false);
        baslik = new JLabel(yonetici ? "İşlem Geçmişi (Yönetici)" : "İşlem Geçmişim");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));

        durum = new JLabel("İşlem kayıtları yükleniyor...");
        durum.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel metinler = new JPanel(new BorderLayout(0, 4));
        metinler.setOpaque(false);
        metinler.add(baslik, BorderLayout.NORTH);
        metinler.add(durum, BorderLayout.CENTER);

        ButonTasarimi gecmisiTemizle = new ButonTasarimi("Geçmişi Temizle", TemaYoneticisi.kritik());
        gecmisiTemizle.setVisible(yonetici);
        gecmisiTemizle.addActionListener(e -> gecmisiTemizleAksiyonu());

        ust.add(metinler, BorderLayout.CENTER);
        ust.add(gecmisiTemizle, BorderLayout.EAST);

        JPanel ustBolum = new JPanel(new BorderLayout(0, 8));
        ustBolum.setOpaque(false);
        ustBolum.add(ust, BorderLayout.NORTH);

        if (yonetici) {
            filtrePaneli = filtrePaneliOlustur();
            ustBolum.add(filtrePaneli, BorderLayout.SOUTH);
        }

        String[] kolonlar = yonetici
                ? new String[]{"Tarih / Saat", "Kullanıcı", "Rol", "İşlem", "Kayıt No"}
                : new String[]{"Tarih / Saat", "İşlem", "Kayıt No"};

        model = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablo = new JTable(model);
        tablo.setRowHeight(36);
        tablo.setFillsViewportHeight(true);
        tablo.setShowGrid(false);
        tablo.setIntercellSpacing(new Dimension(0, 3));
        tablo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablo.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        int islemKolonIndex = yonetici ? 3 : 1;
        for (int i = 0; i < tablo.getColumnCount(); i++) {
            TableColumn kolon = tablo.getColumnModel().getColumn(i);
            if (i == 0) {
                kolon.setMinWidth(145);
                kolon.setPreferredWidth(160);
                kolon.setMaxWidth(185);
            } else if (yonetici && i == 1) {
                kolon.setMinWidth(120);
                kolon.setPreferredWidth(145);
            } else if (yonetici && i == 2) {
                kolon.setMinWidth(90);
                kolon.setPreferredWidth(105);
                kolon.setMaxWidth(130);
            } else if (i == islemKolonIndex) {
                kolon.setMinWidth(280);
                kolon.setPreferredWidth(460);
            } else {
                kolon.setMinWidth(90);
                kolon.setPreferredWidth(110);
                kolon.setMaxWidth(140);
            }

            kolon.setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                                                               boolean selected, boolean focus, int row, int column) {
                    Component c = super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                    c.setBackground(selected ? TemaYoneticisi.anaVurgu()
                            : row % 2 == 0 ? TemaYoneticisi.kartArkaPlan() : TemaYoneticisi.kartIkincil());
                    c.setForeground(selected ? Color.WHITE : TemaYoneticisi.birincilMetin());
                    setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                    setToolTipText(value == null || value.toString().isBlank() ? null : value.toString());
                    return c;
                }
            });
        }

        kaydirma = new JScrollPane(tablo);
        kaydirma.setBorder(null);

        kart.add(ustBolum, BorderLayout.NORTH);
        kart.add(kaydirma, BorderLayout.CENTER);
        add(kart, BorderLayout.CENTER);

        temaUygula();
        kayitlariYukle();
    }

    private void gecmisiTemizleAksiyonu() {
        if (!yonetici) {
            return;
        }
        if (temayaUygunOnayPenceresi(
                "İşlem Geçmişini Temizle",
                "Tüm işlem geçmişi kayıtları kalıcı olarak silinecek. Devam etmek istiyor musunuz?"
        )) {
            IslemGecmisiServisi.kayitlariTemizle();
            String adSoyad = (aktifKullanici != null && aktifKullanici.getAdSoyad() != null && !aktifKullanici.getAdSoyad().isBlank())
                    ? aktifKullanici.getAdSoyad()
                    : "Yönetici";
            String rol = (aktifKullanici != null && aktifKullanici.getRol() != null && !aktifKullanici.getRol().isBlank())
                    ? aktifKullanici.getRol()
                    : "Yönetici";
            IslemGecmisiServisi.kaydet(adSoyad, rol, "İşlem geçmişi temizlendi", "-");
            kayitlariYukle();
        }
    }

    private boolean temayaUygunOnayPenceresi(String pencereBasligi, String mesaj) {
        final boolean[] onaylandi = {false};
        java.awt.Window sahip = javax.swing.SwingUtilities.getWindowAncestor(this);
        javax.swing.JDialog dialog = new javax.swing.JDialog(
                sahip,
                pencereBasligi,
                java.awt.Dialog.ModalityType.APPLICATION_MODAL
        );
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(TemaYoneticisi.kartArkaPlan());

        JPanel anaKutu = new JPanel(new BorderLayout(0, 16));
        anaKutu.setBackground(TemaYoneticisi.kartArkaPlan());
        anaKutu.setBorder(new javax.swing.border.EmptyBorder(20, 22, 18, 22));

        // Üst kısım: uyarı rozeti + başlık
        JPanel ustSatir = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        ustSatir.setOpaque(false);

        JLabel rozet = new JLabel("DİKKAT", SwingConstants.CENTER);
        rozet.setFont(new Font("Segoe UI", Font.BOLD, 11));
        rozet.setForeground(Color.WHITE);
        rozet.setBackground(TemaYoneticisi.kritik());
        rozet.setOpaque(true);
        rozet.setBorder(new javax.swing.border.EmptyBorder(4, 9, 4, 9));

        JLabel lblBaslik = new JLabel(pencereBasligi);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblBaslik.setForeground(TemaYoneticisi.birincilMetin());

        ustSatir.add(rozet);
        ustSatir.add(lblBaslik);

        // Orta kısım: açıklama metni
        JLabel lblMesaj = new JLabel(
                "<html><div style='width:310px; line-height:1.5;'>" + mesaj + "</div></html>"
        );
        lblMesaj.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMesaj.setForeground(TemaYoneticisi.ikincilMetin());

        // Alt kısım: aksiyon butonları
        JPanel altSatir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        altSatir.setOpaque(false);

        ButonTasarimi btnVazgec = new ButonTasarimi("Vazgeç", TemaYoneticisi.anaVurgu());
        btnVazgec.setPreferredSize(new Dimension(105, 36));
        btnVazgec.addActionListener(e -> dialog.dispose());

        ButonTasarimi btnSil = new ButonTasarimi("Evet, Sil", TemaYoneticisi.kritik());
        btnSil.setPreferredSize(new Dimension(115, 36));
        btnSil.addActionListener(e -> {
            onaylandi[0] = true;
            dialog.dispose();
        });

        altSatir.add(btnVazgec);
        altSatir.add(btnSil);

        anaKutu.add(ustSatir, BorderLayout.NORTH);
        anaKutu.add(lblMesaj, BorderLayout.CENTER);
        anaKutu.add(altSatir, BorderLayout.SOUTH);

        dialog.add(anaKutu, BorderLayout.CENTER);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(sahip);
        dialog.setVisible(true);
        return onaylandi[0];
    }

    private JPanel filtrePaneliOlustur() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        panel.setOpaque(false);

        lblKullaniciFiltre = new JLabel("Kullanıcı:");
        lblKullaniciFiltre.setFont(new Font("Segoe UI", Font.BOLD, 12));

        cmbKullanici = new JComboBox<>();
        cmbKullanici.addItem(TUMU_SECENEGI);
        cmbKullanici.addItem(HASTA_1_AD);
        cmbKullanici.addItem(HASTA_2_AD);
        cmbKullanici.setPreferredSize(new Dimension(180, 30));
        cmbKullanici.addActionListener(e -> {
            if (!filtreGuncelleniyor) {
                tablolariDoldur(IslemGecmisiServisi.tumKayitlariGetir());
            }
        });

        lblRolFiltre = new JLabel("Rol:");
        lblRolFiltre.setFont(new Font("Segoe UI", Font.BOLD, 12));

        cmbRol = new JComboBox<>(new String[]{"Tümü", "Yönetici", "Hasta"});
        cmbRol.setPreferredSize(new Dimension(120, 30));
        cmbRol.addActionListener(e -> {
            if (!filtreGuncelleniyor) {
                tablolariDoldur(IslemGecmisiServisi.tumKayitlariGetir());
            }
        });

        lblArama = new JLabel("Ara:");
        lblArama.setFont(new Font("Segoe UI", Font.BOLD, 12));

        txtArama = new MetinKutusuTasarimi("İşlem veya kayıt no ara...");
        txtArama.setPreferredSize(new Dimension(210, 30));
        txtArama.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!filtreGuncelleniyor) tablolariDoldur(IslemGecmisiServisi.tumKayitlariGetir());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!filtreGuncelleniyor) tablolariDoldur(IslemGecmisiServisi.tumKayitlariGetir());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                if (!filtreGuncelleniyor) tablolariDoldur(IslemGecmisiServisi.tumKayitlariGetir());
            }
        });

        ButonTasarimi temizle = new ButonTasarimi("Filtreyi Sıfırla", TemaYoneticisi.uyari());
        temizle.addActionListener(e -> {
            filtreGuncelleniyor = true;
            cmbKullanici.setSelectedItem(TUMU_SECENEGI);
            cmbRol.setSelectedItem("Tümü");
            txtArama.setText("");
            txtArama.temaUygula();
            filtreGuncelleniyor = false;
            tablolariDoldur(IslemGecmisiServisi.tumKayitlariGetir());
        });

        panel.add(lblKullaniciFiltre);
        panel.add(cmbKullanici);
        panel.add(lblRolFiltre);
        panel.add(cmbRol);
        panel.add(lblArama);
        panel.add(txtArama);
        panel.add(temizle);

        return panel;
    }

    private void kullaniciSecenekleriniGuncelle(List<IslemKaydi> tumKayitlar) {
        if (!yonetici || cmbKullanici == null) {
            return;
        }
        String oncekiSecim = (String) cmbKullanici.getSelectedItem();
        Set<String> kullanicilar = new LinkedHashSet<>();
        kullanicilar.add(HASTA_1_AD);
        kullanicilar.add(HASTA_2_AD);

        for (IslemKaydi kayit : tumKayitlar) {
            if (kayit.getKullanici() != null && !kayit.getKullanici().isBlank()) {
                String ad = kayit.getKullanici().trim();
                if (!ad.equalsIgnoreCase("Yönetici") && !ad.equalsIgnoreCase("YONETICI")) {
                    kullanicilar.add(ad);
                }
            }
        }

        filtreGuncelleniyor = true;
        cmbKullanici.removeAllItems();
        cmbKullanici.addItem(TUMU_SECENEGI);
        for (String k : kullanicilar) {
            cmbKullanici.addItem(k);
        }
        if (oncekiSecim != null && kullanicilar.contains(oncekiSecim)) {
            cmbKullanici.setSelectedItem(oncekiSecim);
        } else {
            cmbKullanici.setSelectedItem(TUMU_SECENEGI);
        }
        filtreGuncelleniyor = false;
    }

    private static boolean yoneticiMi(Kullanici kullanici) {
        if (kullanici == null || kullanici.getRol() == null) {
            return false;
        }
        String rol = kullanici.getRol().trim();
        return rol.equalsIgnoreCase("Yönetici") || rol.equalsIgnoreCase("YONETICI");
    }

    private boolean kayitAktifHastayaAitMi(IslemKaydi kayit) {
        if (kayit == null || aktifKullanici == null) {
            return false;
        }
        String kayitKullanici = kayit.getKullanici();
        if (kayitKullanici == null || kayitKullanici.isBlank()) {
            return false;
        }
        String k = kayitKullanici.trim();
        String adSoyad = aktifKullanici.getAdSoyad() != null ? aktifKullanici.getAdSoyad().trim() : "";
        String kadi = aktifKullanici.getKullaniciAdi() != null ? aktifKullanici.getKullaniciAdi().trim() : "";

        return (!adSoyad.isEmpty() && k.equalsIgnoreCase(adSoyad))
                || (!kadi.isEmpty() && k.equalsIgnoreCase(kadi));
    }

    private boolean rolEslesiyorMu(String kayitRol, String seciliRol) {
        if (seciliRol == null || seciliRol.equals("Tümü")) {
            return true;
        }
        String r = kayitRol != null ? kayitRol.trim().toLowerCase(Locale.ROOT) : "";
        if (seciliRol.equals("Yönetici")) {
            return r.equals("yönetici") || r.equals("yonetici");
        }
        if (seciliRol.equals("Hasta")) {
            return r.equals("hasta");
        }
        return true;
    }

    private void tablolariDoldur(List<IslemKaydi> tumKayitlar) {
        model.setRowCount(0);
        List<IslemKaydi> gosterilecekler = new ArrayList<>();

        if (yonetici) {
            String seciliKullanici = cmbKullanici != null ? (String) cmbKullanici.getSelectedItem() : TUMU_SECENEGI;
            String seciliRol = cmbRol != null ? (String) cmbRol.getSelectedItem() : "Tümü";
            String arama = txtArama != null ? txtArama.getText().trim().toLowerCase(Locale.ROOT) : "";

            for (IslemKaydi kayit : tumKayitlar) {
                String k = kayit.getKullanici() != null ? kayit.getKullanici().trim() : "";
                if (seciliKullanici != null && !seciliKullanici.equals(TUMU_SECENEGI)) {
                    if (!k.equalsIgnoreCase(seciliKullanici)) {
                        continue;
                    }
                }
                if (!rolEslesiyorMu(kayit.getRol(), seciliRol)) {
                    continue;
                }
                if (!arama.isEmpty()) {
                    String islemMetni = kayit.getIslem() != null ? kayit.getIslem().toLowerCase(Locale.ROOT) : "";
                    String kayitNoMetni = kayit.getKayitNo() != null ? kayit.getKayitNo().toLowerCase(Locale.ROOT) : "";
                    String kullaniciMetni = k.toLowerCase(Locale.ROOT);
                    if (!islemMetni.contains(arama) && !kayitNoMetni.contains(arama) && !kullaniciMetni.contains(arama)) {
                        continue;
                    }
                }
                gosterilecekler.add(kayit);
                model.addRow(new Object[]{
                        kayit.getZaman(),
                        kayit.getKullanici(),
                        kayit.getRol(),
                        kayit.getIslem(),
                        kayit.getKayitNo()
                });
            }

            durum.setText(gosterilecekler.size() + " / " + tumKayitlar.size()
                    + " kayıt gösteriliyor. Tanı, not, T.C. ve iletişim bilgileri günlüğe eklenmez.");
        } else {
            for (IslemKaydi kayit : tumKayitlar) {
                if (kayitAktifHastayaAitMi(kayit)) {
                    gosterilecekler.add(kayit);
                    model.addRow(new Object[]{
                            kayit.getZaman(),
                            kayit.getIslem(),
                            kayit.getKayitNo()
                    });
                }
            }
            durum.setText(gosterilecekler.size()
                    + " kayıt gösteriliyor (Yalnızca size ait işlemler). Tanı, not, T.C. ve iletişim bilgileri günlüğe eklenmez.");
        }
    }

    public void kayitlariYukle() {
        List<IslemKaydi> tumKayitlar = IslemGecmisiServisi.tumKayitlariGetir();
        if (yonetici) {
            kullaniciSecenekleriniGuncelle(tumKayitlar);
        }
        tablolariDoldur(tumKayitlar);
    }

    public void temaUygula() {
        Color metin = TemaYoneticisi.birincilMetin();
        Color ikincil = TemaYoneticisi.ikincilMetin();

        baslik.setForeground(metin);
        durum.setForeground(ikincil);

        if (lblKullaniciFiltre != null) lblKullaniciFiltre.setForeground(metin);
        if (lblRolFiltre != null) lblRolFiltre.setForeground(metin);
        if (lblArama != null) lblArama.setForeground(metin);

        if (cmbKullanici != null) {
            cmbKullanici.setBackground(TemaYoneticisi.inputArkaPlan());
            cmbKullanici.setForeground(metin);
        }
        if (cmbRol != null) {
            cmbRol.setBackground(TemaYoneticisi.inputArkaPlan());
            cmbRol.setForeground(metin);
        }
        if (txtArama != null) {
            txtArama.temaUygula();
        }

        tablo.setBackground(TemaYoneticisi.kartArkaPlan());
        tablo.setForeground(metin);
        kaydirma.getViewport().setBackground(TemaYoneticisi.kartArkaPlan());
        JTableHeader tabloBaslik = tablo.getTableHeader();
        tabloBaslik.setBackground(TemaYoneticisi.yanMenuArkaPlan());
        tabloBaslik.setForeground(metin);
        tabloBaslik.setFont(new Font("Segoe UI", Font.BOLD, 12));
        repaint();
    }
}