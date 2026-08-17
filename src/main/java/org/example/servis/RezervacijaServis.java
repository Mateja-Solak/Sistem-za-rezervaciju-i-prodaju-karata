package org.example.servis;

import javafx.collections.*;
import org.example.db.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;

public class RezervacijaServis {

    public ObservableList<ObservableList<Object>> getAll() throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        String sql = "SELECT r.idRezervacija, r.VrijemeRezervacije, r.RokIsteka, " +
                "r.StatusRezervacije, r.ZaradjenaProvizija, " +
                "COALESCE(CONCAT(ku.Ime,' ',ku.Prezime),'—'), " +
                "COALESCE(CONCAT(a.Ime,' ',a.Prezime),'—'), " +
                "COALESCE(r.Kupac_idKupac,-1), COALESCE(r.Ambasador_idAmbasador,-1) " +
                "FROM Rezervacija r " +
                "LEFT JOIN Kupac ku    ON r.Kupac_idKupac=ku.idKupac " +
                "LEFT JOIN Ambasador a ON r.Ambasador_idAmbasador=a.idAmbasador " +
                "ORDER BY r.idRezervacija DESC";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(FXCollections.observableArrayList(
                        rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getBigDecimal(5),
                        rs.getString(6), rs.getString(7),
                        rs.getInt(8), rs.getInt(9)));
        }
        return list;
    }

    public void add(String status, BigDecimal provizija, int kupacId, int ambasadorId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO Rezervacija (RokIsteka, StatusRezervacije, ZaradjenaProvizija, " +
                     "Kupac_idKupac, Ambasador_idAmbasador) VALUES (NOW(), ?, ?, ?, ?)")) {
            ps.setString(1, status); ps.setBigDecimal(2, provizija);
            ps.setInt(3, kupacId); ps.setInt(4, ambasadorId);
            ps.executeUpdate();
        }
    }

    public void update(int id, String status, BigDecimal provizija, int kupacId, int ambasadorId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE Rezervacija SET StatusRezervacije=?, ZaradjenaProvizija=?, " +
                     "Kupac_idKupac=?, Ambasador_idAmbasador=? WHERE idRezervacija=?")) {
            ps.setString(1, status); ps.setBigDecimal(2, provizija);
            ps.setInt(3, kupacId); ps.setInt(4, ambasadorId); ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM Rezervacija WHERE idRezervacija=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
