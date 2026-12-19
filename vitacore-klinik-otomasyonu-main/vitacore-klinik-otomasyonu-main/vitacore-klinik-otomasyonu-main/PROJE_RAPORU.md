# VitaCore Klinik Otomasyonu — Proje Raporu

## 1. Proje özeti

VitaCore, Java Swing ile yazılmış masaüstü klinik otomasyon prototipidir. Hasta ve personel rollerini ayırır; hasta kaydı, randevu, muayene sonucu, iletişim, duyuru ve temel sağlık panellerini bir araya getirir. Veriler kullanıcı profilinde SQLite veritabanında saklanır.

## 2. Amaç ve problem

Küçük kliniklerde randevu, hasta bilgisi ve muayene notları farklı yerlerde tutulabilir. Projenin amacı bu akışları tek arayüzde toplamak, kayıt sırasında temel tutarlılık kontrolleri yapmak ve rol gereği görünür veriyi sınırlamaktır.

## 3. Hedefler ve özgün katkı

- Hasta ve personel için ayrı ekran davranışları.
- Branşa göre doktor seçimi ve doktor takviminde boş saat gösterimi.
- Yaş ve şikâyet üzerinden açıklanabilir öncelik tahmini.
- Önceki randevu/muayenelerin hasta hesabında görüntülenmesi.
- Yönetici için tarih aralıklı randevu, aciliyet ve doktor yoğunluğu raporu; kimlik içermeyen CSV çıktısı.
- Oturumlar arasında korunan SQLite verisi, transaction ve yedek geri yükleme.
- Ayrı SSS alanı, hava durumu görselleri ve açık/koyu tema.
- İnternet/API gerektirmeyen, kural tabanlı akıllı sağlık asistanı ile şikâyet-polikliniği eşleştirmesi.

## 4. Teknoloji ve çalıştırma ortamı

- Dil: Java
- Arayüz: Java Swing
- Önerilen JDK: 17 veya üzeri
- SQLite JDBC: Xerial `sqlite-jdbc` 3.54.1.0
- Görseller: `src/images`
- Giriş noktası: `src/Main.java`

Uygulama IntelliJ IDEA'da açılıp `Main.main` ile başlatılır. Ayrıntılı kullanım için [Kullanım Kılavuzu](KULLANIM_KILAVUZU.md) dosyasına bakın.

## 5. Sınıf yapısı ve mimari

Kod dört ana sorumluluk alanına ayrılır:

- `model`: Kullanıcı rolleri (`Hasta`, `Doktor`, `Hemsire`, `Yonetici`), `Randevu`, `IletisimBilgisi`, `IslemKaydi` ve kalıcı veri paketi.
- `servis`: Kimlik doğrulama, randevu kuralları, klinik mesajları, raporlama ve SQLite veri deposu.
- `arayuz`: Giriş, rol bazlı ana panel, randevu, doktor, haber, iletişim, SSS, akıllı asistan, rapor ve işlem geçmişi ekranları.
- `bilesenler` / `Tasarimlar`: Maskeli giriş, bildirim, görsel yükleme ve yeniden kullanılabilir tema bileşenleri.

Arayüz olayları servis metotlarını çağırır. Doğrulama servis katmanında tekrar yapıldığı için yalnızca form bileşeninin kısıtlarına güvenilmez.

SQLite şemasında `users`, `appointments`, `messages` ve `audit_events` tabloları ayrı tutulur. `app_meta` şema sürümünü saklar. Her tablo model kayıtlarını anahtar ve sıralama alanlarıyla saklar; güncellemeler transaction içinde birlikte yazılır.

## 6. Olay tabanlı kullanıcı akışı

Butonlar, menü seçenekleri, belge değişikliği dinleyicileri ve takvim günleri Swing olay dinleyicileriyle çalışır. Örnek akış: hasta branş seçer → branşa bağlı doktor seçenekleri yenilenir → takvim boş saatleri servis üzerinden alır → randevu doğrulanır ve kalıcı depoya yazılır → yönetici işlem geçmişi güncellenir.

## 7. Temel algoritmalar

### 7.1 T.C. kimlik kontrolü

Numaranın 11 haneli olması, ilk hanenin sıfır olmaması, 10. kontrol basamağı ve ilk on hanenin toplamına göre 11. kontrol basamağı denetlenir.

### 7.2 Randevu uygunluğu

Randevu tarihi geçmiş olamaz. Doktor ve branş eşleşmesi doğrulanır. Aynı doktor için 30 dakika içinde başka bir aktif randevu varsa kayıt engellenir. Takvim, 09.00–16.30 arasındaki yarım saatlik uygun slotları listeler. Yeniden planlama yeni bir kayıt açıp eskiyi iptal ederek geçmişi korur; iptal edilen slot yeniden seçilebilir.

### 7.3 Öncelik tahmini

Kritik belirti sözcükleri veya çok küçük/ileri yaş için kritik; çocuk ve 65–74 yaş grubu için yüksek; 13–17 ve 50–64 yaş aralığı için orta; diğer yaşlar için normal etiketi üretilir. Bu kural yalnızca eğitim amaçlı ön değerlendirmedir, tıbbi triyaj sisteminin yerine geçmez.

