package bilesenler;

import Tasarimlar.MetinKutusuTasarimi;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class MaskeliMetinKutusu extends MetinKutusuTasarimi {

    public enum MaskeTuru {
        TC_KIMLIK,   // 11 hane sadece rakam
        TELEFON,     // 0555 555 55 55 (11 hane rakam, 4-3-2-2 ayrık)
        TARIH,       // GG.AA.YYYY otomatik biçimlendirme
        SADECE_SAYI  // Yaş vb. alanlar için
    }

    public MaskeliMetinKutusu(MaskeTuru tur, String ipucu) {
        super(ipucu);
        ((AbstractDocument) getDocument()).setDocumentFilter(new MaskeFiltresi(tur));
    }

    private static class MaskeFiltresi extends DocumentFilter {
        private final MaskeTuru tur;

        public MaskeFiltresi(MaskeTuru tur) {
            this.tur = tur;
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            String mevcut = fb.getDocument().getText(0, fb.getDocument().getLength());
            String aday = mevcut.substring(0, offset) + (text == null ? "" : text) + mevcut.substring(offset + length);
            String bicimli = bicimlendir(aday);
            if (bicimli != null) {
                super.replace(fb, 0, fb.getDocument().getLength(), bicimli, attrs);
            }
        }

        @Override
        public void remove(FilterBypass fb, int offset, int length) throws BadLocationException {
            super.remove(fb, offset, length);
        }

        private String bicimlendir(String ham) {
            String rakamlar = ham.replaceAll("\\D", "");
            switch (tur) {
                case TC_KIMLIK:
                    return rakamlar.length() <= 11 ? rakamlar : null;
                case SADECE_SAYI:
                    return rakamlar.length() <= 3 ? rakamlar : null;
                case TELEFON:
                    // 11 hane: 0555 555 55 55 (indeks 4, 7, 9 sonrası boşluk)
                    if (rakamlar.length() > 11) return null;
                    StringBuilder tel = new StringBuilder();
                    for (int i = 0; i < rakamlar.length(); i++) {
                        if (i == 4 || i == 7 || i == 9) {
                            tel.append(" ");
                        }
                        tel.append(rakamlar.charAt(i));
                    }
                    return tel.toString();
                case TARIH:
                    if (rakamlar.length() > 8) return null;
                    StringBuilder tarih = new StringBuilder();
                    for (int i = 0; i < rakamlar.length(); i++) {
                        if (i == 2 || i == 4) tarih.append(".");
                        tarih.append(rakamlar.charAt(i));
                    }
                    return tarih.toString();
                default:
                    return ham;
            }
        }
    }
}