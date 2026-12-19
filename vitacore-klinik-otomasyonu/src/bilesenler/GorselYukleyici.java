package bilesenler;

import Tasarimlar.TemaYoneticisi;

import javax.swing.ImageIcon;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;

public class GorselYukleyici {
    private static final Map<String, BufferedImage> ONBELLEK = new LinkedHashMap<>();

    public static ImageIcon ekranaSigdirIkonYukle(String dosyaAdi, int maxGenislik, int maxYukseklik) {
        BufferedImage kaynak = orijinalGorselGetir(dosyaAdi);
        if (kaynak == null) return null;

        double oran = Math.min(1.0, Math.min(
                (double) maxGenislik / kaynak.getWidth(),
                (double) maxYukseklik / kaynak.getHeight()
        ));
        if (oran >= 1.0) return new ImageIcon(kaynak);

        int genislik = Math.max(1, (int) Math.round(kaynak.getWidth() * oran));
        int yukseklik = Math.max(1, (int) Math.round(kaynak.getHeight() * oran));
        BufferedImage olcekli = new BufferedImage(genislik, yukseklik, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = olcekli.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(kaynak, 0, 0, genislik, yukseklik, null);
        g2.dispose();
        return new ImageIcon(olcekli);
    }

    public static ImageIcon ikonYukle(String dosyaAdi, int genislik, int yukseklik, String yedekMetin) {
        BufferedImage kaynak = orijinalGorselGetir(dosyaAdi);
        if (kaynak == null) {
            return yedekIkonOlustur(genislik, yukseklik, yedekMetin != null ? yedekMetin : dosyaAdi);
        }

        int hedefW = Math.max(16, genislik);
        int hedefH = Math.max(16, yukseklik);

        double oranW = (double) hedefW / kaynak.getWidth();
        double oranH = (double) hedefH / kaynak.getHeight();
        double oran = Math.min(oranW, oranH);

        int cizW = Math.max(1, (int) Math.round(kaynak.getWidth() * oran));
        int cizH = Math.max(1, (int) Math.round(kaynak.getHeight() * oran));

        BufferedImage tuval = new BufferedImage(hedefW, hedefH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = tuval.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = (hedefW - cizW) / 2;
        int y = (hedefH - cizH) / 2;
        g2.drawImage(kaynak, x, y, cizW, cizH, null);
        g2.dispose();

        return new ImageIcon(tuval);
    }

    public static ImageIcon tamAlanIkonYukle(String dosyaAdi, int genislik, int yukseklik, String yedekMetin) {
        BufferedImage kaynak = orijinalGorselGetir(dosyaAdi);
        if (kaynak == null) {
            return yedekIkonOlustur(genislik, yukseklik, yedekMetin != null ? yedekMetin : dosyaAdi);
        }

        int hedefW = Math.max(16, genislik);
        int hedefH = Math.max(16, yukseklik);

        double oran = Math.max((double) hedefW / kaynak.getWidth(), (double) hedefH / kaynak.getHeight());
        int olcekW = Math.max(1, (int) Math.round(kaynak.getWidth() * oran));
        int olcekH = Math.max(1, (int) Math.round(kaynak.getHeight() * oran));

        Image olcekli = kaynak.getScaledInstance(olcekW, olcekH, Image.SCALE_SMOOTH);
        BufferedImage tuval = new BufferedImage(hedefW, hedefH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = tuval.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = (hedefW - olcekW) / 2;
        int y = (hedefH - olcekH) / 2;
        g2.drawImage(olcekli, x, y, null);
        g2.dispose();

        return new ImageIcon(tuval);
    }

    private static BufferedImage orijinalGorselGetir(String dosyaAdi) {
        if (dosyaAdi == null || dosyaAdi.isBlank()) return null;
        String temizAd = new File(dosyaAdi).getName();

        if (ONBELLEK.containsKey(temizAd)) {
            return ONBELLEK.get(temizAd);
        }

        String[] classpathAdaylari = {
                "/images/" + temizAd,
                "/" + temizAd,
                "images/" + temizAd,
                temizAd
        };

        for (String yol : classpathAdaylari) {
            URL url = GorselYukleyici.class.getResource(yol);
            if (url != null) {
                Image img = new ImageIcon(url).getImage();
                BufferedImage buf = imageToBuffered(img);
                if (buf != null) {
                    ONBELLEK.put(temizAd, buf);
                    return buf;
                }
            }
        }

        String[] dosyaAdaylari = {
                "src/images/" + temizAd,
                "VitaCoreKlinik/src/images/" + temizAd,
                "out/production/VitaCoreKlinik/images/" + temizAd,
                "VitaCoreKlinik/out/production/VitaCoreKlinik/images/" + temizAd,
                "images/" + temizAd
        };

        for (String dosyaYolu : dosyaAdaylari) {
            File f = new File(dosyaYolu);
            if (f.exists() && f.isFile()) {
                Image img = new ImageIcon(f.getAbsolutePath()).getImage();
                BufferedImage buf = imageToBuffered(img);
                if (buf != null) {
                    ONBELLEK.put(temizAd, buf);
                    return buf;
                }
            }
        }

        return null;
    }

    private static BufferedImage imageToBuffered(Image img) {
        if (img == null) return null;
        int w = img.getWidth(null);
        int h = img.getHeight(null);
        if (w <= 0 || h <= 0) return null;

        BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = bi.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.drawImage(img, 0, 0, w, h, null);
        g2.dispose();
        return bi;
    }

    private static ImageIcon yedekIkonOlustur(int w, int h, String metin) {
        int gw = Math.max(32, w);
        int gh = Math.max(24, h);
        BufferedImage bi = new BufferedImage(gw, gh, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = bi.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(TemaYoneticisi.inputArkaPlan());
        g2.fillRoundRect(0, 0, gw, gh, 12, 12);
        g2.setColor(TemaYoneticisi.anaVurgu());
        g2.drawRoundRect(1, 1, gw - 2, gh - 2, 12, 12);

        g2.setColor(TemaYoneticisi.birincilMetin());
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        FontMetrics fm = g2.getFontMetrics();
        String kisa = metin.length() > 18 ? metin.substring(0, 15) + "..." : metin;
        int tx = (gw - fm.stringWidth(kisa)) / 2;
        int ty = (gh + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(kisa, Math.max(4, tx), Math.max(fm.getAscent() + 2, ty));
        g2.dispose();
        return new ImageIcon(bi);
    }
}