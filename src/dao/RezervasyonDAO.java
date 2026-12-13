package dao;

import db.DatabaseConnection;
import model.Rezervasyon;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RezervasyonDAO {

    public int rezervasyonEkle(Rezervasyon r) throws SQLException {
        String sql = "INSERT INTO Rezervasyon (MusteriId, OdaId, KisiSayisi, EkYatakSayisi, GirisTarihi, CikisTarihi, Aktif) "
                   + "VALUES (?, ?, ?, ?, ?, ?, 1)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql,
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getMusteriId());
            ps.setInt(2, r.getOdaId());
            ps.setInt(3, r.getKisiSayisi());
            ps.setInt(4, r.getEkYatakSayisi());
            ps.setString(5, r.getGirisTarihi());
            ps.setString(6, r.getCikisTarihi());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public Rezervasyon aktifRezervasyonGetirByOdaId(int odaId) throws SQLException {
        String sql = "SELECT * FROM Rezervasyon WHERE OdaId = ? AND Aktif = 1";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, odaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRezervasyon(rs);
            }
        }
        return null;
    }

    public List<Rezervasyon> aktifRezervasyonlariGetir() throws SQLException {
        List<Rezervasyon> liste = new ArrayList<>();
        String sql = "SELECT * FROM Rezervasyon WHERE Aktif = 1";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapRezervasyon(rs));
        }
        return liste;
    }

    public void rezervasyonKapat(int rezervasyonId) throws SQLException {
        String sql = "UPDATE Rezervasyon SET Aktif = 0 WHERE RezervasyonId = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, rezervasyonId);
            ps.executeUpdate();
        }
    }

    private Rezervasyon mapRezervasyon(ResultSet rs) throws SQLException {
        Rezervasyon r = new Rezervasyon();
        r.setRezervasyonId(rs.getInt("RezervasyonId"));
        r.setMusteriId(rs.getInt("MusteriId"));
        r.setOdaId(rs.getInt("OdaId"));
        r.setKisiSayisi(rs.getInt("KisiSayisi"));
        r.setEkYatakSayisi(rs.getInt("EkYatakSayisi"));
        r.setGirisTarihi(rs.getString("GirisTarihi"));
        r.setCikisTarihi(rs.getString("CikisTarihi"));
        r.setAktif(rs.getBoolean("Aktif"));
        return r;
    }
}
