package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import bilesenler.AcilirBildirim;
import bilesenler.DurumRozeti;
import bilesenler.MaskeliMetinKutusu;
import model.Hasta;
import model.Kullanici;
import model.Randevu;
import servis.IslemGecmisiServisi;
import servis.KlinikServisi;
import servis.RandevuServisi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.time.Period;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class RandevuHastaPaneli extends JPanel {
    private static final String[] BOLUMLER = {
            "Kardiyoloji",
            "Ortopedi ve Travmatoloji",
            "Çocuk Sağlığı ve Hastalıkları",
            "Nöroloji",
            "Dahiliye"
    };
    private static final DateTimeFormatter DOGUM_TARIHI_FORMATI = new DateTimeFormatterBuilder()
            .appendPattern("dd.MM.uuuu")
            .toFormatter(Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    private final Kullanici aktifKullanici;
    private final RandevuServisi randevuServisi;
    private final KlinikServisi klinikServisi;

    private KartPanelTasarimi ustOzetKart;
    private KartPanelTasarimi tabloKart;
    private JScrollPane tabloScroll;
    private JTable tablo;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;

    private MetinKutusuTasarimi txtAra;
    private KoyuSecimKutusu cmbBransFiltre;
    private KoyuSecimKutusu cmbAciliyetFiltre;
    private KoyuSecimKutusu cmbDurumFiltre;
    private KoyuSecimKutusu cmbSirala;
    private JCheckBox chkSadeceAlerji;
    private JCheckBox chkYaklasanlar;

    private ButonTasarimi btnOnayla;
    private ButonTasarimi btnSil;
    private ButonTasarimi btnMuayene;
    private ButonTasarimi btnYenidenPlanla;
    private JLabel lblPanelBaslik;
    private String onerilenBrans;

    private final String[] kolonlar = {
            "No", "T.C. Maskeli", "Hasta (Maskeli)", "Yaş Grubu", "Alerji",
            "Bölüm", "Doktor", "Tarih", "Aciliyet", "Durum"
    };

    public RandevuHastaPaneli(Kullanici aktifKullanici, RandevuServisi randevuServisi, KlinikServisi klinikServisi) {
        this.aktifKullanici = aktifKullanici;
        this.randevuServisi = randevuServisi;
        this.klinikServisi = klinikServisi;

        setLayout(new BorderLayout(12, 12));
        setOpaque(false);

        ustOzetKart = new KartPanelTasarimi(new BorderLayout(10, 8));
        JPanel solUst = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        solUst.setOpaque(false);

        lblPanelBaslik = new JLabel(aktifKullanici.getRol().equalsIgnoreCase("Hasta")
                ? "Randevularım" : "Hasta Kayıt & Randevu Yönetimi");
        lblPanelBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblPanelBaslik.setForeground(TemaYoneticisi.birincilMetin());

        String gorunumBilgisi = aktifKullanici.getRol().equalsIgnoreCase("Yönetici")
                ? "Yönetici Görünümü • T.C. Tam Görünür"
                : aktifKullanici.getRol().equalsIgnoreCase("Hasta")
                ? "Kişisel Randevular • Kendi Bilgileriniz Görünür"
                : "Hasta & Randevu Yönetimi";
        DurumRozeti rozetOzet = new DurumRozeti(gorunumBilgisi, TemaYoneticisi.anaVurgu());
        solUst.add(lblPanelBaslik);
        solUst.add(rozetOzet);

        String kayitButonMetni = aktifKullanici.getRol().equalsIgnoreCase("Hasta")
                ? "+ Randevu Oluştur" : "+ Hasta Kayıt & Randevu Oluştur";
        ButonTasarimi btnHastaKayitAc = new ButonTasarimi(kayitButonMetni, TemaYoneticisi.basari());
        btnHastaKayitAc.addActionListener(e -> hastaKayitPenceresiAc());

        ustOzetKart.add(solUst, BorderLayout.WEST);
        ustOzetKart.add(btnHastaKayitAc, BorderLayout.EAST);

        tabloKart = new KartPanelTasarimi(new BorderLayout(10, 10));

        JPanel filtrePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtrePanel.setOpaque(false);

        txtAra = new MetinKutusuTasarimi("Ad, T.C., doktor veya şikayet ara...");
        txtAra.setColumns(16);
        txtAra.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { tabloyuYenile(); }
            @Override public void removeUpdate(DocumentEvent e) { tabloyuYenile(); }
            @Override public void changedUpdate(DocumentEvent e) { tabloyuYenile(); }
        });

        cmbBransFiltre = new KoyuSecimKutusu(new String[]{
                "Tümü", "Kardiyoloji", "Ortopedi ve Travmatoloji",
                "Çocuk Sağlığı ve Hastalıkları", "Nöroloji", "Dahiliye"
        });
        cmbBransFiltre.setPreferredSize(new Dimension(160, 36));
        cmbBransFiltre.degisiklikEkle(this::tabloyuYenile);

        cmbAciliyetFiltre = new KoyuSecimKutusu(new String[]{"Tümü", "NORMAL", "ACİL"});
        cmbAciliyetFiltre.setPreferredSize(new Dimension(115, 36));
        cmbAciliyetFiltre.degisiklikEkle(this::tabloyuYenile);

        cmbDurumFiltre = new KoyuSecimKutusu(new String[]{"Tüm Durumlar", "Onaylandı", "Tamamlandı", "İptal Edildi"});
        cmbDurumFiltre.setPreferredSize(new Dimension(135, 36));
        cmbDurumFiltre.degisiklikEkle(this::tabloyuYenile);

        cmbSirala = new KoyuSecimKutusu(new String[]{
                "Sırala: Varsayılan",
                "Sırala: Hasta Adı (A-Z)",
                "Sırala: Yaş Grubu",
                "Sırala: Alerji Durumu",
                "Sırala: Bölüm",
                "Sırala: Tarih"
        });
        cmbSirala.setPreferredSize(new Dimension(155, 36));
        cmbSirala.degisiklikEkle(this::siralamaUygula);

        chkSadeceAlerji = new JCheckBox("Sadece Alerjili Hastalar");
        chkSadeceAlerji.setOpaque(false);
        chkSadeceAlerji.addActionListener(e -> tabloyuYenile());
        chkYaklasanlar = new JCheckBox("Yaklaşan Randevular");
        chkYaklasanlar.setOpaque(false);
        chkYaklasanlar.setToolTipText("Yalnızca gelecekteki, iptal edilmemiş ve tamamlanmamış randevuları gösterir.");
        chkYaklasanlar.addActionListener(e -> tabloyuYenile());

        filtrePanel.add(txtAra);
        filtrePanel.add(cmbBransFiltre);
        filtrePanel.add(cmbAciliyetFiltre);
        filtrePanel.add(cmbDurumFiltre);
        filtrePanel.add(cmbSirala);
        filtrePanel.add(chkSadeceAlerji);
        filtrePanel.add(chkYaklasanlar);

        model = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        boolean personelMi = rolHastaBilgisiGorebilir();
        boolean yoneticiMi = aktifKullanici.getRol().equalsIgnoreCase("Yönetici");
        if (yoneticiMi) {
            model.setColumnIdentifiers(new String[]{
                    "No", "T.C. Kimlik", "Hasta Ad Soyad", "Yaş Grubu", "Alerji",
                    "Bölüm", "Doktor", "Tarih", "Aciliyet", "Durum"
            });
        } else if (personelMi) {
            model.setColumnIdentifiers(new String[]{
                    "No", "T.C. Maskeli", "Hasta Ad Soyad", "Yaş Grubu", "Alerji",
                    "Bölüm", "Doktor", "Tarih", "Aciliyet", "Durum"
            });
        } else {
            model.setColumnIdentifiers(new String[]{
                    "No", "T.C. Kimlik", "Ad Soyad", "Yaş Grubu", "Alerji",
                    "Bölüm", "Doktor", "Tarih", "Aciliyet", "Durum"
            });
        }

        tablo = new JTable(model) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setStroke(new BasicStroke(1.5f));
                Rectangle gorunenAlan = getVisibleRect();
                for (int row = 0; row < getRowCount(); row++) {
                    Rectangle sol = getCellRect(row, 0, true);
                    Rectangle sag = getCellRect(row, getColumnCount() - 1, true);
                    Rectangle satir = new Rectangle(sol.x, sol.y, sag.x + sag.width - sol.x, satirHeight(row));
                    if (!gorunenAlan.intersects(satir)) continue;
                    int modelRow = convertRowIndexToModel(row);
                    g2.setColor(aciliyetRengi(String.valueOf(model.getValueAt(modelRow, 8))));
                    g2.drawRoundRect(satir.x + 1, satir.y + 1, satir.width - 3, satir.height - 3, 8, 8);
                }
                g2.dispose();
            }

            private int satirHeight(int row) {
                return getRowHeight(row);
            }
        };
        tablo.setRowHeight(46);
        tablo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablo.setFillsViewportHeight(true);
        tablo.setShowGrid(false);
        tablo.setIntercellSpacing(new Dimension(0, 9));
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        sorter = new TableRowSorter<>(model);
        DateTimeFormatter tarihSiralamasi = DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm");
        sorter.setComparator(7, Comparator.comparing(value -> {
            String raw = value == null ? "" : value.toString().split("\\s+")[0];
            String full = value != null && value.toString().matches(".*\\d{2}\\.\\d{2}\\.\\d{4}\\s+\\d{2}:\\d{2}.*")
                    ? value.toString().substring(0, 16)
                    : raw + " 00:00";
            return LocalDateTime.parse(full, tarihSiralamasi);
        }));
        tablo.setRowSorter(sorter);

        DefaultTableCellRenderer hucreBoyayici = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                int modelRow = table.convertRowIndexToModel(row);
                String aciliyet = String.valueOf(model.getValueAt(modelRow, 8));

                Color aciliyetRengi = aciliyetRengi(aciliyet);

                if (isSelected) {
                    c.setBackground(TemaYoneticisi.anaVurgu());
                    c.setForeground(TemaYoneticisi.kontrastliMetin(TemaYoneticisi.anaVurgu()));
                    setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                    return c;
                }

                c.setBackground(row % 2 == 0
                        ? TemaYoneticisi.kartArkaPlan()
                        : TemaYoneticisi.kartIkincil());
                if (column == 8) {
                    c.setForeground(aciliyetRengi);
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    c.setForeground(TemaYoneticisi.birincilMetin());
                    setFont(getFont().deriveFont(Font.PLAIN));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        };

        for (int i = 0; i < tablo.getColumnCount(); i++) {
            tablo.getColumnModel().getColumn(i).setCellRenderer(hucreBoyayici);
        }

        tabloScroll = new JScrollPane(tablo);
        tablo.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        var noSutunu = tablo.getColumnModel().getColumn(0);
        noSutunu.setMinWidth(85);
        noSutunu.setPreferredWidth(90);
        noSutunu.setMaxWidth(105);
        int[] sutunGenislikleri = {65, 115, 140, 105, 110, 195, 175, 135, 90, 105};
        for (int i = 0; i < sutunGenislikleri.length && i < tablo.getColumnCount(); i++) {
            tablo.getColumnModel().getColumn(i).setPreferredWidth(sutunGenislikleri[i]);
        }
        tabloScroll.setBorder(null);

        JPanel altButonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        altButonlar.setOpaque(false);

        btnOnayla = new ButonTasarimi("Seçili Randevuyu Onayla", TemaYoneticisi.basari());
        btnOnayla.addActionListener(e -> seciliRandevuOnayla());

        btnSil = new ButonTasarimi("Randevuyu İptal Et", TemaYoneticisi.kritik());
        btnSil.addActionListener(e -> seciliRandevuSil());

        btnMuayene = new ButonTasarimi(aktifKullanici instanceof Hasta
                ? "Muayene Sonucum" : "Muayene Kaydı Ekle / Düzenle", TemaYoneticisi.anaVurgu());
        btnMuayene.addActionListener(e -> muayenePenceresiAc(aktifKullanici instanceof Hasta));
        btnYenidenPlanla = new ButonTasarimi("Seçiliyi Yeniden Planla", TemaYoneticisi.morVurgu());
        btnYenidenPlanla.addActionListener(e -> seciliRandevuyuYenidenPlanla());

        boolean yetkiliMi = aktifKullanici.getRol().equalsIgnoreCase("Yönetici");
        btnOnayla.setEnabled(yetkiliMi);
        btnSil.setEnabled(yetkiliMi || aktifKullanici instanceof Hasta);
        btnYenidenPlanla.setEnabled(yetkiliMi || aktifKullanici instanceof Hasta);

        altButonlar.add(btnMuayene);
        altButonlar.add(btnYenidenPlanla);
        altButonlar.add(btnOnayla);
        altButonlar.add(btnSil);

        tabloKart.add(filtrePanel, BorderLayout.NORTH);
        tabloKart.add(tabloScroll, BorderLayout.CENTER);
        tabloKart.add(altButonlar, BorderLayout.SOUTH);

        add(ustOzetKart, BorderLayout.NORTH);
        add(tabloKart, BorderLayout.CENTER);

        tabloyuYenile();
        temaUygula();
    }

    // Yazmaya başlandığında placeholder kaybolan kutular (ekstra paint yapmaz, bulanıklık olmaz)
    private static void yazmayaKaybolanDavranisEkle(final javax.swing.text.JTextComponent kutu, final String yerTutucu) {
        kutu.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char ch = e.getKeyChar();
                if (ch != KeyEvent.CHAR_UNDEFINED && !Character.isISOControl(ch)) {
                    kutu.putClientProperty("placeholder", "");
                    kutu.repaint();
                }
            }
        });
        kutu.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                if (kutu.getText().isEmpty()) {
                    kutu.putClientProperty("placeholder", yerTutucu);
                    kutu.repaint();
                }
            }
        });
    }

    private static class YazmayaKaybolanMetinKutusu extends MetinKutusuTasarimi {
        YazmayaKaybolanMetinKutusu(String yerTutucu) {
            super(yerTutucu);
            yazmayaKaybolanDavranisEkle(this, yerTutucu);
        }
    }

    private static class YazmayaKaybolanMaskeliKutusu extends MaskeliMetinKutusu {
        YazmayaKaybolanMaskeliKutusu(MaskeTuru tur, String yerTutucu) {
            super(tur, yerTutucu);
            yazmayaKaybolanDavranisEkle(this, yerTutucu);
        }
    }

    private static class KoyuSecimKutusu extends JComponent {
        private final List<String> secenekler;
        private int seciliIndeks = 0;
        private boolean odakli = false;
        private final List<Runnable> degisiklikDinleyicileri = new ArrayList<>();

        public KoyuSecimKutusu(String[] items) {
            this.secenekler = new ArrayList<>(List.of(items));
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setFocusable(true);

            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { odakli = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { odakli = false; repaint(); }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    requestFocusInWindow();
                    menuAc();
                }
            });
        }

        public void degisiklikEkle(Runnable r) {
            degisiklikDinleyicileri.add(r);
        }

        public String getSeciliDeger() {
            return secenekler.isEmpty() ? "" : secenekler.get(seciliIndeks);
        }

        public void setSecenekler(String[] yeniSecenekler) {
            secenekler.clear();
            secenekler.addAll(List.of(yeniSecenekler));
            seciliIndeks = 0;
            repaint();
            for (Runnable dinleyici : degisiklikDinleyicileri) dinleyici.run();
        }

        public int getSeciliIndeks() {
            return seciliIndeks;
        }

        public void setSeciliDeger(String deger) {
            for (int i = 0; i < secenekler.size(); i++) {
                if (secenekler.get(i).equalsIgnoreCase(deger == null ? "" : deger.trim())) {
                    seciliIndeks = i;
                    repaint();
                    for (Runnable dinleyici : degisiklikDinleyicileri) dinleyici.run();
                    return;
                }
            }
        }

        private void menuAc() {
            JPopupMenu menu = new JPopupMenu();
            menu.setBackground(TemaYoneticisi.inputArkaPlan());
            menu.setBorder(BorderFactory.createLineBorder(TemaYoneticisi.kartKenarlik(), 1));

            for (int i = 0; i < secenekler.size(); i++) {
                final int idx = i;
                String secenek = secenekler.get(i);
                JMenuItem item = new JMenuItem(secenek);
                item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                item.setOpaque(true);
                item.setBorder(new EmptyBorder(7, 12, 7, 12));

                if (i == seciliIndeks) {
                    item.setBackground(TemaYoneticisi.anaVurgu());
                    item.setForeground(TemaYoneticisi.kontrastliMetin(TemaYoneticisi.anaVurgu()));
                } else {
                    item.setBackground(TemaYoneticisi.inputArkaPlan());
                    item.setForeground(TemaYoneticisi.birincilMetin());
                }

                item.addActionListener(ev -> {
                    seciliIndeks = idx;
                    repaint();
                    for (Runnable r : degisiklikDinleyicileri) {
                        r.run();
                    }
                });
                menu.add(item);
            }

            menu.show(this, 0, getHeight());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(TemaYoneticisi.inputArkaPlan());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

            g2.setColor(odakli ? TemaYoneticisi.anaVurgu() : TemaYoneticisi.kartKenarlik());
            g2.setStroke(new BasicStroke(odakli ? 2f : 1.2f));
            g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);

            g2.setFont(getFont());
            g2.setColor(TemaYoneticisi.birincilMetin());
            int metinY = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;

            String gosterilecek = getSeciliDeger();
            int maxGenislik = Math.max(20, getWidth() - 36);
            while (gosterilecek.length() > 1 && g2.getFontMetrics().stringWidth(gosterilecek + "...") > maxGenislik) {
                gosterilecek = gosterilecek.substring(0, gosterilecek.length() - 1);
            }
            if (!gosterilecek.equals(getSeciliDeger())) {
                gosterilecek = gosterilecek + "...";
            }
            g2.drawString(gosterilecek, 12, metinY);

            int okX = getWidth() - 20;
            int okY = getHeight() / 2 - 2;
            g2.setColor(TemaYoneticisi.placeholderRenk());
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(okX, okY, okX + 4, okY + 4);
            g2.drawLine(okX + 4, okY + 4, okX + 8, okY);

            g2.dispose();
        }
    }

    private void takvimSeciciAc(Window sahip, MetinKutusuTasarimi hedefKutu, KoyuSecimKutusu cmbDoktor) {
        JDialog takvimDialog = new JDialog(sahip, "Randevu Günü ve Saat Seçimi", Dialog.ModalityType.APPLICATION_MODAL);
        takvimDialog.setSize(440, 590);

        JPanel anaPanel = new JPanel(new BorderLayout(8, 8));
        anaPanel.setBackground(TemaYoneticisi.kartArkaPlan());
        anaPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        final LocalDate[] secilenTarih = {LocalDate.now().plusDays(1)};
        final YearMonth[] aktifAy = {YearMonth.from(secilenTarih[0])};

        JPanel ustBar = new JPanel(new BorderLayout());
        ustBar.setOpaque(false);
        JButton btnOnceki = new JButton("<");
        JButton btnSonraki = new JButton(">");
        JLabel lblAyYil = new JLabel("", SwingConstants.CENTER);
        lblAyYil.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblAyYil.setForeground(TemaYoneticisi.birincilMetin());
        for (JButton b : new JButton[]{btnOnceki, btnSonraki}) {
            b.setBackground(TemaYoneticisi.inputArkaPlan());
            b.setForeground(TemaYoneticisi.birincilMetin());
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createLineBorder(TemaYoneticisi.kartKenarlik()));
            b.setPreferredSize(new Dimension(36, 28));
        }
        ustBar.add(btnOnceki, BorderLayout.WEST);
        ustBar.add(lblAyYil, BorderLayout.CENTER);
        ustBar.add(btnSonraki, BorderLayout.EAST);

        JPanel gunlerGrid = new JPanel(new GridLayout(7, 7, 4, 4));
        gunlerGrid.setOpaque(false);

        JPanel saatPanel = new JPanel(new BorderLayout(6, 6));
        saatPanel.setOpaque(false);
        saatPanel.setPreferredSize(new Dimension(410, 155));
        JLabel lblDurum = new JLabel("Bir saat seçin ya da yalnızca günü seçin.", SwingConstants.CENTER);
        lblDurum.setForeground(TemaYoneticisi.ikincilMetin());

        JPanel saatIzgara = new JPanel(new GridLayout(0, 4, 5, 5));
        saatIzgara.setOpaque(false);
        JScrollPane saatKaydirma = new JScrollPane(saatIzgara,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        saatKaydirma.setBorder(null);
        saatKaydirma.setOpaque(false);
        saatKaydirma.getViewport().setOpaque(false);
        saatKaydirma.setPreferredSize(new Dimension(390, 88));
        final String[] secilenSaat = {null};

        ButonTasarimi btnSadeceGunSec = new ButonTasarimi("Sadece Günü Seç (Saatsiz)", TemaYoneticisi.morVurgu());
        btnSadeceGunSec.addActionListener(ev -> {
            hedefKutu.setText(secilenTarih[0].format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
            takvimDialog.dispose();
        });

        ButonTasarimi btnSaatiSec = new ButonTasarimi("Seçili Günü ve Saati Al", TemaYoneticisi.basari());
        btnSaatiSec.setEnabled(false);
        btnSaatiSec.addActionListener(ev -> {
            if (secilenSaat[0] == null) return;
            hedefKutu.setText(secilenTarih[0].format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
                    + " " + secilenSaat[0]);
            takvimDialog.dispose();
        });

        JPanel saatSecim = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        saatSecim.setOpaque(false);
        JLabel lblSaat = new JLabel("Saat (İsteğe Bağlı):");
        lblSaat.setForeground(TemaYoneticisi.birincilMetin());
        saatSecim.add(lblSaat);

        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        butonSatiri.setOpaque(false);
        butonSatiri.add(btnSadeceGunSec);
        butonSatiri.add(btnSaatiSec);

        saatPanel.add(lblDurum, BorderLayout.NORTH);
        saatPanel.add(saatSecim, BorderLayout.WEST);
        saatPanel.add(saatKaydirma, BorderLayout.CENTER);
        saatPanel.add(butonSatiri, BorderLayout.SOUTH);

        Runnable saatleriYenile = () -> {
            saatIzgara.removeAll();
            secilenSaat[0] = null;
            for (String saat : randevuServisi.uygunSaatleriGetir(cmbDoktor.getSeciliDeger(), secilenTarih[0])) {
                JButton btnSaat = new JButton(saat);
                btnSaat.setFont(new Font("Segoe UI", Font.BOLD, 12));
                btnSaat.setFocusPainted(false);
                btnSaat.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnSaat.setBackground(TemaYoneticisi.inputArkaPlan());
                btnSaat.setForeground(TemaYoneticisi.birincilMetin());
                btnSaat.setBorder(BorderFactory.createLineBorder(TemaYoneticisi.kartKenarlik()));
                btnSaat.addActionListener(ev -> {
                    secilenSaat[0] = saat;
                    for (Component bilesen : saatIzgara.getComponents()) {
                        if (bilesen instanceof JButton diger) {
                            boolean secili = diger == btnSaat;
                            diger.setBackground(secili ? TemaYoneticisi.anaVurgu()
                                    : TemaYoneticisi.inputArkaPlan());
                            diger.setForeground(secili
                                    ? TemaYoneticisi.kontrastliMetin(TemaYoneticisi.anaVurgu())
                                    : TemaYoneticisi.birincilMetin());
                        }
                    }
                    btnSaatiSec.setEnabled(true);
                });
                saatIzgara.add(btnSaat);
            }
            boolean uygun = saatIzgara.getComponentCount() > 0;
            lblDurum.setText(uygun ? "Saat seçmek için aşağıdaki saat düğmelerine tıklayın:"
                    : "Bu gün için uygun saat kalmadı.");
            lblDurum.setForeground(uygun ? TemaYoneticisi.birincilMetin() : TemaYoneticisi.ikincilMetin());
            btnSaatiSec.setEnabled(false);
            saatIzgara.revalidate();
            saatIzgara.repaint();
            saatKaydirma.revalidate();
            saatKaydirma.repaint();
        };

        final Runnable[] ayiCiz = new Runnable[1];
        ayiCiz[0] = () -> {
            gunlerGrid.removeAll();
            DateTimeFormatter ayFmt = DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("tr"));
            lblAyYil.setText(aktifAy[0].format(ayFmt));
            for (String gunAdi : new String[]{"Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"}) {
                JLabel h = new JLabel(gunAdi, SwingConstants.CENTER);
                h.setFont(new Font("Segoe UI", Font.BOLD, 11));
                h.setForeground(TemaYoneticisi.placeholderRenk());
                gunlerGrid.add(h);
            }
            LocalDate ilkGun = aktifAy[0].atDay(1);
            for (int i = 1; i < ilkGun.getDayOfWeek().getValue(); i++) gunlerGrid.add(new JLabel(""));
            LocalDate bugun = LocalDate.now();
            for (int gun = 1; gun <= aktifAy[0].lengthOfMonth(); gun++) {
                LocalDate tarih = aktifAy[0].atDay(gun);
                boolean secili = tarih.equals(secilenTarih[0]);
                JButton btnGun = new JButton(String.valueOf(gun));
                btnGun.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                btnGun.setFocusPainted(false);
                btnGun.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnGun.setBackground(secili ? TemaYoneticisi.anaVurgu() : TemaYoneticisi.inputArkaPlan());
                btnGun.setForeground(secili ? TemaYoneticisi.kontrastliMetin(TemaYoneticisi.anaVurgu())
                        : TemaYoneticisi.birincilMetin());
                btnGun.setBorder(BorderFactory.createLineBorder(TemaYoneticisi.kartKenarlik()));
                btnGun.setEnabled(!tarih.isBefore(bugun));
                btnGun.addActionListener(ev -> {
                    secilenTarih[0] = tarih;
                    saatleriYenile.run();
                    ayiCiz[0].run();
                });
                gunlerGrid.add(btnGun);
            }
            gunlerGrid.revalidate();
            gunlerGrid.repaint();
        };

        btnOnceki.addActionListener(ev -> { aktifAy[0] = aktifAy[0].minusMonths(1); ayiCiz[0].run(); });
        btnSonraki.addActionListener(ev -> { aktifAy[0] = aktifAy[0].plusMonths(1); ayiCiz[0].run(); });
        ayiCiz[0].run();
        saatleriYenile.run();

        anaPanel.add(ustBar, BorderLayout.NORTH);
        anaPanel.add(gunlerGrid, BorderLayout.CENTER);
        anaPanel.add(saatPanel, BorderLayout.SOUTH);
        takvimDialog.setContentPane(anaPanel);
        takvimDialog.setLocationRelativeTo(hedefKutu);
        takvimDialog.setVisible(true);
    }

    private void dogumTarihiSeciciAc(Window sahip, MetinKutusuTasarimi hedefKutu) {
        JDialog takvimDialog = new JDialog(sahip, "Doğum Tarihi Seçimi", Dialog.ModalityType.APPLICATION_MODAL);
        takvimDialog.setSize(360, 330);

        JPanel anaPanel = new JPanel(new BorderLayout(8, 8));
        anaPanel.setBackground(TemaYoneticisi.kartArkaPlan());
        anaPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        LocalDate baslangic = LocalDate.now().minusYears(30);
        try {
            LocalDate mevcutTarih = LocalDate.parse(hedefKutu.getText().trim(), DOGUM_TARIHI_FORMATI);
            if (!mevcutTarih.isAfter(LocalDate.now())) baslangic = mevcutTarih;
        } catch (DateTimeParseException ignored) {
        }
        LocalDate vurguluTarih = baslangic;
        final YearMonth[] aktifAy = {YearMonth.from(baslangic)};

        JPanel ustBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        ustBar.setOpaque(false);
        JComboBox<String> cmbAy = new JComboBox<>();
        for (int ay = 1; ay <= 12; ay++) {
            cmbAy.addItem(Month.of(ay).getDisplayName(java.time.format.TextStyle.FULL, new Locale("tr")));
        }
        JComboBox<Integer> cmbYil = new JComboBox<>();
        for (int yil = LocalDate.now().getYear(); yil >= 1900; yil--) cmbYil.addItem(yil);
        cmbAy.setSelectedIndex(aktifAy[0].getMonthValue() - 1);
        cmbYil.setSelectedItem(aktifAy[0].getYear());
        cmbAy.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbAy.setForeground(TemaYoneticisi.birincilMetin());
        cmbYil.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbYil.setForeground(TemaYoneticisi.birincilMetin());
        cmbAy.setPreferredSize(new Dimension(150, 30));
        cmbYil.setPreferredSize(new Dimension(90, 30));
        ustBar.add(cmbAy);
        ustBar.add(cmbYil);

        JPanel gunlerGrid = new JPanel(new GridLayout(7, 7, 4, 4));
        gunlerGrid.setOpaque(false);
        Runnable[] ayiCiz = new Runnable[1];
        ayiCiz[0] = () -> {
            gunlerGrid.removeAll();
            for (String gunAdi : new String[]{"Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"}) {
                JLabel baslik = new JLabel(gunAdi, SwingConstants.CENTER);
                baslik.setFont(new Font("Segoe UI", Font.BOLD, 11));
                baslik.setForeground(TemaYoneticisi.placeholderRenk());
                gunlerGrid.add(baslik);
            }
            LocalDate ilkGun = aktifAy[0].atDay(1);
            for (int i = 1; i < ilkGun.getDayOfWeek().getValue(); i++) gunlerGrid.add(new JLabel(""));
            LocalDate bugun = LocalDate.now();
            for (int gun = 1; gun <= aktifAy[0].lengthOfMonth(); gun++) {
                LocalDate tarih = aktifAy[0].atDay(gun);
                JButton btnGun = new JButton(String.valueOf(gun));
                btnGun.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                btnGun.setFocusPainted(false);
                btnGun.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnGun.setBackground(TemaYoneticisi.inputArkaPlan());
                btnGun.setForeground(TemaYoneticisi.birincilMetin());
                btnGun.setBorder(BorderFactory.createLineBorder(TemaYoneticisi.kartKenarlik()));
                btnGun.setEnabled(!tarih.isAfter(bugun));
                btnGun.setBackground(tarih.equals(vurguluTarih)
                        ? TemaYoneticisi.anaVurgu() : TemaYoneticisi.inputArkaPlan());
                if (tarih.equals(vurguluTarih)) {
                    btnGun.setForeground(TemaYoneticisi.kontrastliMetin(TemaYoneticisi.anaVurgu()));
                }
                btnGun.addActionListener(e -> {
                    hedefKutu.setText(tarih.format(DateTimeFormatter.ofPattern("dd.MM.uuuu")));
                    takvimDialog.dispose();
                });
                gunlerGrid.add(btnGun);
            }
            gunlerGrid.revalidate();
            gunlerGrid.repaint();
        };
        Runnable seciliAyiAyarla = () -> {
            aktifAy[0] = YearMonth.of((Integer) cmbYil.getSelectedItem(), cmbAy.getSelectedIndex() + 1);
            ayiCiz[0].run();
        };
        cmbAy.addActionListener(e -> seciliAyiAyarla.run());
        cmbYil.addActionListener(e -> seciliAyiAyarla.run());
        ayiCiz[0].run();

        anaPanel.add(ustBar, BorderLayout.NORTH);
        anaPanel.add(gunlerGrid, BorderLayout.CENTER);
        takvimDialog.setContentPane(anaPanel);
        takvimDialog.setLocationRelativeTo(hedefKutu);
        takvimDialog.setVisible(true);
    }

    private void hastaKayitPenceresiAc() {
        hastaKayitPenceresiAc(null);
    }

    private void hastaKayitPenceresiAc(Randevu eskiRandevu) {
        Window pencere = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = (pencere instanceof JFrame)
                ? new JDialog((JFrame) pencere, "Hasta Kayıt & Randevu Formu", true)
                : new JDialog();

        dialog.setSize(880, 560);
        dialog.setMinimumSize(new Dimension(840, 520));
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(TemaYoneticisi.arkaPlanUst());

        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(12, 12));
        kart.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel lblBaslik = new JLabel(eskiRandevu != null ? "Randevu Yeniden Planlama"
                : aktifKullanici.getRol().equalsIgnoreCase("Hasta")
                ? "Kendi Adınıza Randevu Oluştur" : "Yeni Hasta Kayıt & Randevu Oluştur");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBaslik.setForeground(TemaYoneticisi.birincilMetin());

        JPanel formGrid = new JPanel(new GridLayout(5, 2, 12, 10));
        formGrid.setOpaque(false);

        YazmayaKaybolanMaskeliKutusu txtTc = new YazmayaKaybolanMaskeliKutusu(
                MaskeliMetinKutusu.MaskeTuru.TC_KIMLIK,
                "T.C. Kimlik No * (11 hane)"
        );
        YazmayaKaybolanMetinKutusu txtAdSoyad = new YazmayaKaybolanMetinKutusu("Ad Soyad *");
        YazmayaKaybolanMetinKutusu txtDogumTarihi = new YazmayaKaybolanMetinKutusu("Doğum Tarihi * (gg.aa.yyyy)");
        txtDogumTarihi.setCursor(new Cursor(Cursor.HAND_CURSOR));
        YazmayaKaybolanMaskeliKutusu txtTelefon = new YazmayaKaybolanMaskeliKutusu(
                MaskeliMetinKutusu.MaskeTuru.TELEFON,
                "Telefon * (05XXXXXXXXX)"
        );
        YazmayaKaybolanMetinKutusu txtAlerji = new YazmayaKaybolanMetinKutusu("Alerji (İsteğe Bağlı)");
        YazmayaKaybolanMetinKutusu txtTarih = new YazmayaKaybolanMetinKutusu("Randevu Günü Seç * (Saat İsteğe Bağlı)");
        txtTarih.setCursor(new Cursor(Cursor.HAND_CURSOR));

        YazmayaKaybolanMetinKutusu txtSikayet = new YazmayaKaybolanMetinKutusu("Hastalık / Şikayet / Not");

        KoyuSecimKutusu cmbBrans = new KoyuSecimKutusu(BOLUMLER);
        KoyuSecimKutusu cmbDoktor = new KoyuSecimKutusu(doktorSecenekleri(cmbBrans.getSeciliDeger()));

        txtTarih.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                takvimSeciciAc(dialog, txtTarih, cmbDoktor);
            }
        });
        txtDogumTarihi.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dogumTarihiSeciciAc(dialog, txtDogumTarihi);
            }
        });
        cmbBrans.degisiklikEkle(() -> cmbDoktor.setSecenekler(doktorSecenekleri(cmbBrans.getSeciliDeger())));
        if (eskiRandevu == null && onerilenBrans != null) {
            cmbBrans.setSeciliDeger(onerilenBrans);
            cmbDoktor.setSecenekler(doktorSecenekleri(onerilenBrans));
        }

        txtTc.temaUygula();
        txtTelefon.temaUygula();

        formGrid.add(txtTc);
        formGrid.add(txtAdSoyad);
        formGrid.add(cmbBrans);
        formGrid.add(cmbDoktor);
        formGrid.add(txtTarih);
        formGrid.add(txtSikayet);
        formGrid.add(txtDogumTarihi);
        formGrid.add(txtTelefon);
        formGrid.add(txtAlerji);

        JLabel lblBosHucre = new JLabel("(* Zorunlu: T.C., Ad Soyad, Bölüm, Takvim Günü, Doğum Tarihi, Telefon)");
        lblBosHucre.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblBosHucre.setForeground(TemaYoneticisi.ikincilMetin());
        formGrid.add(lblBosHucre);

        Color normalMetinRengi = TemaYoneticisi.durumYesilMetin();
        JLabel lblAciliyetTahmini = new JLabel(
                "<html><span style='color:" + renkHex(normalMetinRengi)
                        + "'>Aciliyet tahmini: NORMAL (Acil hastalık girilirse otomatik ACİL olur)</span></html>"
        );
        lblAciliyetTahmini.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAciliyetTahmini.setForeground(normalMetinRengi);

        DocumentListener aciliyetDinleyicisi = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aciliyetOnizle(lblAciliyetTahmini, txtDogumTarihi, txtSikayet); }
            @Override public void removeUpdate(DocumentEvent e) { aciliyetOnizle(lblAciliyetTahmini, txtDogumTarihi, txtSikayet); }
            @Override public void changedUpdate(DocumentEvent e) { aciliyetOnizle(lblAciliyetTahmini, txtDogumTarihi, txtSikayet); }
        };
        txtDogumTarihi.getDocument().addDocumentListener(aciliyetDinleyicisi);
        txtSikayet.getDocument().addDocumentListener(aciliyetDinleyicisi);

        JPanel aciliyetBilgiPaneli = new JPanel(new BorderLayout(4, 6));
        aciliyetBilgiPaneli.setOpaque(false);
        JLabel lblKural = new JLabel(
                "<html><div style='width:810px;line-height:1.35;color:" + renkHex(TemaYoneticisi.ikincilMetin())
                        + "'><b>Acil Hastalıklar:</b> Göğüs sıkışması/ağrısı, nefes darlığı, bayılma/bilinç kaybı, "
                        + "felç belirtisi/uyuşma, yüksek ateş, şiddetli travma/kırık/kanama, ani şiddetli baş ağrısı/nöbet. "
                        + "Bunlardan biri yazıldığında randevu otomatik <span style='color:#EF4444;font-weight:bold'>ACİL</span> olarak belirlenir.</div></html>"
        );
        lblKural.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblKural.setForeground(TemaYoneticisi.ikincilMetin());
        aciliyetBilgiPaneli.add(lblAciliyetTahmini, BorderLayout.NORTH);
        aciliyetBilgiPaneli.add(lblKural, BorderLayout.CENTER);

        if (eskiRandevu != null) {
            cmbBrans.setSeciliDeger(eskiRandevu.getBrans());
            cmbDoktor.setSeciliDeger(eskiRandevu.getDoktorAdi());
            txtSikayet.setText(eskiRandevu.getSikayet());
            txtAlerji.setText(eskiRandevu.getAlerji());
            if (!(aktifKullanici instanceof Hasta)) {
                txtTc.setText(eskiRandevu.getTcKimlik());
                txtAdSoyad.setText(eskiRandevu.getHastaAdSoyad());
                txtTelefon.setText(eskiRandevu.getTelefon());
            }
        }

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        alt.setOpaque(false);

        ButonTasarimi btnIptal = new ButonTasarimi("Vazgeç", TemaYoneticisi.kritik());
        btnIptal.addActionListener(e -> dialog.dispose());

        ButonTasarimi btnKaydet = new ButonTasarimi("Kaydet ve Tabloyu Güncelle", TemaYoneticisi.basari());
        btnKaydet.addActionListener(e -> {
            try {
                String dogumStr = txtDogumTarihi.getText().trim();
                if (dogumStr.isEmpty()) {
                    throw new IllegalArgumentException("Doğum tarihi zorunludur (gg.aa.yyyy).");
                }
                LocalDate dogumTarihi;
                try {
                    dogumTarihi = LocalDate.parse(dogumStr, DOGUM_TARIHI_FORMATI);
                } catch (DateTimeParseException ex) {
                    throw new IllegalArgumentException("Doğum tarihi gg.aa.yyyy biçiminde olmalıdır (Örn: 15.05.1998).");
                }
                if (dogumTarihi.isAfter(LocalDate.now())) {
                    throw new IllegalArgumentException("Doğum tarihi bugünden sonra olamaz.");
                }
                int yasDegeri = Period.between(dogumTarihi, LocalDate.now()).getYears();

                String telHam = txtTelefon.getText().trim();
                if (telHam.isEmpty()) {
                    throw new IllegalArgumentException("Telefon numarası zorunludur (05XXXXXXXXX).");
                }

                Randevu yeniRandevu = randevuServisi.randevuEkle(
                        txtTc.getText(),
                        txtAdSoyad.getText(),
                        yasDegeri,
                        telHam,
                        txtAlerji.getText(),
                        cmbBrans.getSeciliDeger(),
                        cmbDoktor.getSeciliDeger(),
                        txtTarih.getText(),
                        txtSikayet.getText(),
                        "Onaylandı"
                );
                IslemGecmisiServisi.kaydet(aktifKullanici.getAdSoyad(), aktifKullanici.getRol(),
                        "Randevu oluşturuldu (" + yeniRandevu.getAciliyetSeviyesi() + ")", yeniRandevu.getRandevuNo());
                if (eskiRandevu != null) {
                    randevuServisi.durumGuncelle(eskiRandevu.getRandevuNo(), "İptal Edildi");
                    IslemGecmisiServisi.kaydet(aktifKullanici.getAdSoyad(), aktifKullanici.getRol(),
                            "Randevu yeni saate taşındı; eski randevu iptal edildi", eskiRandevu.getRandevuNo());
                }
                tabloyuYenile();
                dialog.dispose();
                AcilirBildirim.goster(
                        this,
                        "Randevu Kaydedildi",
                        "Randevu oluşturuldu (" + yeniRandevu.getAciliyetSeviyesi() + ") ve tabloya eklendi.",
                        AcilirBildirim.Tur.BASARI
                );
            } catch (IllegalArgumentException ex) {
                IslemGecmisiServisi.kaydet(aktifKullanici.getAdSoyad(), aktifKullanici.getRol(),
                        "Randevu kaydı doğrulamada reddedildi", "-");
                AcilirBildirim.goster(this, "Eksik / Hatalı Bilgi", ex.getMessage(), AcilirBildirim.Tur.UYARI);
            }
        });

        alt.add(btnIptal);
        alt.add(btnKaydet);

        kart.add(lblBaslik, BorderLayout.NORTH);
        JPanel formMerkez = new JPanel(new BorderLayout(0, 8));
        formMerkez.setOpaque(false);
        formMerkez.add(formGrid, BorderLayout.CENTER);
        formMerkez.add(aciliyetBilgiPaneli, BorderLayout.SOUTH);
        kart.add(formMerkez, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);

        dialog.setContentPane(kart);
        dialog.setVisible(true);
    }

    private String[] doktorSecenekleri(String brans) {
        if (brans == null) return new String[]{"Seçilmedi (İsteğe Bağlı)", "Uzm. Dr. Kerem Kaya"};
        return switch (brans) {
            case "Kardiyoloji" -> new String[]{"Seçilmedi (İsteğe Bağlı)", "Uzm. Dr. Kerem Kaya"};
            case "Ortopedi ve Travmatoloji" -> new String[]{"Seçilmedi (İsteğe Bağlı)", "Uzm. Dr. Deniz Aksoy"};
            case "Çocuk Sağlığı ve Hastalıkları" -> new String[]{"Seçilmedi (İsteğe Bağlı)", "Uzm. Dr. Emre Yıldız"};
            case "Nöroloji" -> new String[]{"Seçilmedi (İsteğe Bağlı)", "Uzm. Dr. Selin Arslan"};
            case "Dahiliye" -> new String[]{"Seçilmedi (İsteğe Bağlı)", "Uzm. Dr. Burak Demir"};
            default -> new String[]{"Seçilmedi (İsteğe Bağlı)", "Uzm. Dr. Kerem Kaya"};
        };
    }

    private void siralamaUygula() {
        if (sorter == null) return;
        int idx = cmbSirala.getSeciliIndeks();
        sorter.setSortKeys(null);
        switch (idx) {
            case 1 -> sorter.toggleSortOrder(2);
            case 2 -> sorter.toggleSortOrder(3);
            case 3 -> sorter.toggleSortOrder(4);
            case 4 -> sorter.toggleSortOrder(5);
            case 5 -> sorter.toggleSortOrder(7);
            default -> sorter.setSortKeys(null);
        }
    }

    private void tabloyuYenile() {
        model.setRowCount(0);
        List<Randevu> liste = randevuServisi.filtrele(
                txtAra.getText(),
                cmbBransFiltre.getSeciliDeger(),
                cmbAciliyetFiltre.getSeciliDeger(),
                chkSadeceAlerji.isSelected()
        );
        if (chkYaklasanlar.isSelected()) {
            liste = RandevuServisi.yaklasanlariFiltrele(liste, LocalDateTime.now());
        }
        for (Randevu r : liste) {
            boolean kendiRandevusu = aktifKullanici instanceof Hasta
                    && r.getTcKimlik().equals(((Hasta) aktifKullanici).getTcKimlik());
            if (aktifKullanici instanceof Hasta && !kendiRandevusu) {
                continue;
            }
            String durumFiltresi = cmbDurumFiltre.getSeciliDeger();
            if (!"Tüm Durumlar".equals(durumFiltresi) && !r.getDurum().equalsIgnoreCase(durumFiltresi)) continue;
            model.addRow(new Object[]{
                    r.getRandevuNo(),
                    aktifKullanici.getRol().equalsIgnoreCase("Yönetici") || kendiRandevusu
                            ? r.getTcKimlik() : RandevuServisi.tcMaskele(r.getTcKimlik()),
                    rolHastaBilgisiGorebilir() || kendiRandevusu
                            ? r.getHastaAdSoyad() : RandevuServisi.adSoyadMaskele(r.getHastaAdSoyad()),
                    RandevuServisi.yasGrubuEtiketi(r.getHastaYas()),
                    r.getAlerji(),
                    r.getBrans(),
                    r.getDoktorAdi(),
                    r.getTarihSaat(),
                    r.getAciliyetSeviyesi(),
                    r.getDurum()
            });
        }
        siralamaUygula();
    }

    private void aciliyetOnizle(JLabel hedef, MetinKutusuTasarimi dogumAlani, MetinKutusuTasarimi sikayetAlani) {
        int yas = 25;
        String dogumStr = dogumAlani.getText().trim();
        if (!dogumStr.isEmpty()) {
            try {
                LocalDate dt = LocalDate.parse(dogumStr, DOGUM_TARIHI_FORMATI);
                if (!dt.isAfter(LocalDate.now())) {
                    yas = Period.between(dt, LocalDate.now()).getYears();
                }
            } catch (DateTimeParseException ignored) {
            }
        }
        String seviye = randevuServisi.aciliyetHesapla(yas, sikayetAlani.getText());
        Color metinRengi = "ACİL".equals(seviye)
                ? TemaYoneticisi.durumKirmiziMetin() : TemaYoneticisi.durumYesilMetin();
        String aciklama = "ACİL".equals(seviye)
                ? "Aciliyet tahmini: ACİL (Acil hastalık tespit edildi)"
                : "Aciliyet tahmini: NORMAL (Acil hastalık girilirse otomatik ACİL olur)";
        hedef.setText("<html><span style='color:" + renkHex(metinRengi) + "'>"
                + aciklama + "</span></html>");
        hedef.setForeground(metinRengi);
    }

    private String renkHex(Color c) {
        if (c == null) return "#10B981";
        return String.format("#%02X%02X%02X", c.getRed(), c.getGreen(), c.getBlue());
    }

    private boolean rolHastaBilgisiGorebilir() {
        return aktifKullanici.getRol().equalsIgnoreCase("Yönetici");
    }

    private void muayenePenceresiAc(boolean saltOkunur) {
        int secili = tablo.getSelectedRow();
        if (secili < 0) {
            AcilirBildirim.goster(this, "Randevu Seçilmedi", "Muayene için tablodan bir randevu seçin.", AcilirBildirim.Tur.UYARI);
            return;
        }
        int modelRow = tablo.convertRowIndexToModel(secili);
        String no = String.valueOf(model.getValueAt(modelRow, 0));
        Randevu randevu = randevuServisi.randevuBul(no);
        if (randevu == null) return;

        if (saltOkunur) {
            if (!randevu.muayeneKaydiVarMi()) {
                AcilirBildirim.goster(this, "Muayene Kaydı Yok", "Bu randevu için henüz muayene sonucu girilmemiş.", AcilirBildirim.Tur.BILGI);
                return;
            }
            String mesaj = "Tanı: " + randevu.getTani()
                    + "<br><br>Muayene bulguları: " + randevu.getMuayeneNotu()
                    + "<br><br>Tedavi planı: " + (randevu.getTedaviPlani().isBlank() ? "Belirtilmedi" : randevu.getTedaviPlani())
                    + "<br><br>Muayene eden: " + randevu.getMuayeneYapan()
                    + "<br>Tarih: " + randevu.getMuayeneTarihi();
            AcilirBildirim.goster(this, "Muayene Sonucunuz", mesaj, AcilirBildirim.Tur.BILGI);
            return;
        }

        Window sahip = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(sahip, "Muayene Kaydı • " + randevu.getRandevuNo(), Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(620, 460);
        dialog.setLocationRelativeTo(this);
        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(10, 10));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel baslik = new JLabel(randevu.getHastaAdSoyad() + " • Muayene Bilgileri");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        baslik.setForeground(TemaYoneticisi.birincilMetin());

        MetinKutusuTasarimi tani = new MetinKutusuTasarimi("Örn: Ön tanı / değerlendirme");
        tani.setText(randevu.getTani());
        tani.temaUygula();
        JTextArea bulgular = muayeneMetinAlani(randevu.getMuayeneNotu());
        JTextArea tedavi = muayeneMetinAlani(randevu.getTedaviPlani());
        JScrollPane bulguScroll = new JScrollPane(bulgular);
        JScrollPane tedaviScroll = new JScrollPane(tedavi);
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 10));
        form.setOpaque(false);
        JLabel taniEtiketi = new JLabel("Tanı / değerlendirme");
        JLabel bulguEtiketi = new JLabel("Muayene bulguları");
        JLabel tedaviEtiketi = new JLabel("Tedavi planı / notlar");
        for (JLabel etiket : new JLabel[]{taniEtiketi, bulguEtiketi, tedaviEtiketi}) {
            etiket.setForeground(TemaYoneticisi.birincilMetin());
        }
        form.add(taniEtiketi); form.add(tani);
        form.add(bulguEtiketi); form.add(bulguScroll);
        form.add(tedaviEtiketi); form.add(tedaviScroll);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        ButonTasarimi kapat = new ButonTasarimi("Vazgeç", TemaYoneticisi.kritik());
        kapat.addActionListener(e -> dialog.dispose());
        ButonTasarimi kaydet = new ButonTasarimi("Muayeneyi Kaydet", TemaYoneticisi.basari());
        kaydet.addActionListener(e -> {
            try {
                randevuServisi.muayeneKaydet(no, tani.getText(), bulgular.getText(), tedavi.getText(), aktifKullanici.getAdSoyad());
                IslemGecmisiServisi.kaydet(aktifKullanici.getAdSoyad(), aktifKullanici.getRol(),
                        "Muayene kaydı oluşturuldu / güncellendi", no);
                tabloyuYenile();
                dialog.dispose();
                AcilirBildirim.goster(this, "Muayene Kaydedildi", "Muayene notu kaydedildi, randevu tamamlandı olarak işaretlendi.", AcilirBildirim.Tur.BASARI);
            } catch (IllegalArgumentException ex) {
                AcilirBildirim.goster(dialog, "Eksik Muayene Bilgisi", ex.getMessage(), AcilirBildirim.Tur.UYARI);
            }
        });
        actions.add(kapat);
        actions.add(kaydet);
        kart.add(baslik, BorderLayout.NORTH);
        kart.add(form, BorderLayout.CENTER);
        kart.add(actions, BorderLayout.SOUTH);
        dialog.setContentPane(kart);
        dialog.setVisible(true);
    }

    private JTextArea muayeneMetinAlani(String metin) {
        JTextArea alan = new JTextArea(metin);
        alan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        alan.setLineWrap(true);
        alan.setWrapStyleWord(true);
        alan.setBackground(TemaYoneticisi.inputArkaPlan());
        alan.setForeground(TemaYoneticisi.birincilMetin());
        alan.setCaretColor(TemaYoneticisi.birincilMetin());
        alan.setBorder(new EmptyBorder(8, 10, 8, 10));
        return alan;
    }

    private Color aciliyetRengi(String aciliyet) {
        if ("ACİL".equalsIgnoreCase(aciliyet) || "KRİTİK".equalsIgnoreCase(aciliyet)) {
            return TemaYoneticisi.durumKirmiziMetin();
        }
        return TemaYoneticisi.durumYesilMetin();
    }

    private void seciliRandevuOnayla() {
        int secili = tablo.getSelectedRow();
        if (secili < 0) {
            AcilirBildirim.goster(this, "Seçim Yapılmadı", "Lütfen tablodan bir randevu seçiniz.", AcilirBildirim.Tur.UYARI);
            return;
        }
        int modelRow = tablo.convertRowIndexToModel(secili);
        String no = String.valueOf(model.getValueAt(modelRow, 0));
        randevuServisi.durumGuncelle(no, "Onaylandı");
        IslemGecmisiServisi.kaydet(aktifKullanici.getAdSoyad(), aktifKullanici.getRol(), "Randevu onaylandı", no);
        tabloyuYenile();
    }

    private void seciliRandevuSil() {
        int secili = tablo.getSelectedRow();
        if (secili < 0) {
            AcilirBildirim.goster(this, "Seçim Yapılmadı", "Lütfen silmek istediğiniz randevuyu seçiniz.", AcilirBildirim.Tur.UYARI);
            return;
        }
        int modelRow = tablo.convertRowIndexToModel(secili);
        String no = String.valueOf(model.getValueAt(modelRow, 0));
        Randevu randevu = randevuServisi.randevuBul(no);
        if (randevu == null || "Tamamlandı".equalsIgnoreCase(randevu.getDurum())
                || "İptal Edildi".equalsIgnoreCase(randevu.getDurum())) {
            AcilirBildirim.goster(this, "İptal Edilemiyor", "Tamamlanmış veya iptal edilmiş randevu yeniden iptal edilemez.", AcilirBildirim.Tur.BILGI);
            return;
        }
        int onay = JOptionPane.showConfirmDialog(this, "" + no + " numaralı randevu iptal edilsin mi?",
                "Randevu İptali", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (onay != JOptionPane.YES_OPTION) return;
        randevuServisi.durumGuncelle(no, "İptal Edildi");
        IslemGecmisiServisi.kaydet(aktifKullanici.getAdSoyad(), aktifKullanici.getRol(), "Randevu iptal edildi", no);
        tabloyuYenile();
    }

    private void seciliRandevuyuYenidenPlanla() {
        int secili = tablo.getSelectedRow();
        if (secili < 0) {
            AcilirBildirim.goster(this, "Randevu Seçilmedi", "Yeniden planlamak için tablodan bir randevu seçin.", AcilirBildirim.Tur.UYARI);
            return;
        }
        int modelRow = tablo.convertRowIndexToModel(secili);
        String no = String.valueOf(model.getValueAt(modelRow, 0));
        Randevu eskiRandevu = randevuServisi.randevuBul(no);
        if (eskiRandevu == null || "Tamamlandı".equalsIgnoreCase(eskiRandevu.getDurum())
                || "İptal Edildi".equalsIgnoreCase(eskiRandevu.getDurum())) {
            AcilirBildirim.goster(this, "Yeniden Planlanamıyor", "Tamamlanmış veya iptal edilmiş randevu taşınamaz.", AcilirBildirim.Tur.BILGI);
            return;
        }
        hastaKayitPenceresiAc(eskiRandevu);
    }

    public void onerilenBransiAyarla(String brans) {
        if (brans == null) return;
        for (String mevcut : BOLUMLER) {
            if (mevcut.equalsIgnoreCase(brans)) {
                onerilenBrans = mevcut;
                if (cmbBransFiltre != null) cmbBransFiltre.setSeciliDeger(mevcut);
                return;
            }
        }
    }

    public void temaUygula() {
        txtAra.temaUygula();
        lblPanelBaslik.setForeground(TemaYoneticisi.birincilMetin());
        chkSadeceAlerji.setForeground(TemaYoneticisi.birincilMetin());
        chkYaklasanlar.setForeground(TemaYoneticisi.birincilMetin());
        cmbBransFiltre.repaint();
        cmbAciliyetFiltre.repaint();
        cmbSirala.repaint();

        Color zeminRenk = TemaYoneticisi.kartArkaPlan();
        tablo.setBackground(zeminRenk);
        tablo.setForeground(TemaYoneticisi.birincilMetin());
        tabloScroll.setBackground(zeminRenk);
        tabloScroll.getViewport().setBackground(zeminRenk);

        JTableHeader header = tablo.getTableHeader();
        if (header != null) {
            header.setBackground(TemaYoneticisi.yanMenuArkaPlan());
            header.setForeground(TemaYoneticisi.birincilMetin());
            header.setFont(new Font("Segoe UI", Font.BOLD, 12));
            header.setPreferredSize(new Dimension(header.getWidth(), 40));
            header.setReorderingAllowed(false);
        }

        tabloyuYenile();
        repaint();
    }
}