package Tasarimlar;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

public class TabloTasarimi extends JTable {
    public TabloTasarimi() {
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setRowHeight(32);
        setShowVerticalLines(false);
        setIntercellSpacing(new Dimension(0, 4));
        temaUygula();
    }

    public void temaUygula() {
        setBackground(TemaYoneticisi.kartArkaPlan());
        setForeground(TemaYoneticisi.birincilMetin());
        setGridColor(TemaYoneticisi.pasifKenarlik());
        setSelectionBackground(TemaYoneticisi.anaVurgu());
        setSelectionForeground(TemaYoneticisi.kontrastliMetin(TemaYoneticisi.anaVurgu()));

        JTableHeader baslik = getTableHeader();
        if (baslik != null) {
            baslik.setPreferredSize(new Dimension(baslik.getWidth(), 40));
            baslik.setFont(new Font("Segoe UI", Font.BOLD, 13));
            baslik.setBackground(TemaYoneticisi.kartIkincil());
            baslik.setForeground(TemaYoneticisi.birincilMetin());
            baslik.setReorderingAllowed(false);
        }
        repaint();
    }
}