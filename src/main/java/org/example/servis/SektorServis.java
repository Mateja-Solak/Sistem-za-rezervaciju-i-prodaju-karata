package org.example.servis;

import javafx.collections.*;
import org.example.db.DatabaseConnection;

import java.sql.*;

public class SektorServis {

    public ObservableList<ObservableList<Object>> getAll() throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        String sql = "SELECT s.idSektor, s.Naziv, s.Kapacitet, l.NazivSale, s.Lokacija_idLokacija " +
                "FROM sektor s JOIN lokacija l ON s.Lokacija_idLokacija=l.idLokacija ORDER BY s.idSektor";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(FXCollections.observableArrayList(
                        rs.getInt(1), rs.getString(2), rs.getInt(3), rs.getString(4), rs.getInt(5)));
        }
        return list;
    }

    public void add(String naziv, int kapacitet, int lokacijaId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO sektor (Naziv, Kapacitet, Lokacija_idLokacija) VALUES (?, ?, ?)")) {
            ps.setString(1, naziv); ps.setInt(2, kapacitet); ps.setInt(3, lokacijaId);
            ps.executeUpdate();
        }
    }

    public void update(int id, String naziv, int kapacitet, int lokacijaId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE sektor SET Naziv=?, Kapacitet=?, Lokacija_idLokacija=? WHERE idSektor=?")) {
            ps.setString(1, naziv); ps.setInt(2, kapacitet); ps.setInt(3, lokacijaId); ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM sektor WHERE idSektor=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
