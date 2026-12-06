package arayuz;

import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.TemaYoneticisi;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

public class SikSorulanSorularPaneli extends JPanel {
    private final JLabel baslik = new JLabel("Sık Sorulan Sorular");
    private final JPanel soruListesi = new JPanel();

    public SikSorulanSorularPaneli() {
        setLayout(new BorderLayout(12, 12));
        setOpaque(false);

        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(10, 12));
        kart.setBorder(new EmptyBorder(20, 22, 20, 22));
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 20));
        baslik.setForeground(TemaYoneticisi.birincilMetin());

        soruListesi.setOpaque(false);
        soruListesi.setLayout(new BoxLayout(soruListesi, BoxLayout.Y_AXIS));
        String[][] sorular = {
                {"Randevumu nasıl alırım?", "Hasta & Randevu bölümüne gidip branş, doktor, tarih ve saati seçin. Hasta hesabında bilgileriniz otomatik doldurulur."},
                {"Randevumu nasıl iptal ederim?", "Randevu numaranızla İletişim bölümünden Randevu Koordinasyonu birimine mesaj gönderin."},
                {"Tahlil sonuçlarımı nerede görürüm?", "Ana Ekran bölümündeki Tahlil Panelini Aç düğmesine basın. Sonuçları doktorunuzla değerlendirin."},
                {"Klinik hangi saatlerde açık?", "Hafta içi 08:00–20:00, cumartesi 09:00–15:00. Acil triaj hattı 0 (216) 555 01 12."},
                {"Alerji veya ilaç bilgimi nasıl bildiririm?", "İletişim bölümündeki formu kullanarak Klinik Destek ekibine mesaj iletin."}
        };

        for (String[] soru : sorular) {
            KartPanelTasarimi soruKarti = new KartPanelTasarimi(new BorderLayout(8, 6));
            soruKarti.setBorder(new EmptyBorder(14, 16, 14, 16));
            JLabel soruBaslik = new JLabel(soru[0]);
            soruBaslik.setFont(new Font("Segoe UI", Font.BOLD, 15));
            soruBaslik.setForeground(TemaYoneticisi.anaVurgu());
            JLabel yanit = new JLabel("<html><div style='width:760px; line-height:1.45'>" + soru[1] + "</div></html>");
            yanit.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            yanit.setForeground(TemaYoneticisi.birincilMetin());
            soruKarti.add(soruBaslik, BorderLayout.NORTH);
            soruKarti.add(yanit, BorderLayout.CENTER);
            soruKarti.setAlignmentX(LEFT_ALIGNMENT);
            soruListesi.add(soruKarti);
            soruListesi.add(Box.createVerticalStrut(10));
        }

        JScrollPane kaydirma = new JScrollPane(soruListesi);
        kaydirma.setBorder(null);
        kaydirma.setOpaque(false);
        kaydirma.getViewport().setOpaque(false);
        kaydirma.getVerticalScrollBar().setUnitIncrement(18);
        kart.add(baslik, BorderLayout.NORTH);
        kart.add(kaydirma, BorderLayout.CENTER);
        add(kart, BorderLayout.CENTER);
        temaUygula();
    }

    public void temaUygula() {
        Color metin = TemaYoneticisi.birincilMetin();
        baslik.setForeground(metin);
        for (java.awt.Component component : soruListesi.getComponents()) {
            if (component instanceof KartPanelTasarimi) {
                KartPanelTasarimi soruKarti = (KartPanelTasarimi) component;
                for (java.awt.Component child : soruKarti.getComponents()) {
                    if (child instanceof JLabel && ((JLabel) child).getText().startsWith("<html>")) {
                        child.setForeground(metin);
                    } else if (child instanceof JLabel) {
                        child.setForeground(TemaYoneticisi.anaVurgu());
                    }
                }
                soruKarti.repaint();
            }
        }
        revalidate();
        repaint();
    }
}
