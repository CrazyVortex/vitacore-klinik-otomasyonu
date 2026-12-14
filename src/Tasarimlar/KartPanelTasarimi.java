package Tasarimlar;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

public class KartPanelTasarimi extends JPanel {
    private int kavis = 16;
    private Color ozelKenarlikRengi;
    private Color ozelArkaPlanRengi;

    public KartPanelTasarimi() {
        this(new java.awt.BorderLayout(10, 10));
    }

    public KartPanelTasarimi(LayoutManager layout) {
        super(layout);
        setOpaque(false);
        setBorder(new EmptyBorder(14, 16, 14, 16));
    }

    public void setKavis(int kavis) {
        this.kavis = kavis;
        repaint();
    }

    public void setOzelKenarlikRengi(Color renk) {
        this.ozelKenarlikRengi = renk;
        repaint();
    }

    public void setOzelArkaPlanRengi(Color renk) {
        this.ozelArkaPlanRengi = renk;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(ozelArkaPlanRengi != null ? ozelArkaPlanRengi : TemaYoneticisi.kartArkaPlan());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), kavis, kavis);

        g2.setColor(ozelKenarlikRengi != null ? ozelKenarlikRengi : TemaYoneticisi.kartKenarlik());
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, kavis, kavis);

        g2.dispose();
        super.paintComponent(g);
    }
}