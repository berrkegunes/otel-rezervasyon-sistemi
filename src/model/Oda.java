package model;

public class Oda {

    public enum OdaTipi {
        SUIT("Suit", 3, 1000.0, 2, 10),
        ORTA("Orta Sınıf", 2, 750.0, 2, 20),
        EKONOMIK("Ekonomik", 2, 400.0, 1, 30);

        private final String ad;
        private final int maxKisi;
        private final double gunlukFiyat;
        private final int maxEkYatak;
        private final int toplamOdaSayisi;

        OdaTipi(String ad, int maxKisi, double gunlukFiyat, int maxEkYatak, int toplamOdaSayisi) {
            this.ad = ad;
            this.maxKisi = maxKisi;
            this.gunlukFiyat = gunlukFiyat;
            this.maxEkYatak = maxEkYatak;
            this.toplamOdaSayisi = toplamOdaSayisi;
        }

        public String getAd() { return ad; }
        public int getMaxKisi() { return maxKisi; }
        public double getGunlukFiyat() { return gunlukFiyat; }
        public int getMaxEkYatak() { return maxEkYatak; }
        public int getToplamOdaSayisi() { return toplamOdaSayisi; }

        public int getRezervasyonMaxKisi() {
            return maxKisi + maxEkYatak;
        }

        public String getKapasite() {
            return maxKisi + " kişi (ek yatakla max " + getRezervasyonMaxKisi() + " kişi)";
        }
    }

    private int odaId;
    private int odaNo;
    private OdaTipi tip;
    private boolean dolu;
    private String sonCikisTarihi;
    private String temizlikBaslangic;

    public Oda() {}

    public Oda(int odaId, int odaNo, OdaTipi tip, boolean dolu) {
        this.odaId = odaId;
        this.odaNo = odaNo;
        this.tip = tip;
        this.dolu = dolu;
    }

    public int getOdaId() { return odaId; }
    public void setOdaId(int odaId) { this.odaId = odaId; }
    public int getOdaNo() { return odaNo; }
    public void setOdaNo(int odaNo) { this.odaNo = odaNo; }
    public OdaTipi getTip() { return tip; }
    public void setTip(OdaTipi tip) { this.tip = tip; }
    public boolean isDolu() { return dolu; }
    public void setDolu(boolean dolu) { this.dolu = dolu; }
    public String getSonCikisTarihi() { return sonCikisTarihi; }
    public void setSonCikisTarihi(String sonCikisTarihi) { this.sonCikisTarihi = sonCikisTarihi; }
    public String getTemizlikBaslangic() { return temizlikBaslangic; }
    public void setTemizlikBaslangic(String temizlikBaslangic) { this.temizlikBaslangic = temizlikBaslangic; }

    @Override
    public String toString() {
        return "Oda " + odaNo + " - " + tip.getAd() + (dolu ? " [DOLU]" : " [BOŞ]");
    }
}
