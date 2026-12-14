package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.Serializable;

public final class IslemKaydi implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter GOSTERIM = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
    private final LocalDateTime zaman;
    private final String kullanici;
    private final String rol;
    private final String islem;
    private final String kayitNo;

    public IslemKaydi(LocalDateTime zaman, String kullanici, String rol, String islem, String kayitNo) {
        this.zaman = zaman;
        this.kullanici = kullanici;
        this.rol = rol;
        this.islem = islem;
        this.kayitNo = kayitNo;
    }

    public String getZaman() { return zaman.format(GOSTERIM); }
    public String getKullanici() { return kullanici; }
    public String getRol() { return rol; }
    public String getIslem() { return islem; }
    public String getKayitNo() { return kayitNo; }
}
