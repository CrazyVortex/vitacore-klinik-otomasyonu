import model.Doktor;
import servis.AkilliAsistanServisi;

import java.util.List;

/** Harici servis veya veritabanı gerektirmeyen yerel asistan regresyon kontrolleri. */
public final class AkilliAsistanSelfTest {
    public static void main(String[] args) {
        List<Doktor> doktorlar = List.of(
                doktor("Selin Arslan", "Nöroloji", "Poliklinik 401"),
                doktor("Kerem Kaya", "Kardiyoloji", "Poliklinik 101"),
                doktor("Deniz Aksoy", "Ortopedi ve Travmatoloji", "Poliklinik 302")
        );
        AkilliAsistanServisi asistan = new AkilliAsistanServisi(doktorlar);

        AkilliAsistanServisi.Sonuc ilk = asistan.mesajIsle("Son günlerde başım ağrıyor");
        kontrol("Nöroloji".equals(ilk.getBrans()) && ilk.getYanit().contains("ne zamandır"),
                "Asistan nörolojik şikâyette takip sorusu sormalı.");

        AkilliAsistanServisi.Sonuc sonuc = asistan.mesajIsle("3 gündür");
        kontrol(sonuc.isOnerilenBransMevcut() && sonuc.getYanit().contains("Selin Arslan"),
                "Asistan ilgili branşın kayıtlı doktorunu göstermeli.");

        AkilliAsistanServisi.Sonuc kardiyoloji = new AkilliAsistanServisi(doktorlar)
                .mesajIsle("Ara ara kalbim çarpıyor");
        kontrol("Kardiyoloji".equals(kardiyoloji.getBrans()), "Çarpıntı kardiyolojiyle eşleşmeli.");

        AkilliAsistanServisi.Sonuc bolumBilgisi = new AkilliAsistanServisi(doktorlar)
                .mesajIsle("Kardiyoloji hangi hastalıklara bakar?");
        kontrol(bolumBilgisi.getYanit().contains("yüksek tansiyon")
                        && !bolumBilgisi.getYanit().contains("ne zamandır"),
                "Doğrudan bölüm bilgi sorusu takip sorusu yerine açıklama döndürmeli.");

        AkilliAsistanServisi.Sonuc ortopedi = new AkilliAsistanServisi(doktorlar)
                .mesajIsle("Dizim ağrıyor");
        kontrol("Ortopedi ve Travmatoloji".equals(ortopedi.getBrans()), "Diz ağrısı ortopediyle eşleşmeli.");

        AkilliAsistanServisi.Sonuc pediatri = new AkilliAsistanServisi(doktorlar)
                .mesajIsle("Çocuğumun ateşi var");
        kontrol("Çocuk Sağlığı ve Hastalıkları".equals(pediatri.getBrans()), "Çocuk şikâyeti pediatriyle eşleşmeli.");

        AkilliAsistanServisi.Sonuc dahiliye = new AkilliAsistanServisi(doktorlar)
                .mesajIsle("Midem bulanıyor");
        kontrol("Dahiliye".equals(dahiliye.getBrans()), "Mide yakınması dahiliyeyle eşleşmeli.");

        AkilliAsistanServisi.Sonuc acil = asistan.mesajIsle("Nefes alamıyorum");
        kontrol(acil.isAcil() && acil.getYanit().contains("112"),
                "Acil belirti durumunda 112 uyarısı gösterilmeli.");

        AkilliAsistanServisi ikinciAsistan = new AkilliAsistanServisi(doktorlar);
        ikinciAsistan.mesajIsle("Başım ağrıyor");
        AkilliAsistanServisi.Sonuc takipteAcil = ikinciAsistan.mesajIsle("Birden başladı ve çok şiddetli");
        kontrol(takipteAcil.isAcil(), "Takip yanıtındaki acil uyarı belirtileri de değerlendirilmelidir.");

        AkilliAsistanServisi.Sonuc bulunmayan = asistan.mesajIsle("Cildimde döküntü ve kaşıntı var");
        kontrol("Dermatoloji".equals(bulunmayan.getBrans()) && !bulunmayan.isOnerilenBransMevcut(),
                "Klinikte bulunmayan branşta hizmet varmış gibi gösterilmemeli.");

        AkilliAsistanServisi.Sonuc belirsiz = asistan.mesajIsle("Bir belirti fark ettim");
        kontrol(belirsiz.getBrans() == null,
                "Belirsiz cümle parçası yanlışlıkla branş eşleşmesine yol açmamalı.");

        System.out.println("AkilliAsistanSelfTest başarılı.");
    }

    private static Doktor doktor(String ad, String brans, String poliklinik) {
        return new Doktor(ad, ad.toLowerCase().replace(' ', '.'), "1234", "Uzm. Dr.", brans,
                poliklinik, true, "", "", "", "");
    }

    private static void kontrol(boolean kosul, String mesaj) {
        if (!kosul) throw new AssertionError(mesaj);
    }
}
