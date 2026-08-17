package org.example.servis;

import javafx.collections.*;
import org.example.db.DatabaseConnection;

import java.sql.*;

public class KoncertServis {

    public ObservableList<ObservableList<Object>> getAll() throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        String sql = "SELECT k.idKoncerta, k.Naziv, k.Datum, k.Vrijeme, l.NazivSale, k.Lokacija_idLokacija " +
                "FROM koncert k JOIN lokacija l ON k.Lokacija_idLokacija=l.idLokacija ORDER BY k.Datum DESC";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(FXCollections.observableArrayList(
                        rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getInt(6)));
        }
        return list;
    }

    public void add(String naziv, String datum, String vrijeme, int lokacijaId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO koncert (Naziv, Datum, Vrijeme, Lokacija_idLokacija) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, naziv); ps.setString(2, datum);
            ps.setString(3, vrijeme); ps.setInt(4, lokacijaId);
            ps.executeUpdate();
        }
    }

    public void update(int id, String naziv, String datum, String vrijeme, int lokacijaId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE koncert SET Naziv=?, Datum=?, Vrijeme=?, Lokacija_idLokacija=? WHERE idKoncerta=?")) {
            ps.setString(1, naziv); ps.setString(2, datum);
            ps.setString(3, vrijeme); ps.setInt(4, lokacijaId); ps.setInt(5, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM koncert WHERE idKoncerta=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public ObservableList<ObservableList<Object>> getIzvodjaci(int koncertId) throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        String sql = "SELECT i.idIzvodjac, i.Naziv FROM izvodjac i " +
                "JOIN koncert_izvodjac ki ON i.idIzvodjac=ki.Izvodjac_idIzvodjac " +
                "WHERE ki.Koncert_idKoncerta=? ORDER BY i.Naziv";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, koncertId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(FXCollections.observableArrayList(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }

    public ObservableList<ObservableList<Object>> getAvailableIzvodjaci(int koncertId) throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        String sql = "SELECT idIzvodjac, Naziv FROM izvodjac WHERE idIzvodjac NOT IN " +
                "(SELECT Izvodjac_idIzvodjac FROM koncert_izvodjac WHERE Koncert_idKoncerta=?) ORDER BY Naziv";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, koncertId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(FXCollections.observableArrayList(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }

    public void dodajIzvodjaca(int koncertId, int izvodjacId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO koncert_izvodjac (Koncert_idKoncerta, Izvodjac_idIzvodjac) VALUES (?, ?)")) {
            ps.setInt(1, koncertId); ps.setInt(2, izvodjacId);
            ps.executeUpdate();
        }
    }

    public void ukloniIzvodjaca(int koncertId, int izvodjacId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "DELETE FROM koncert_izvodjac WHERE Koncert_idKoncerta=? AND Izvodjac_idIzvodjac=?")) {
            ps.setInt(1, koncertId); ps.setInt(2, izvodjacId);
            ps.executeUpdate();
        }
    }

    public ObservableList<ObservableList<Object>> getPrihodiPoKoncertu() throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        String sql = "SELECT NazivKoncerta, Datum, NazivSale, BrojProdatihKarata, UkupanPrihod " +
                "FROM v_prihod_po_koncertu ORDER BY Datum DESC";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(FXCollections.observableArrayList(
                        rs.getString(1), rs.getString(2),
                        rs.getString(3), rs.getInt(4), rs.getBigDecimal(5)));
        }
        return list;
    }
}
