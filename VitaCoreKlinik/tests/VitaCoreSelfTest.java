import model.Hasta;
import model.Kullanici;
import model.Randevu;
import arayuz.RaporPaneli;
import arayuz.RandevuHastaPaneli;
import servis.IslemGecmisiServisi;
import servis.KlinikServisi;
import servis.KimlikDogrulamaServisi;
import servis.RandevuServisi;
import servis.RaporServisi;
import servis.VeriDeposu;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Maven/JUnit gerektirmeyen, ayrı süreçlerde kalıcı veri kontrolü yapan regresyon testi. */
public final class VitaCoreSelfTest {
    public static void main(String[] args) {
        switch (args[0]) {
            case "write": yazmaSenaryosu(); break;
            case "read": okumaSenaryosu(false); break;
            case "recover": okumaSenaryosu(true); break;
            case "corrupt": bozukDosyaSenaryosu(); break;
            default: throw new IllegalArgumentException("write veya read parametresi gerekli.");
        }
        System.out.println("VitaCore " + args[0] + " senaryosu başarılı.");
    }

    private static void yazmaSenaryosu() {
        assertTrue(RandevuServisi.tcKimlikGecerliMi("10000000146"), "Geçerli T.C. reddedildi");
        assertTrue(!RandevuServisi.tcKimlikGecerliMi("10000000147"), "Hatalı kontrol basamağı kabul edildi");
        RandevuServisi randevular = new RandevuServisi();
        assertTrue(new RaporPaneli(randevular) != null, "Rapor paneli başlatılamadı");
        assertTrue("NORMAL".equals(randevular.aciliyetHesapla(32, "Genel kontrol")), "Normal triaj sınıfı değişti");
        assertTrue("KRİTİK".equals(randevular.aciliyetHesapla(32, "Nefes darlığı")), "Kritik triaj kuralı çalışmadı");
        KimlikDogrulamaServisi hesaplar = new KimlikDogrulamaServisi();
        Hasta hasta = hesaplar.hastaKaydet("Test Hasta", "test.patient", "pass123", "10000000214",
                32, "05551112233", "Yok");
        assertTrue(hasta != null, "Hasta hesabı oluşturulamadı");
        assertTrue(new RandevuHastaPaneli(hasta, randevular, new KlinikServisi()) != null,
                "Hasta randevu/geçmiş paneli başlatılamadı");
        assertThrows(() -> hesaplar.sifreGuncelle("Hasta", "test.patient", "10000000214", "05550000000", "newpass"),
                "Yanlış kurtarma telefonu kabul edildi");
        hesaplar.sifreGuncelle("Hasta", "test.patient", "10000000214", "05551112233", "newpass");

        String tarih = LocalDate.now().plusDays(8).format(DateTimeFormatter.ofPattern("dd.MM.uuuu"));
        Randevu randevu = randevular.randevuEkle("10000000214", "Test Hasta", 32, "05551112233", "Yok",
                "Kardiyoloji", "Uzm. Dr. Kerem Kaya", tarih + " 16:00", "Rutin kontrol", "Beklemede");
        assertThrows(() -> randevular.randevuEkle("10000000214", "Test Hasta", 32, "05551112233", "Yok",
                "Kardiyoloji", "Uzm. Dr. Kerem Kaya", tarih + " 16:15", "Rutin kontrol", "Beklemede"),
                "Çakışan randevu kabul edildi");
        List<Randevu> gunRaporu = RaporServisi.tarihAraliginda(randevular.getTumRandevular(),
                LocalDate.now().plusDays(8), LocalDate.now().plusDays(8));
        assertTrue(gunRaporu.size() == 1, "Tarih filtreli rapor hatalı");
        assertTrue(RaporServisi.ozet(gunRaporu).doktorYogunlugu.size() == 1, "Doktor yoğunluğu özeti hatalı");
        assertTrue(!RaporServisi.csvSatirlari(gunRaporu).contains("10000000214"), "CSV raporunda kimlik bilgisi sızdı");
        randevular.muayeneKaydet(randevu.getRandevuNo(), "Örnek tanı", "Kontrol bulgusu", "Takip planı", "Test Doktor");
        new KlinikServisi().mesajKaydet("Test Hasta", "Hasta Danışma", "Test konusu", "Test mesajı");
        IslemGecmisiServisi.kaydet("Test Hasta", "Hasta", "Test kaydı", randevu.getRandevuNo());
        assertTrue(!IslemGecmisiServisi.tumKayitlariGetir().isEmpty(), "İşlem geçmişine kayıt eklenemedi");
    }

    private static void okumaSenaryosu(boolean yedekBekleniyor) {
        VeriDeposu.veriGetir();
        assertTrue(VeriDeposu.yedektenGeriYuklendi() == yedekBekleniyor,
                "Yedekten kurtarma durumu beklenenle uyuşmuyor");
        KimlikDogrulamaServisi hesaplar = new KimlikDogrulamaServisi();
        Kullanici kullanici = hesaplar.girisYap("Hasta", "test.patient", "newpass");
        assertTrue(kullanici instanceof Hasta, "Kaydedilen hesap geri yüklenemedi");
        RandevuServisi randevular = new RandevuServisi();
        List<Randevu> bulunan = randevular.filtrele("Test Hasta", "Tümü", "Tümü", false);
        assertTrue(bulunan.stream().anyMatch(r -> r.getTarihSaat().contains("16:00")
                        && "Örnek tanı".equals(r.getTani()) && "Tamamlandı".equals(r.getDurum())),
                "Randevu yeniden başlatma sonrası bulunamadı");
        assertTrue(new KlinikServisi().getMesajlar().stream().anyMatch(m -> "Test konusu".equals(m.getKonu())),
                "İletişim mesajı yeniden başlatma sonrası bulunamadı");
        assertTrue(IslemGecmisiServisi.tumKayitlariGetir().stream().anyMatch(k -> "Test kaydı".equals(k.getIslem())),
                "İşlem geçmişi yeniden başlatma sonrası bulunamadı");
        VeriDeposu.kaydet();
    }

    private static void bozukDosyaSenaryosu() {
        java.nio.file.Path anaDosya = java.nio.file.Path.of(System.getProperty("user.home"),
                ".vitacore-klinik", "vitacore.db");
        try { java.nio.file.Files.writeString(anaDosya, "gecersiz veri"); }
        catch (java.io.IOException ex) { throw new AssertionError("Test verisi bozulamadı", ex); }
    }

    private static void assertTrue(boolean kosul, String mesaj) {
        if (!kosul) throw new AssertionError(mesaj);
    }

    private static void assertThrows(Runnable islem, String mesaj) {
        try { islem.run(); }
        catch (IllegalArgumentException beklenen) { return; }
        throw new AssertionError(mesaj);
    }
}
