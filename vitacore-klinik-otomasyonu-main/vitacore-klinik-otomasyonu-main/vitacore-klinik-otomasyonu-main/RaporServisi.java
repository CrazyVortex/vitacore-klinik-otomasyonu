package servis;

import model.Randevu;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public final class RaporServisi {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.uuuu HH:mm");
    private RaporServisi() { }

    public static List<Randevu> tarihAraliginda(List<Randevu> tumu, LocalDate baslangic, LocalDate bitis) {
        if (baslangic == null || bitis == null || baslangic.isAfter(bitis)) {
            throw new IllegalArgumentException("Başlangıç tarihi bitiş tarihinden sonra olamaz.");
        }
        List<Randevu> sonuc = new ArrayList<>();
        for (Randevu r : tumu) {
            try {
                LocalDate tarih = LocalDateTime.parse(r.getTarihSaat(), FORMAT).toLocalDate();
                if (!tarih.isBefore(baslangic) && !tarih.isAfter(bitis)) sonuc.add(r);
            } catch (DateTimeParseException ignored) { }
        }
        return sonuc;
    }

    public static Ozet ozet(List<Randevu> kayitlar) {
        int kritik = 0, yuksek = 0, orta = 0, normal = 0, tamamlandi = 0, beklemede = 0, iptal = 0;
        Map<String, Integer> doktorYogunlugu = new LinkedHashMap<>();
        for (Randevu r : kayitlar) {
            doktorYogunlugu.merge(r.getDoktorAdi(), 1, Integer::sum);
            switch (r.getAciliyetSeviyesi().toUpperCase(java.util.Locale.ROOT)) {
                case "KRİTİK": kritik++; break;
                case "YÜKSEK": yuksek++; break;
                case "ORTA": orta++; break;
                default: normal++;
            }
            if ("Tamamlandı".equalsIgnoreCase(r.getDurum())) tamamlandi++;
            else if ("Beklemede".equalsIgnoreCase(r.getDurum())) beklemede++;
            else if ("İptal Edildi".equalsIgnoreCase(r.getDurum())) iptal++;
        }
        return new Ozet(kayitlar.size(), kritik, yuksek, orta, normal, tamamlandi, beklemede, iptal, doktorYogunlugu);
    }

    public static List<Randevu> filtrele(List<Randevu> kayitlar, String brans, String durum) {
        List<Randevu> sonuc = new ArrayList<>();
        for (Randevu randevu : kayitlar) {
            boolean bransUyuyor = brans == null || brans.equals("Tüm Branşlar")
                    || brans.equalsIgnoreCase(randevu.getBrans());
            boolean durumUyuyor = durum == null || durum.equals("Tüm Durumlar")
                    || durum.equalsIgnoreCase(randevu.getDurum());
            if (bransUyuyor && durumUyuyor) sonuc.add(randevu);
        }
        return sonuc;
    }

    public static String csvSatirlari(List<Randevu> kayitlar) {
        StringBuilder csv = new StringBuilder(
                "Randevu No,Tarih Saat,Hasta,Branş,Doktor,Tanı,Muayene Bulguları," +
                "Tedavi Planı,Muayene Tarihi\r\n");
        for (Randevu r : kayitlar) {
            csv.append(csv(r.getRandevuNo())).append(',').append(csv(r.getTarihSaat())).append(',')
                    .append(csv(r.getHastaAdSoyad())).append(',').append(csv(r.getBrans())).append(',')
                    .append(csv(r.getDoktorAdi())).append(',').append(csv(r.getTani())).append(',')
                    .append(csv(r.getMuayeneNotu())).append(',').append(csv(r.getTedaviPlani())).append(',')
                    .append(csv(r.getMuayeneTarihi())).append("\r\n");
        }
        return csv.toString();
    }

    private static String csv(String deger) {
        String guvenli = deger == null ? "" : deger.replace("\"", "\"\"");
        return "\"" + guvenli + "\"";
    }

    public static final class Ozet {
        public final int toplam, kritik, yuksek, orta, normal, tamamlandi, beklemede, iptal;
        public final Map<String, Integer> doktorYogunlugu;
        private Ozet(int toplam, int kritik, int yuksek, int orta, int normal,
                     int tamamlandi, int beklemede, int iptal, Map<String, Integer> doktorYogunlugu) {
            this.toplam = toplam; this.kritik = kritik; this.yuksek = yuksek; this.orta = orta;
            this.normal = normal; this.tamamlandi = tamamlandi; this.beklemede = beklemede; this.iptal = iptal;
            this.doktorYogunlugu = java.util.Collections.unmodifiableMap(new LinkedHashMap<>(doktorYogunlugu));
        }
    }
}
