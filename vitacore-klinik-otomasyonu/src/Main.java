import arayuz.GirisEkrani;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import servis.VeriDeposu;

public class Main {
    public static void main(String[] args) {
        try {
            VeriDeposu.veriGetir();
        } catch (RuntimeException ex) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null, ex.getMessage(),
                    "VitaCore Veri Kurtarma", JOptionPane.ERROR_MESSAGE));
            return;
        }
        SwingUtilities.invokeLater(() -> {
            if (VeriDeposu.yedektenGeriYuklendi()) {
                JOptionPane.showMessageDialog(null, "Veritabanı yedek kopyadan geri yüklendi.",
                        "VitaCore Veri Kurtarma", JOptionPane.INFORMATION_MESSAGE);
            }
            GirisEkrani girisEkrani = new GirisEkrani();
            girisEkrani.setVisible(true);
        });
    }
}
