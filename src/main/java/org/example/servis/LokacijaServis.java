package org.example.servis;

import javafx.collections.*;
import org.example.db.DatabaseConnection;

import java.sql.*;

public class LokacijaServis {

    public ObservableList<ObservableList<Object>> getAll() throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT idLokacija, NazivSale, Adresa, Kapacitet FROM lokacija ORDER BY idLokacija")) {
            while (rs.next())
                list.add(FXCollections.observableArrayList(
                        rs.getInt(1), rs.getString(2), rs.getString(3), rs.getObject(4)));
        }
        return list;
    }

    public void add(String naziv, String adresa, Integer kapacitet) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO lokacija (NazivSale, Adresa, Kapacitet) VALUES (?, ?, ?)")) {
            ps.setString(1, naziv); ps.setString(2, adresa);
            if (kapacitet == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, kapacitet);
            ps.executeUpdate();
        }
    }

    public void update(int id, String naziv, String adresa, Integer kapacitet) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE lokacija SET NazivSale=?, Adresa=?, Kapacitet=? WHERE idLokacija=?")) {
            ps.setString(1, naziv); ps.setString(2, adresa);
            if (kapacitet == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, kapacitet);
            ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM lokacija WHERE idLokacija=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
