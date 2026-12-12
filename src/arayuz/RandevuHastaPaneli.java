package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import bilesenler.AcilirBildirim;
import bilesenler.DurumRozeti;
import bilesenler.MaskeliMetinKutusu;
import model.Kullanici;
import model.Hasta;
import model.Randevu;
import servis.KlinikServisi;
import servis.IslemGecmisiServisi;
import servis.RandevuServisi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.JTextArea;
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
import java.awt.RenderingHints;
import java.awt.Rectangle;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class RandevuHastaPaneli extends JPanel {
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

    private final String[] kolonlar = {
            "No", "T.C. Maskeli", "Hasta (Maskeli)", "Yaş Grubu", "Alerji",
            "Branş", "Doktor", "Tarih", "Aciliyet", "Durum"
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
                "Tümü", "Kardiyoloji", "Çocuk Sağlığı ve Hastalıkları",
                "İç Hastalıkları (Dahiliye)", "Ortopedi ve Travmatoloji"
        });
        cmbBransFiltre.setPreferredSize(new Dimension(150, 36));
        cmbBransFiltre.degisiklikEkle(this::tabloyuYenile);

        cmbAciliyetFiltre = new KoyuSecimKutusu(new String[]{"Tümü", "NORMAL", "ORTA", "YÜKSEK", "KRİTİK"});
        cmbAciliyetFiltre.setPreferredSize(new Dimension(115, 36));
        cmbAciliyetFiltre.degisiklikEkle(this::tabloyuYenile);
        cmbDurumFiltre = new KoyuSecimKutusu(new String[]{"Tüm Durumlar", "Beklemede", "Onaylandı", "Tamamlandı", "İptal Edildi"});
        cmbDurumFiltre.setPreferredSize(new Dimension(135, 36));
        cmbDurumFiltre.degisiklikEkle(this::tabloyuYenile);

        cmbSirala = new KoyuSecimKutusu(new String[]{
                "Sırala: Varsayılan",
                "Sırala: Hasta Adı (A-Z)",
                "Sırala: Yaş Grubu",
                "Sırala: Alerji Durumu",
                "Sırala: Branş",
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
                    "Branş", "Doktor", "Tarih", "Aciliyet", "Durum"
            });
        } else if (personelMi) {
            model.setColumnIdentifiers(new String[]{
                    "No", "T.C. Maskeli", "Hasta Ad Soyad", "Yaş Grubu", "Alerji",
                    "Branş", "Doktor", "Tarih", "Aciliyet", "Durum"
            });
        } else {
            model.setColumnIdentifiers(new String[]{
                    "No", "T.C. Kimlik", "Ad Soyad", "Yaş Grubu", "Alerji",
                    "Branş", "Doktor", "Tarih", "Aciliyet", "Durum"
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
                    Rectangle satir = new Rectangle(sol.x, sol.y, sag.x + sag.width - sol.x, sol.height);
                    if (!gorunenAlan.intersects(satir)) continue;
                    int modelRow = convertRowIndexToModel(row);
                    g2.setColor(aciliyetRengi(String.valueOf(model.getValueAt(modelRow, 8))));
                    g2.drawRoundRect(satir.x + 1, satir.y + 1, satir.width - 3, satir.height - 3, 8, 8);
                }
                g2.dispose();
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
        sorter.setComparator(7, Comparator.comparing(
                value -> LocalDateTime.parse(value.toString(), tarihSiralamasi)));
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
                    c.setForeground(Color.WHITE);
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
                    item.setForeground(Color.WHITE);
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
        JDialog takvimDialog = new JDialog(sahip, "Doktora Göre Uygun Randevu Saati", Dialog.ModalityType.APPLICATION_MODAL);
        takvimDialog.setSize(380, 455);
        takvimDialog.setLocationRelativeTo(hedefKutu);

        JPanel anaPanel = new JPanel(new BorderLayout(8, 8));
        anaPanel.setBackground(TemaYoneticisi.kartArkaPlan());
        anaPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        final YearMonth[] aktifAy = {YearMonth.now()};
        final LocalDate[] secilenTarih = {LocalDate.now().plusDays(1)};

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
        JLabel lblDurum = new JLabel("Uygun gün ve saatler gösterilir.", SwingConstants.CENTER);
        lblDurum.setForeground(TemaYoneticisi.ikincilMetin());
        JComboBox<String> cmbSaat = new JComboBox<>();
        cmbSaat.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbSaat.setForeground(TemaYoneticisi.birincilMetin());
        ButonTasarimi btnSaatiSec = new ButonTasarimi("Saati Seç", TemaYoneticisi.basari());
        btnSaatiSec.addActionListener(ev -> {
            Object saat = cmbSaat.getSelectedItem();
            if (saat == null) return;
            hedefKutu.setText(secilenTarih[0].format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " " + saat);
            takvimDialog.dispose();
        });
        JPanel saatSecim = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        saatSecim.setOpaque(false);
        JLabel lblSaat = new JLabel("Saat:");
        lblSaat.setForeground(TemaYoneticisi.birincilMetin());
        saatSecim.add(lblSaat);
        saatSecim.add(cmbSaat);
        saatPanel.add(lblDurum, BorderLayout.NORTH);
        saatPanel.add(saatSecim, BorderLayout.CENTER);
        saatPanel.add(btnSaatiSec, BorderLayout.SOUTH);

        Runnable saatleriYenile = () -> {
            cmbSaat.removeAllItems();
            for (String saat : randevuServisi.uygunSaatleriGetir(cmbDoktor.getSeciliDeger(), secilenTarih[0])) {
                cmbSaat.addItem(saat);
            }
            boolean uygun = cmbSaat.getItemCount() > 0;
            lblDurum.setText(uygun ? "Seçilen günün boş saatleri:" : "Bu doktor için o gün uygun saat kalmadı.");
            lblDurum.setForeground(uygun ? TemaYoneticisi.basari() : TemaYoneticisi.kritik());
            btnSaatiSec.setEnabled(uygun);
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
                boolean gunUygun = !randevuServisi.uygunSaatleriGetir(cmbDoktor.getSeciliDeger(), tarih).isEmpty();
                boolean secili = tarih.equals(secilenTarih[0]);
                JButton btnGun = new JButton(String.valueOf(gun));
                btnGun.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                btnGun.setFocusPainted(false);
                btnGun.setCursor(new Cursor(Cursor.HAND_CURSOR));
                btnGun.setBackground(secili ? TemaYoneticisi.anaVurgu() : TemaYoneticisi.inputArkaPlan());
                btnGun.setForeground(secili ? Color.WHITE : TemaYoneticisi.birincilMetin());
                btnGun.setBorder(BorderFactory.createLineBorder(TemaYoneticisi.kartKenarlik()));
                btnGun.setToolTipText(gunUygun ? "Uygun saat var" : "Uygun saat yok");
                btnGun.setEnabled(!tarih.isBefore(bugun) && gunUygun);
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

        dialog.setSize(680, 480);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(TemaYoneticisi.arkaPlanUst());

        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(12, 12));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblBaslik = new JLabel(eskiRandevu != null ? "Randevu Yeniden Planlama"
                : aktifKullanici.getRol().equalsIgnoreCase("Hasta")
                ? "Kendi Adınıza Randevu Oluştur" : "Yeni Hasta Kayıt & Randevu Oluştur");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBaslik.setForeground(TemaYoneticisi.birincilMetin());

        JPanel formGrid = new JPanel(new GridLayout(5, 2, 10, 10));
        formGrid.setOpaque(false);

        MaskeliMetinKutusu txtTc = new MaskeliMetinKutusu(
                MaskeliMetinKutusu.MaskeTuru.TC_KIMLIK,
                "T.C. Kimlik No (11 hane)"
        );
        MetinKutusuTasarimi txtAdSoyad = new MetinKutusuTasarimi("Hasta Ad Soyad (Örn: Zehra Aydın)");
        MaskeliMetinKutusu txtYas = new MaskeliMetinKutusu(
                MaskeliMetinKutusu.MaskeTuru.SADECE_SAYI, "Yaş (Sayı, Örn: 28)");
        MaskeliMetinKutusu txtTelefon = new MaskeliMetinKutusu(
                MaskeliMetinKutusu.MaskeTuru.TELEFON,
                "Telefon (0555 555 55 55)"
        );
        MetinKutusuTasarimi txtAlerji = new MetinKutusuTasarimi("Alerji (Yok / Penisilin / Fıstık / Aspirin)");
        MetinKutusuTasarimi txtTarih = new MetinKutusuTasarimi("Randevu Tarihi Seç (Takvim için tıkla)");
        txtTarih.setCursor(new Cursor(Cursor.HAND_CURSOR));

        MetinKutusuTasarimi txtSikayet = new MetinKutusuTasarimi("Hastalık / Şikayet / Klinik Not");

        KoyuSecimKutusu cmbBrans = new KoyuSecimKutusu(new String[]{
                "Kardiyoloji", "Çocuk Sağlığı ve Hastalıkları",
                "İç Hastalıkları (Dahiliye)", "Ortopedi ve Travmatoloji"
        });
        KoyuSecimKutusu cmbDoktor = new KoyuSecimKutusu(new String[]{
                "Uzm. Dr. Kerem Kaya", "Uzm. Dr. Emre Yıldız",
                "Uzm. Dr. Bora Çelik", "Op. Dr. Deniz Aksoy"
        });
        txtTarih.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { takvimSeciciAc(dialog, txtTarih, cmbDoktor); }
        });
        cmbBrans.degisiklikEkle(() -> cmbDoktor.setSecenekler(doktorSecenekleri(cmbBrans.getSeciliDeger())));
        KoyuSecimKutusu cmbDurum = new KoyuSecimKutusu(new String[]{"Beklemede", "Onaylandı"});

        txtTc.temaUygula();
        txtTelefon.temaUygula();

        formGrid.add(txtTc);
        formGrid.add(txtAdSoyad);
        formGrid.add(txtYas);
        formGrid.add(txtTelefon);
        formGrid.add(txtAlerji);
        formGrid.add(cmbBrans);
        formGrid.add(cmbDoktor);
        formGrid.add(txtTarih);
        formGrid.add(txtSikayet);
        formGrid.add(cmbDurum);

        JLabel lblAciliyetTahmini = new JLabel("Yaş ve şikâyet girildikçe aciliyet tahmini gösterilir.");
        lblAciliyetTahmini.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAciliyetTahmini.setForeground(TemaYoneticisi.ikincilMetin());
        lblAciliyetTahmini.setToolTipText("Kritik: belirti veya yaş ≤3 / ≥75; Yüksek: 4–12 / 65–74; Orta: 13–17 / 50–64; aksi durumda Normal. Personel değerlendirmesi gerekir.");
        DocumentListener aciliyetDinleyicisi = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aciliyetOnizle(lblAciliyetTahmini, txtYas, txtSikayet); }
            @Override public void removeUpdate(DocumentEvent e) { aciliyetOnizle(lblAciliyetTahmini, txtYas, txtSikayet); }
            @Override public void changedUpdate(DocumentEvent e) { aciliyetOnizle(lblAciliyetTahmini, txtYas, txtSikayet); }
        };
        txtYas.getDocument().addDocumentListener(aciliyetDinleyicisi);
        txtSikayet.getDocument().addDocumentListener(aciliyetDinleyicisi);
        JPanel aciliyetBilgiPaneli = new JPanel(new BorderLayout(4, 4));
        aciliyetBilgiPaneli.setOpaque(false);
        JLabel lblKural = new JLabel("<html><div style='width:620px'>Sistem yaş ve şikâyet belirtilerine göre öncelik önerir. Kritik belirtiler: göğüs sıkışması, nefes darlığı, bayılma, felç veya yüksek ateş. Bu öneri klinik değerlendirmesinin yerine geçmez.</div></html>");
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
                txtYas.setText(String.valueOf(eskiRandevu.getHastaYas()));
                txtTelefon.setText(eskiRandevu.getTelefon());
            }
        }

        if (aktifKullanici instanceof Hasta) {
            Hasta hasta = (Hasta) aktifKullanici;
            txtTc.setText(hasta.getTcKimlik());
            txtAdSoyad.setText(hasta.getAdSoyad());
            txtYas.setText(String.valueOf(hasta.getYas()));
            txtTelefon.setText(hasta.getTelefon());
            txtAlerji.setText(hasta.getAlerjiBilgisi());
            txtTc.setEnabled(false);
            txtAdSoyad.setEnabled(false);
            txtYas.setEnabled(false);
            txtTelefon.setEnabled(false);
            txtAlerji.setEnabled(false);
            cmbDurum.setEnabled(false);
            cmbBrans.setEnabled(true);
            cmbDoktor.setEnabled(true);
        }

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        alt.setOpaque(false);

        ButonTasarimi btnIptal = new ButonTasarimi("Vazgeç", TemaYoneticisi.kritik());
        btnIptal.addActionListener(e -> dialog.dispose());

        ButonTasarimi btnKaydet = new ButonTasarimi("Kaydet ve Tabloyu Güncelle", TemaYoneticisi.basari());
        btnKaydet.addActionListener(e -> {
            try {
                int yasDegeri = Integer.parseInt(txtYas.getText().trim());
                Randevu yeniRandevu = randevuServisi.randevuEkle(
                        txtTc.getText(),
                        txtAdSoyad.getText(),
                        yasDegeri,
                        txtTelefon.getText(),
                        txtAlerji.getText(),
                        cmbBrans.getSeciliDeger(),
                        cmbDoktor.getSeciliDeger(),
                        txtTarih.getText(),
                        txtSikayet.getText(),
                        cmbDurum.getSeciliDeger()
                );
                IslemGecmisiServisi.kaydet(aktifKullanici.getAdSoyad(), aktifKullanici.getRol(),
                        "Randevu oluşturuldu", yeniRandevu.getRandevuNo());
                if (eskiRandevu != null) {
                    randevuServisi.durumGuncelle(eskiRandevu.getRandevuNo(), "İptal Edildi");
                    IslemGecmisiServisi.kaydet(aktifKullanici.getAdSoyad(), aktifKullanici.getRol(),
                            "Randevu yeni saate taşındı; eski randevu iptal edildi", eskiRandevu.getRandevuNo());
                }
                tabloyuYenile();
                dialog.dispose();
                AcilirBildirim.goster(
                        this,
                        "Hasta Kaydedildi",
                        "Yeni hasta kaydı ve randevusu oluşturularak tabloya eklendi.",
                        AcilirBildirim.Tur.BASARI
                );
            } catch (NumberFormatException ex) {
                IslemGecmisiServisi.kaydet(aktifKullanici.getAdSoyad(), aktifKullanici.getRol(),
                        "Randevu kaydı geçersiz yaş nedeniyle reddedildi", "-");
                AcilirBildirim.goster(this, "Hatalı Yaş", "Lütfen yaş alanına geçerli bir sayı giriniz.", AcilirBildirim.Tur.UYARI);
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
        switch (brans) {
            case "Çocuk Sağlığı ve Hastalıkları": return new String[]{"Uzm. Dr. Emre Yıldız"};
            case "İç Hastalıkları (Dahiliye)": return new String[]{"Uzm. Dr. Bora Çelik"};
            case "Ortopedi ve Travmatoloji": return new String[]{"Op. Dr. Deniz Aksoy"};
            default: return new String[]{"Uzm. Dr. Kerem Kaya"};
        }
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

    private void aciliyetOnizle(JLabel hedef, MetinKutusuTasarimi yasAlani, MetinKutusuTasarimi sikayetAlani) {
        String yasMetni = yasAlani.getText().trim();
        if (yasMetni.isEmpty()) {
            hedef.setText("Aciliyet tahmini için yaş ve şikâyeti girin.");
            hedef.setForeground(TemaYoneticisi.ikincilMetin());
            return;
        }
        try {
            int yas = Integer.parseInt(yasMetni);
            String seviye = randevuServisi.aciliyetHesapla(yas, sikayetAlani.getText());
            hedef.setText("Otomatik aciliyet tahmini: " + seviye);
            hedef.setForeground(aciliyetRengi(seviye));
        } catch (NumberFormatException ex) {
            hedef.setText("Yaşı sayı olarak girin.");
            hedef.setForeground(TemaYoneticisi.kritik());
        }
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
        if ("KRİTİK".equalsIgnoreCase(aciliyet)) return TemaYoneticisi.kritik();
        if ("YÜKSEK".equalsIgnoreCase(aciliyet)) return TemaYoneticisi.uyari();
        if ("ORTA".equalsIgnoreCase(aciliyet)) {
            return TemaYoneticisi.isKaranlikMod() ? new Color(250, 204, 21) : new Color(161, 98, 7);
        }
        return TemaYoneticisi.basari();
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
