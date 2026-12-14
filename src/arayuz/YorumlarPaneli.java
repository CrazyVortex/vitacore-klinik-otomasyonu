package arayuz;

import Tasarimlar.ButonTasarimi;
import Tasarimlar.KartPanelTasarimi;
import Tasarimlar.MetinKutusuTasarimi;
import Tasarimlar.TemaYoneticisi;
import bilesenler.AcilirBildirim;
import bilesenler.GorselYukleyici;
import model.Kullanici;
import model.UygulamaVerisi;
import servis.VeriDeposu;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.LineBreakMeasurer;
import java.awt.font.TextAttribute;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.AttributedString;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class YorumlarPaneli extends JPanel {
    private static final DateTimeFormatter TARIH_FORMATI =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // Gri tonu kesinlikle kullanılmıyor; canlı vurgu renkleri
    private static final Color RENK_YILDIZ = new Color(245, 158, 11);
    private static final Color RENK_MEMNUN = new Color(16, 185, 129);
    private static final Color RENK_ORTA = new Color(14, 165, 233);
    private static final Color RENK_DUSUK = new Color(239, 68, 68);
    private static final Color RENK_STICKER_CERCEVE = new Color(139, 92, 246);
    private static final Color RENK_IPTAL = new Color(185, 28, 28);
    private static final Color RENK_GUNCELLE = new Color(29, 78, 216);

    private record StickerSecenegi(
            String baslik,
            String ifadeMetni,
            File kaynakDosya,
            boolean gorselMi,
            boolean bosMu
    ) {
        ImageIcon kartIkonu(int hedefGenislik) {
            if (!gorselMi || kaynakDosya == null) return null;
            int maxW = Math.max(160, Math.min(340, hedefGenislik - 28));
            return gorseliOlcekle(kaynakDosya, maxW, 174);
        }

        ImageIcon panelIkonu(int maxGenislik, int maxYukseklik) {
            if (!gorselMi || kaynakDosya == null) return null;
            return gorseliEkranaSigdir(kaynakDosya, maxGenislik, maxYukseklik);
        }

        ImageIcon seciciIkonu() {
            if (!gorselMi || kaynakDosya == null) return null;
            return gorseliOlcekle(kaynakDosya, 72, 48);
        }

        ImageIcon emojiIkonu(int boyut) {
            if (gorselMi || bosMu || ifadeMetni == null || ifadeMetni.isBlank()) return null;
            String dosyaAdi = "emoji_" + Integer.toHexString(ifadeMetni.codePointAt(0)) + ".png";
            return GorselYukleyici.ikonYukle(dosyaAdi, boyut, boyut, baslik);
        }

        ImageIcon onizlemeIkonu() {
            if (!gorselMi || kaynakDosya == null) return null;
            return gorseliOlcekle(kaynakDosya, 68, 44);
        }

        @Override
        public String toString() {
            if (bosMu) return "Seçim Yok";
            return gorselMi ? baslik + " (Sticker)" : baslik;
        }
    }

    private static final class YorumKaydi {
        String ad;
        int yildiz;
        String memnuniyet;
        StickerSecenegi sticker;
        String yorumMetni;
        LocalDateTime tarihSaat;
        String sahibiKullaniciAdi;

        YorumKaydi(
                String ad,
                int yildiz,
                String memnuniyet,
                StickerSecenegi sticker,
                String yorumMetni,
                LocalDateTime tarihSaat,
                String sahibiKullaniciAdi
        ) {
            this.ad = ad;
            this.yildiz = yildiz;
            this.memnuniyet = memnuniyet;
            this.sticker = sticker;
            this.yorumMetni = yorumMetni;
            this.tarihSaat = tarihSaat;
            this.sahibiKullaniciAdi = sahibiKullaniciAdi;
        }

        int memnuniyetPuani() {
            return switch (memnuniyet) {
                case "Çok Memnunum" -> 4;
                case "Memnunum" -> 3;
                case "Orta" -> 2;
                default -> 1;
            };
        }
    }

    private final Kullanici aktifKullanici;
    private final List<StickerSecenegi> stickerSecenekleri = new ArrayList<>();
    private final List<YorumKaydi> yorumlar = new ArrayList<>();

    private YorumKaydi duzenlenenYorum = null;

    private final JLabel lblBaslik = new JLabel("Yorumlar Paneli");
    private final JLabel lblAltBilgi = new JLabel(
            "Ad, yıldız puanı, memnuniyet durumu ve kutu seçici / sticker ile yorum ekleyin, güncelleyin veya silin."
    );
    private final JLabel lblOrtalamaPuan = new JLabel("Ortalama: -");
    private final JLabel lblPuanDagilimiBaslik = new JLabel("Yıldız Dağılımı");
    private final ButonTasarimi btnPuanDagilimi =
            new ButonTasarimi("Puan Dağılımını Göster", TemaYoneticisi.anaVurgu());
    private KartPanelTasarimi puanDagilimiKarti;
    private final Map<Integer, JLabel> puanDagilimiEtiketleri = new HashMap<>();
    private final Map<Integer, JLabel> puanDagilimiSayilari = new HashMap<>();
    private final Map<Integer, JProgressBar> puanDagilimiCubuklari = new HashMap<>();
    private final JLabel lblSiralaEtiket = new JLabel("Sırala:");
    private final JComboBox<String> cmbSirala = new JComboBox<>(new String[]{
            "En Yeni Tarih",
            "En Yüksek Puan",
            "En Düşük Puan",
            "Memnuniyete Göre"
    });
    private final JComboBox<String> cmbYildizFiltresi = new JComboBox<>(new String[]{
            "Tüm Puanlar", "5 Yıldız", "4 Yıldız", "3 Yıldız", "2 Yıldız", "1 Yıldız"
    });

    private final KartPanelTasarimi formKart = new KartPanelTasarimi(new BorderLayout(6, 4));
    private final JLabel lblAdEtiket = new JLabel("Ad:");
    private final MetinKutusuTasarimi txtAd = new MetinKutusuTasarimi("Adınızı yazın...");
    private final JLabel lblYildizEtiket = new JLabel("Yıldız:");
    private final JComboBox<Integer> cmbYildiz = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
    private final JLabel lblMemnuniyetEtiket = new JLabel("Memnuniyet:");
    private final JComboBox<String> cmbMemnuniyet = new JComboBox<>(new String[]{
            "Çok Memnunum", "Memnunum", "Orta", "Memnun Değilim"
    });
    private final JLabel lblStickerEtiket = new JLabel("Sticker / İfade:");
    private final JComboBox<StickerSecenegi> cmbSticker = new JComboBox<>();
    private final JPanel yataySeciciPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
    private final ButonTasarimi btnStickerEkle =
            new ButonTasarimi("Sticker Ekle", TemaYoneticisi.morVurgu());
    private final ButonTasarimi btnStickerIptal = new ButonTasarimi("Kaldır", RENK_IPTAL);
    private final JLabel lblStickerOnizleme = new JLabel();
    private final JLabel lblYorumEtiket = new JLabel("Yorum:");
    private final JTextArea txtYorum = new JTextArea(2, 24) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(TemaYoneticisi.placeholderRenk());
                g2.setFont(getFont());
                int y = getInsets().top + getFontMetrics(getFont()).getAscent();
                g2.drawString("Deneyiminizi kısaca yazın...", getInsets().left + 2, y);
                g2.dispose();
            }
        }
    };
    private final ButonTasarimi btnEkle = new ButonTasarimi("Yorum Ekle", TemaYoneticisi.basari());
    private final JButton btnDuzenlemeIptal = new JButton("Vazgeç");

    private final JPanel yorumIzgaraPanel = new JPanel();
    private JScrollPane anaKaydirmaPaneli;
    private int sonKartGenislik = 300;
    private int sonSutunSayisi = 3;

    public YorumlarPaneli(Kullanici aktifKullanici) {
        this.aktifKullanici = aktifKullanici;

        setLayout(new BorderLayout(6, 6));
        setOpaque(false);

        stickerlariYukle();
        ornekYorumlariHazirla();

        add(ustPanelOlustur(), BorderLayout.NORTH);
        add(kaydirilabilirSayfaOlustur(), BorderLayout.CENTER);

        if (aktifKullanici != null && aktifKullanici.getAdSoyad() != null && !aktifKullanici.getAdSoyad().isBlank()) {
            txtAd.setText(aktifKullanici.getAdSoyad().trim());
        }

        stickerComboDoldur();
        yataySeciciKutulariniOlustur();
        yorumListesiniGuncelle();
        temaUygula();
    }

    public void panelYenile() {
        stickerlariYukle();
        stickerComboDoldur();
        yataySeciciKutulariniOlustur();
        yorumListesiniGuncelle();
        temaUygula();
    }

    private void ortalamaPuaniGuncelle() {
        if (yorumlar.isEmpty()) {
            lblOrtalamaPuan.setText("Ortalama: - (0 yorum)");
            return;
        }
        double toplam = 0;
        for (YorumKaydi y : yorumlar) {
            toplam += y.yildiz;
        }
        double ortalama = toplam / yorumlar.size();
        lblOrtalamaPuan.setText(
                String.format(Locale.US, "Ortalama: %.1f / 5 (%d yorum)", ortalama, yorumlar.size())
        );
    }

    private void stickerlariYukle() {
        stickerSecenekleri.clear();

        stickerSecenekleri.add(new StickerSecenegi("Seçim Yok", "", null, false, true));
        stickerSecenekleri.add(new StickerSecenegi("Mutlu", "😊", null, false, false));
        stickerSecenekleri.add(new StickerSecenegi("Kalpli", "💖", null, false, false));
        stickerSecenekleri.add(new StickerSecenegi("Teşekkür", "🙏", null, false, false));
        stickerSecenekleri.add(new StickerSecenegi("Düşünceli", "🤔", null, false, false));
        stickerSecenekleri.add(new StickerSecenegi("Neşeli", "😄", null, false, false));
        stickerSecenekleri.add(new StickerSecenegi("Destek", "🤗", null, false, false));
        stickerSecenekleri.add(new StickerSecenegi("Kutlama", "🎉", null, false, false));
        stickerSecenekleri.add(new StickerSecenegi("Umut", "🌟", null, false, false));

        Path klasorYolu = stickersKlasorunuBul();
        if (klasorYolu != null && Files.isDirectory(klasorYolu)) {
            File[] dosyalar = klasorYolu.toFile().listFiles((dir, name) -> {
                String kucuk = name.toLowerCase(Locale.ROOT);
                return kucuk.endsWith(".png") || kucuk.endsWith(".jpg") || kucuk.endsWith(".jpeg");
            });
            if (dosyalar != null) {
                Arrays.sort(dosyalar, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
                for (File f : dosyalar) {
                    if (gorseliOlcekle(f, 72, 48) != null) {
                        String adTemiz = dosyaAdiniTemizle(f.getName());
                        stickerSecenekleri.add(new StickerSecenegi(adTemiz, "STICKER", f, true, false));
                    }
                }
            }
        }
    }

    private Path stickersKlasorunuBul() {
        List<Path> adaylar = List.of(
                Paths.get("src", "stickers"),
                Paths.get("stickers"),
                Paths.get("out", "production", "stickers")
        );
        for (Path p : adaylar) {
            if (Files.isDirectory(p)) {
                return p;
            }
        }
        return Paths.get("src", "stickers");
    }

    private String dosyaAdiniTemizle(String dosyaAdi) {
        int nokta = dosyaAdi.lastIndexOf('.');
        String govde = nokta > 0 ? dosyaAdi.substring(0, nokta) : dosyaAdi;
        return govde.replace('_', ' ').replace('-', ' ').trim();
    }

    private static ImageIcon gorseliOlcekle(File dosya, int maxGenislik, int maxYukseklik) {
        return gorseliOlcekle(dosya, maxGenislik, maxYukseklik, true);
    }

    private static ImageIcon gorseliEkranaSigdir(File dosya, int maxGenislik, int maxYukseklik) {
        return gorseliOlcekle(dosya, maxGenislik, maxYukseklik, false);
    }

    private static ImageIcon gorseliOlcekle(File dosya, int maxGenislik, int maxYukseklik, boolean buyut) {
        try {
            BufferedImage ham = ImageIO.read(dosya);
            if (ham == null) return null;
            double oran = Math.min((double) maxGenislik / ham.getWidth(), (double) maxYukseklik / ham.getHeight());
            if (!buyut) oran = Math.min(1.0, oran);
            int minimumBoyut = buyut ? 28 : 1;
            int w = Math.max(minimumBoyut, (int) Math.round(ham.getWidth() * oran));
            int h = Math.max(minimumBoyut, (int) Math.round(ham.getHeight() * oran));

            BufferedImage net = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = net.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(ham, 0, 0, w, h, null);
            g2.dispose();
            return new ImageIcon(net);
        } catch (IOException ex) {
            return null;
        }
    }

    private void stickerBuyukPencereAc(StickerSecenegi sticker) {
        if (sticker == null || sticker.bosMu()) return;

        Frame sahip = (Frame) SwingUtilities.getWindowAncestor(this);
        JDialog pencere = new JDialog(sahip, sticker.baslik(), true);
        pencere.setLayout(new BorderLayout(6, 6));

        JPanel icerik = new JPanel(new BorderLayout(6, 6));
        icerik.setBorder(new EmptyBorder(8, 10, 8, 10));
        icerik.setBackground(TemaYoneticisi.inputArkaPlan());

        JLabel lblBuyuk = new JLabel();
        lblBuyuk.setHorizontalAlignment(SwingConstants.CENTER);
        lblBuyuk.setVerticalAlignment(SwingConstants.CENTER);

        JButton btnKapat = new JButton("Kapat");
        btnKapat.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnKapat.setFocusPainted(false);
        btnKapat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnKapat.addActionListener(e -> pencere.dispose());

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        altPanel.setOpaque(false);
        altPanel.add(btnKapat);

        Rectangle ekranSinirlari = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int goruntuGenisligi = 1020;
        int goruntuYuksekligi = 740;
        if (sticker.gorselMi() && sticker.kaynakDosya() != null) {
            ImageIcon orijinal = sticker.panelIkonu(
                    Math.max(1, ekranSinirlari.width - 60),
                    Math.max(1, ekranSinirlari.height - 120)
            );
            if (orijinal == null || orijinal.getIconWidth() <= 0 || orijinal.getIconHeight() <= 0) {
                AcilirBildirim.goster(this, "Sticker Açılmadı",
                        "Görsel dosyası okunamadı.", AcilirBildirim.Tur.HATA);
                return;
            }
            lblBuyuk.setIcon(orijinal);
            goruntuGenisligi = orijinal.getIconWidth();
            goruntuYuksekligi = orijinal.getIconHeight();
        } else {
            lblBuyuk.setIcon(sticker.emojiIkonu(128));
            lblBuyuk.setText(sticker.baslik());
            lblBuyuk.setFont(new Font("Segoe UI", Font.PLAIN, 20));
            lblBuyuk.setHorizontalTextPosition(SwingConstants.CENTER);
            lblBuyuk.setVerticalTextPosition(SwingConstants.BOTTOM);
        }

        JScrollPane gorselKaydirma = new JScrollPane(lblBuyuk);
        gorselKaydirma.setBorder(null);
        icerik.add(gorselKaydirma, BorderLayout.CENTER);
        icerik.add(altPanel, BorderLayout.SOUTH);

        pencere.add(icerik, BorderLayout.CENTER);
        int genislik = Math.min(ekranSinirlari.width, Math.max(560, goruntuGenisligi + 40));
        int yukseklik = Math.min(ekranSinirlari.height, Math.max(420, goruntuYuksekligi + 100));
        pencere.setMinimumSize(new Dimension(Math.min(560, ekranSinirlari.width),
                Math.min(420, ekranSinirlari.height)));
        pencere.setSize(genislik, yukseklik);
        pencere.setLocationRelativeTo(this);
        pencere.setVisible(true);
    }

    private void stickerBilgisayardanEkle() {
        JFileChooser secici = new JFileChooser();
        secici.setDialogTitle("Sticker Görseli Seç (PNG, JPG, JPEG)");
        secici.setFileFilter(new FileNameExtensionFilter("Görsel Dosyaları (*.png, *.jpg, *.jpeg)", "png", "jpg", "jpeg"));

        if (secici.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File secilen = secici.getSelectedFile();
            if (secilen != null && secilen.exists()) {
                try {
                    Path hedefKlasor = stickersKlasorunuBul();
                    Files.createDirectories(hedefKlasor);
                    Path hedefDosya = hedefKlasor.resolve(secilen.getName());
                    Files.copy(secilen.toPath(), hedefDosya, StandardCopyOption.REPLACE_EXISTING);

                    stickerlariYukle();
                    stickerComboDoldur();

                    String eklenenAd = dosyaAdiniTemizle(secilen.getName());
                    for (int i = 0; i < cmbSticker.getItemCount(); i++) {
                        StickerSecenegi item = cmbSticker.getItemAt(i);
                        if (item.gorselMi() && item.baslik().equalsIgnoreCase(eklenenAd)) {
                            cmbSticker.setSelectedIndex(i);
                            break;
                        }
                    }
                    yataySeciciKutulariniOlustur();
                    yorumListesiniGuncelle();
                    temaUygula();
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Sticker kopyalanırken bir hata oluştu: " + ex.getMessage(),
                            "Uyarı",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
            }
        }
    }

    private void stickerSeciminiTemizle() {
        if (cmbSticker.getItemCount() > 0) {
            cmbSticker.setSelectedIndex(0);
            stickerOnizlemeyiGuncelle(cmbSticker.getItemAt(0));
            yataySeciciVurgusunuGuncelle();
        }
    }

    private void stickerComboDoldur() {
        cmbSticker.removeAllItems();
        for (StickerSecenegi s : stickerSecenekleri) {
            cmbSticker.addItem(s);
        }
        if (cmbSticker.getItemCount() > 0) {
            cmbSticker.setSelectedIndex(0);
            stickerOnizlemeyiGuncelle((StickerSecenegi) cmbSticker.getSelectedItem());
        }
    }

    private void yataySeciciKutulariniOlustur() {
        yataySeciciPanel.removeAll();
        yataySeciciPanel.setOpaque(false);

        for (int i = 0; i < stickerSecenekleri.size(); i++) {
            StickerSecenegi s = stickerSecenekleri.get(i);
            if (s.bosMu()) continue;

            final int hedefIndex = i;
            JButton kutuBtn = new JButton();
            kutuBtn.putClientProperty("stickerIndex", hedefIndex);
            kutuBtn.setPreferredSize(new Dimension(84, 58));
            kutuBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            kutuBtn.setFocusPainted(false);
            kutuBtn.setOpaque(true);
            kutuBtn.setContentAreaFilled(true);
            kutuBtn.setToolTipText(s.baslik());

            if (s.gorselMi()) {
                kutuBtn.setIcon(s.seciciIkonu());
                kutuBtn.setText(s.baslik());
                kutuBtn.setHorizontalTextPosition(SwingConstants.CENTER);
                kutuBtn.setVerticalTextPosition(SwingConstants.BOTTOM);
                kutuBtn.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            } else {
                kutuBtn.setIcon(s.emojiIkonu(28));
                kutuBtn.setText(s.baslik());
                kutuBtn.setHorizontalTextPosition(SwingConstants.CENTER);
                kutuBtn.setVerticalTextPosition(SwingConstants.BOTTOM);
                kutuBtn.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            }

            kutuBtn.addActionListener(e -> {
                cmbSticker.setSelectedIndex(hedefIndex);
                stickerOnizlemeyiGuncelle(cmbSticker.getItemAt(hedefIndex));
                yataySeciciVurgusunuGuncelle();
                if (s.gorselMi()) {
                    stickerBuyukPencereAc(s);
                }
            });

            yataySeciciPanel.add(kutuBtn);
        }

        yataySeciciVurgusunuGuncelle();
        yataySeciciPanel.revalidate();
        yataySeciciPanel.repaint();
    }

    private void yataySeciciVurgusunuGuncelle() {
        int seciliIndex = cmbSticker.getSelectedIndex();
        for (Component c : yataySeciciPanel.getComponents()) {
            if (c instanceof JButton btn) {
                Object prop = btn.getClientProperty("stickerIndex");
                int idx = prop instanceof Integer index ? index : -1;
                boolean secili = idx == seciliIndex;
                boolean emoji = idx >= 0 && idx < stickerSecenekleri.size()
                        && !stickerSecenekleri.get(idx).gorselMi();
                btn.setBackground(emoji ? TemaYoneticisi.panelLavanta() : TemaYoneticisi.inputArkaPlan());
                btn.setForeground(emoji ? TemaYoneticisi.morVurgu() : TemaYoneticisi.birincilMetin());
                btn.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(secili ? RENK_MEMNUN : RENK_STICKER_CERCEVE, secili ? 2 : 1, true),
                        new EmptyBorder(2, 3, 2, 3)
                ));
            }
        }
    }

    private void stickerOnizlemeyiGuncelle(StickerSecenegi s) {
        btnStickerIptal.setEnabled(true);
        if (s == null || s.bosMu()) {
            lblStickerOnizleme.setIcon(null);
            lblStickerOnizleme.setText("Seçim yok");
            lblStickerOnizleme.setCursor(Cursor.getDefaultCursor());
            lblStickerOnizleme.setToolTipText(null);
            lblStickerOnizleme.setOpaque(false);
            return;
        }
        if (s.gorselMi()) {
            lblStickerOnizleme.setIcon(s.onizlemeIkonu());
            lblStickerOnizleme.setText(" " + s.baslik());
            lblStickerOnizleme.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblStickerOnizleme.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            lblStickerOnizleme.setToolTipText("Tam boyutta görüntülemek için tıklayın");
            lblStickerOnizleme.setOpaque(false);
        } else {
            lblStickerOnizleme.setIcon(s.emojiIkonu(40));
            lblStickerOnizleme.setText(" " + s.baslik());
            lblStickerOnizleme.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblStickerOnizleme.setHorizontalTextPosition(SwingConstants.RIGHT);
            lblStickerOnizleme.setVerticalTextPosition(SwingConstants.CENTER);
            lblStickerOnizleme.setCursor(Cursor.getDefaultCursor());
            lblStickerOnizleme.setToolTipText(null);
            lblStickerOnizleme.setBackground(TemaYoneticisi.panelLavanta());
            lblStickerOnizleme.setOpaque(true);
        }
    }

    private void ornekYorumlariHazirla() {
        yorumlar.clear();
        UygulamaVerisi veri = VeriDeposu.veriGetir();
        if (!veri.getYorumlar().isEmpty()) {
            for (model.YorumKaydi kayit : veri.getYorumlar()) {
                yorumlar.add(new YorumKaydi(
                        kayit.getAd(),
                        kayit.getYildiz(),
                        kayit.getMemnuniyet(),
                        kayitStickeriniBul(kayit),
                        kayit.getYorumMetni(),
                        kayit.getTarihSaat(),
                        kayit.getSahibiKullaniciAdi()
                ));
            }
            return;
        }
        if (veri.isYorumlarBaslangicYuklendi()) {
            return;
        }

        StickerSecenegi ilk = stickerSecenekleri.size() > 1 ? stickerSecenekleri.get(1) : null;
        StickerSecenegi ikinci = stickerSecenekleri.size() > 2 ? stickerSecenekleri.get(2) : ilk;

        yorumlar.add(new YorumKaydi(
                "Selin Demir",
                5,
                "Çok Memnunum",
                ilk,
                "Tahlil ve ilaç takip ekranı çok düzenli, gün gün takip etmek kolay.",
                LocalDateTime.of(2026, 12, 10, 14, 20),
                null
        ));
        yorumlar.add(new YorumKaydi(
                "Mert Arslan",
                4,
                "Memnunum",
                ikinci,
                "Rutin kontrol ve ilaç saatlerimi tek ekranda net görebiliyorum.",
                LocalDateTime.of(2026, 12, 8, 10, 45),
                null
        ));
        veri.yorumlarBaslangicYuklendi();
        yorumlariPersistEt();
    }

    private StickerSecenegi kayitStickeriniBul(model.YorumKaydi kayit) {
        if (kayit.isStickerBosMu()) {
            return stickerSecenekleri.stream().filter(s -> s.bosMu()).findFirst().orElse(null);
        }
        if (kayit.isStickerGorselMi() && kayit.getStickerDosyaAdi() != null) {
            return stickerSecenekleri.stream()
                    .filter(s -> s.gorselMi() && s.kaynakDosya != null
                            && s.kaynakDosya.getName().equals(kayit.getStickerDosyaAdi()))
                    .findFirst()
                    .orElse(null);
        }
        StickerSecenegi tamEslesme = stickerSecenekleri.stream()
                .filter(s -> !s.gorselMi() && !s.bosMu()
                        && s.baslik.equals(kayit.getStickerBaslik())
                        && s.ifadeMetni.equals(kayit.getStickerIfadesi()))
                .findFirst()
                .orElse(null);
        if (tamEslesme != null) return tamEslesme;
        return stickerSecenekleri.stream()
                .filter(s -> !s.gorselMi() && !s.bosMu()
                        && s.baslik.equals(kayit.getStickerBaslik()))
                .findFirst()
                .orElse(null);
    }

    private JPanel ustPanelOlustur() {
        KartPanelTasarimi ustKart = new KartPanelTasarimi(new BorderLayout(8, 2));
        ustKart.setBorder(new EmptyBorder(7, 12, 7, 12));
        ustKart.setOzelKenarlikRengi(TemaYoneticisi.anaVurgu());

        JPanel sol = new JPanel(new BorderLayout(0, 2));
        sol.setOpaque(false);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblAltBilgi.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        sol.add(lblBaslik, BorderLayout.NORTH);
        sol.add(lblAltBilgi, BorderLayout.CENTER);

        JPanel ortalamaSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        ortalamaSatiri.setOpaque(false);
        lblOrtalamaPuan.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblOrtalamaPuan.setForeground(TemaYoneticisi.durumAltinMetin());
        lblOrtalamaPuan.setOpaque(true);
        lblOrtalamaPuan.setBackground(TemaYoneticisi.panelAmber());
        lblOrtalamaPuan.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(RENK_YILDIZ, 1, true),
                new EmptyBorder(3, 8, 3, 8)
        ));
        ortalamaSatiri.add(lblOrtalamaPuan);
        btnPuanDagilimi.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnPuanDagilimi.setPreferredSize(new Dimension(196, 32));
        btnPuanDagilimi.addActionListener(e -> {
            boolean goster = !puanDagilimiKarti.isVisible();
            puanDagilimiKarti.setVisible(goster);
            btnPuanDagilimi.setText(goster
                    ? "Puan Dağılımını Gizle"
                    : "Puan Dağılımını Göster");
            puanDagilimiKarti.getParent().revalidate();
            puanDagilimiKarti.getParent().repaint();
            if (goster && anaKaydirmaPaneli != null) {
                SwingUtilities.invokeLater(() -> anaKaydirmaPaneli.getViewport().setViewPosition(new Point(0, 0)));
            }
        });
        ortalamaSatiri.add(btnPuanDagilimi);
        sol.add(ortalamaSatiri, BorderLayout.SOUTH);

        JPanel sagSirala = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sagSirala.setOpaque(false);

        cmbYildizFiltresi.setPreferredSize(new Dimension(112, 30));
        cmbYildizFiltresi.addActionListener(e -> yorumListesiniGuncelle());
        sagSirala.add(cmbYildizFiltresi);

        lblSiralaEtiket.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cmbSirala.setPreferredSize(new Dimension(155, 30));
        cmbSirala.addActionListener(e -> yorumListesiniGuncelle());
        sagSirala.add(lblSiralaEtiket);
        sagSirala.add(cmbSirala);

        ustKart.add(sol, BorderLayout.CENTER);
        ustKart.add(sagSirala, BorderLayout.EAST);
        return ustKart;
    }

    private JScrollPane kaydirilabilirSayfaOlustur() {
        JPanel sayfaKapsayici = new JPanel();
        sayfaKapsayici.setLayout(new BoxLayout(sayfaKapsayici, BoxLayout.Y_AXIS));
        sayfaKapsayici.setOpaque(false);

        sayfaKapsayici.add(puanDagilimiPaneliniOlustur());
        sayfaKapsayici.add(formPaneliniOlustur());

        yorumIzgaraPanel.setLayout(new GridLayout(0, sonSutunSayisi, 10, 10));
        yorumIzgaraPanel.setBorder(new EmptyBorder(6, 10, 10, 10));
        yorumIzgaraPanel.setOpaque(false);
        sayfaKapsayici.add(yorumIzgaraPanel);

        anaKaydirmaPaneli = new JScrollPane(sayfaKapsayici);
        anaKaydirmaPaneli.setOpaque(false);
        anaKaydirmaPaneli.getViewport().setOpaque(false);
        anaKaydirmaPaneli.setBorder(null);
        anaKaydirmaPaneli.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        anaKaydirmaPaneli.getVerticalScrollBar().setUnitIncrement(18);

        anaKaydirmaPaneli.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                kartGenislikleriniAyarla();
            }
        });

        return anaKaydirmaPaneli;
    }

    private KartPanelTasarimi puanDagilimiPaneliniOlustur() {
        KartPanelTasarimi kart = new KartPanelTasarimi(new BorderLayout(8, 6));
        kart.setBorder(new EmptyBorder(10, 14, 10, 14));
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 158));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.setVisible(false);
        puanDagilimiKarti = kart;

        lblPuanDagilimiBaslik.setFont(new Font("Segoe UI", Font.BOLD, 13));
        kart.add(lblPuanDagilimiBaslik, BorderLayout.NORTH);

        JPanel satirlar = new JPanel(new GridLayout(5, 1, 6, 2));
        satirlar.setOpaque(false);
        for (int puan = 5; puan >= 1; puan--) {
            JPanel satir = new JPanel(new BorderLayout(8, 0));
            satir.setOpaque(false);

            JLabel etiket = new JLabel(puan + " yıldız");
            etiket.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            etiket.setPreferredSize(new Dimension(58, 18));
            puanDagilimiEtiketleri.put(puan, etiket);

            JProgressBar cubuk = new JProgressBar(0, 1);
            cubuk.setBorderPainted(false);
            cubuk.setStringPainted(false);
            cubuk.setPreferredSize(new Dimension(160, 14));
            cubuk.setForeground(RENK_YILDIZ);
            puanDagilimiCubuklari.put(puan, cubuk);

            JLabel adet = new JLabel("0 (0%)");
            adet.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            adet.setHorizontalAlignment(SwingConstants.RIGHT);
            adet.setPreferredSize(new Dimension(58, 18));
            puanDagilimiSayilari.put(puan, adet);

            satir.add(etiket, BorderLayout.WEST);
            satir.add(cubuk, BorderLayout.CENTER);
            satir.add(adet, BorderLayout.EAST);
            satirlar.add(satir);
        }
        kart.add(satirlar, BorderLayout.CENTER);
        return kart;
    }

    private Component formPaneliniOlustur() {
        formKart.setBorder(new EmptyBorder(5, 12, 5, 12));
        formKart.setOzelKenarlikRengi(TemaYoneticisi.morVurgu());

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 4, 2, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        // Satır 0: Ad | Yıldız | Memnuniyet
        gbc.gridx = 0; gbc.weightx = 0;
        lblAdEtiket.setFont(new Font("Segoe UI", Font.BOLD, 12));
        grid.add(lblAdEtiket, gbc);

        gbc.gridx = 1; gbc.weightx = 0.40;
        txtAd.setPreferredSize(new Dimension(180, 30));
        grid.add(txtAd, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        lblYildizEtiket.setFont(new Font("Segoe UI", Font.BOLD, 12));
        grid.add(lblYildizEtiket, gbc);

        gbc.gridx = 3; gbc.weightx = 0.14;
        cmbYildiz.setPreferredSize(new Dimension(70, 30));
        grid.add(cmbYildiz, gbc);

        gbc.gridx = 4; gbc.weightx = 0;
        lblMemnuniyetEtiket.setFont(new Font("Segoe UI", Font.BOLD, 12));
        grid.add(lblMemnuniyetEtiket, gbc);

        gbc.gridx = 5; gbc.gridwidth = 3; gbc.weightx = 0.41;
        cmbMemnuniyet.setPreferredSize(new Dimension(130, 30));
        grid.add(cmbMemnuniyet, gbc);
        gbc.gridwidth = 1;

        // Satır 1: Sticker / İfade | Combo | Sticker Ekle | İptal (✕) | Önizleme
        gbc.gridy = 1;
        gbc.gridx = 0; gbc.weightx = 0;
        lblStickerEtiket.setFont(new Font("Segoe UI", Font.BOLD, 12));
        grid.add(lblStickerEtiket, gbc);

        gbc.gridx = 1; gbc.weightx = 0.25;
        cmbSticker.setPreferredSize(new Dimension(130, 30));
        cmbSticker.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus
            ) {
                JLabel hucre = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );
                if (value instanceof StickerSecenegi secenek) {
                    hucre.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    if (!secenek.gorselMi() && !secenek.bosMu()) {
                        hucre.setIcon(secenek.emojiIkonu(20));
                        hucre.setText(secenek.baslik());
                    } else {
                        hucre.setIcon(null);
                        hucre.setText(secenek.toString());
                    }
                }
                return hucre;
            }
        });
        cmbSticker.addActionListener(e -> {
            stickerOnizlemeyiGuncelle((StickerSecenegi) cmbSticker.getSelectedItem());
            yataySeciciVurgusunuGuncelle();
        });
        grid.add(cmbSticker, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        btnStickerEkle.setPreferredSize(new Dimension(108, 30));
        btnStickerEkle.addActionListener(e -> stickerBilgisayardanEkle());
        grid.add(btnStickerEkle, gbc);

        gbc.gridx = 3; gbc.weightx = 0;
        btnStickerIptal.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnStickerIptal.setToolTipText("Seçili stickerı yorumdan kaldır");
        btnStickerIptal.setPreferredSize(new Dimension(76, 30));
        btnStickerIptal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnStickerIptal.setFocusPainted(false);
        btnStickerIptal.addActionListener(e -> stickerSeciminiTemizle());
        grid.add(btnStickerIptal, gbc);

        gbc.gridx = 4; gbc.gridwidth = 4; gbc.weightx = 0.55;
        lblStickerOnizleme.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblStickerOnizleme.setHorizontalAlignment(SwingConstants.CENTER);
        lblStickerOnizleme.setPreferredSize(new Dimension(160, 44));
        lblStickerOnizleme.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                StickerSecenegi secili = (StickerSecenegi) cmbSticker.getSelectedItem();
                if (SwingUtilities.isLeftMouseButton(e) && secili != null && secili.gorselMi()) {
                    stickerBuyukPencereAc(secili);
                }
            }
        });
        lblStickerOnizleme.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(RENK_STICKER_CERCEVE, 1, true),
                new EmptyBorder(2, 6, 2, 6)
        ));
        grid.add(lblStickerOnizleme, gbc);
        gbc.gridwidth = 1;

        // Satır 2: Yatay kutu kutu seçici şeridi
        gbc.gridy = 2;
        gbc.gridx = 0; gbc.gridwidth = 8; gbc.weightx = 1.0;
        JScrollPane yatayKaydirma = new JScrollPane(yataySeciciPanel);
        yatayKaydirma.setOpaque(false);
        yatayKaydirma.getViewport().setOpaque(false);
        yatayKaydirma.setBorder(null);
        yatayKaydirma.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        yatayKaydirma.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        yatayKaydirma.setPreferredSize(new Dimension(500, 68));
        grid.add(yatayKaydirma, gbc);
        gbc.gridwidth = 1;

        // Satır 3: Yorum | Metin Kutusu | Yorum Ekle / Güncelle | Vazgeç
        gbc.gridy = 3;
        gbc.gridx = 0; gbc.weightx = 0;
        lblYorumEtiket.setFont(new Font("Segoe UI", Font.BOLD, 12));
        grid.add(lblYorumEtiket, gbc);

        gbc.gridx = 1; gbc.gridwidth = 4; gbc.weightx = 0.72;
        txtYorum.setLineWrap(true);
        txtYorum.setWrapStyleWord(true);
        txtYorum.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtYorum.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                yorumAlaniSatirlariniAyarla();
            }
        });
        txtYorum.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { yorumAlaniSatirlariniAyarla(); }
            @Override public void removeUpdate(DocumentEvent e) { yorumAlaniSatirlariniAyarla(); }
            @Override public void changedUpdate(DocumentEvent e) { yorumAlaniSatirlariniAyarla(); }
        });
        txtYorum.setToolTipText("Deneyiminizi kısaca yazın...");
        txtYorum.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                yorumAlaniKenarliginiGuncelle();
            }

            @Override
            public void focusLost(FocusEvent e) {
                yorumAlaniKenarliginiGuncelle();
            }
        });
        grid.add(txtYorum, gbc);

        gbc.gridx = 5; gbc.gridwidth = 2; gbc.weightx = 0.18;
        btnEkle.setPreferredSize(new Dimension(118, 30));
        btnEkle.addActionListener(e -> yorumKaydetVeyaGuncelle());
        grid.add(btnEkle, gbc);

        gbc.gridx = 7; gbc.gridwidth = 1; gbc.weightx = 0.10;
        btnDuzenlemeIptal.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnDuzenlemeIptal.setPreferredSize(new Dimension(72, 30));
        btnDuzenlemeIptal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnDuzenlemeIptal.setFocusPainted(false);
        btnDuzenlemeIptal.setVisible(false);
        btnDuzenlemeIptal.addActionListener(e -> duzenlemeyiIptalEt());
        grid.add(btnDuzenlemeIptal, gbc);

        formKart.add(grid, BorderLayout.CENTER);
        return formKart;
    }

    private void duzenlemeyeBasla(YorumKaydi yorum) {
        duzenlenenYorum = yorum;
        txtAd.setText(yorum.ad);
        txtAd.temaUygula();
        cmbYildiz.setSelectedItem(yorum.yildiz);
        cmbMemnuniyet.setSelectedItem(yorum.memnuniyet);
        txtYorum.setText(yorum.yorumMetni);
        txtYorum.repaint();

        if (yorum.sticker != null) {
            int hedef = stickerSecenekleri.indexOf(yorum.sticker);
            if (hedef >= 0 && hedef < cmbSticker.getItemCount()) {
                cmbSticker.setSelectedIndex(hedef);
                stickerOnizlemeyiGuncelle(cmbSticker.getItemAt(hedef));
                yataySeciciVurgusunuGuncelle();
            } else {
                stickerSeciminiTemizle();
            }
        } else {
            stickerSeciminiTemizle();
        }

        btnEkle.setText("Güncelle");
        btnDuzenlemeIptal.setVisible(true);
        txtYorum.requestFocusInWindow();
    }

    private void duzenlemeyiIptalEt() {
        duzenlenenYorum = null;
        btnEkle.setText("Yorum Ekle");
        btnDuzenlemeIptal.setVisible(false);
        txtYorum.setText("");
        txtYorum.repaint();
        stickerSeciminiTemizle();
    }

    private boolean yorumSilmeYetkisiVarMi(YorumKaydi yorum) {
        if (aktifKullanici == null || yorum == null) return false;
        if ("Yönetici".equalsIgnoreCase(aktifKullanici.getRol())) return true;
        String yorumSahibi = yorum.sahibiKullaniciAdi;
        String aktifKullaniciAdi = aktifKullanici.getKullaniciAdi();
        return yorumSahibi != null && aktifKullaniciAdi != null
                && yorumSahibi.equalsIgnoreCase(aktifKullaniciAdi);
    }

    private void yorumSil(YorumKaydi yorum) {
        if (!yorumSilmeYetkisiVarMi(yorum)) {
            AcilirBildirim.goster(this, "Yetki Yok",
                    "Başka kullanıcıların yorumlarını yalnızca yönetici silebilir.",
                    AcilirBildirim.Tur.UYARI);
            return;
        }
        int onay = JOptionPane.showConfirmDialog(
                this,
                "Bu yorumu silmek istediğinize emin misiniz?",
                "Yorumu Sil",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (onay == JOptionPane.YES_OPTION) {
            if (duzenlenenYorum == yorum) {
                duzenlemeyiIptalEt();
            }
            yorumlar.remove(yorum);
            yorumListesiniGuncelle();
            temaUygula();
            yorumlariPersistEt();
        }
    }

    private void kartGenislikleriniAyarla() {
        int mevcutGenislik = anaKaydirmaPaneli != null ? anaKaydirmaPaneli.getViewport().getWidth() : getWidth();
        if (mevcutGenislik <= 0) {
            mevcutGenislik = 960;
        }
        int yeniSutun = mevcutGenislik >= 740 ? 3 : (mevcutGenislik >= 520 ? 2 : 1);
        int yatayBosluk = 20 + 10 * (yeniSutun - 1);
        int yeniKartGenislik = Math.max(190, (mevcutGenislik - yatayBosluk) / yeniSutun);

        boolean degisti = (yeniSutun != sonSutunSayisi) || (Math.abs(yeniKartGenislik - sonKartGenislik) > 4);
        sonSutunSayisi = yeniSutun;
        sonKartGenislik = yeniKartGenislik;

        if (degisti) {
            yorumIzgaraPanel.setLayout(new GridLayout(0, sonSutunSayisi, 10, 10));
            yorumListesiniGuncelle();
        }
    }

    private void yorumKaydetVeyaGuncelle() {
        String ad = txtAd.getText() == null ? "" : txtAd.getText().trim();
        if (ad.isEmpty()) {
            ad = "Misafir";
        }
        int yildiz = cmbYildiz.getSelectedItem() instanceof Integer i ? i : 5;
        String memnuniyet = (String) cmbMemnuniyet.getSelectedItem();
        StickerSecenegi sticker = (StickerSecenegi) cmbSticker.getSelectedItem();
        String metin = txtYorum.getText() == null ? "" : txtYorum.getText().trim();
        if (metin.isEmpty()) {
            metin = "Memnuniyet yorumu paylaşıldı.";
        }

        if (duzenlenenYorum != null) {
            duzenlenenYorum.ad = ad;
            duzenlenenYorum.yildiz = yildiz;
            duzenlenenYorum.memnuniyet = memnuniyet != null ? memnuniyet : "Memnunum";
            duzenlenenYorum.sticker = sticker;
            duzenlenenYorum.yorumMetni = metin;
            duzenlemeyiIptalEt();
        } else {
            yorumlar.add(new YorumKaydi(
                    ad,
                    yildiz,
                    memnuniyet != null ? memnuniyet : "Memnunum",
                    sticker,
                    metin,
                    LocalDateTime.now(),
                    aktifKullanici == null ? null : aktifKullanici.getKullaniciAdi()
            ));
            txtYorum.setText("");
            txtYorum.repaint();
            stickerSeciminiTemizle();
        }

        yorumListesiniGuncelle();
        temaUygula();
        yorumlariPersistEt();
    }

    private void yorumlariPersistEt() {
        UygulamaVerisi veri = VeriDeposu.veriGetir();
        veri.getYorumlar().clear();
        for (YorumKaydi yorum : yorumlar) {
            StickerSecenegi sticker = yorum.sticker;
            veri.getYorumlar().add(new model.YorumKaydi(
                    yorum.ad,
                    yorum.yildiz,
                    yorum.memnuniyet,
                    sticker == null ? null : sticker.baslik,
                    sticker == null ? null : sticker.ifadeMetni,
                    sticker != null && sticker.kaynakDosya != null
                            ? sticker.kaynakDosya.getName() : null,
                    sticker != null && sticker.gorselMi,
                    sticker == null || sticker.bosMu,
                    yorum.yorumMetni,
                    yorum.tarihSaat,
                    yorum.sahibiKullaniciAdi
            ));
        }
        veri.yorumlarBaslangicYuklendi();
        try {
            VeriDeposu.kaydet();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Yorum kaydedilemedi: " + ex.getMessage(),
                    "Veri Kaydetme Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void yorumListesiniGuncelle() {
        List<YorumKaydi> sirali = new ArrayList<>(yorumlar);
        String yildizFiltresi = (String) cmbYildizFiltresi.getSelectedItem();
        if (yildizFiltresi != null && !"Tüm Puanlar".equals(yildizFiltresi)) {
            int seciliYildiz = Integer.parseInt(yildizFiltresi.substring(0, 1));
            sirali.removeIf(yorum -> yorum.yildiz != seciliYildiz);
        }
        String secim = (String) cmbSirala.getSelectedItem();

        Comparator<YorumKaydi> karsilastirici;
        if ("En Yüksek Puan".equals(secim)) {
            karsilastirici = Comparator.comparingInt((YorumKaydi y) -> y.yildiz).reversed()
                    .thenComparing(y -> y.tarihSaat, Comparator.reverseOrder());
        } else if ("En Düşük Puan".equals(secim)) {
            karsilastirici = Comparator.comparingInt((YorumKaydi y) -> y.yildiz)
                    .thenComparing(y -> y.tarihSaat, Comparator.reverseOrder());
        } else if ("Memnuniyete Göre".equals(secim)) {
            karsilastirici = Comparator.comparingInt(YorumKaydi::memnuniyetPuani).reversed()
                    .thenComparing(y -> y.tarihSaat, Comparator.reverseOrder());
        } else {
            karsilastirici = Comparator.comparing(y -> y.tarihSaat, Comparator.reverseOrder());
        }
        sirali.sort(karsilastirici);

        yorumIzgaraPanel.removeAll();
        for (YorumKaydi y : sirali) {
            yorumIzgaraPanel.add(yorumKutusuOlustur(y, sonKartGenislik));
        }

        int kalan = sirali.size() % sonSutunSayisi;
        if (kalan != 0 && sirali.size() > sonSutunSayisi) {
            int eksik = sonSutunSayisi - kalan;
            for (int i = 0; i < eksik; i++) {
                JPanel bos = new JPanel();
                bos.setOpaque(false);
                yorumIzgaraPanel.add(bos);
            }
        }

        ortalamaPuaniGuncelle();
        puanDagiliminiGuncelle();
        yorumIzgaraPanel.revalidate();
        yorumIzgaraPanel.repaint();
    }

    private void puanDagiliminiGuncelle() {
        int toplam = yorumlar.size();
        for (int puan = 5; puan >= 1; puan--) {
            int adet = 0;
            for (YorumKaydi yorum : yorumlar) {
                if (yorum.yildiz == puan) adet++;
            }
            JProgressBar cubuk = puanDagilimiCubuklari.get(puan);
            JLabel sayi = puanDagilimiSayilari.get(puan);
            if (cubuk != null) {
                cubuk.setMaximum(Math.max(1, toplam));
                cubuk.setValue(adet);
                cubuk.setBackground(TemaYoneticisi.kartIkincil());
                cubuk.setToolTipText(adet + " / " + toplam + " yorum");
            }
            if (sayi != null) {
                int yuzde = toplam == 0 ? 0 : (int) Math.round(adet * 100.0 / toplam);
                sayi.setText(adet + " (" + yuzde + "%)");
            }
        }
    }

    private Component yorumKutusuOlustur(YorumKaydi y, int kutuGenislik) {
        Color durumRenk = switch (y.memnuniyet) {
            case "Çok Memnunum", "Memnunum" -> RENK_MEMNUN;
            case "Orta" -> RENK_ORTA;
            default -> RENK_DUSUK;
        };
        Color durumMetinRengi = switch (y.memnuniyet) {
            case "Çok Memnunum", "Memnunum" -> TemaYoneticisi.durumYesilMetin();
            case "Orta" -> TemaYoneticisi.durumTurkuazMetin();
            default -> TemaYoneticisi.durumKirmiziMetin();
        };

        boolean stickerVar = y.sticker != null && !y.sticker.bosMu();
        boolean gorselSticker = stickerVar && y.sticker.gorselMi();
        int temelKutuYuksekligi = gorselSticker ? 338 : (stickerVar ? 282 : 182);

        KartPanelTasarimi kutu = new KartPanelTasarimi(new BorderLayout(0, 6));
        kutu.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(durumRenk, 2, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        kutu.setOzelKenarlikRengi(durumRenk);

        JPanel ustBilgi = new JPanel(new BorderLayout(4, 3));
        ustBilgi.setOpaque(false);

        JPanel adVeButonlar = new JPanel(new BorderLayout(4, 0));
        adVeButonlar.setOpaque(false);

        JLabel lblAd = new JLabel(y.ad);
        lblAd.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAd.setForeground(TemaYoneticisi.birincilMetin());

        JPanel islemButonlari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        islemButonlari.setOpaque(false);

        ButonTasarimi btnGuncelle = new ButonTasarimi("Düzenle", RENK_GUNCELLE);
        btnGuncelle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnGuncelle.setBorder(new EmptyBorder(3, 7, 3, 7));
        btnGuncelle.setPreferredSize(new Dimension(76, 26));
        btnGuncelle.addActionListener(e -> duzenlemeyeBasla(y));

        ButonTasarimi btnSil = new ButonTasarimi("Sil", RENK_IPTAL);
        btnSil.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnSil.setBorder(new EmptyBorder(3, 7, 3, 7));
        btnSil.setText("Sil");
        btnSil.setHorizontalAlignment(SwingConstants.CENTER);
        btnSil.setPreferredSize(new Dimension(58, 28));
        btnSil.setMinimumSize(new Dimension(58, 28));
        btnSil.setToolTipText("Yorumu sil");
        btnSil.addActionListener(e -> yorumSil(y));

        islemButonlari.add(btnGuncelle);
        if (yorumSilmeYetkisiVarMi(y)) {
            islemButonlari.add(btnSil);
        }

        adVeButonlar.add(lblAd, BorderLayout.CENTER);
        adVeButonlar.add(islemButonlari, BorderLayout.EAST);

        JPanel puanSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        puanSatiri.setOpaque(false);
        puanSatiri.add(yildizCubuguOlustur(y.yildiz));

        JLabel lblDurum = new JLabel(
                "<html>(" + y.yildiz + "/5) • <span style='color:" + renkHex(durumMetinRengi) + "'><b>"
                        + html(y.memnuniyet) + "</b></span> • <small><span style='color:"
                        + renkHex(TemaYoneticisi.ikincilMetin()) + "'>"
                        + y.tarihSaat.format(TARIH_FORMATI) + "</span></small></html>"
        );
        lblDurum.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblDurum.setForeground(TemaYoneticisi.ikincilMetin());
        puanSatiri.add(lblDurum);

        ustBilgi.add(adVeButonlar, BorderLayout.NORTH);
        ustBilgi.add(puanSatiri, BorderLayout.CENTER);

        // Sağdan taşmayan, satır kaydırmalı yorum metni alanı
        JTextArea txtYorumMetni = new JTextArea(y.yorumMetni);
        txtYorumMetni.setEditable(false);
        txtYorumMetni.setOpaque(false);
        txtYorumMetni.setLineWrap(true);
        txtYorumMetni.setWrapStyleWord(true);
        txtYorumMetni.setFocusable(false);
        txtYorumMetni.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtYorumMetni.setForeground(TemaYoneticisi.birincilMetin());
        txtYorumMetni.setBorder(new EmptyBorder(2, 0, 2, 0));
        int yorumSatirlari = yorumSatirSayisi(y.yorumMetni, txtYorumMetni.getFont(),
                Math.max(100, kutuGenislik - 54));
        int yorumYuksekligi = yorumSatirlari * txtYorumMetni.getFontMetrics(txtYorumMetni.getFont()).getHeight() + 4;
        int ekYukseklik = Math.max(0, yorumYuksekligi - 82);
        kutu.setPreferredSize(new Dimension(kutuGenislik, temelKutuYuksekligi + ekYukseklik));

        kutu.add(ustBilgi, BorderLayout.NORTH);
        kutu.add(txtYorumMetni, BorderLayout.CENTER);

        if (stickerVar) {
            int icGenislik = Math.max(140, kutuGenislik - 28);
            JLabel lblBuyukStickerKutu = new JLabel();
            lblBuyukStickerKutu.setHorizontalAlignment(SwingConstants.CENTER);
            lblBuyukStickerKutu.setVerticalAlignment(SwingConstants.CENTER);
            lblBuyukStickerKutu.setToolTipText(y.sticker.baslik() + " — Büyütmek için tıkla");
            lblBuyukStickerKutu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            lblBuyukStickerKutu.setOpaque(!gorselSticker);
            if (!gorselSticker) {
                lblBuyukStickerKutu.setBackground(TemaYoneticisi.panelLavanta());
            }
            lblBuyukStickerKutu.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(RENK_STICKER_CERCEVE, 2, true),
                    new EmptyBorder(6, 8, 6, 8)
            ));

            if (gorselSticker) {
                lblBuyukStickerKutu.setPreferredSize(new Dimension(icGenislik, 190));
                lblBuyukStickerKutu.setIcon(y.sticker.kartIkonu(kutuGenislik));
            } else {
                lblBuyukStickerKutu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                lblBuyukStickerKutu.setPreferredSize(new Dimension(icGenislik, 130));
                lblBuyukStickerKutu.setIcon(y.sticker.emojiIkonu(72));
                lblBuyukStickerKutu.setText(y.sticker.baslik());
                lblBuyukStickerKutu.setHorizontalTextPosition(SwingConstants.CENTER);
                lblBuyukStickerKutu.setVerticalTextPosition(SwingConstants.BOTTOM);
            }

            final StickerSecenegi tiklananSticker = y.sticker;
            lblBuyukStickerKutu.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        stickerBuyukPencereAc(tiklananSticker);
                    }
                }
            });

            kutu.add(lblBuyukStickerKutu, BorderLayout.SOUTH);
        }

        return kutu;
    }

    private static int yorumSatirSayisi(String metin, Font font, int satirGenisligi) {
        if (metin == null || metin.isEmpty()) return 1;

        FontRenderContext baglam = new FontRenderContext(null, true, true);
        int toplamSatir = 0;
        for (String paragraf : metin.split("\\R", -1)) {
            if (paragraf.isEmpty()) {
                toplamSatir++;
                continue;
            }
            AttributedString bicimliMetin = new AttributedString(paragraf);
            bicimliMetin.addAttribute(TextAttribute.FONT, font);
            LineBreakMeasurer olcer = new LineBreakMeasurer(bicimliMetin.getIterator(), baglam);
            while (olcer.getPosition() < paragraf.length()) {
                olcer.nextLayout(satirGenisligi);
                toplamSatir++;
            }
        }
        return Math.max(1, toplamSatir);
    }

    private JPanel yildizCubuguOlustur(int puan) {
        int doluAdet = Math.max(0, Math.min(5, puan));
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int adim = 15;
                int merkezY = getHeight() / 2;
                for (int i = 0; i < 5; i++) {
                    int cx = i * adim + 7;
                    Polygon yildiz = yildizSekli(cx, merkezY, 6.2, 2.7);
                    if (i < doluAdet) {
                        g2.setColor(RENK_YILDIZ);
                        g2.fill(yildiz);
                    } else {
                        g2.setColor(TemaYoneticisi.ikincilMetin());
                        g2.draw(yildiz);
                    }
                }
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(78, 16));
        return panel;
    }

    private static Polygon yildizSekli(double cx, double cy, double disYaricap, double icYaricap) {
        int[] x = new int[10];
        int[] y = new int[10];
        double aci = -Math.PI / 2.0;
        double adim = Math.PI / 5.0;
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? disYaricap : icYaricap;
            x[i] = (int) Math.round(cx + Math.cos(aci) * r);
            y[i] = (int) Math.round(cy + Math.sin(aci) * r);
            aci += adim;
        }
        return new Polygon(x, y, 10);
    }

    public void temaUygula() {
        Point eskiKaydirmaKonumu = anaKaydirmaPaneli == null
                ? null : anaKaydirmaPaneli.getViewport().getViewPosition();
        Color metin = TemaYoneticisi.birincilMetin();
        Color ikincil = TemaYoneticisi.ikincilMetin();

        lblBaslik.setForeground(metin);
        lblAltBilgi.setForeground(ikincil);
        lblOrtalamaPuan.setForeground(TemaYoneticisi.durumAltinMetin());
        lblOrtalamaPuan.setBackground(TemaYoneticisi.panelAmber());
        lblPuanDagilimiBaslik.setForeground(metin);
        lblSiralaEtiket.setForeground(metin);

        cmbYildizFiltresi.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbYildizFiltresi.setForeground(metin);
        cmbSirala.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbSirala.setForeground(metin);
        puanDagilimiEtiketleri.values().forEach(etiket -> etiket.setForeground(ikincil));
        puanDagilimiSayilari.values().forEach(adet -> adet.setForeground(metin));

        lblAdEtiket.setForeground(metin);
        lblYildizEtiket.setForeground(metin);
        lblMemnuniyetEtiket.setForeground(metin);
        lblStickerEtiket.setForeground(metin);
        lblYorumEtiket.setForeground(metin);
        lblStickerOnizleme.setForeground(metin);

        txtAd.temaUygula();
        yorumAlaniTemasiUygula();

        cmbYildiz.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbYildiz.setForeground(metin);
        cmbMemnuniyet.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbMemnuniyet.setForeground(metin);
        cmbSticker.setBackground(TemaYoneticisi.inputArkaPlan());
        cmbSticker.setForeground(metin);

        btnPuanDagilimi.setTemelRenk(TemaYoneticisi.anaVurgu());
        btnStickerIptal.setTemelRenk(RENK_IPTAL);

        btnDuzenlemeIptal.setBackground(TemaYoneticisi.inputArkaPlan());
        btnDuzenlemeIptal.setForeground(metin);

        stickerOnizlemeyiGuncelle((StickerSecenegi) cmbSticker.getSelectedItem());
        ortalamaPuaniGuncelle();
        yataySeciciKutulariniOlustur();
        yorumListesiniGuncelle();
        if (eskiKaydirmaKonumu != null) {
            SwingUtilities.invokeLater(() -> {
                if (anaKaydirmaPaneli == null) return;
                var gorunum = anaKaydirmaPaneli.getViewport();
                Dimension gorunumBoyutu = gorunum.getExtentSize();
                Dimension icerikBoyutu = gorunum.getViewSize();
                int maxX = Math.max(0, icerikBoyutu.width - gorunumBoyutu.width);
                int maxY = Math.max(0, icerikBoyutu.height - gorunumBoyutu.height);
                gorunum.setViewPosition(new Point(
                        Math.min(eskiKaydirmaKonumu.x, maxX),
                        Math.min(eskiKaydirmaKonumu.y, maxY)
                ));
            });
        }
        btnStickerEkle.repaint();
        btnEkle.repaint();
        repaint();
    }

    private void yorumAlaniTemasiUygula() {
        txtYorum.setBackground(TemaYoneticisi.inputArkaPlan());
        txtYorum.setForeground(TemaYoneticisi.birincilMetin());
        txtYorum.setCaretColor(TemaYoneticisi.birincilMetin());
        yorumAlaniKenarliginiGuncelle();
        txtYorum.repaint();
    }

    private void yorumAlaniKenarliginiGuncelle() {
        Color kenarlik = txtYorum.isFocusOwner()
                ? TemaYoneticisi.anaVurgu() : TemaYoneticisi.kartKenarlik();
        txtYorum.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(kenarlik, txtYorum.isFocusOwner() ? 2 : 1, true),
                new EmptyBorder(6, 9, 6, 9)
        ));
    }

    private void yorumAlaniSatirlariniAyarla() {
        int genislik = txtYorum.getWidth() - txtYorum.getInsets().left - txtYorum.getInsets().right;
        if (genislik <= 0) {
            genislik = txtYorum.getColumns() * txtYorum.getFontMetrics(txtYorum.getFont()).charWidth('m');
        }
        int satirSayisi = Math.max(2, yorumSatirSayisi(txtYorum.getText(), txtYorum.getFont(), genislik));
        if (txtYorum.getRows() != satirSayisi) {
            txtYorum.setRows(satirSayisi);
            txtYorum.revalidate();
            formKart.revalidate();
            if (anaKaydirmaPaneli != null) {
                anaKaydirmaPaneli.revalidate();
            }
        }
    }

    private static String renkHex(Color c) {
        return "#" + String.format("%06X", c.getRGB() & 0xFFFFFF);
    }

    private static String html(String metin) {
        if (metin == null) return "";
        return metin.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}