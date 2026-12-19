package Tasarimlar;

import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class MetinKutusuTasarimi extends JTextField {
    private String placeholder;
    private boolean odakli = false;

    public MetinKutusuTasarimi(String placeholder) {
        this.placeholder = placeholder;
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setOpaque(false);
        setBorder(new EmptyBorder(5, 12, 5, 12));

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                odakli = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                odakli = false;
                repaint();
            }
        });

        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                repaint();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                repaint();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                repaint();
            }
        });

        temaUygula();
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    public String getPlaceholder() {
        return placeholder;
    }

    public void temaUygula() {
        setBackground(TemaYoneticisi.inputArkaPlan());
        setForeground(TemaYoneticisi.birincilMetin());
        setCaretColor(TemaYoneticisi.birincilMetin());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(TemaYoneticisi.inputArkaPlan());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

        g2.setColor(odakli ? TemaYoneticisi.anaVurgu() : TemaYoneticisi.kartKenarlik());
        g2.setStroke(new java.awt.BasicStroke(odakli ? 2f : 1.2f));
        g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);

        super.paintComponent(g);

        // Kullanıcı gerçekten yazı yazmaya başladığında placeholder kaybolur; boşsa görünür kalır
        if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
            g2.setFont(getFont().deriveFont(Font.PLAIN));
            g2.setColor(TemaYoneticisi.placeholderRenk());
            int metinY = (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(placeholder, getInsets().left + 2, metinY);
        }

        g2.dispose();
    }
}