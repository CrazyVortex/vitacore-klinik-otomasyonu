package servis;

import model.UygulamaVerisi;
import model.Kullanici;
import model.Randevu;
import model.IletisimBilgisi;
import model.IslemKaydi;
import model.YorumKaydi;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Function;

/** SQLite tabanlı yerel veri deposu; her güncelleme tamamlanınca otomatik kopya alır. */
public final class VeriDeposu {
    private static final int SURUM = 1;
    private static final Path KLASOR = Path.of(System.getProperty("user.home"), ".vitacore-klinik");
    private static final Path DOSYA = KLASOR.resolve("vitacore.db");
    private static final Path YEDEK = KLASOR.resolve("vitacore.db.bak");
    private static UygulamaVerisi veri;
    private static boolean yedektenGeriYuklendi;

    private VeriDeposu() { }

    public static synchronized UygulamaVerisi veriGetir() {
        if (veri != null) return veri;
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("SQLite JDBC kütüphanesi yüklenmemiş. IntelliJ'de pom.xml dosyasını "
                    + "Maven projesi olarak ekleyip bağımlılıkları yenileyin.", ex);
        }
        try {
            Files.createDirectories(KLASOR);
            if (!Files.exists(DOSYA) && Files.exists(YEDEK)) {
                Files.copy(YEDEK, DOSYA, StandardCopyOption.REPLACE_EXISTING);
                yedektenGeriYuklendi = true;
            }
            veri = veritabanindanOku();
        } catch (Exception anaHata) {
            try {
                if (!Files.exists(YEDEK)) {
                    throw new IllegalStateException("VitaCore veritabanı açılamadı ve yedek dosyası bulunamadı: "
                            + anaHata.getMessage(), anaHata);
                }
                Files.copy(YEDEK, DOSYA, StandardCopyOption.REPLACE_EXISTING);
                yedektenGeriYuklendi = true;
                veri = veritabanindanOku();
            } catch (Exception yedekHatasi) {
                if (yedekHatasi != anaHata) anaHata.addSuppressed(yedekHatasi);
                throw new IllegalStateException("VitaCore veritabanı açılamadı; yedek de kurtarılamadı. "
                        + "Dosyalar korunarak açılış durduruldu: " + yedekHatasi.getMessage(), anaHata);
            }
        }
        return veri;
    }

    public static synchronized void kaydet() {
        UygulamaVerisi guncel = veriGetir();
        try {
            try (Connection baglanti = baglantiAc()) {
                tabloyuHazirla(baglanti);
                baglanti.setAutoCommit(false);
                try {
                    listeKaydet(baglanti, "users", "username", guncel.getKullanicilar(), Kullanici::getKullaniciAdi);
                    listeKaydet(baglanti, "appointments", "appointment_no", guncel.getRandevular(), Randevu::getRandevuNo);
                    listeKaydet(baglanti, "messages", "record_no", guncel.getMesajlar(), v -> null);
                    listeKaydet(baglanti, "audit_events", "record_no", guncel.getIslemKayitlari(), v -> null);
                    listeKaydet(baglanti, "comments", "record_no", guncel.getYorumlar(), v -> null);
                    try (PreparedStatement ifade = baglanti.prepareStatement(
                            "INSERT INTO app_state(key, value) VALUES('comments_initialized', ?) "
                                    + "ON CONFLICT(key) DO UPDATE SET value=excluded.value")) {
                        ifade.setInt(1, guncel.isYorumlarBaslangicYuklendi() ? 1 : 0);
                        ifade.executeUpdate();
                    }
                    try (PreparedStatement ifade = baglanti.prepareStatement(
                            "INSERT INTO app_meta(id, schema_version) VALUES(1, ?) "
                                    + "ON CONFLICT(id) DO UPDATE SET schema_version=excluded.schema_version")) {
                        ifade.setInt(1, SURUM);
                        ifade.executeUpdate();
                    }
                    baglanti.commit();
                } catch (SQLException ex) {
                    baglanti.rollback();
                    throw ex;
                } catch (IOException ex) {
                    baglanti.rollback();
                    throw ex;
                }
            }
            Files.copy(DOSYA, YEDEK, StandardCopyOption.REPLACE_EXISTING);
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException("VitaCore veritabanına kaydedilemedi: " + ex.getMessage(), ex);
        }
    }

    public static synchronized void ayarKaydet(String anahtar, String deger) {
        if (anahtar == null || anahtar.isBlank()) return;
        veriGetir();
        try {
            Files.createDirectories(KLASOR);
            try (Connection baglanti = baglantiAc()) {
                tabloyuHazirla(baglanti);
                try (PreparedStatement ifade = baglanti.prepareStatement(
                        "INSERT INTO app_text_state(key, value) VALUES(?, ?) "
                                + "ON CONFLICT(key) DO UPDATE SET value=excluded.value")) {
                    ifade.setString(1, anahtar);
                    ifade.setString(2, deger == null ? "" : deger);
                    ifade.executeUpdate();
                }
            }
            if (Files.exists(DOSYA)) {
                Files.copy(DOSYA, YEDEK, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (SQLException | IOException ex) {
            throw new IllegalStateException("VitaCore ayarı kaydedilemedi: " + ex.getMessage(), ex);
        }
    }

    public static synchronized String ayarGetir(String anahtar, String varsayilan) {
        if (anahtar == null || anahtar.isBlank()) return varsayilan;
        veriGetir();
        try {
            if (!Files.exists(DOSYA)) return varsayilan;
            try (Connection baglanti = baglantiAc()) {
                tabloyuHazirla(baglanti);
                try (PreparedStatement ifade = baglanti.prepareStatement(
                        "SELECT value FROM app_text_state WHERE key=?")) {
                    ifade.setString(1, anahtar);
                    try (ResultSet sonuc = ifade.executeQuery()) {
                        if (sonuc.next()) {
                            return sonuc.getString("value");
                        }
                    }
                }
            }
        } catch (SQLException ignored) {
        }
        return varsayilan;
    }

    private static UygulamaVerisi veritabanindanOku() throws SQLException, IOException, ClassNotFoundException {
        try (Connection baglanti = baglantiAc()) {
            tabloyuHazirla(baglanti);
            try (Statement ifade = baglanti.createStatement();
                 ResultSet sonuc = ifade.executeQuery("SELECT schema_version FROM app_meta WHERE id=1")) {
                if (!sonuc.next()) return new UygulamaVerisi();
                int surum = sonuc.getInt("schema_version");
                if (surum != SURUM) throw new SQLException("Desteklenmeyen veri şeması sürümü: " + surum);
            }
            UygulamaVerisi paket = new UygulamaVerisi();
            paket.getKullanicilar().addAll(listeOku(baglanti, "users", Kullanici.class));
            paket.getRandevular().addAll(listeOku(baglanti, "appointments", Randevu.class));
            paket.getMesajlar().addAll(listeOku(baglanti, "messages", IletisimBilgisi.class));
            paket.getIslemKayitlari().addAll(listeOku(baglanti, "audit_events", IslemKaydi.class));
            paket.getYorumlar().addAll(listeOku(baglanti, "comments", YorumKaydi.class));
            try (Statement ifade = baglanti.createStatement();
                 ResultSet sonuc = ifade.executeQuery(
                         "SELECT value FROM app_state WHERE key='comments_initialized'")) {
                if (sonuc.next() && sonuc.getInt("value") == 1) {
                    paket.yorumlarBaslangicYuklendi();
                }
            }
            return paket;
        }
    }

    private static Connection baglantiAc() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + DOSYA.toAbsolutePath());
    }

    private static void tabloyuHazirla(Connection baglanti) throws SQLException {
        try (Statement ifade = baglanti.createStatement()) {
            ifade.execute("CREATE TABLE IF NOT EXISTS app_meta (id INTEGER PRIMARY KEY CHECK(id=1), schema_version INTEGER NOT NULL)");
            ifade.execute("CREATE TABLE IF NOT EXISTS app_state (key TEXT PRIMARY KEY, value INTEGER NOT NULL)");
            ifade.execute("CREATE TABLE IF NOT EXISTS app_text_state (key TEXT PRIMARY KEY, value TEXT NOT NULL)");
            ifade.execute("CREATE TABLE IF NOT EXISTS users (username TEXT PRIMARY KEY, sort_order INTEGER NOT NULL, payload BLOB NOT NULL)");
            ifade.execute("CREATE TABLE IF NOT EXISTS appointments (appointment_no TEXT PRIMARY KEY, sort_order INTEGER NOT NULL, payload BLOB NOT NULL)");
            ifade.execute("CREATE TABLE IF NOT EXISTS messages (record_no INTEGER PRIMARY KEY, sort_order INTEGER NOT NULL, payload BLOB NOT NULL)");
            ifade.execute("CREATE TABLE IF NOT EXISTS audit_events (record_no INTEGER PRIMARY KEY, sort_order INTEGER NOT NULL, payload BLOB NOT NULL)");
            ifade.execute("CREATE TABLE IF NOT EXISTS comments (record_no INTEGER PRIMARY KEY, sort_order INTEGER NOT NULL, payload BLOB NOT NULL)");
        }
    }

    private static <T> void listeKaydet(Connection baglanti, String tablo, String anahtarKolonu,
                                        List<T> kayitlar, Function<T, String> anahtar) throws SQLException, IOException {
        try (Statement sil = baglanti.createStatement()) { sil.executeUpdate("DELETE FROM " + tablo); }
        String sql = "INSERT INTO " + tablo + "(" + anahtarKolonu + ", sort_order, payload) VALUES(?,?,?)";
        try (PreparedStatement ifade = baglanti.prepareStatement(sql)) {
            for (int i = 0; i < kayitlar.size(); i++) {
                T kayit = kayitlar.get(i);
                String anahtarDegeri = anahtar.apply(kayit);
                ifade.setString(1, anahtarDegeri == null ? String.valueOf(i) : anahtarDegeri);
                ifade.setInt(2, i);
                ifade.setBytes(3, nesneSerilestir(kayit));
                ifade.addBatch();
            }
            ifade.executeBatch();
        }
    }

    private static <T> List<T> listeOku(Connection baglanti, String tablo, Class<T> tip)
            throws SQLException, IOException, ClassNotFoundException {
        List<T> kayitlar = new ArrayList<>();
        try (Statement ifade = baglanti.createStatement();
             ResultSet sonuc = ifade.executeQuery("SELECT payload FROM " + tablo + " ORDER BY sort_order")) {
            while (sonuc.next()) {
                Object kayit = nesneDeserilestir(sonuc.getBytes("payload"));
                if (!tip.isInstance(kayit)) throw new IOException("" + tablo + " tablosunda beklenmeyen kayıt türü.");
                kayitlar.add(tip.cast(kayit));
            }
        }
        return kayitlar;
    }

    private static byte[] nesneSerilestir(Object nesne) throws IOException {
        ByteArrayOutputStream baytlar = new ByteArrayOutputStream();
        try (ObjectOutputStream cikti = new ObjectOutputStream(baytlar)) {
            cikti.writeInt(SURUM);
            cikti.writeObject(nesne);
        }
        return baytlar.toByteArray();
    }

    private static Object nesneDeserilestir(byte[] payload) throws IOException, ClassNotFoundException {
        try (ObjectInputStream giris = new ObjectInputStream(new ByteArrayInputStream(payload))) {
            giris.setObjectInputFilter(VeriDeposu::filtrele);
            int surum = giris.readInt();
            if (surum != SURUM) throw new IOException("Desteklenmeyen veri paketi sürümü: " + surum);
            return giris.readObject();
        }
    }

    private static ObjectInputFilter.Status filtrele(ObjectInputFilter.FilterInfo bilgi) {
        if (bilgi.depth() > 24 || bilgi.references() > 100_000 || bilgi.streamBytes() > 32_000_000) {
            return ObjectInputFilter.Status.REJECTED;
        }
        Class<?> sinif = bilgi.serialClass();
        if (sinif == null) return ObjectInputFilter.Status.UNDECIDED;
        if (sinif.isArray()) {
            sinif = sinif.getComponentType();
            if (sinif == Object.class) return ObjectInputFilter.Status.ALLOWED;
        }
        String ad = sinif.getName();
        if (ad.startsWith("model.") || ad.equals("java.lang.String") || ad.equals("java.lang.Integer")
                || ad.equals("java.lang.Long") || ad.equals("java.util.ArrayList")
                || ad.startsWith("java.time.")) return ObjectInputFilter.Status.ALLOWED;
        return ObjectInputFilter.Status.REJECTED;
    }

    public static synchronized Path yedekDosyasi() { return YEDEK; }
    public static synchronized boolean yedektenGeriYuklendi() { return yedektenGeriYuklendi; }

    public static synchronized void disariyaYedekle(Path hedef) throws IOException {
        if (hedef == null) throw new IllegalArgumentException("Yedek dosyası yolu seçilmedi.");
        if (!Files.exists(DOSYA)) kaydet();
        Path mutlakHedef = hedef.toAbsolutePath();
        if (DOSYA.toAbsolutePath().equals(mutlakHedef)) {
            throw new IOException("Yedek, etkin veritabanının üzerine yazamaz.");
        }
        Files.copy(DOSYA, mutlakHedef, StandardCopyOption.REPLACE_EXISTING);
    }
}
