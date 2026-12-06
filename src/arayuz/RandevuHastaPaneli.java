package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import bilesenler.AcilirBildirim;
import bilesenler.DurumRozeti;
import model.Kullanici;
import model.Randevu;
import servis.KlinikServisi;
import servis.RandevuServisi;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;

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
    private JComboBox<String> cmbBransFiltre;
    private JComboBox<String> cmbAciliyetFiltre;
    private JComboBox<String> cmbSirala;
    private JCheckBox chkSadeceAlerji;

    private ButonTasarimi btnOnayla;
    private ButonTasarimi btnSil;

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

        JLabel lblBaslik = new JLabel("Hasta Kayıt & Randevu Yönetimi");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBaslik.setForeground(TemaYoneticisi.birincilMetin());

        DurumRozeti rozetOzet = new DurumRozeti("Maskeli & Renkli Alerji Tablosu", TemaYoneticisi.anaVurgu());
        solUst.add(lblBaslik);
        solUst.add(rozetOzet);

        ButonTasarimi btnHastaKayitAc = new ButonTasarimi("+ Hasta Kayıt & Randevu Oluştur", TemaYoneticisi.basari());
        btnHastaKayitAc.addActionListener(e -> hastaKayitPenceresiAc());

        ustOzetKart.add(solUst, BorderLayout.WEST);
        ustOzetKart.add(btnHastaKayitAc, BorderLayout.EAST);

        tabloKart = new KartPanelTasarimi(new BorderLayout(10, 10));

        JPanel filtrePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtrePanel.setOpaque(false);

        txtAra = new MetinKutusuTasarimi("Ad, T.C., doktor veya şikayet ara...");
        txtAra.setColumns(18);
        txtAra.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { tabloyuYenile(); }
            @Override public void removeUpdate(DocumentEvent e) { tabloyuYenile(); }
            @Override public void changedUpdate(DocumentEvent e) { tabloyuYenile(); }
        });

        cmbBransFiltre = new JComboBox<>(new String[]{
                "Tümü", "Kardiyoloji", "Çocuk Sağlığı ve Hastalıkları",
                "İç Hastalıkları (Dahiliye)", "Ortopedi ve Travmatoloji"
        });
        cmbBransFiltre.addActionListener(e -> tabloyuYenile());

        cmbAciliyetFiltre = new JComboBox<>(new String[]{"Tümü", "NORMAL", "ORTA", "YÜKSEK", "KRİTİK"});
        cmbAciliyetFiltre.addActionListener(e -> tabloyuYenile());

        cmbSirala = new JComboBox<>(new String[]{
                "Sırala: Varsayılan",
                "Sırala: Hasta Adı (A-Z)",
                "Sırala: Yaş Grubu",
                "Sırala: Alerji Durumu",
                "Sırala: Branş",
                "Sırala: Tarih"
        });
        cmbSirala.addActionListener(e -> siralamaUygula());

        chkSadeceAlerji = new JCheckBox("Sadece Alerjili Hastalar");
        chkSadeceAlerji.setOpaque(false);
        chkSadeceAlerji.addActionListener(e -> tabloyuYenile());

        filtrePanel.add(txtAra);
        filtrePanel.add(cmbBransFiltre);
        filtrePanel.add(cmbAciliyetFiltre);
        filtrePanel.add(cmbSirala);
        filtrePanel.add(chkSadeceAlerji);

        model = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablo = new JTable(model);
        tablo.setRowHeight(32);
        tablo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablo.setFillsViewportHeight(true);
        tablo.setShowGrid(false);
        tablo.setIntercellSpacing(new Dimension(0, 4));

        sorter = new TableRowSorter<>(model);
        tablo.setRowSorter(sorter);

        DefaultTableCellRenderer hucreBoyayici = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                int modelRow = table.convertRowIndexToModel(row);
                String alerji = String.valueOf(model.getValueAt(modelRow, 4));
                String aciliyet = String.valueOf(model.getValueAt(modelRow, 8));
                boolean alerjiVar = alerji != null && !alerji.equalsIgnoreCase("Yok") && !alerji.isBlank();

                if (isSelected) {
                    c.setBackground(TemaYoneticisi.anaVurgu());
                    c.setForeground(Color.WHITE);
                    return c;
                }

                if (column == 4 && alerjiVar) {
                    c.setBackground(TemaYoneticisi.isKaranlikMod() ? new Color(127, 29, 29) : new Color(254, 202, 202));
                    c.setForeground(TemaYoneticisi.isKaranlikMod() ? new Color(254, 226, 226) : new Color(127, 29, 29));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else if (column == 8) {
                    if ("KRİTİK".equalsIgnoreCase(aciliyet)) {
                        c.setBackground(TemaYoneticisi.kritik());
                        c.setForeground(Color.WHITE);
                    } else if ("YÜKSEK".equalsIgnoreCase(aciliyet) || "ORTA".equalsIgnoreCase(aciliyet)) {
                        c.setBackground(TemaYoneticisi.uyari());
                        c.setForeground(Color.WHITE);
                    } else {
                        c.setBackground(TemaYoneticisi.basari());
                        c.setForeground(Color.WHITE);
                    }
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    if (alerjiVar) {
                        c.setBackground(TemaYoneticisi.isKaranlikMod() ? new Color(69, 26, 33) : new Color(255, 241, 242));
                    } else {
                        c.setBackground(TemaYoneticisi.kartArkaPlan());
                    }
                    c.setForeground(TemaYoneticisi.birincilMetin());
                    setFont(getFont().deriveFont(Font.PLAIN));
                }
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

        btnSil = new ButonTasarimi("Randevu Sil", TemaYoneticisi.kritik());
        btnSil.addActionListener(e -> seciliRandevuSil());

        boolean yetkiliMi = aktifKullanici.getRol().equalsIgnoreCase("Doktor")
                || aktifKullanici.getRol().equalsIgnoreCase("Hemşire")
                || aktifKullanici.getRol().equalsIgnoreCase("Yönetici");
        btnOnayla.setEnabled(yetkiliMi);
        btnSil.setEnabled(yetkiliMi);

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

    private void hastaKayitPenceresiAc() {
        Window pencere = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = (pencere instanceof JFrame)
                ? new JDialog((JFrame) pencere, "Hasta Kayıt & Randevu Formu", true)
                : new JDialog();

        dialog.setSize(680, 480);
        dialog.setLocationRelativeTo(this);

        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(12, 12));
        kart.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblBaslik = new JLabel("Yeni Hasta Kayıt & Randevu Oluştur");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBaslik.setForeground(TemaYoneticisi.birincilMetin());

        JPanel formGrid = new JPanel(new GridLayout(5, 2, 10, 10));
        formGrid.setOpaque(false);

        MetinKutusuTasarimi txtTc = new MetinKutusuTasarimi("T.C. Kimlik No (11 hane)");
        MetinKutusuTasarimi txtAdSoyad = new MetinKutusuTasarimi("Hasta Ad Soyad (Örn: Zehra Aydın)");
        MetinKutusuTasarimi txtYas = new MetinKutusuTasarimi("Yaş (Sayı, Örn: 28)");
        MetinKutusuTasarimi txtTelefon = new MetinKutusuTasarimi("Telefon (05XX XXX XX XX)");
        MetinKutusuTasarimi txtAlerji = new MetinKutusuTasarimi("Alerji (Yok / Penisilin / Fıstık / Aspirin)");
        MetinKutusuTasarimi txtTarih = new MetinKutusuTasarimi("Randevu Tarihi (Örn: 06.12.2026 14:30)");
        MetinKutusuTasarimi txtSikayet = new MetinKutusuTasarimi("Hastalık / Şikayet / Klinik Not");

        JComboBox<String> cmbBrans = new JComboBox<>(new String[]{
                "Kardiyoloji", "Çocuk Sağlığı ve Hastalıkları",
                "İç Hastalıkları (Dahiliye)", "Ortopedi ve Travmatoloji"
        });
        JComboBox<String> cmbDoktor = new JComboBox<>(new String[]{
                "Uzm. Dr. Kerem Kaya", "Uzm. Dr. Emre Yıldız",
                "Uzm. Dr. Bora Çelik", "Op. Dr. Deniz Aksoy"
        });
        JComboBox<String> cmbDurum = new JComboBox<>(new String[]{"Beklemede", "Onaylandı"});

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

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        alt.setOpaque(false);

        ButonTasarimi btnIptal = new ButonTasarimi("Vazgeç", TemaYoneticisi.kritik());
        btnIptal.addActionListener(e -> dialog.dispose());

        ButonTasarimi btnKaydet = new ButonTasarimi("Kaydet ve Tabloyu Güncelle", TemaYoneticisi.basari());
        btnKaydet.addActionListener(e -> {
            try {
                int yasDegeri = Integer.parseInt(txtYas.getText().trim());
                randevuServisi.randevuEkle(
                        txtTc.getText(),
                        txtAdSoyad.getText(),
                        yasDegeri,
                        txtTelefon.getText(),
                        txtAlerji.getText(),
                        (String) cmbBrans.getSelectedItem(),
                        (String) cmbDoktor.getSelectedItem(),
                        txtTarih.getText(),
                        txtSikayet.getText(),
                        (String) cmbDurum.getSelectedItem()
                );
                tabloyuYenile();
                dialog.dispose();
                AcilirBildirim.goster(
                        this,
                        "Hasta Kaydedildi",
                        "Yeni hasta kaydı ve randevusu oluşturularak tabloya eklendi.",
                        AcilirBildirim.Tur.BASARI
                );
            } catch (NumberFormatException ex) {
                AcilirBildirim.goster(this, "Hatalı Yaş", "Lütfen yaş alanına geçerli bir sayı giriniz.", AcilirBildirim.Tur.UYARI);
            } catch (IllegalArgumentException ex) {
                AcilirBildirim.goster(this, "Eksik / Hatalı Bilgi", ex.getMessage(), AcilirBildirim.Tur.UYARI);
            }
        });

        alt.add(btnIptal);
        alt.add(btnKaydet);

        kart.add(lblBaslik, BorderLayout.NORTH);
        kart.add(formGrid, BorderLayout.CENTER);
        kart.add(alt, BorderLayout.SOUTH);

        dialog.setContentPane(kart);
        dialog.setVisible(true);
    }

    private void siralamaUygula() {
        if (sorter == null) return;
        int idx = cmbSirala.getSelectedIndex();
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
                (String) cmbBransFiltre.getSelectedItem(),
                (String) cmbAciliyetFiltre.getSelectedItem(),
                chkSadeceAlerji.isSelected()
        );
        for (Randevu r : liste) {
            model.addRow(new Object[]{
                    r.getRandevuNo(),
                    RandevuServisi.tcMaskele(r.getTcKimlik()),
                    RandevuServisi.adSoyadMaskele(r.getHastaAdSoyad()),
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

    private void seciliRandevuOnayla() {
        int secili = tablo.getSelectedRow();
        if (secili < 0) {
            AcilirBildirim.goster(this, "Seçim Yapılmadı", "Lütfen tablodan bir randevu seçiniz.", AcilirBildirim.Tur.UYARI);
            return;
        }
        int modelRow = tablo.convertRowIndexToModel(secili);
        String no = String.valueOf(model.getValueAt(modelRow, 0));
        randevuServisi.durumGuncelle(no, "Onaylandı");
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
        randevuServisi.randevuSil(no);
        tabloyuYenile();
    }

    public void temaUygula() {
        txtAra.temaUygula();
        chkSadeceAlerji.setForeground(TemaYoneticisi.birincilMetin());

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
        }

        tabloyuYenile();
        repaint();
    }
}