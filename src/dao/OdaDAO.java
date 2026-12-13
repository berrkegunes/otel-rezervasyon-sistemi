package dao;

import db.DatabaseConnection;
import model.Oda;
import model.Oda.OdaTipi;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OdaDAO {

    public List<Oda> tumOdalariGetir() throws SQLException {
        List<Oda> odalar = new ArrayList<>();
        String sql = "SELECT * FROM Oda ORDER BY OdaNo";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                odalar.add(mapOda(rs));
            }
        }
        return odalar;
    }

    public List<Oda> bosOdalariGetir() throws SQLException {
        List<Oda> odalar = new ArrayList<>();
        String sql = "SELECT * FROM Oda WHERE Dolu = 0 ORDER BY OdaNo";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                odalar.add(mapOda(rs));
            }
        }
        return odalar;
    }

    public List<Oda> bosOdalariTipeGoreGetir(OdaTipi tip) throws SQLException {
        List<Oda> odalar = new ArrayList<>();
        String sql = "SELECT * FROM Oda WHERE Dolu = 0 AND Tip = ? ORDER BY OdaNo";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, tip.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    odalar.add(mapOda(rs));
                }
            }
        }
        return odalar;
    }

    public void odaDurumGuncelle(int odaId, boolean dolu) throws SQLException {
        String sql = "UPDATE Oda SET Dolu = ? WHERE OdaId = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, dolu ? 1 : 0);
            ps.setInt(2, odaId);
            ps.executeUpdate();
        }
    }

    public Oda odaGetirById(int odaId) throws SQLException {
        String sql = "SELECT * FROM Oda WHERE OdaId = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, odaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapOda(rs);
            }
        }
        return null;
    }

    private Oda mapOda(ResultSet rs) throws SQLException {
        Oda oda = new Oda(
            rs.getInt("OdaId"),
            rs.getInt("OdaNo"),
            OdaTipi.valueOf(rs.getString("Tip")),
            rs.getBoolean("Dolu")
        );
        oda.setSonCikisTarihi(rs.getString("SonCikisTarihi"));
        oda.setTemizlikBaslangic(rs.getString("TemizlikBaslangic"));
        return oda;
    }

    public void temizlikBaslangicGuncelle(int odaId, String zaman) throws SQLException {
        String sql = "UPDATE Oda SET TemizlikBaslangic = ? WHERE OdaId = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, zaman);
            ps.setInt(2, odaId);
            ps.executeUpdate();
        }
    }
}
