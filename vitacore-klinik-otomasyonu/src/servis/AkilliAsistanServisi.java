package servis;

import model.Doktor;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * İnternet bağlantısı veya harici yapay zekâ servisi gerektirmeyen, yerel kural tabanlı
 * poliklinik yönlendirme servisi. Tanı koymaz; yalnızca bölüm bilgisi sunar.
 */
public final class AkilliAsistanServisi {
    private final List<Doktor> doktorlar;
    private String bekleyenBrans;
    private String ilkSikayet;

    public AkilliAsistanServisi(KlinikServisi klinikServisi) {
        this(klinikServisi == null ? null : klinikServisi.getDoktorlar());
    }

    public AkilliAsistanServisi(List<Doktor> doktorlar) {
        if (doktorlar == null) throw new IllegalArgumentException("Doktor listesi boş olamaz.");
        this.doktorlar = List.copyOf(doktorlar);
    }

    public Sonuc mesajIsle(String mesaj) {
        if (mesaj == null || mesaj.trim().isEmpty()) {
            return new Sonuc("Mesajınızı yazabilir misiniz? Örneğin: 'Son günlerde sık sık başım ağrıyor.'", null, false, false, List.of());
        }

        String temizMesaj = mesaj.trim();
        String normal = normalize(temizMesaj);
        String acilKontrolMetni = bekleyenBrans == null
                ? normal : normalize((ilkSikayet == null ? "" : ilkSikayet) + " " + temizMesaj);

        if (acilBelirtiVarMi(acilKontrolMetni)) {
            sifirla();
            return new Sonuc(
                    "ACİL UYARI\n\nYazdığınız belirti acil değerlendirme gerektirebilir. Lütfen çevrenizden yardım isteyin ve 112 Acil Çağrı Merkezi'ni arayın ya da en yakın acil servise başvurun. Bu sohbeti sürdürmek için beklemeyin.\n\nVitaCore Akıllı Asistanı acil durumları teşhis edemez; güvenliğiniz için bu uyarıyı gösterir.",
                    null, true, false, List.of());
        }

        if (bekleyenBrans == null && bolumBilgisiSorusuMu(normal)) {
            Eslesme bilgiSorusu = eslestir(normal);
            if (bilgiSorusu != null) {
                if (!bilgiSorusu.klinikteVar) {
                    return new Sonuc("" + bilgiSorusu.brans + " bölümü hakkında bilgi: " + bilgiSorusu.aciklama
                            + " İlgilendiği konular: " + bilgiSorusu.ilgilendigi
                            + "\n\nBu branş şu anda VitaCore'un kayıtlı poliklinik/doktor listesinde bulunmuyor.",
                            bilgiSorusu.brans, false, false, List.of());
                }
                return bolumSonucuOlustur(bilgiSorusu.brans, null, null);
            }
        }

        if (bekleyenBrans != null) {
            Eslesme yeniEslesme = eslestir(normal);
            String yeniBrans = yeniEslesme == null ? null : yeniEslesme.brans;
            if (yeniBrans != null && !yeniBrans.isBlank()) bekleyenBrans = yeniBrans;
            String brans = bekleyenBrans;
            String sikayet = ilkSikayet;
            sifirla();
            return bolumSonucuOlustur(brans, sikayet, temizMesaj);
        }

        Eslesme eslesme = eslestir(normal);
        if (eslesme == null) {
            return new Sonuc(
                    "Şikâyetinizi henüz belirli bir poliklinikle eşleştiremedim. Biraz daha ayrıntı verebilir misiniz?\n\nÖrneğin; baş ağrısı veya baş dönmesi, çarpıntı veya tansiyon, diz-bel-eklem ağrısı, çocukta ateş, mide bulantısı veya halsizlik gibi belirtileri yazabilirsiniz.\n\nBelirti ani başladıysa, şiddetliyse ya da hızla kötüleşiyorsa asistanın yanıtını beklemeyin; acil tıbbi yardım alın.",
                    null, false, false, List.of());
        }

        if (!eslesme.klinikteVar) {
            return new Sonuc(
                    "Paylaştığınız belirti " + eslesme.brans + " bölümüyle ilişkili olabilir. " + eslesme.aciklama +
                            "\n\nAncak bu branş şu anda VitaCore'un kayıtlı poliklinik/doktor listesinde bulunmuyor. Randevu oluşturmadan önce klinik danışmasından hizmet ve yönlendirme bilgisini teyit edin.",
                    eslesme.brans, false, false, List.of());
        }

        bekleyenBrans = eslesme.brans;
        ilkSikayet = temizMesaj;
        return new Sonuc(
                "Anlattığınız şikâyet " + eslesme.brans + " bölümüyle ilişkili olabilir. Doğru yönlendirme için tek bir şey daha sorayım:\n\nBu şikâyet ne zamandır devam ediyor? (Örneğin: bugün başladı, 2-3 gündür, birkaç haftadır veya uzun süredir.)",
                eslesme.brans, false, false, List.of());
    }

