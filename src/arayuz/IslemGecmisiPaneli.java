package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.TemaYoneticisi;
import model.IslemKaydi;
import servis.IslemGecmisiServisi;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;

public class IslemGecmisiPaneli extends JPanel {
    private final DefaultTableModel model;
    private final JTable tablo;
    private final JScrollPane kaydirma;
    private final JLabel baslik;
    private final JLabel durum;

    public IslemGecmisiPaneli() {
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);
        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(10, 10));

        JPanel ust = new JPanel(new BorderLayout(10, 0));
        ust.setOpaque(false);
        baslik = new JLabel("İşlem Geçmişi");
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        durum = new JLabel("Son 1.000 işlem, hasta tanı ve T.C. bilgileri kaydedilmeden listelenir.");
        durum.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JPanel metinler = new JPanel(new BorderLayout(0, 4));
        metinler.setOpaque(false);
        metinler.add(baslik, BorderLayout.NORTH);
        metinler.add(durum, BorderLayout.CENTER);
        ButonTasarimi yenile = new ButonTasarimi("Yenile", TemaYoneticisi.anaVurgu());
        yenile.addActionListener(e -> kayitlariYukle());
        ust.add(metinler, BorderLayout.CENTER);
        ust.add(yenile, BorderLayout.EAST);

        model = new DefaultTableModel(new String[]{"Tarih / Saat", "İşlem", "Kayıt No"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablo = new JTable(model);
        tablo.setRowHeight(36);
        tablo.setFillsViewportHeight(true);
        tablo.setShowGrid(false);
        tablo.setIntercellSpacing(new Dimension(0, 3));
        tablo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        for (int i = 0; i < tablo.getColumnCount(); i++) {
            tablo.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                @Override public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                        boolean selected, boolean focus, int row, int column) {
                    java.awt.Component c = super.getTableCellRendererComponent(table, value, selected, focus, row, column);
                    c.setBackground(selected ? TemaYoneticisi.anaVurgu()
                            : row % 2 == 0 ? TemaYoneticisi.kartArkaPlan() : TemaYoneticisi.kartIkincil());
                    c.setForeground(selected ? Color.WHITE : TemaYoneticisi.birincilMetin());
                    setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                    return c;
                }
            });
        }
        kaydirma = new JScrollPane(tablo);
        kaydirma.setBorder(null);
        kart.add(ust, BorderLayout.NORTH);
        kart.add(kaydirma, BorderLayout.CENTER);
        add(kart, BorderLayout.CENTER);
        temaUygula();
        kayitlariYukle();
    }

    public void kayitlariYukle() {
        model.setRowCount(0);
        List<IslemKaydi> kayitlar = IslemGecmisiServisi.tumKayitlariGetir();
        for (IslemKaydi kayit : kayitlar) {
            model.addRow(new Object[]{kayit.getZaman(), kayit.getIslem(), kayit.getKayitNo()});
        }
        durum.setText(kayitlar.size() + " kayıt gösteriliyor. Tanı, not, T.C. ve iletişim bilgileri günlüğe eklenmez.");
    }

    public void temaUygula() {
        baslik.setForeground(TemaYoneticisi.birincilMetin());
        durum.setForeground(TemaYoneticisi.ikincilMetin());
        tablo.setBackground(TemaYoneticisi.kartArkaPlan());
        tablo.setForeground(TemaYoneticisi.birincilMetin());
        kaydirma.getViewport().setBackground(TemaYoneticisi.kartArkaPlan());
        JTableHeader baslik = tablo.getTableHeader();
        baslik.setBackground(TemaYoneticisi.yanMenuArkaPlan());
        baslik.setForeground(TemaYoneticisi.birincilMetin());
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 12));
        repaint();
    }
}
