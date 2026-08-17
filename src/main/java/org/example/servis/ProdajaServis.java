package org.example.servis;

import javafx.collections.*;
import org.example.db.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.*;

public class ProdajaServis {

    public static class RezervacijaRezultat {
        public final int idRezervacije;
        public final double provizija;
        RezervacijaRezultat(int id, double prov) { idRezervacije = id; provizija = prov; }
    }

    public static class KupovinaRezultat {
        public final int idKupovine;
        public final double ukupno;
        public final int brojKarata;
        KupovinaRezultat(int id, double ukupno, int broj) { idKupovine = id; this.ukupno = ukupno; brojKarata = broj; }
    }

    public RezervacijaRezultat kreirajRezervaciju(int kupacId, int ambasadorId,
                                                   int koncertId, int sektorId, int brojKarata) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             CallableStatement cs = con.prepareCall("{CALL kreiraj_rezervaciju(?, ?, ?, ?, ?)}")) {
            cs.setInt(1, kupacId); cs.setInt(2, ambasadorId);
            cs.setInt(3, koncertId); cs.setInt(4, sektorId); cs.setInt(5, brojKarata);
            boolean hasResult = cs.execute();
            if (hasResult) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next())
                        return new RezervacijaRezultat(rs.getInt("idRezervacije"), rs.getDouble("ZaradjenaProvizija"));
                }
            }
        }
        return null;
    }

    public KupovinaRezultat pretvoriUKupovinu(int rezervacijaId, int radnikId, String nacin) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             CallableStatement cs = con.prepareCall("{CALL pretvori_u_kupovinu(?, ?, ?)}")) {
            cs.setInt(1, rezervacijaId); cs.setInt(2, radnikId); cs.setString(3, nacin);
            boolean hasResult = cs.execute();
            if (hasResult) {
                try (ResultSet rs = cs.getResultSet()) {
                    if (rs.next())
                        return new KupovinaRezultat(
                                rs.getInt("idKupovine"), rs.getDouble("UkupanIznos"), rs.getInt("BrojKarata"));
                }
            }
        }
        return null;
    }

    public KupovinaRezultat direktnaKupovina(int koncertId, int sektorId,
                                              int brojKarata, int radnikId, String nacin) throws SQLException {
        try (Connection con = DatabaseConnection.getConnection()) {
            BigDecimal cijena;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT CijenaKarte FROM Koncert_ima_Sektor WHERE Koncert_idKoncerta=? AND Sektor_idSektor=?")) {
                ps.setInt(1, koncertId); ps.setInt(2, sektorId);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) throw new SQLException("Nema podataka o cijeni za odabrani sektor.");
                cijena = rs.getBigDecimal(1);
            }
            BigDecimal ukupno = cijena.multiply(BigDecimal.valueOf(brojKarata));

            int kupovinaId;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Kupovina (DatumKupovine, UkupanIznos, NacinPlacanja, Radnik_idRadnika) " +
                    "VALUES (NOW(), ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                ps.setBigDecimal(1, ukupno); ps.setString(2, nacin); ps.setInt(3, radnikId);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (!keys.next()) throw new SQLException("Greška: nije dobiven ID kupovine.");
                kupovinaId = keys.getInt(1);
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Karta (Sjediste, IdKarteAgencija, StatusKarte, " +
                    "Kupovina_idKupovina, Rezervacija_idRezervacija, " +
                    "Koncert_ima_Sektor_Koncert_idKoncerta, Koncert_ima_Sektor_Sektor_idSektor) " +
                    "VALUES (NULL, ?, 'prodata', ?, NULL, ?, ?)")) {
                for (int i = 1; i <= brojKarata; i++) {
                    ps.setString(1, "KUP-" + kupovinaId + "-" + i);
                    ps.setInt(2, kupovinaId); ps.setInt(3, koncertId); ps.setInt(4, sektorId);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            return new KupovinaRezultat(kupovinaId, ukupno.doubleValue(), brojKarata);
        }
    }

    public ObservableList<ObservableList<Object>> pregledSlobodnihMjesta(int koncertId) throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        try (Connection con = DatabaseConnection.getConnection();
             CallableStatement cs = con.prepareCall("{CALL slobodna_mjesta_po_sektoru(?)}")) {
            cs.setInt(1, koncertId);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next())
                    list.add(FXCollections.observableArrayList(
                            rs.getString("NazivSektora"), rs.getInt("Kapacitet"),
                            rs.getInt("Prodato"), rs.getInt("Slobodno"),
                            rs.getBigDecimal("CijenaKarte")));
            }
        }
        return list;
    }

    public ObservableList<ObservableList<Object>> getSektoriZaKoncert(int koncertId) throws SQLException {
        ObservableList<ObservableList<Object>> list = FXCollections.observableArrayList();
        String sql = "SELECT s.idSektor, CONCAT(s.Naziv,' (cijena: ',ks.CijenaKarte,' KM)') " +
                "FROM Sektor s JOIN Koncert_ima_Sektor ks ON ks.Sektor_idSektor=s.idSektor " +
                "WHERE ks.Koncert_idKoncerta=? ORDER BY s.Naziv";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, koncertId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                list.add(FXCollections.observableArrayList(rs.getInt(1), rs.getString(2)));
        }
        return list;
    }
}
