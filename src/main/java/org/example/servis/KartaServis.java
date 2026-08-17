package org.example.servis;

import javafx.collections.*;
import org.example.db.DatabaseConnection;

import java.sql.*;

public class KartaServis {

    public ObservableList<ObservableList<Object>> getAll() throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        String sql = "SELECT idKarte, Sjediste, IdKarteAgencija, StatusKarte, " +
                "CONCAT(NazivKoncerta,' / ',NazivSektora), " +
                "CONCAT('#',Kupovina_idKupovina), " +
                "CONCAT('#',Rezervacija_idRezervacija), " +
                "(Koncert_ima_Sektor_Koncert_idKoncerta*10000+Koncert_ima_Sektor_Sektor_idSektor), " +
                "Kupovina_idKupovina, Rezervacija_idRezervacija " +
                "FROM v_karte_detalji " +
                "ORDER BY idKarte";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int kupId = rs.getInt(9); if (rs.wasNull()) kupId = -1;
                int rezId = rs.getInt(10); if (rs.wasNull()) rezId = -1;
                list.add(FXCollections.observableArrayList(
                        rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5),
                        rs.getString(6), rs.getString(7),
                        rs.getInt(8), kupId, rezId));
            }
        }
        return list;
    }
    public void add(String sjediste, String idAgencija, String status,
                    int koncId, int sekId, int kupId, int rezId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO Karta (Sjediste, IdKarteAgencija, StatusKarte, " +
                     "Kupovina_idKupovina, Rezervacija_idRezervacija, " +
                     "Koncert_ima_Sektor_Koncert_idKoncerta, Koncert_ima_Sektor_Sektor_idSektor) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, sjediste.isEmpty() ? null : sjediste);
            ps.setString(2, idAgencija.isEmpty() ? "AUTO" : idAgencija);
            ps.setString(3, status);
            if (kupId < 0) ps.setNull(4, Types.INTEGER); else ps.setInt(4, kupId);
            if (rezId < 0) ps.setNull(5, Types.INTEGER); else ps.setInt(5, rezId);
            ps.setInt(6, koncId); ps.setInt(7, sekId);
            ps.executeUpdate();
        }
    }

    public void update(int id, String sjediste, String idAgencija, String status,
                       int koncId, int sekId, int kupId, int rezId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE Karta SET Sjediste=?, IdKarteAgencija=?, StatusKarte=?, " +
                     "Kupovina_idKupovina=?, Rezervacija_idRezervacija=?, " +
                     "Koncert_ima_Sektor_Koncert_idKoncerta=?, Koncert_ima_Sektor_Sektor_idSektor=? " +
                     "WHERE idKarte=?")) {
            ps.setString(1, sjediste.isEmpty() ? null : sjediste);
            ps.setString(2, idAgencija.isEmpty() ? null : idAgencija);
            ps.setString(3, status);
            if (kupId < 0) ps.setNull(4, Types.INTEGER); else ps.setInt(4, kupId);
            if (rezId < 0) ps.setNull(5, Types.INTEGER); else ps.setInt(5, rezId);
            ps.setInt(6, koncId); ps.setInt(7, sekId); ps.setInt(8, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Karta WHERE idKarte=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public ObservableList<ObservableList<Object>> getKoncertSektori() throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        String sql = "SELECT ks.Koncert_idKoncerta, ks.Sektor_idSektor, " +
                "CONCAT(k.Naziv,' / ',s.Naziv,' (',ks.CijenaKarte,' KM)') " +
                "FROM Koncert_ima_Sektor ks " +
                "JOIN Koncert k ON ks.Koncert_idKoncerta=k.idKoncerta " +
                "JOIN Sektor  s ON ks.Sektor_idSektor=s.idSektor " +
                "ORDER BY k.Naziv, s.Naziv";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int encId = rs.getInt(1) * 10000 + rs.getInt(2);
                list.add(FXCollections.observableArrayList(encId, rs.getString(3)));
            }
        }
        return list;
    }
}
