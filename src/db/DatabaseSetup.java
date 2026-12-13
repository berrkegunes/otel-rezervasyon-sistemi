package db;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSetup {

    public static void kur() throws SQLException {
        Connection conn = DatabaseConnection.getConnection();

        tabloOlustur(conn, "Musteri",
                "MusteriId AUTOINCREMENT PRIMARY KEY, "
                + "Ad TEXT(50) NOT NULL, "
                + "Soyad TEXT(50) NOT NULL, "
                + "TcKimlik TEXT(11) NOT NULL, "
                + "Telefon TEXT(15), "
                + "Email TEXT(100)");

        tabloOlustur(conn, "Oda",
                "OdaId AUTOINCREMENT PRIMARY KEY, "
                + "OdaNo INTEGER NOT NULL, "
                + "Tip TEXT(20) NOT NULL, "
                + "Dolu BYTE, "
                + "SonCikisTarihi TEXT(20), "
                + "TemizlikBaslangic TEXT(30)");

        tabloOlustur(conn, "Rezervasyon",
                "RezervasyonId AUTOINCREMENT PRIMARY KEY, "
                + "MusteriId INTEGER NOT NULL, "
                + "OdaId INTEGER NOT NULL, "
                + "KisiSayisi INTEGER NOT NULL, "
                + "EkYatakSayisi INTEGER, "
                + "GirisTarihi TEXT(20) NOT NULL, "
                + "CikisTarihi TEXT(20) NOT NULL, "
                + "Aktif BYTE");

        tabloOlustur(conn, "BufeKullanim",
                "BufeId AUTOINCREMENT PRIMARY KEY, "
                + "RezervasyonId INTEGER NOT NULL, "
                + "UrunTipi TEXT(30) NOT NULL, "
                + "Adet INTEGER NOT NULL");

        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery("SELECT COUNT(*) AS Sayi FROM Oda");
        boolean bos = rs.next() && rs.getInt("Sayi") == 0;
        rs.close();
        st.close();

        if (bos) odaVerisiEkle(conn);
    }

    private static void tabloOlustur(Connection conn, String tabloAdi, String kolonlar) throws SQLException {
        DatabaseMetaData meta = conn.getMetaData();
        ResultSet rs = meta.getTables(null, null, tabloAdi, null);
        boolean var = rs.next();
        rs.close();
        if (!var) {
            ResultSet rs2 = meta.getTables(null, null, tabloAdi.toLowerCase(), null);
            var = rs2.next();
            rs2.close();
        }
        if (!var) {
            try (Statement st = conn.createStatement()) {
                st.execute("CREATE TABLE " + tabloAdi + " (" + kolonlar + ")");
            }
        }
    }

    private static void odaVerisiEkle(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO Oda (OdaNo, Tip, Dolu) VALUES (?, ?, 0)")) {
            for (int i = 1; i <= 10; i++) {
                ps.setInt(1, i); ps.setString(2, "SUIT"); ps.executeUpdate();
            }
            for (int i = 11; i <= 30; i++) {
                ps.setInt(1, i); ps.setString(2, "ORTA"); ps.executeUpdate();
            }
            for (int i = 31; i <= 60; i++) {
                ps.setInt(1, i); ps.setString(2, "EKONOMIK"); ps.executeUpdate();
            }
        }
    }
}
