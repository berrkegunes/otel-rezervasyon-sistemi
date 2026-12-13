package model;

public class BufeKullanim {

    public enum UrunTipi {
        GAZLI_ICECEK("Gazlı İçecek", 25.0),
        KAHVE("Kahve Türevleri", 20.0),
        SU("Su", 10.0);

        private final String ad;
        private final double fiyat;

        UrunTipi(String ad, double fiyat) {
            this.ad = ad;
            this.fiyat = fiyat;
        }

        public String getAd() { return ad; }
        public double getFiyat() { return fiyat; }
    }

    private int bufeId;
    private int rezervasyonId;
    private UrunTipi urunTipi;
    private int adet;

    public BufeKullanim() {}

    public BufeKullanim(int rezervasyonId, UrunTipi urunTipi, int adet) {
        this.rezervasyonId = rezervasyonId;
        this.urunTipi = urunTipi;
        this.adet = adet;
    }

    public int getBufeId() { return bufeId; }
    public void setBufeId(int bufeId) { this.bufeId = bufeId; }
    public int getRezervasyonId() { return rezervasyonId; }
    public void setRezervasyonId(int rezervasyonId) { this.rezervasyonId = rezervasyonId; }
    public UrunTipi getUrunTipi() { return urunTipi; }
    public void setUrunTipi(UrunTipi urunTipi) { this.urunTipi = urunTipi; }
    public int getAdet() { return adet; }
    public void setAdet(int adet) { this.adet = adet; }

    public double getToplam() {
        return urunTipi.getFiyat() * adet;
    }
}