    private Sonuc bolumSonucuOlustur(String brans, String sikayet, String ekBilgi) {
        Eslesme bilgi = bransBilgisi(brans);
        if (bilgi == null) {
            return new Sonuc("Bölüm bilgisine şu anda erişemedim. Lütfen klinik danışmasına başvurun.", null, false, false, List.of());
        }

        List<Doktor> uygunDoktorlar = new ArrayList<>();
        for (Doktor doktor : this.doktorlar) {
            if (doktor != null && doktor.getBrans() != null && doktor.getBrans().equalsIgnoreCase(brans)) {
                uygunDoktorlar.add(doktor);
            }
        }

        StringBuilder yanit = new StringBuilder();
        yanit.append("ÖNERİLEN BÖLÜM: ").append(bilgi.brans).append("\n\n")
                .append(bilgi.aciklama).append("\n\n")
                .append("Bu bölüm hangi konularla ilgilenir?\n")
                .append(bilgi.ilgilendigi).append("\n\n")
                .append("Paylaştığınız şikâyet: ").append(sikayet).append("\n")
                .append("Ek bilginiz: ").append(ekBilgi).append("\n\n");

        if (uygunDoktorlar.isEmpty()) {
            yanit.append("Bu branş için şu anda kayıtlı doktor görünmüyor. Randevu oluşturmadan önce danışmadan teyit almanızı öneririm.");
        } else {
            yanit.append("VitaCore'da bu bölümde kayıtlı doktorlar:\n");
            for (Doktor doktor : uygunDoktorlar) {
                yanit.append("• ").append(doktor.getUnvan()).append(" ").append(doktor.getAdSoyad())
                        .append(" — ").append(doktor.getPoliklinik())
                        .append(doktor.isMusaitMi() ? " (uygunluk bilgisi: müsait)" : " (uygunluk bilgisi: şu an müsait değil)")
                        .append("\n");
            }
        }

        yanit.append("\nİsterseniz Doktorları Gör veya Randevu Al düğmesiyle ilgili ekrana geçebilirsiniz.")
                .append("\n\nÖnemli: Bu öneri tanı veya tedavi değildir. Belirtilerinizin nedenini yalnızca sağlık profesyoneli değerlendirebilir.");

        return new Sonuc(yanit.toString(), brans, false, true, uygunDoktorlar);
    }