### 7.4 Çevrimdışı akıllı asistan yönlendirmesi

`AkilliAsistanServisi`, Türkçe karakterleri normalize ederek belirti ifadelerini yerel anahtar kelime listeleriyle eşleştirir. Mevcut beş branştan birini bulduğunda tek bir takip sorusu sorar; ardından bölümün ilgi alanlarını ve `KlinikServisi` içindeki eşleşen doktorları listeler. Randevu ekranı önerilen branşı önceden seçer, doktor ekranı aynı branşa göre filtrelenir. Klinik listesinde bulunmayan bir branş için doktor veya hizmet uydurulmaz. Kritik olabilecek ifadeler acil uyarı akışına alınır. Bu yapı üretken yapay zekâ değil, internet/API gerektirmeyen deterministik bir kural sistemidir; tanı koymaz.

## 8. Doğrulama ve güvenlik

- Yeni hasta kayıtlarında benzersiz kullanıcı adı, geçerli T.C. kontrol basamakları, yaş sınırı, 11 haneli telefon ve minimum parola uzunluğu doğrulanır.
- Parolalar açık metin olarak tutulmaz; hesap başına rastgele salt ve PBKDF2 özeti kullanılır, karşılaştırma sabit zamanlı yapılır.
- Hasta kendi kayıtlarını görür; personel ve yönetici yetkileri farklıdır.
- Rapor CSV'si isim ve T.C. içermez.
- SQLite içindeki sürümlü veri paketi sınıf filtresi ve boyut sınırlarıyla yüklenir; yazımlar transaction ve geri alma ile korunur.
- Eğitim prototipinin yerel SQLite dosyası şifreli değildir; gerçek hasta bilgisi için kullanıma uygun değildir.

## 9. Test yaklaşımı ve sonuç

`tests/VitaCoreSelfTest.java`, harici test kütüphanesi istemeyen küçük bir regresyon senaryosudur. Ayrı Java süreçleriyle hesap, parola özeti, randevu, işlem geçmişi kalıcılığı; T.C. kontrol basamakları; triyaj kuralı; çakışan randevunun reddi; tarih raporu, CSV'de kimlik bulunmaması ve bozuk ana dosyadan yedekle kurtarma kontrol edilir. `tests/AkilliAsistanSelfTest.java` ise veritabanı veya internet gerektirmeden branş eşleştirmelerini, doktor bilgisini, takip sorusunu, acil uyarıyı ve klinikte bulunmayan branş davranışını sınar.

Çalıştırma: `tests/run-tests.ps1` PowerShell betiğini çalıştırın. Betik izole geçici kullanıcı profili oluşturur, kaynakları derler ve yazma/okuma/bozuk dosyadan kurtarma senaryolarını yeni Java süreçlerinde yürütür.

## 10. Hata ve yedek yönetimi

SQLite veritabanı açılamazsa son sağlam `.db.bak` dosyası yüklenir. Ana veritabanı ve yedek açılamazsa uygulama boş kayıtla devam etmez; veri kaybını önlemek için açılışı durdurup hata bildirir. Her kayıt transaction içinde commit edilir.

## 11. Geliştirme sırasında karşılaşılan noktalar

- Randevu formundaki alanları yalnızca Swing maskesiyle sınırlamak servis katmanı için yeterli değildi; aynı kurallar servis doğrulamasına taşındı.
- Doktor saat çakışmasını kesin zaman eşitliği yerine 30 dakikalık aralıkla ele almak, takvim slotlarıyla uyuşmayı sağladı.
- Oturum belleğine bağlı örnek veri, süreç yeniden açılınca kayboluyordu; SQLite kalıcılığı ve yedekleme eklendi.

## 12. Yapay zekâ ve araçlar

Kod inceleme, Java değişiklikleri, dokümantasyon ve regresyon testi hazırlığında OpenAI Codex kullanıldı. Akıllı asistan özelliği çevrimdışı ve kural tabanlıdır; dış API veya üretken yapay zekâ bağlantısı içermez. Proje örnek raporundaki bölüm yapısı rehber alındı; örnek rapordaki başka proje bilgileri VitaCore'a aktarılmadı.

## 13. Sonuç ve gelecek çalışma

Prototip, kayıt ve randevu akışlarını tek uygulamada birleştirir ve temel veri kalıcılığı sağlar. Sonraki aşamalar: yerel veriyi şifreleme, doğrulanmış e-posta/SMS sağlayıcısıyla hesap kurtarma, çok kullanıcılı merkezi sunucu, yedekleri geri yüklemek için yönetici ekranı ve erişilebilirlik/arayüz testleri.

## 14. Kaynaklar

- Oracle Java SE API dokümantasyonu: https://docs.oracle.com/en/java/
- Open-Meteo hava durumu servisi: https://open-meteo.com/
- Dersin Nesne Tabanlı Programlama yönergesi ve öğretim elemanının örnek proje raporu (bu proje için biçim/ölçüt referansı).
