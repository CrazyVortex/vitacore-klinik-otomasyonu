package Tasarimlar;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ButonTasarimi extends JButton {
    private Color temelRenk;
    private boolean uzerinde = false;
    private int yaricap = 12;

    public ButonTasarimi(String metin, Color temelRenk) {
        super(metin);
        this.temelRenk = temelRenk;
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setForeground(TemaYoneticisi.kontrastliMetin(temelRenk));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(10, 18, 10, 18));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (isEnabled()) {
                    uzerinde = true;
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                uzerinde = false;
                repaint();
            }
        });
    }

    public void setTemelRenk(Color temelRenk) {
        this.temelRenk = temelRenk;
        setForeground(TemaYoneticisi.kontrastliMetin(temelRenk));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color cizimRengi;
        if (!isEnabled()) {
            cizimRengi = new Color(71, 85, 105);
        } else if (getModel().isPressed()) {
            cizimRengi = temelRenk.darker();
        } else if (uzerinde) {
            cizimRengi = temelRenk.brighter();
        } else {
            cizimRengi = temelRenk;
        }

        g2.setColor(cizimRengi);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), yaricap, yaricap);
        setForeground(TemaYoneticisi.kontrastliMetin(cizimRengi));
        g2.dispose();
        super.paintComponent(g);
    }
}