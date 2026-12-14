package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import Tasarimlar.TabloTasarimi;
import bilesenler.AcilirBildirim;
import model.Randevu;
import servis.RandevuServisi;
import servis.RaporServisi;
import servis.VeriDeposu;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class RaporPaneli extends JPanel {
    private static final DateTimeFormatter TARIH_SAAT_FORMATI =
            DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private final RandevuServisi randevuServisi;
    private final MetinKutusuTasarimi baslangic;
    private final MetinKutusuTasarimi bitis;
    private final JComboBox<String> cmbBrans = new JComboBox<>(new String[]{"Tüm Branşlar"});
    private final JLabel lblOzet = new JLabel();
    private final JLabel lblDoktorYogunlugu = new JLabel();
    private final JLabel lblTarihEtiket = new JLabel("Tarih aralığı:");
    private final JLabel lblBransEtiket = new JLabel("Branş:");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Randevu No", "Tarih / Saat", "Hasta", "Branş", "Doktor",
                    "Tanı", "Muayene Bulguları", "Tedavi Planı", "Muayene Tarihi"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private List<Randevu> tarihAraligindaki = List.of();
    private List<Randevu> gorunen = List.of();
    private final TabloTasarimi tablo = new TabloTasarimi();
    private final KartPanelTasarimi ozetKart = new KartPanelTasarimi(new BorderLayout());
    private boolean filtreSecenekleriGuncelleniyor;

    public RaporPaneli(RandevuServisi randevuServisi) {
        this.randevuServisi = randevuServisi;
        setLayout(new BorderLayout(10, 10));
        setOpaque(false);
        JPanel ust = new JPanel(new BorderLayout(8, 8));
        ust.setOpaque(false);
        JLabel baslik = new JLabel("Randevu ve Klinik Özeti");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        baslik.setForeground(TemaYoneticisi.birincilMetin());
        JPanel tarihSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        tarihSatiri.setOpaque(false);
        JPanel disaAktarSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        disaAktarSatiri.setOpaque(false);
        JPanel detayFiltreSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        detayFiltreSatiri.setOpaque(false);
        JPanel filtre = new JPanel(new java.awt.GridLayout(3, 1, 0, 4));
        filtre.setOpaque(false);
        baslangic = new MetinKutusuTasarimi("Başlangıç (gg.aa.yyyy)");
        bitis = new MetinKutusuTasarimi("Bitiş (gg.aa.yyyy)");
        LocalDate bugun = LocalDate.now();
        baslangic.setText(bugun.withDayOfMonth(1).format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        bitis.setText(bugun.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        baslangic.setColumns(10); bitis.setColumns(10);
        baslangic.temaUygula(); bitis.temaUygula();
        ButonTasarimi btnUygula = new ButonTasarimi("Raporu Güncelle", TemaYoneticisi.anaVurgu());
        ButonTasarimi btnCsv = new ButonTasarimi("CSV Dışa Aktar", TemaYoneticisi.basari());
        ButonTasarimi btnYedek = new ButonTasarimi("Veri Yedeği Al", TemaYoneticisi.morVurgu());
        btnUygula.addActionListener(e -> yukle());
        btnCsv.addActionListener(e -> csvKaydet());
        btnYedek.addActionListener(e -> yedekAl());
        cmbBrans.setPreferredSize(new java.awt.Dimension(220, 30));
        cmbBrans.addActionListener(e -> filtreleriUygula());
        tarihSatiri.add(lblTarihEtiket); tarihSatiri.add(baslangic); tarihSatiri.add(bitis); tarihSatiri.add(btnUygula);
        detayFiltreSatiri.add(lblBransEtiket); detayFiltreSatiri.add(cmbBrans);
        disaAktarSatiri.add(btnCsv); disaAktarSatiri.add(btnYedek);
        filtre.add(tarihSatiri); filtre.add(detayFiltreSatiri); filtre.add(disaAktarSatiri);
        JPanel ustIcerik = new JPanel(new BorderLayout(6, 8));
        ustIcerik.setOpaque(false);
        ustIcerik.add(baslik, BorderLayout.NORTH); ustIcerik.add(filtre, BorderLayout.CENTER);
        ozetKart.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        lblOzet.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblOzet.setForeground(TemaYoneticisi.birincilMetin());
        lblDoktorYogunlugu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDoktorYogunlugu.setForeground(TemaYoneticisi.ikincilMetin());
        ozetKart.add(lblOzet, BorderLayout.CENTER);
        ozetKart.add(lblDoktorYogunlugu, BorderLayout.SOUTH);
        JPanel baslikBolumu = new JPanel(new BorderLayout(8, 8));
        baslikBolumu.setOpaque(false);
        baslikBolumu.add(ustIcerik, BorderLayout.NORTH); baslikBolumu.add(ozetKart, BorderLayout.CENTER);
        tablo.setModel(model);
        tablo.setFillsViewportHeight(true);
        tablo.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tablo.setShowHorizontalLines(true);
        tablo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablo.setDefaultRenderer(Object.class, new SarilabilirHucreBoyayici());
        int[] sutunGenislikleri = {100, 145, 160, 210, 175, 210, 260, 240, 150};
        for (int i = 0; i < sutunGenislikleri.length; i++) {
            tablo.getColumnModel().getColumn(i).setPreferredWidth(sutunGenislikleri[i]);
        }
        TableRowSorter<DefaultTableModel> siralayici = new TableRowSorter<>(model);
        siralayici.setComparator(1, this::tarihSaatKarsilastir);
        tablo.setRowSorter(siralayici);
        JScrollPane scroll = new JScrollPane(tablo);
        add(baslikBolumu, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        temaUygula();
        yukle();
    }

    public void temaUygula() {
        Color metin = TemaYoneticisi.birincilMetin();
        baslangic.temaUygula(); bitis.temaUygula();
        lblOzet.setForeground(metin);
        lblDoktorYogunlugu.setForeground(TemaYoneticisi.ikincilMetin());
        lblTarihEtiket.setForeground(metin);
        lblBransEtiket.setForeground(metin);
        cmbBrans.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbBrans.setForeground(metin);
        tablo.temaUygula();
        repaint();
    }

    private void yukle() {
        try {
            DateTimeFormatter tarihFormati = DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);
            LocalDate bas = LocalDate.parse(baslangic.getText().trim(), tarihFormati);
            LocalDate son = LocalDate.parse(bitis.getText().trim(), tarihFormati);
            tarihAraligindaki = RaporServisi.tarihAraliginda(randevuServisi.getTumRandevular(), bas, son);
            bransSecenekleriniGuncelle();
            filtreleriUygula();
        } catch (DateTimeParseException ex) {
            AcilirBildirim.goster(this, "Rapor Tarihi Geçersiz",
                    "Tarihleri gg.aa.yyyy biçiminde, geçerli ve başlangıç tarihi bitişten önce olacak şekilde girin.",
                    AcilirBildirim.Tur.UYARI);
        } catch (IllegalArgumentException ex) {
            AcilirBildirim.goster(this, "Rapor Tarihi Geçersiz", ex.getMessage(), AcilirBildirim.Tur.UYARI);
        }
    }

    private void bransSecenekleriniGuncelle() {
        String seciliBrans = (String) cmbBrans.getSelectedItem();
        java.util.TreeSet<String> branslar = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Randevu randevu : tarihAraligindaki) {
            if (randevu.getBrans() != null && !randevu.getBrans().isBlank()) branslar.add(randevu.getBrans());
        }
        filtreSecenekleriGuncelleniyor = true;
        try {
            cmbBrans.removeAllItems();
            cmbBrans.addItem("Tüm Branşlar");
            for (String brans : branslar) cmbBrans.addItem(brans);
            if (seciliBrans != null && branslar.contains(seciliBrans)) cmbBrans.setSelectedItem(seciliBrans);
            else cmbBrans.setSelectedItem("Tüm Branşlar");
        } finally {
            filtreSecenekleriGuncelleniyor = false;
        }
    }

    private void filtreleriUygula() {
        if (filtreSecenekleriGuncelleniyor || tarihAraligindaki.isEmpty() && cmbBrans.getItemCount() == 0) return;
        gorunen = RaporServisi.filtrele(tarihAraligindaki,
                (String) cmbBrans.getSelectedItem(), "Tüm Durumlar");
        ozetVeTabloyuGuncelle();
    }

    private void ozetVeTabloyuGuncelle() {
            RaporServisi.Ozet o = RaporServisi.ozet(gorunen);
            Color birincil = TemaYoneticisi.birincilMetin();
            String renk = "#" + String.format("%06X", birincil.getRGB() & 0xFFFFFF);
            lblOzet.setText("<html><body style='color:" + renk + ";font-family:Segoe UI'>"
                    + "Toplam: <b>" + o.toplam + "</b>"
                    + "&nbsp;&nbsp; Kritik: <b>" + o.kritik + "</b>"
                    + "&nbsp;&nbsp; Yüksek: <b>" + o.yuksek + "</b>"
                    + "&nbsp;&nbsp; Orta: <b>" + o.orta + "</b>"
                    + "&nbsp;&nbsp; Normal: <b>" + o.normal + "</b>"
                    + "&nbsp;&nbsp; Tamamlandı: <b>" + o.tamamlandi + "</b>"
                    + "&nbsp;&nbsp; Beklemede: <b>" + o.beklemede + "</b>"
                    + "&nbsp;&nbsp; İptal: <b>" + o.iptal + "</b>"
                    + "</body></html>");

            ArrayList<Map.Entry<String, Integer>> yogunluklar = new ArrayList<>(o.doktorYogunlugu.entrySet());
            yogunluklar.sort(Comparator.<Map.Entry<String, Integer>>comparingInt(Map.Entry::getValue).reversed()
                    .thenComparing(entry -> entry.getKey()));
            StringBuilder yogunluk = new StringBuilder();
            yogunluk.append("<html><body style='color:").append(renk)
                    .append(";font-family:Segoe UI'><b>Doktor yoğunluğu</b><br>");
            if (yogunluklar.isEmpty()) {
                yogunluk.append("Seçili filtrelerde randevu bulunmuyor.");
            } else {
                yogunluk.append("<table cellpadding='3' cellspacing='4'>");
                int sutun = 0;
                for (Map.Entry<String, Integer> entry : yogunluklar) {
                    if (sutun == 0) yogunluk.append("<tr>");
                    yogunluk.append("<td style='border:1px solid ")
                            .append(TemaYoneticisi.isKaranlikMod() ? "#385682" : "#9CB6D6")
                            .append(";padding:5px 10px'>")
                            .append(htmlMetni(entry.getKey())).append(": <b>").append(entry.getValue()).append("</b></td>");
                    sutun++;
                    if (sutun == 3) {
                        yogunluk.append("</tr>");
                        sutun = 0;
                    }
                }
                if (sutun > 0) yogunluk.append("</tr>");
                yogunluk.append("</table>");
            }
            yogunluk.append("</body></html>");
            lblDoktorYogunlugu.setText(yogunluk.toString());
            model.setRowCount(0);
            for (Randevu r : gorunen) model.addRow(new Object[]{r.getRandevuNo(), r.getTarihSaat(),
                    r.getHastaAdSoyad(), r.getBrans(), r.getDoktorAdi(), r.getTani(), r.getMuayeneNotu(),
                    r.getTedaviPlani(), r.getMuayeneTarihi()});
            for (int satir = 0; satir < tablo.getRowCount(); satir++) {
                int yukseklik = 34;
                for (int sutun = 0; sutun < tablo.getColumnCount(); sutun++) {
                    Component hucre = tablo.prepareRenderer(tablo.getCellRenderer(satir, sutun), satir, sutun);
                    yukseklik = Math.max(yukseklik, hucre.getPreferredSize().height + 8);
                }
                tablo.setRowHeight(satir, yukseklik);
            }
    }

    private int tarihSaatKarsilastir(Object sol, Object sag) {
        try {
            return LocalDateTime.parse(String.valueOf(sol), TARIH_SAAT_FORMATI)
                    .compareTo(LocalDateTime.parse(String.valueOf(sag), TARIH_SAAT_FORMATI));
        } catch (DateTimeParseException ex) {
            return String.valueOf(sol).compareToIgnoreCase(String.valueOf(sag));
        }
    }

    private String htmlMetni(String metin) {
        return metin == null ? "" : metin.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static final class SarilabilirHucreBoyayici extends JTextArea implements TableCellRenderer {
        private SarilabilirHucreBoyayici() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean hasFocus, int row, int column) {
            setText(value == null ? "" : value.toString());
            setFont(table.getFont());
            setForeground(selected ? table.getSelectionForeground() : table.getForeground());
            setBackground(selected ? table.getSelectionBackground() : table.getBackground());
            setSize(Math.max(1, table.getColumnModel().getColumn(column).getWidth() - 12), Short.MAX_VALUE);
            return this;
        }
    }

    private void csvKaydet() {
        JFileChooser secici = new JFileChooser();
        secici.setSelectedFile(new java.io.File("vitacore-rapor.csv"));
        if (secici.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Files.writeString(secici.getSelectedFile().toPath(), RaporServisi.csvSatirlari(gorunen), StandardCharsets.UTF_8);
            AcilirBildirim.goster(this, "Rapor Kaydedildi", "CSV raporu dışa aktarıldı.", AcilirBildirim.Tur.BASARI);
        } catch (Exception ex) {
            AcilirBildirim.goster(this, "Dışa Aktarım Başarısız", ex.getMessage(), AcilirBildirim.Tur.HATA);
        }
    }

    private void yedekAl() {
        JFileChooser secici = new JFileChooser();
        secici.setSelectedFile(new java.io.File("vitacore-yedek.db"));
        if (secici.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            VeriDeposu.disariyaYedekle(secici.getSelectedFile().toPath());
            AcilirBildirim.goster(this, "Yedek Alındı", "Veri dosyası seçtiğiniz konuma kopyalandı.", AcilirBildirim.Tur.BASARI);
        } catch (Exception ex) {
            AcilirBildirim.goster(this, "Yedek Alınamadı", ex.getMessage(), AcilirBildirim.Tur.HATA);
        }
    }
}
