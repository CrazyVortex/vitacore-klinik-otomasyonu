# VitaCore Klinik Otomasyonu

Java Swing ile geliştirilmiş, rol tabanlı bir klinik otomasyonu eğitim prototipi.

## Özellikler

- Hasta hesabı ve hasta/personel/yönetici rollerine göre ekran ve erişim.
- Randevu oluşturma, doktor takviminde uygun yarım saatlik slotlar, çakışma kontrolü, onay ve iptal.
- Muayene kaydı, hasta randevu/sonuç geçmişi, ayrı SSS paneli.
- Yönetici işlem geçmişi, tarih aralıklı randevu/öncelik/doktor yoğunluğu raporu, kimlik içermeyen CSV ve dışarı yedek alma.
- VKİ, su takibi, hava durumu önerileri, doktorlar, haber ve iletişim panelleri.
- Açık/koyu tema.

## Çalıştırma

1. Projeyi IntelliJ IDEA'da açın.
2. `pom.xml` algılandığında Maven projesi olarak içe aktarın ve bağımlılıkları yenileyin.
3. JDK 17 veya üstünü seçin.
4. `src/Main.java` içindeki `main` metodunu çalıştırın.

SQLite JDBC bağımlılığı Maven ile çözülür; görseller `src/images` içindedir.

## Örnek hesaplar

| Rol | Kullanıcı adı | İlk parola |
| --- | --- | --- |
| Hasta | `hasta` | `1234` |
| Doktor | `doktor` | `1234` |
| Hemşire | `hemsire` | `1234` |
| Yönetici | `yonetici` | `1234` |

Bunlar demo hesaplarıdır. Hasta yeni hesabı giriş ekranındaki **Kayıt Ol** ile açabilir. Hasta parola yenilerken kayıtlı T.C. ve telefonu; personel parola değiştirirken mevcut parolayı doğrular. Harici e-posta/SMS kurtarma servisi bağlı değildir.

## Testler

Windows PowerShell'de Maven bağımlılıklarını çözdükten ve JDK `bin` klasörünü PATH'e ekledikten sonra:

```powershell
powershell -ExecutionPolicy Bypass -File tests/run-tests.ps1
```

Testler ayrı Java süreçlerinde çalışır; hesap, parola özeti, randevu/muayene/mesaj kalıcılığı, bozuk veritabanından yedekle kurtarma, çakışma, rapor ve T.C. doğrulaması kontrol edilir. Test verisi geçici klasörde üretilir. JAR bulunamazsa `-SQLiteJar` parametresi verin.

## Roller

- **Hasta:** Yalnızca kendi randevu ve muayene kayıtları. Kendi kimlik bilgileriyle randevu oluşturur ve iptal eder.
- **Doktor/Hemşire:** Hasta adları ve klinik kayıtları, muayene ekleme/düzenleme; T.C. maskeli.
- **Yönetici:** Tam hasta kaydı, randevu yönetimi, rapor ve işlem geçmişi.

## Kod düzeni

- `src/model`: Kullanıcı, randevu, mesaj, işlem kaydı ve veri paketi.
- `src/servis`: Kimlik doğrulama, randevu kuralları, raporlar ve SQLite veri deposu.
- `src/arayuz`: Giriş ve uygulama panelleri.
- `src/bilesenler`, `src/Tasarimlar`: Yeniden kullanılabilir Swing bileşenleri ve tema stilleri.
- `tests`: Harici test bağımlılığı gerektirmeyen regresyon senaryosu.

## Veri saklama ve sınırlar

Uygulama hesap, randevu, muayene, mesaj ve işlem geçmişini SQLite veritabanında `user.home/.vitacore-klinik/vitacore.db` konumunda saklar. Yazımlar transaction içinde yapılır; son sağlam kopya `.db.bak` dosyasında tutulur. Yönetici **Raporlar → Veri Yedeği Al** ile dışarı kopya alabilir. Veritabanı şifrelenmez; bu nedenle yalnızca sentetik/demo veriyle kullanın. Bu eğitim prototipi merkezi, eşzamanlı çok kullanıcılı klinik sistemi değildir.

## Belgeler

- [Kullanım Kılavuzu](KULLANIM_KILAVUZU.md)
- [Proje Raporu](PROJE_RAPORU.md)
