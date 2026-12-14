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
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.List;

public final class RaporPaneli extends JPanel {
    private final RandevuServisi randevuServisi;
    private final MetinKutusuTasarimi baslangic;
    private final MetinKutusuTasarimi bitis;
    private final JLabel lblOzet = new JLabel();
    private final JLabel lblTarihEtiket = new JLabel("Tarih aralığı:");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Randevu No", "Tarih / Saat", "Branş", "Doktor", "Öncelik", "Durum"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private List<Randevu> gorunen = List.of();
    private final TabloTasarimi tablo = new TabloTasarimi();
    private final KartPanelTasarimi ozetKart = new KartPanelTasarimi(new BorderLayout());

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
        JPanel filtre = new JPanel(new java.awt.GridLayout(2, 1, 0, 4));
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
        tarihSatiri.add(lblTarihEtiket); tarihSatiri.add(baslangic); tarihSatiri.add(bitis); tarihSatiri.add(btnUygula);
        disaAktarSatiri.add(btnCsv); disaAktarSatiri.add(btnYedek);
        filtre.add(tarihSatiri); filtre.add(disaAktarSatiri);
        JPanel ustIcerik = new JPanel(new BorderLayout(6, 8));
        ustIcerik.setOpaque(false);
        ustIcerik.add(baslik, BorderLayout.NORTH); ustIcerik.add(filtre, BorderLayout.CENTER);
        ozetKart.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        lblOzet.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblOzet.setForeground(TemaYoneticisi.birincilMetin());
        ozetKart.add(lblOzet, BorderLayout.CENTER);
        JPanel baslikBolumu = new JPanel(new BorderLayout(8, 8));
        baslikBolumu.setOpaque(false);
        baslikBolumu.add(ustIcerik, BorderLayout.NORTH); baslikBolumu.add(ozetKart, BorderLayout.CENTER);
        tablo.setModel(model);
        tablo.setRowHeight(32);
        tablo.setFillsViewportHeight(true);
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
        lblTarihEtiket.setForeground(metin);
        tablo.temaUygula();
        repaint();
    }

    private void yukle() {
        try {
            DateTimeFormatter tarihFormati = DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);
            LocalDate bas = LocalDate.parse(baslangic.getText().trim(), tarihFormati);
            LocalDate son = LocalDate.parse(bitis.getText().trim(), tarihFormati);
            gorunen = RaporServisi.tarihAraliginda(randevuServisi.getTumRandevular(), bas, son);
            RaporServisi.Ozet o = RaporServisi.ozet(gorunen);
            StringBuilder yogunluk = new StringBuilder();
            o.doktorYogunlugu.forEach((doktor, sayi) -> {
                if (yogunluk.length() > 0) yogunluk.append(" • ");
                yogunluk.append(doktor).append(": ").append(sayi);
            });
            lblOzet.setText("<html>Toplam: " + o.toplam + "     Kritik: " + o.kritik + "     Yüksek: " + o.yuksek
                    + "     Orta: " + o.orta + "     Normal: " + o.normal + "     Tamamlandı: " + o.tamamlandi
                    + "     Beklemede: " + o.beklemede + "     İptal: " + o.iptal
                    + "<br>Doktor yoğunluğu: " + yogunluk + "</html>");
            model.setRowCount(0);
            for (Randevu r : gorunen) model.addRow(new Object[]{r.getRandevuNo(), r.getTarihSaat(),
                    r.getBrans(), r.getDoktorAdi(), r.getAciliyetSeviyesi(), r.getDurum()});
        } catch (RuntimeException ex) {
            AcilirBildirim.goster(this, "Rapor Tarihi Geçersiz", "Tarihleri gg.aa.yyyy biçiminde ve doğru sırada girin.", AcilirBildirim.Tur.UYARI);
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