    private Eslesme eslestir(String metin) {
        // Çocuk/bebek ifadesi, diğer genel belirti eşleşmelerinden önce değerlendirilir.
        if (herhangiBiri(metin, "cocuk", "cocukta", "cocugum", "cocugumun", "oglum", "kizim", "bebegim", "bebek", "cocuk hastam", "pediatri", "cocuk sagligi")) {
            return bransBilgisi("Çocuk Sağlığı ve Hastalıkları");
        }

        if (herhangiBiri(metin, "kalp", "kalbim", "kalbim hizli", "kalbim hizla atiyor", "carpinti", "carpintim", "ritim bozuklugu", "nabiz", "tansiyon", "tansiyonum", "hipertansiyon", "gogus agrisi", "gogsum agriyor", "kalp yetmezligi", "nefes darligi", "kardiyoloji")) {
            return bransBilgisi("Kardiyoloji");
        }
        if (herhangiBiri(metin, "migren", "bas agrisi", "bas agrim", "basim agriyor", "basimda agri", "bas donmesi", "basim donuyor", "vertigo", "uyusma", "karincalanma", "titreme", "denge kaybi", "sinir sistemi", "uyku bozuklugu", "uykusuzluk", "nobet", "noroloji")) {
            return bransBilgisi("Nöroloji");
        }
        if (herhangiBiri(metin, "diz", "dizim", "dizim agriyor", "bel agrisi", "belim agriyor", "boyun agrisi", "boynum agriyor", "omuz", "eklem", "eklemim", "kemik", "kas agrisi", "sirt agrisi", "burkulma", "kirik", "cikik", "meniskus", "bag yaralanmasi", "bilek", "topuk", "dirsek", "ortopedi")) {
            return bransBilgisi("Ortopedi ve Travmatoloji");
        }
        if (herhangiBiri(metin, "mide", "midem", "mide bulantisi", "karnim agriyor", "karin agrisi", "karin", "bulanti", "kusma", "kusuyorum", "ishal", "ishalim", "kabizlik", "ates", "atesim", "atesim var", "halsizlik", "yorgunluk", "kilo kaybi", "kilo alimi", "diyabet", "seker", "sekerim", "tiroit", "vitamin eksikligi", "anemi", "kansizlik", "enfeksiyon", "sindirim", "genel kontrol", "check up", "dahiliye", "ic hastaliklari")) {
            return bransBilgisi("Dahiliye");
        }

        // VitaCore'da şu anda kayıtlı olmayan branşları da dürüstçe belirt.
        if (herhangiBiri(metin, "cilt", "cildimde", "ciltte", "deri", "sivilce", "egzama", "kasinti", "benimde", "benimde degisiklik", "dokuntu", "sac dokulmesi", "tirnak", "cildiye", "dermatoloji")) {
            return yeniEslesme("Dermatoloji", "Cilt, saç ve tırnak hastalıklarının değerlendirilmesiyle ilgilenir.",
                    "egzama, akne, döküntüler, benler ve saç/tırnak sorunları", false);
        }
        if (herhangiBiri(metin, "kulak", "burun", "bogaz", "bogaz agrisi", "bogazim agriyor", "sinuzit", "isitme", "kulagim", "burun tikanikligi", "ses kisikligi", "kbb")) {
            return yeniEslesme("Kulak Burun Boğaz (KBB)", "Kulak, burun, boğaz ve ilgili baş-boyun sorunlarını değerlendirir.",
                    "sinüzit, işitme sorunları, bademcik ve boğaz yakınmaları", false);
        }
        if (herhangiBiri(metin, "adet", "regl", "hamileyim", "gebelik", "vajinal", "yumurtalik", "jinekoloji")) {
            return yeniEslesme("Kadın Hastalıkları ve Doğum", "Kadın üreme sağlığı, gebelik ve jinekolojik yakınmalarla ilgilenir.",
                    "adet düzensizlikleri, gebelik izlemi ve jinekolojik sorunlar", false);
        }
        if (herhangiBiri(metin, "idrar", "sik idrara cikma", "prostat", "mesane", "idrar yolu", "testis", "uroloji")) {
            return yeniEslesme("Üroloji", "İdrar yolları ve erkek üreme sistemiyle ilgili sorunları değerlendirir.",
                    "idrar yolu yakınmaları, prostat ve mesane sorunları", false);
        }
        if (herhangiBiri(metin, "goz", "gozum", "gorme bulanikligi", "goz agrisi", "goz kizarmasi", "goz hastaliklari")) {
            return yeniEslesme("Göz Hastalıkları", "Görme, göz ve göz çevresiyle ilgili sağlık sorunlarını değerlendirir.",
                    "görme bulanıklığı, göz enfeksiyonları, göz tansiyonu ve kırma kusurları", false);
        }
        if (herhangiBiri(metin, "dis agrisi", "disim agriyor", "dis eti", "curuk", "dis hekimi", "dis hekimligi")) {
            return yeniEslesme("Diş Hekimliği", "Diş, diş eti ve ağız-diş sağlığı sorunlarıyla ilgilenir.",
                    "diş çürükleri, diş eti hastalıkları, diş ağrısı ve ağız sağlığı kontrolleri", false);
        }
        return null;
    }

    private boolean bolumBilgisiSorusuMu(String metin) {
        return herhangiBiri(metin, "neye bakar", "hangi hastalik", "hangi hastaliklara", "nelerle ilgilenir",
                "bolum hakkinda", "bolum nedir", "uzmanlik alanlari", "ne is yapar", "hangi konulara bakar");
    }

    private Eslesme bransBilgisi(String brans) {
        return switch (brans) {
            case "Kardiyoloji" -> yeniEslesme(brans,
                    "Kardiyoloji, kalp ve dolaşım sistemi sağlığını değerlendiren tıp bölümüdür.",
                    "yüksek tansiyon, kalp ritim bozuklukları, koroner damar hastalıkları, kalp yetmezliği ve kalp-damar risklerinin takibi.", true);
            case "Ortopedi ve Travmatoloji" -> yeniEslesme(brans,
                    "Ortopedi ve Travmatoloji; kemik, eklem, kas, bağ ve tendon sistemiyle ilgili sorunları değerlendirir.",
                    "kırık ve çıkıklar, menisküs ve bağ yaralanmaları, eklem sorunları, bel-boyun kaynaklı kas-iskelet yakınmaları ve spor yaralanmaları.", true);
            case "Çocuk Sağlığı ve Hastalıkları" -> yeniEslesme(brans,
                    "Çocuk Sağlığı ve Hastalıkları; yenidoğan, bebek, çocuk ve ergenlerin sağlık izlemini yapar.",
                    "çocukluk çağı enfeksiyonları, ateş, alerjik hastalıklar, büyüme-gelişme izlemi, beslenme ve aşı takibi.", true);
            case "Nöroloji" -> yeniEslesme(brans,
                    "Nöroloji, beyin, omurilik, sinirler ve sinir-kas sistemiyle ilgili hastalıkları değerlendirir.",
                    "migren ve diğer baş ağrıları, baş dönmesi, epilepsi/nöbet bozuklukları, uyuşma-karıncalanma, titreme ve bazı uyku sorunları.", true);
            case "Dahiliye" -> yeniEslesme(brans,
                    "Dahiliye (İç Hastalıkları), yetişkinlerde iç organları ve genel sağlık durumunu değerlendiren bölümdür.",
                    "diyabet, hipertansiyon, tiroit hastalıkları, kansızlık, sindirim sistemi yakınmaları, enfeksiyonlar, halsizlik ve metabolik sorunlar.", true);
            default -> null;
        };
    }

