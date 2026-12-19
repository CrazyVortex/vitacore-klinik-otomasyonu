# VitaCore Klinik Otomasyonu

VitaCore Klinik, Java Swing kullanılarak geliştirilmiş masaüstü tabanlı bir klinik otomasyon eğitim prototipidir. Hasta ve klinik personelinin temel işlemlerini tek bir arayüzde bir araya getirir. Uygulama; rol tabanlı ekranlar, randevu yönetimi, muayene kayıtları, raporlama ve çevrimdışı çalışan kural tabanlı Akıllı Sağlık Asistanı içerir.

> **Proje notu:** VitaCore bir eğitim/prototip uygulamasıdır; gerçek bir sağlık kuruluşunun klinik karar, tanı veya acil triyaj sisteminin yerine geçmez. Gerçek hasta verileriyle kullanılmak üzere tasarlanmamıştır.

## Öne çıkan özellikler

### Hasta ve personel işlemleri

- Hasta, doktor, hemşire ve yönetici rollerine göre ayrılmış ekranlar ve erişim kontrolleri.
- Hasta hesabı oluşturma, giriş yapma ve parola işlemleri.
- Hasta randevusu oluşturma, uygun doktor ve saat seçimi, çakışma kontrolü, randevu onaylama ve iptal etme.
- Muayene kaydı oluşturma/düzenleme ve hastanın kendi geçmiş randevu ve sonuçlarını görüntülemesi.
- Personel ve yönetici işlemlerinin kayıt altına alınması.

### Akıllı Sağlık Asistanı

- Hasta şikâyetini günlük Türkçe ifadelerle yazabilir.
- Yerel anahtar kelime ve kural eşleştirmeleriyle uygun poliklinik için yönlendirme önerisi sunar.
- Gerekli olduğunda takip sorusu sorar; ilgili bölümün ilgilendiği yaygın sağlık sorunları hakkında açıklama verir.
- Uygulamada kayıtlı olan ilgili doktorları gösterir; randevu ve doktor ekranlarına geçişi kolaylaştırır.
- Acil olabilecek belirtilerde acil yardım uyarısı gösterir.
- İnternet bağlantısı veya harici API anahtarı gerektirmez; sohbet metni harici bir servise gönderilmez.

**Önemli:** Akıllı Sağlık Asistanı üretken yapay zekâ modeli değildir. Belirlenmiş sözcükler ve kurallarla çalışan çevrimdışı bir yönlendirme yardımcısıdır; tanı koymaz ve tıbbi değerlendirme yerine geçmez.

### Diğer uygulama panelleri

- Ana ekran sağlık özetleri: VKİ, su takibi, hava durumu önerileri ve tahlil özeti. Boy, kilo, VKİ, su takibi ve hava durumu tercihi kullanıcı adına göre yerel veritabanında saklanır.
- Doktorlar, haberler, iletişim ve sık sorulan sorular panelleri.
- Yönetici için tarih aralığına göre raporlama, doktor yoğunluğu ve randevu durumu özetleri.
- Kimlik bilgilerini içermeyen CSV raporu ve veri yedekleme.
- Yorumlara gerçek emoji veya özel sticker görseli ekleme; yorum ekleme, düzenleme ve silme, yıldız puanına göre filtreleme/sıralama ve açılır yıldız dağılımı. Kullanıcılar kendi yorumlarını, yöneticiler tüm yorumları silebilir; eski sahiplik bilgisi olmayan yorumları yalnızca yöneticiler silebilir.
- Yorum metinleri kartlarda tam görünür; sticker'lar ayrı pencerede açılır. İletişim fotoğrafları panel içinde görüntülenir.
- Yerleşik emoji çizimleri Twemoji'ye (© Twitter, Inc. ve katkı sağlayanlar) aittir; CC BY 4.0 kapsamında arayüz boyutlarına göre ölçeklenerek kullanılır: <https://github.com/twitter/twemoji> · <https://creativecommons.org/licenses/by/4.0/>.

## Görsel tasarım güncellemesi

