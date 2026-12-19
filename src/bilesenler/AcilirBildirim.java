package bilesenler;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.TemaYoneticisi;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;

public class AcilirBildirim {

    public enum Tur {
        BASARI, UYARI, HATA, BILGI
    }

    public static void goster(Component ebeveyn, String baslik, String mesaj, Tur tur) {
        goster(ebeveyn, baslik, mesaj, renkGetir(tur));
    }

    public static void goster(Component ebeveyn, String baslik, String mesaj, Color vurgu) {
        Window pencere = SwingUtilities.getWindowAncestor(ebeveyn);
        JDialog dialog = (pencere instanceof JFrame)
                ? new JDialog((JFrame) pencere, true)
                : new JDialog();

        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(12, 12));
        kart.setOzelKenarlikRengi(vurgu);
        kart.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBaslik.setForeground(vurgu);

        JLabel lblMesaj = new JLabel("<html><body style='width:310px'>" + mesaj + "</body></html>");
        lblMesaj.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMesaj.setForeground(TemaYoneticisi.birincilMetin());

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        altPanel.setOpaque(false);
        ButonTasarimi btnTamam = new ButonTasarimi("Tamam", vurgu);
        btnTamam.addActionListener(e -> dialog.dispose());
        altPanel.add(btnTamam);

        kart.add(lblBaslik, BorderLayout.NORTH);
        kart.add(lblMesaj, BorderLayout.CENTER);
        kart.add(altPanel, BorderLayout.SOUTH);

        dialog.setContentPane(kart);
        dialog.pack();
        dialog.setLocationRelativeTo(ebeveyn);

        // 4 saniye sonra otomatik kapanma desteği (isteğe bağlı tıklamayla da kapanır)
        Timer zamanlayici = new Timer(4500, e -> {
            if (dialog.isDisplayable()) {
                dialog.dispose();
            }
        });
        zamanlayici.setRepeats(false);
        zamanlayici.start();

        dialog.setVisible(true);
    }

    private static Color renkGetir(Tur tur) {
        switch (tur) {
            case BASARI:
                return TemaYoneticisi.basari();
            case UYARI:
                return TemaYoneticisi.uyari();
            case HATA:
                return TemaYoneticisi.kritik();
            default:
                return TemaYoneticisi.anaVurgu();
        }
    }
}
