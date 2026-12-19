package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import model.Doktor;
import servis.AkilliAsistanServisi;
import servis.KlinikServisi;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

/** Yerel çalışan VitaCore sohbet ve poliklinik yönlendirme ekranı. */
public class AkilliAsistanPaneli extends JPanel {
    private final AkilliAsistanServisi asistanServisi;
    private final Runnable randevuAc;
    private final Runnable doktorlariAc;
    private final JPanel mesajListesi = new JPanel();
    private final JScrollPane sohbetKaydirma;
    private final JLabel baslik = new JLabel("VitaCore Akıllı Sağlık Asistanı");
    private final JLabel altBaslik = new JLabel("Şikâyetinizi yazın; uygun poliklinik ve bölüm bilgisi için size adım adım yardımcı olayım.");
    private final JLabel rozet = new JLabel("İNTERNETSİZ  •  YEREL ÇALIŞMA");
    private final JLabel dipnot = new JLabel("Bilgilendirme amaçlıdır; tanı koymaz ve tedavi önermez. Acil belirtilerde 112'yi arayın.");
    private final MetinKutusuTasarimi mesajKutusu = new MetinKutusuTasarimi("Şikâyetinizi buraya yazın...");
    private final ButonTasarimi gonderButonu = new ButonTasarimi("Gönder", TemaYoneticisi.asistanVurgu());
    private final ButonTasarimi randevuButonu = new ButonTasarimi("Randevu Al", TemaYoneticisi.basari());
    private final ButonTasarimi doktorButonu = new ButonTasarimi("Doktorları Gör", TemaYoneticisi.asistanVurgu());
    private final JButton temizleButonu = new JButton("Sohbeti Temizle");
    private final List<MesajBalonu> balonlar = new ArrayList<>();
    private String sonBrans;

