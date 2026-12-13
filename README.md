# Otel Rezervasyon ve Yönetim Sistemi (Okul Projesi)

> **Okul Projesi (University Course Project):** Nesne Yönelimli Programlama ve veritabanı dersleri kapsamında **Java Swing** ve **JDBC (UCanAccess / MS Access)** ile katmanlı mimari (Model / DAO / DB / GUI) kullanılarak geliştirilmiş masaüstü otel rezervasyon uygulamasıdır.

## Özellikler

- **Oda Yönetimi (`OdaListePanel`, `OdaDAO`):** Oda tipleri, fiyatlandırma, doluluk/müsaitlik durumu listeleme ve güncelleme.
- **Rezervasyon & Takvim (`RezervasyonPanel`, `TakvimDialog`, `RezervasyonDAO`):** Tarih seçici diyalog ile müşteri kaydı ve oda rezervasyonu oluşturma.
- **Büfe / Minibar Takibi (`BufeDAO`, `BufeKullanim`):** Konaklama süresince müşterilerin ek harcamalarının kaydedilmesi.
- **Çıkış ve Faturalama (`CikisPanel`):** Konaklama günü ve büfe harcamaları dahil toplam tutar hesaplama ve check-out işlemi.
- **Otomatik Veritabanı Kurulumu (`DatabaseSetup`):** Uygulama başlangıcında gerekli tabloların oluşturulması.

## Teknoloji Yığını

- **Dil & Arayüz:** Java (JDK) & Java Swing (`JFrame`, `JPanel`, `JDialog`)
- **Veri Erişimi:** JDBC + UCanAccess (MS Access)
- **Mimari:** `model`, `dao`, `db`, `gui` katmanlı yapı

## Kurulum ve Çalıştırma

1. [UCanAccess](https://ucanaccess.sourceforge.net/) JDBC kütüphanelerini (`ucanaccess`, `jackcess`, `hsqldb`, `commons-lang3`, `commons-logging`) `lib/` klasörüne ekleyin.
2. Projeyi IDE üzerinden veya komut satırından derleyip `Main` sınıfını çalıştırın:

```bash
javac -cp "lib/*" -d out src/Main.java src/model/*.java src/db/*.java src/dao/*.java src/gui/*.java
java -cp "out;lib/*" Main
```