    private Eslesme yeniEslesme(String brans, String aciklama, String ilgilendigi, boolean klinikteVar) {
        return new Eslesme(brans, aciklama, ilgilendigi, klinikteVar);
    }

    private boolean acilBelirtiVarMi(String metin) {
        if (herhangiBiri(metin,
                "nefes alamiyorum", "nefes almakta cok zorlaniyorum", "boguluyorum", "bilinc kaybi", "bilincimi kaybettim",
                "bayildim", "yuzumde kayma", "agzimda kayma", "konusma bozuklugu", "konusamiyorum",
                "tek tarafli gucsuzluk", "kolum tutmuyor", "bacagim tutmuyor", "felc belirtisi", "havale geciriyorum",
                "durmayan kanama", "bogazim sisiyor", "dilim sisiyor", "anafilaksi", "kalp krizi",
                "kendime zarar verecegim", "intihar edecegim", "kendimi oldurecegim")) return true;

        boolean gogusAgrisi = metin.contains("gogus agrisi") || metin.contains("gogsum agriyor");
        boolean eslikEdenTehlike = herhangiBiri(metin, "soguk terleme", "sol kol", "cene agrisi", "nefes darligi", "bayilacak gibi", "cok siddetli");
        boolean basAgrisiVar = metin.contains("bas agrisi") || metin.contains("basim agriyor") || metin.contains("basimda agri");
        boolean aniSiddetliBasAgrisi = basAgrisiVar
                && herhangiBiri(metin, "ani", "birden") && herhangiBiri(metin, "siddetli", "hayatimdaki en kotu");
        boolean agirNefesDarligi = metin.contains("nefes darligi")
                && herhangiBiri(metin, "ani", "siddetli", "dinlenirken", "nefes alamiyorum");
        boolean ciddiKanamaVeyaTravma = herhangiBiri(metin, "kanamam durmuyor", "acik kirik", "agir kaza", "buyuk travma");
        boolean cokYuksekAtes = (metin.contains("ates") || metin.contains("atesim"))
                && herhangiBiri(metin, "40 derece", "39 5", "cok yuksek", "dusmuyor");
        return (gogusAgrisi && eslikEdenTehlike) || aniSiddetliBasAgrisi || agirNefesDarligi
                || ciddiKanamaVeyaTravma || cokYuksekAtes;
    }

    private boolean herhangiBiri(String metin, String... anahtarlar) {
        String metinSinirli = " " + metin + " ";
        for (String anahtar : anahtarlar) {
            String anahtarSinirli = " " + anahtar + " ";
            if (metinSinirli.contains(anahtarSinirli)) return true;
        }
        return false;
    }

    private String normalize(String metin) {
        String s = Normalizer.normalize(metin.toLowerCase(Locale.forLanguageTag("tr")), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return s.replace('ı', 'i').replaceAll("[^a-z0-9 ]", " ").replaceAll("\\s+", " ").trim();
    }

    public void sifirla() {
        bekleyenBrans = null;
        ilkSikayet = null;
    }

    public static final class Sonuc {
        private final String yanit;
        private final String brans;
        private final boolean acil;
        private final boolean onerilenBransMevcut;
        private final List<Doktor> doktorlar;

        private Sonuc(String yanit, String brans, boolean acil, boolean onerilenBransMevcut, List<Doktor> doktorlar) {
            this.yanit = yanit;
            this.brans = brans;
            this.acil = acil;
            this.onerilenBransMevcut = onerilenBransMevcut;
            this.doktorlar = List.copyOf(doktorlar);
        }

        public String getYanit() { return yanit; }
        public String getBrans() { return brans; }
        public boolean isAcil() { return acil; }
        public boolean isOnerilenBransMevcut() { return onerilenBransMevcut; }
        public List<Doktor> getDoktorlar() { return doktorlar; }
    }

    private static final class Eslesme {
        private final String brans;
        private final String aciklama;
        private final String ilgilendigi;
        private final boolean klinikteVar;

        private Eslesme(String brans, String aciklama, String ilgilendigi, boolean klinikteVar) {
            this.brans = brans;
            this.aciklama = aciklama;
            this.ilgilendigi = ilgilendigi;
            this.klinikteVar = klinikteVar;
        }
    }
}
