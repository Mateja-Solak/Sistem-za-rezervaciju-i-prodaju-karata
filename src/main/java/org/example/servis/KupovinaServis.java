package org.example.servis;

import com.mysql.cj.exceptions.ConnectionIsClosedException;
import javafx.collections.*;
import org.example.db.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KupovinaServis {

    public ObservableList<ObservableList<Object>> getAll() throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        String sql = "SELECT k.idKupovina, k.DatumKupovine, k.UkupanIznos, k.NacinPlacanja, " +
                "COALESCE(CONCAT(r.Ime,' ',r.Prezime),'—'), COALESCE(k.Radnik_idRadnika,-1) " +
                "FROM Kupovina k LEFT JOIN Radnik r ON k.Radnik_idRadnika=r.idRadnika " +
                "ORDER BY k.idKupovina DESC";
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(FXCollections.observableArrayList(
                        rs.getInt(1), rs.getString(2), rs.getBigDecimal(3),
                        rs.getString(4), rs.getString(5), rs.getInt(6)));
        }
        return list;
    }

    public void add(BigDecimal iznos, String nacin, int radnikId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "INSERT INTO Kupovina (DatumKupovine, UkupanIznos, NacinPlacanja, Radnik_idRadnika) " +
                     "VALUES (NOW(), ?, ?, ?)")) {
            ps.setBigDecimal(1, iznos); ps.setString(2, nacin); ps.setInt(3, radnikId);
            ps.executeUpdate();
        }
    }

    public void update(int id, BigDecimal iznos, String nacin, int radnikId) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE Kupovina SET UkupanIznos=?, NacinPlacanja=?, Radnik_idRadnika=? WHERE idKupovina=?")) {
            ps.setBigDecimal(1, iznos); ps.setString(2, nacin); ps.setInt(3, radnikId); ps.setInt(4, id);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE Karta SET Kupovina_idKupovina=NULL WHERE Kupovina_idKupovina=?")) {
                ps.setInt(1, id); ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM Kupovina WHERE idKupovina=?")) {
                ps.setInt(1, id); ps.executeUpdate();
            }
        }
    }
    public List<String> getOsobaNaA() throws SQLException
    {
        String sql="Select Ime,Prezime from Kupac where Ime like '%A'";
        List<String>lista=new ArrayList<>();
        try(Connection con=DatabaseConnection.getConnection();
            Statement st=con.createStatement();
            ResultSet rs=st.executeQuery(sql))
        {
            while(rs.next())
            {
                lista.add(rs.getString("Ime")+" "+rs.getString("Prezime"));
            }
        }

        return lista;
    }

    public ObservableList<ObservableList<Object>> getKarteZaKupovinu(int kupId) throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        String sql = "SELECT k.idKarte, k.Sjediste, k.IdKarteAgencija, k.StatusKarte, " +
                "CONCAT(ko.Naziv,' / ',s.Naziv,' (',ks.CijenaKarte,' KM)') " +
                "FROM Karta k " +
                "JOIN Koncert_ima_Sektor ks " +
                "  ON k.Koncert_ima_Sektor_Koncert_idKoncerta=ks.Koncert_idKoncerta " +
                " AND k.Koncert_ima_Sektor_Sektor_idSektor=ks.Sektor_idSektor " +
                "JOIN Koncert ko ON ks.Koncert_idKoncerta=ko.idKoncerta " +
                "JOIN Sektor  s  ON ks.Sektor_idSektor=s.idSektor " +
                "WHERE k.Kupovina_idKupovina=? ORDER BY k.idKarte";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, kupId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(FXCollections.observableArrayList(
                        rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5)));
        }
        return list;
    }
}
