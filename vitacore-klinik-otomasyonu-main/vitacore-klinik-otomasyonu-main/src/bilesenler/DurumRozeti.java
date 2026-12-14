package bilesenler;

import javax.swing.JLabel;
import Tasarimlar.TemaYoneticisi;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class DurumRozeti extends JLabel {
    private Color rozetRengi;

    public DurumRozeti(String metin, Color rozetRengi) {
        super(metin);
        this.rozetRengi = rozetRengi;
        setFont(new Font("Segoe UI", Font.BOLD, 11));
        setForeground(TemaYoneticisi.kontrastliMetin(rozetRengi));
        setOpaque(false);
        setBorder(new EmptyBorder(4, 10, 4, 10));
    }

    public void guncelle(String metin, Color yeniRenk) {
        setText(metin);
        this.rozetRengi = yeniRenk;
        setForeground(TemaYoneticisi.kontrastliMetin(yeniRenk));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(rozetRengi);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g2.dispose();
        super.paintComponent(g);
    }
}