- Akıllı Asistan menü düğmesi ve sohbet vurguları, diğer panellerden ayrışması için lavanta tonlarıyla düzenlenmiştir.
- Lavanta vurgusu açık ve koyu temayla uyumludur.
- Uygulamanın ana yerleşimi, menü yapısı ve genel tema yaklaşımı korunmuştur.

## Teknolojiler

- **Programlama dili:** Java
- **Arayüz:** Java Swing
- **Veritabanı:** SQLite
- **Veritabanı bağlantısı:** SQLite JDBC
- **JDK:** 17 veya üzeri
- **Proje/bağımlılık yönetimi:** Maven
- **Geliştirme ortamı:** IntelliJ IDEA ile çalıştırılabilir

## Kurulum ve çalıştırma

1. Depoyu bilgisayarınıza klonlayın veya ZIP olarak indirin.
2. Projeyi IntelliJ IDEA'da açın.
3. `pom.xml` dosyasını Maven projesi olarak içe aktarın ve bağımlılıkların indirilmesini bekleyin.
4. Proje SDK'sı olarak JDK 17 veya üzerini seçin.
5. IntelliJ'de **VitaCore** çalıştırma yapılandırmasını seçip çalıştırın. Bu yapılandırma SQLite JDBC'nin yerel kütüphane erişimi için gereken JVM seçeneğini içerir.

SQLite JDBC bağımlılığı Maven üzerinden çözülür. Uygulama görselleri `src/images` klasöründe bulunur. Veritabanı, kullanıcının profilindeki `.vitacore-klinik/vitacore.db` konumunda oluşturulur.

## Demo hesapları

| Rol | Kullanıcı adı | İlk parola |
| --- | --- | --- |
| Hasta | `hasta` | `1234` |
| Doktor | `doktor` | `1234` |
| Hemşire | `hemsire` | `1234` |
| Yönetici | `yonetici` | `1234` |

Bunlar yalnızca demo hesaplarıdır. Gerçek kullanım için uygun değildir. Hasta hesabı giriş ekranındaki **Kayıt Ol** seçeneğiyle oluşturulabilir.

## Testler

Windows PowerShell'de JDK 17+ ve Maven bağımlılıkları hazır olduktan sonra aşağıdaki komut çalıştırılabilir:

```powershell
powershell -ExecutionPolicy Bypass -File tests/run-tests.ps1
```

Akıllı Asistan için ayrıca `tests/AkilliAsistanSelfTest.java` içinde internet ve veritabanı gerektirmeyen yönlendirme, takip sorusu ve acil uyarı senaryoları bulunur.

## Proje klasör yapısı

- `src/model`: Kullanıcı, randevu, mesaj ve uygulama veri modelleri.
- `src/servis`: Kimlik doğrulama, randevu, raporlama, klinik ve veri deposu servisleri.
- `src/arayuz`: Giriş ekranı ve uygulama panelleri.
- `src/bilesenler`: Yeniden kullanılabilir arayüz bileşenleri.
- `src/Tasarimlar`: Tema ve görünüm bileşenleri.
- `src/images`: Uygulama görselleri.
- `tests`: Regresyon ve Akıllı Asistan testleri.

## Veri saklama ve güvenlik sınırları

Uygulama verileri yerel SQLite veritabanında tutulur ve başarılı yazımlardan sonra yedek kopya güncellenir. Parolalar açık metin yerine tuzlanmış PBKDF2 özetiyle saklanır. Bununla birlikte yerel veritabanı dosyası şifrelenmez ve uygulama merkezi, eşzamanlı çok kullanıcılı bir klinik sistemi değildir. Bu nedenle yalnızca örnek/demo verileriyle kullanılmalıdır.

## Belgeler

- [Kullanım Kılavuzu](KULLANIM_KILAVUZU.md)
- [Proje Raporu](PROJE_RAPORU.md)

## Haber kaynağı bağlantısı

Haber detay penceresindeki Dünya Sağlık Örgütü bağlantısı, WHO'nun resmî haber sayfasını varsayılan tarayıcıda açar: <https://www.who.int/news>. Bu dış bağlantıyı açmak için internet gerekir; Akıllı Sağlık Asistanı ve uygulamanın yerel temel işlevleri internet bağlantısına bağlı değildir.
