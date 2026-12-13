package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Rezervasyon {

    private int rezervasyonId;
    private int musteriId;
    private int odaId;
    private int kisiSayisi;
    private int ekYatakSayisi;
    private String girisTarihi;  // "yyyy-MM-dd"
    private String cikisTarihi;  // "yyyy-MM-dd"
    private boolean aktif;

    public Rezervasyon() {}

    public Rezervasyon(int musteriId, int odaId, int kisiSayisi, int ekYatakSayisi,
                       String girisTarihi, String cikisTarihi) {
        this.musteriId = musteriId;
        this.odaId = odaId;
        this.kisiSayisi = kisiSayisi;
        this.ekYatakSayisi = ekYatakSayisi;
        this.girisTarihi = girisTarihi;
        this.cikisTarihi = cikisTarihi;
        this.aktif = true;
    }

    public int getRezervasyonId() { return rezervasyonId; }
    public void setRezervasyonId(int rezervasyonId) { this.rezervasyonId = rezervasyonId; }
    public int getMusteriId() { return musteriId; }
    public void setMusteriId(int musteriId) { this.musteriId = musteriId; }
    public int getOdaId() { return odaId; }
    public void setOdaId(int odaId) { this.odaId = odaId; }
    public int getKisiSayisi() { return kisiSayisi; }
    public void setKisiSayisi(int kisiSayisi) { this.kisiSayisi = kisiSayisi; }
    public int getEkYatakSayisi() { return ekYatakSayisi; }
    public void setEkYatakSayisi(int ekYatakSayisi) { this.ekYatakSayisi = ekYatakSayisi; }
    public String getGirisTarihi() { return girisTarihi; }
    public void setGirisTarihi(String girisTarihi) { this.girisTarihi = girisTarihi; }
    public String getCikisTarihi() { return cikisTarihi; }
    public void setCikisTarihi(String cikisTarihi) { this.cikisTarihi = cikisTarihi; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    public long getGunSayisi() {
        try {
            LocalDate giris = LocalDate.parse(girisTarihi);
            LocalDate cikis = LocalDate.parse(cikisTarihi);
            long gun = ChronoUnit.DAYS.between(giris, cikis);
            return gun < 1 ? 1 : gun;
        } catch (Exception e) {
            return 1;
        }
    }
}
