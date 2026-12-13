package dao;

import db.DatabaseConnection;
import model.Musteri;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MusteriDAO {

    public int musteriEkle(Musteri m) throws SQLException {
        String sql = "INSERT INTO Musteri (Ad, Soyad, TcKimlik, Telefon, Email) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getAd());
            ps.setString(2, m.getSoyad());
            ps.setString(3, m.getTcKimlik());
            ps.setString(4, m.getTelefon());
            ps.setString(5, m.getEmail());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public Musteri musteriGetirByTc(String tc) throws SQLException {
        String sql = "SELECT * FROM Musteri WHERE TcKimlik = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, tc);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapMusteri(rs);
            }
        }
        return null;
    }

    public List<Musteri> tumMusterileriGetir() throws SQLException {
        List<Musteri> liste = new ArrayList<>();
        String sql = "SELECT * FROM Musteri ORDER BY Soyad, Ad";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapMusteri(rs));
        }
        return liste;
    }

    private Musteri mapMusteri(ResultSet rs) throws SQLException {
        Musteri m = new Musteri(
            rs.getString("Ad"),
            rs.getString("Soyad"),
            rs.getString("TcKimlik"),
            rs.getString("Telefon"),
            rs.getString("Email")
        );
        m.setMusteriId(rs.getInt("MusteriId"));
        return m;
    }
}
