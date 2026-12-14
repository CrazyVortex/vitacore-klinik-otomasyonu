# VitaCore Kullanım Kılavuzu

## Başlatma

1. Projeyi IntelliJ IDEA'da açıp `pom.xml` dosyasını Maven projesi olarak içe aktarın.
2. Maven araç penceresinde bağımlılıkları yenileyin ve JDK 17+ seçin.
3. `src/Main.java` dosyasındaki `main` metodunu çalıştırın.
4. Uygulama ilk çalıştırmada örnek hesapları ve örnek randevuları hazırlar.

Örnek girişler: hasta `hasta`, doktor `doktor`, hemşire `hemsire`, yönetici `yonetici`; ilk parola her biri için `1234`.

## Hasta hesabı

Giriş ekranında Hasta rolünü seçip **Kayıt Ol** düğmesini kullanın. Ad, kullanıcı adı, T.C. kimlik numarası, yaş, telefon, alerji ve parola alanlarını doldurun. T.C. numarası 11 haneli ve kontrol basamakları geçerli olmalı; kullanıcı adı benzersiz olmalı. Parola düz metin olarak değil, rastgele tuzlu PBKDF2 özetiyle saklanır.

Hasta hesabı yalnızca kendi randevularını görür. Randevu oluştururken kimlik alanları hesaptan gelir ve değiştirilemez. Branş seçimi doktor listesini günceller. Takvimde seçilen doktorun uygun gün ve saatleri gösterilir. **Seçiliyi Yeniden Planla** ile boş bir slot seçip yeni randevuyu kaydedin; eski kayıt iptal edildi olarak geçmişte kalır. Randevu iptali onay ister; tamamlanan randevu iptal edilemez. **Durum** filtresinden tamamlanan kayıtlar ve önceki muayeneler görüntülenebilir.

## Personel işlemleri

Doktor, hemşire ve yönetici **Hasta & Randevu** ekranında kayıtları inceler. Doktor/hemşire hasta adını görür; yönetici T.C. numarası dahil tam kaydı görür. Randevuyu seçip **Muayene Kaydı Ekle / Düzenle** ile tanı, bulgu ve tedavi planı girilir. Kayıt tamamlanınca randevu durumu tamamlandı olur. Hasta kendi satırından **Muayene Sonucum** ile sonucu okuyabilir.

Aciliyet etiketi yaş ve şikâyet metninden ön değerlendirme üretir. Bu otomatik etiket klinik karar değildir; görevli sağlık personeli tarafından değerlendirilmelidir.

## Rapor, geçmiş ve yedek

- **Raporlar** yönetici menüsündedir. Tarih aralığı girip toplam, aciliyet ve durum sayılarını görebilirsiniz.
- **CSV Dışa Aktar** kimlik ve hasta adı içermeyen rapor üretir.
- **İşlem Geçmişi** yönetici menüsünde hesap, randevu, muayene ve iletişim işlemlerini listeler.
- Uygulama verileri kullanıcı profilindeki `.vitacore-klinik/vitacore.db` SQLite veritabanında tutulur. Her başarılı yazımdan sonra `.db.bak` yedeği güncellenir. Veritabanı bozulursa açılışta yedekten geri yükleme denenir.
- Veritabanını başka cihaza taşımak için uygulamayı kapatıp `vitacore.db` dosyasını güvenli bir konuma kopyalayın; yedeği de ayrı yerde saklayın.

## Parola yenileme

Hasta rolündeki hesap, kullanıcı adı, kayıtlı T.C. kimlik numarası ve kayıtlı telefon numarasıyla doğrulanır. Personel hesaplarında **Şifre Değiştir**, mevcut parolayı ister. E-posta/SMS sağlayıcısı bu eğitim sürümüne bağlı değildir.

## Akıllı Sağlık Asistanı

Sol menüdeki **Akıllı Asistan** ekranına girip şikâyetinizi günlük dilde yazın. Asistan, yerel anahtar kelime ve kural eşleştirmesiyle uygun polikliniği belirlemeye çalışır; ardından şikâyetin ne zamandır sürdüğünü sorar. Yanıtta bölümün ilgilendiği yaygın sağlık sorunlarını ve VitaCore'da o branşta kayıtlı doktorları gösterir. **Randevu Al** ilgili branşı randevu formunda önceden seçer; **Doktorları Gör** doktor listesini aynı branşa göre filtreler.

Asistan internet veya harici API kullanmaz. Sohbet metni veritabanına kaydedilmez ve harici servise gönderilmez. Dermatoloji, KBB, kadın hastalıkları, üroloji, göz hastalıkları ve diş hekimliği gibi mevcut doktor listesinde bulunmayan branşlarda, hizmet varmış gibi davranmak yerine bu branşın kayıtlı olmadığını bildirir. Acil olabilecek belirtilerde normal yönlendirme yapmayıp 112 uyarısı gösterir.

Bu özellik üretken bir yapay zekâ modeli değildir; belirlenmiş Türkçe belirti sözcükleri ve bölüm kurallarıyla çalışan çevrimdışı bir yönlendirme yardımcısıdır. Tanı koymaz ve tıbbi triyajın yerini tutmaz.

## Diğer paneller

- **Doktorlar**: Branş ve doktor bilgilerini inceleyin.
- **Haberler**: Duyuru ve sağlık içeriklerini görüntüleyin.
- **İletişim**: Birim seçip konu ve mesaj iletin.
- **Sık Sorulanlar**: İletişimden ayrı menüde yaygın soruların yanıtlarını açın.
- **Ana Ekran**: VKİ, hava durumu, su takibi ve tahlil özet panellerini kullanın.

## Kullanım sınırı

Bu uygulama ders projesi prototipidir. Yerel SQLite veritabanı şifrelenmez; gerçek hasta verisi kullanmayın ve demo parolalarını üretim ortamında kullanmayın. Uygulama verileri tek bilgisayarda saklar; eşzamanlı çok kullanıcılı klinik sistemi değildir.
