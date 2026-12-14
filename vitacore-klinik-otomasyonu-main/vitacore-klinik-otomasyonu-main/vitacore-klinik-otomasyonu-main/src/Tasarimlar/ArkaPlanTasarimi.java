package Tasarimlar;

import javax.swing.JPanel;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class ArkaPlanTasarimi extends JPanel {
    private final boolean dikey;

    public ArkaPlanTasarimi() {
        this(true);
    }

    public ArkaPlanTasarimi(boolean dikey) {
        this.dikey = dikey;
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();
        GradientPaint gp = dikey
                ? new GradientPaint(0, 0, TemaYoneticisi.arkaPlanUst(), 0, h, TemaYoneticisi.arkaPlanAlt())
                : new GradientPaint(0, 0, TemaYoneticisi.arkaPlanUst(), w, h, TemaYoneticisi.arkaPlanAlt());

        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);
        g2.dispose();
    }
}