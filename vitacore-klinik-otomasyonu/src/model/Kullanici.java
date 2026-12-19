package model;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.io.Serializable;

public abstract class Kullanici implements Serializable {
    private static final long serialVersionUID = 1L;
    private String adSoyad;
    private String kullaniciAdi;
    private String sifreOzeti;
    private String sifreTuzu;
    private static final int SIFRE_ITERASYON = 120_000;
    private static final int SIFRE_BIT_UZUNLUGU = 256;
    private static final SecureRandom RASTGELE = new SecureRandom();
    private String rol;

    public Kullanici(String adSoyad, String kullaniciAdi, String sifre, String rol) {
        setAdSoyad(adSoyad);
        setKullaniciAdi(kullaniciAdi);
        setSifre(sifre);
        this.rol = rol;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        if (adSoyad == null || adSoyad.trim().isEmpty()) {
            throw new IllegalArgumentException("Ad Soyad alanı boş bırakılamaz.");
        }
        this.adSoyad = adSoyad.trim();
    }

    public String getKullaniciAdi() {
        return kullaniciAdi;
    }

    public void setKullaniciAdi(String kullaniciAdi) {
        if (kullaniciAdi == null || kullaniciAdi.trim().isEmpty()) {
            throw new IllegalArgumentException("Kullanıcı adı boş olamaz.");
        }
        this.kullaniciAdi = kullaniciAdi.trim();
    }

    public void setSifre(String sifre) {
        if (sifre == null || sifre.trim().length() < 4) {
            throw new IllegalArgumentException("Şifre en az 4 karakter olmalıdır.");
        }
        byte[] tuz = new byte[16];
        RASTGELE.nextBytes(tuz);
        this.sifreTuzu = Base64.getEncoder().encodeToString(tuz);
        this.sifreOzeti = sifreyiOzetle(sifre.trim().toCharArray(), tuz);
    }

    public boolean sifreDogrula(String girilenSifre) {
        if (sifreOzeti == null || sifreTuzu == null || girilenSifre == null) return false;
        byte[] tuz = Base64.getDecoder().decode(sifreTuzu);
        byte[] beklenen = Base64.getDecoder().decode(sifreOzeti);
        byte[] gelen = Base64.getDecoder().decode(sifreyiOzetle(girilenSifre.toCharArray(), tuz));
        return MessageDigest.isEqual(beklenen, gelen);
    }

    private String sifreyiOzetle(char[] sifre, byte[] tuz) {
        PBEKeySpec spec = new PBEKeySpec(sifre, tuz, SIFRE_ITERASYON, SIFRE_BIT_UZUNLUGU);
        try {
            byte[] ozet = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(ozet);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Şifre güvenli biçimde işlenemedi.", ex);
        } finally {
            spec.clearPassword();
            java.util.Arrays.fill(sifre, '\0');
        }
    }

    public String getRol() {
        return rol;
    }

    public abstract String yetkiOzeti();

    public abstract boolean panelErisimiVarMi(String panelAdi);
}
