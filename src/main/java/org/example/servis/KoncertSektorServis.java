package org.example.servis;

import javafx.collections.*;
import org.example.db.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;

public class KoncertSektorServis {

    public ObservableList<ObservableList<Object>> getAll() throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        String sql = "SELECT k.Naziv, s.Naziv, ks.CijenaKarte, ks.Koncert_idKoncerta, ks.Sektor_idSektor " +
                "FROM Koncert_ima_Sektor ks " +
                "JOIN Koncert k ON ks.Koncert_idKoncerta=k.idKoncerta " +
                "JOIN Sektor  s ON ks.Sektor_idSektor=s.idSektor " +
                "ORDER BY k.Naziv, s.Naziv";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(FXCollections.observableArrayList(
                        rs.getString(1), rs.getString(2), rs.getBigDecimal(3),
                        rs.getInt(4), rs.getInt(5)));
        }
        return list;
    }

    public void add(int koncertId, int sektorId, BigDecimal cijena) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO Koncert_ima_Sektor (Koncert_idKoncerta, Sektor_idSektor, CijenaKarte) VALUES (?, ?, ?)")) {
            ps.setInt(1, koncertId); ps.setInt(2, sektorId); ps.setBigDecimal(3, cijena);
            ps.executeUpdate();
        }
    }

    public void update(int koncertId, int sektorId, BigDecimal cijena) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE Koncert_ima_Sektor SET CijenaKarte=? WHERE Koncert_idKoncerta=? AND Sektor_idSektor=?")) {
            ps.setBigDecimal(1, cijena); ps.setInt(2, koncertId); ps.setInt(3, sektorId);
            ps.executeUpdate();
        }
    }

    public void delete(int koncertId, int sektorId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM Koncert_ima_Sektor WHERE Koncert_idKoncerta=? AND Sektor_idSektor=?")) {
            ps.setInt(1, koncertId); ps.setInt(2, sektorId);
            ps.executeUpdate();
        }
    }
}
