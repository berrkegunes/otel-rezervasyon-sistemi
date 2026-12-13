package dao;

import db.DatabaseConnection;
import model.BufeKullanim;
import model.BufeKullanim.UrunTipi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BufeDAO {

    public void bufeEkle(BufeKullanim b) throws SQLException {
        String sql = "INSERT INTO BufeKullanim (RezervasyonId, UrunTipi, Adet) VALUES (?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, b.getRezervasyonId());
            ps.setString(2, b.getUrunTipi().name());
            ps.setInt(3, b.getAdet());
            ps.executeUpdate();
        }
    }

    public List<BufeKullanim> rezervasyonaBufeGetir(int rezervasyonId) throws SQLException {
        List<BufeKullanim> liste = new ArrayList<>();
        String sql = "SELECT * FROM BufeKullanim WHERE RezervasyonId = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, rezervasyonId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BufeKullanim b = new BufeKullanim();
                    b.setBufeId(rs.getInt("BufeId"));
                    b.setRezervasyonId(rs.getInt("RezervasyonId"));
                    b.setUrunTipi(UrunTipi.valueOf(rs.getString("UrunTipi")));
                    b.setAdet(rs.getInt("Adet"));
                    liste.add(b);
                }
            }
        }
        return liste;
    }

    public double toplamBufeTutari(int rezervasyonId) throws SQLException {
        double toplam = 0;
        for (BufeKullanim b : rezervasyonaBufeGetir(rezervasyonId)) {
            toplam += b.getToplam();
        }
        return toplam;
    }
}
