package model;

public class Musteri {

    private int musteriId;
    private String ad;
    private String soyad;
    private String tcKimlik;
    private String telefon;
    private String email;

    public Musteri() {}

    public Musteri(String ad, String soyad, String tcKimlik, String telefon, String email) {
        this.ad = ad;
        this.soyad = soyad;
        this.tcKimlik = tcKimlik;
        this.telefon = telefon;
        this.email = email;
    }

    public int getMusteriId() { return musteriId; }
    public void setMusteriId(int musteriId) { this.musteriId = musteriId; }
    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }
    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }
    public String getTcKimlik() { return tcKimlik; }
    public void setTcKimlik(String tcKimlik) { this.tcKimlik = tcKimlik; }
    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return ad + " " + soyad + " (" + tcKimlik + ")";
    }
}