    public AkilliAsistanPaneli(KlinikServisi klinikServisi, Runnable randevuAc, Runnable doktorlariAc) {
        this.asistanServisi = new AkilliAsistanServisi(klinikServisi);
        this.randevuAc = randevuAc;
        this.doktorlariAc = doktorlariAc;

        setLayout(new BorderLayout(12, 12));
        setOpaque(false);

        KartPanelTasarimi ustKart = new KartPanelTasarimi(new BorderLayout(12, 6));
        ustKart.setBorder(new EmptyBorder(17, 20, 15, 20));
        JPanel basliklar = new JPanel();
        basliklar.setOpaque(false);
        basliklar.setLayout(new BoxLayout(basliklar, BoxLayout.Y_AXIS));
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 21));
        altBaslik.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        rozet.setFont(new Font("Segoe UI", Font.BOLD, 10));
        rozet.setHorizontalAlignment(SwingConstants.CENTER);
        rozet.setOpaque(true);
        rozet.setBorder(new EmptyBorder(8, 12, 8, 12));
        basliklar.add(baslik);
        basliklar.add(Box.createVerticalStrut(5));
        basliklar.add(altBaslik);
        JPanel rozetAlani = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rozetAlani.setOpaque(false);
        rozetAlani.add(rozet);
        ustKart.add(basliklar, BorderLayout.CENTER);
        ustKart.add(rozetAlani, BorderLayout.EAST);

        mesajListesi.setLayout(new BoxLayout(mesajListesi, BoxLayout.Y_AXIS));
        mesajListesi.setOpaque(false);
        mesajListesi.setBorder(new EmptyBorder(12, 12, 12, 12));
        sohbetKaydirma = new JScrollPane(mesajListesi);
        sohbetKaydirma.setBorder(null);
        sohbetKaydirma.setOpaque(false);
        sohbetKaydirma.getViewport().setOpaque(false);
        sohbetKaydirma.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sohbetKaydirma.getVerticalScrollBar().setUnitIncrement(18);

        KartPanelTasarimi sohbetKart = new KartPanelTasarimi(new BorderLayout());
        sohbetKart.setBorder(new EmptyBorder(3, 3, 3, 3));
        sohbetKart.add(sohbetKaydirma, BorderLayout.CENTER);

        KartPanelTasarimi altKart = new KartPanelTasarimi(new BorderLayout(8, 10));
        altKart.setBorder(new EmptyBorder(12, 14, 12, 14));
        JPanel girisSatiri = new JPanel(new BorderLayout(9, 0));
        girisSatiri.setOpaque(false);
        mesajKutusu.setPreferredSize(new Dimension(300, 42));
        mesajKutusu.addActionListener(this::mesajGonder);
        gonderButonu.setPreferredSize(new Dimension(112, 42));
        gonderButonu.addActionListener(this::mesajGonder);
        girisSatiri.add(mesajKutusu, BorderLayout.CENTER);
        girisSatiri.add(gonderButonu, BorderLayout.EAST);

        JPanel hazirSorular = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        hazirSorular.setOpaque(false);
        hazirSorular.add(hazirSoruButonu("Baş dönmesi", "Son birkaç gündür başım dönüyor."));
        hazirSorular.add(hazirSoruButonu("Mide bulantısı", "Midem bulanıyor."));
        hazirSorular.add(hazirSoruButonu("Kardiyoloji bilgisi", "Kardiyoloji hangi hastalıklara bakar?"));

        JPanel aksiyonSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksiyonSatiri.setOpaque(false);
        randevuButonu.addActionListener(e -> { if (this.randevuAc != null) this.randevuAc.run(); });
        doktorButonu.addActionListener(e -> { if (this.doktorlariAc != null) this.doktorlariAc.run(); });
        randevuButonu.setVisible(false);
        doktorButonu.setVisible(false);
        temizleButonu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        temizleButonu.setFocusPainted(false);
        temizleButonu.setContentAreaFilled(false);
        temizleButonu.setBorder(new EmptyBorder(8, 10, 8, 10));
        temizleButonu.addActionListener(e -> sohbetiTemizle());
        aksiyonSatiri.add(randevuButonu);
        aksiyonSatiri.add(doktorButonu);
        aksiyonSatiri.add(temizleButonu);

        JPanel altAksiyonlar = new JPanel();
        altAksiyonlar.setOpaque(false);
        altAksiyonlar.setLayout(new BoxLayout(altAksiyonlar, BoxLayout.Y_AXIS));
        altAksiyonlar.add(hazirSorular);
        altAksiyonlar.add(Box.createVerticalStrut(4));
        altAksiyonlar.add(aksiyonSatiri);

        dipnot.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        altKart.add(girisSatiri, BorderLayout.NORTH);
        altKart.add(altAksiyonlar, BorderLayout.CENTER);
        altKart.add(dipnot, BorderLayout.SOUTH);

        add(ustKart, BorderLayout.NORTH);
        add(sohbetKart, BorderLayout.CENTER);
        add(altKart, BorderLayout.SOUTH);

        asistanMesajiEkle("Merhaba! Ben VitaCore'un internetsiz çalışan akıllı yönlendirme asistanıyım. Şikâyetinizi günlük dilde yazabilirsiniz. Belirtinize göre ilgili bölümü ve o bölümün hangi sağlık sorunlarıyla ilgilendiğini açıklayacağım. Gerekirse size ek bir soru soracağım.\n\nÖrnek: 'Son birkaç gündür başım dönüyor.'", false);
        temaUygula();
    }

    private JButton hazirSoruButonu(String etiket, String mesaj) {
        JButton buton = new ButonTasarimi(etiket, TemaYoneticisi.asistanVurgu());
        buton.setToolTipText("Bu örnek soruyu asistana gönderir.");
        buton.addActionListener(e -> {
            mesajKutusu.setText(mesaj);
            mesajGonder(new ActionEvent(buton, ActionEvent.ACTION_PERFORMED, "hazir-soru"));
        });
        return buton;
    }

    private void mesajGonder(ActionEvent event) {
        String metin = mesajKutusu.getText().trim();
        if (metin.isEmpty()) return;
        mesajKutusu.setText("");
        asistanMesajiEkle(metin, true);

        AkilliAsistanServisi.Sonuc sonuc = asistanServisi.mesajIsle(metin);
        asistanMesajiEkle(sonuc.getYanit(), false);

        if (sonuc.isAcil()) {
            sonBrans = null;
            randevuButonu.setVisible(false);
            doktorButonu.setVisible(false);
        } else if (sonuc.isOnerilenBransMevcut() && sonuc.getBrans() != null) {
            sonBrans = sonuc.getBrans();
            randevuButonu.setVisible(true);
            doktorButonu.setVisible(true);
        } else {
            sonBrans = sonuc.getBrans();
            randevuButonu.setVisible(false);
            doktorButonu.setVisible(false);
        }

        revalidate();
        repaint();
        SwingUtilities.invokeLater(() -> sohbetKaydirma.getVerticalScrollBar().setValue(
                sohbetKaydirma.getVerticalScrollBar().getMaximum()));
    }

    private void asistanMesajiEkle(String metin, boolean kullanici) {
        MesajBalonu balon = new MesajBalonu(metin, kullanici);
        JPanel satir = new JPanel(new FlowLayout(kullanici ? FlowLayout.RIGHT : FlowLayout.LEFT, 8, 5));
        satir.setOpaque(false);
        satir.add(balon);
        satir.setAlignmentX(LEFT_ALIGNMENT);
        mesajListesi.add(satir);
        mesajListesi.add(Box.createVerticalStrut(2));
        balonlar.add(balon);
        mesajListesi.revalidate();
        mesajListesi.repaint();
        SwingUtilities.invokeLater(() -> sohbetKaydirma.getVerticalScrollBar().setValue(
                sohbetKaydirma.getVerticalScrollBar().getMaximum()));
    }

    public String getOnerilenBrans() {
        return sonBrans;
    }

    private void sohbetiTemizle() {
        asistanServisi.sifirla();
        sonBrans = null;
        balonlar.clear();
        mesajListesi.removeAll();
        randevuButonu.setVisible(false);
        doktorButonu.setVisible(false);
        asistanMesajiEkle("Sohbet temizlendi. Yeni bir şikâyet yazarak yeniden başlayabilirsiniz.", false);
        revalidate();
        repaint();
    }

    public void temaUygula() {
        Color metin = TemaYoneticisi.birincilMetin();
        Color ikincil = TemaYoneticisi.ikincilMetin();
        baslik.setForeground(metin);
        altBaslik.setForeground(ikincil);
        rozet.setBackground(TemaYoneticisi.kartIkincil());
        rozet.setForeground(TemaYoneticisi.durumYesilMetin());
        mesajKutusu.temaUygula();
        gonderButonu.setTemelRenk(TemaYoneticisi.asistanVurgu());
        doktorButonu.setTemelRenk(TemaYoneticisi.asistanVurgu());
        randevuButonu.setTemelRenk(TemaYoneticisi.basari());
        temizleButonu.setForeground(TemaYoneticisi.asistanAksiyonMetni());
        dipnot.setForeground(TemaYoneticisi.asistanAltMetin());
        for (MesajBalonu balon : balonlar) balon.temaUygula();
        repaint();
    }

    private static final class MesajBalonu extends JPanel {
        private final boolean kullanici;
        private final JTextArea metinAlani;

        private MesajBalonu(String metin, boolean kullanici) {
            super(new BorderLayout());
            this.kullanici = kullanici;
            setOpaque(true);
            setBorder(new EmptyBorder(10, 13, 10, 13));
            metinAlani = new JTextArea(metin);
            metinAlani.setEditable(false);
            metinAlani.setFocusable(false);
            metinAlani.setLineWrap(true);
            metinAlani.setWrapStyleWord(true);
            metinAlani.setColumns(58);
            metinAlani.setRows(Math.max(2, Math.min(10, metin.split("\n").length + metin.length() / 75)));
            metinAlani.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            metinAlani.setOpaque(false);
            metinAlani.setBorder(null);
            add(metinAlani, BorderLayout.CENTER);
            setMaximumSize(new Dimension(790, Integer.MAX_VALUE));
            temaUygula();
        }

        private void temaUygula() {
            setBackground(kullanici ? (TemaYoneticisi.isKaranlikMod() ? new Color(27, 91, 145) : new Color(215, 235, 255))
                    : TemaYoneticisi.asistanBalon());
            metinAlani.setForeground(kullanici
                    ? (TemaYoneticisi.isKaranlikMod() ? Color.WHITE : new Color(15, 43, 72))
                    : TemaYoneticisi.birincilMetin());
            repaint();
        }
    }
}
