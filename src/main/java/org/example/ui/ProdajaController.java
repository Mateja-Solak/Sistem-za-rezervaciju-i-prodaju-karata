package org.example.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.SpinnerValueFactory.IntegerSpinnerValueFactory;
import javafx.scene.paint.Color;
import org.example.servis.ProdajaServis;
import org.example.servis.ProdajaServis.KupovinaRezultat;
import org.example.servis.ProdajaServis.RezervacijaRezultat;

import java.sql.SQLException;

public class ProdajaController {

    // Section 1
    @FXML private ComboBox<ComboItem> cbRezKupac;
    @FXML private ComboBox<ComboItem> cbRezAmbasador;
    @FXML private ComboBox<ComboItem> cbRezKoncert;
    @FXML private ComboBox<ComboItem> cbRezSektor;
    @FXML private Spinner<Integer>    spBrojKarata;
    @FXML private Label               lblRezRezultat;

    // Section 2
    @FXML private ComboBox<ComboItem> cbKupRezervacija;
    @FXML private ComboBox<ComboItem> cbKupRadnik;
    @FXML private ComboBox<String>    cbKupNacin;
    @FXML private Label               lblKupRezultat;

    // Section 3
    @FXML private ComboBox<ComboItem> cbDirKoncert;
    @FXML private ComboBox<ComboItem> cbDirSektor;
    @FXML private Spinner<Integer>    spDirBroj;
    @FXML private ComboBox<ComboItem> cbDirRadnik;
    @FXML private ComboBox<String>    cbDirNacin;
    @FXML private Label               lblDirRezultat;

    // Section 4
    @FXML private ComboBox<ComboItem>               cbSlobKoncert;
    @FXML private TableView<ObservableList<Object>> slobodnaTable;

    private final ObservableList<ObservableList<Object>> slobodnaData = FXCollections.observableArrayList();
    private final ProdajaServis servis = new ProdajaServis();

    @FXML
    @SuppressWarnings("unchecked")
    private void initialize() {
        spBrojKarata.setValueFactory(new IntegerSpinnerValueFactory(1, 100, 1));
        spDirBroj.setValueFactory(new IntegerSpinnerValueFactory(1, 100, 1));

        cbKupNacin.getItems().addAll("gotovina", "kartica");
        cbKupNacin.getSelectionModel().selectFirst();
        cbDirNacin.getItems().addAll("gotovina", "kartica");
        cbDirNacin.getSelectionModel().selectFirst();

        String[] cols = {"Sektor", "Kapacitet", "Prodato", "Slobodno", "Cijena (KM)"};
        for (int i = 0; i < cols.length; i++) {
            final int ci = i;
            TableColumn<ObservableList<Object>, Object> col = new TableColumn<>(cols[i]);
            col.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(ci)));
            col.setSortable(false);
            slobodnaTable.getColumns().add(col);
        }
        slobodnaTable.setItems(slobodnaData);

        loadAllCombos();
    }

    @FXML private void onRezKoncertChanged() { popuniSektore(cbRezKoncert, cbRezSektor); }
    @FXML private void onDirKoncertChanged() { popuniSektore(cbDirKoncert, cbDirSektor); }
    @FXML private void refreshData() { loadAllCombos(); }

    @FXML private void kreirajRezervaciju() {
        int kupacId     = UIUtils.getSelectedId(cbRezKupac);
        int ambasadorId = UIUtils.getSelectedId(cbRezAmbasador);
        int koncertId   = UIUtils.getSelectedId(cbRezKoncert);
        int sektorId    = UIUtils.getSelectedId(cbRezSektor);
        int brojKarata  = spBrojKarata.getValue();
        if (kupacId < 0 || ambasadorId < 0 || koncertId < 0 || sektorId < 0) {
            err("Popunite sva polja za kreiranje rezervacije."); return;
        }
        try {
            RezervacijaRezultat rez = servis.kreirajRezervaciju(kupacId, ambasadorId, koncertId, sektorId, brojKarata);
            if (rez != null) {
                setLabel(lblRezRezultat,
                        String.format("✔  Rezervacija #%d kreirana! %d karte. Provizija: %.2f KM",
                                rez.idRezervacije, brojKarata, rez.provizija), Color.GREEN);
                loadKupovinaRezervacijeCombo();
            }
        } catch (SQLException ex) { setLabel(lblRezRezultat, "✘ Greška: " + ex.getMessage(), Color.RED); }
    }

    @FXML private void pretvoriUKupovinu() {
        int rezervacijaId = UIUtils.getSelectedId(cbKupRezervacija);
        int radnikId      = UIUtils.getSelectedId(cbKupRadnik);
        String nacin      = cbKupNacin.getSelectionModel().getSelectedItem();
        if (rezervacijaId < 0 || radnikId < 0) {
            err("Odaberite rezervaciju i radnika."); return;
        }
        try {
            KupovinaRezultat kup = servis.pretvoriUKupovinu(rezervacijaId, radnikId, nacin);
            if (kup != null) {
                setLabel(lblKupRezultat,
                        String.format("✔  Kupovina #%d kreirana! %d karte. Ukupno: %.2f KM",
                                kup.idKupovine, kup.brojKarata, kup.ukupno), Color.GREEN);
                loadKupovinaRezervacijeCombo();
            }
        } catch (SQLException ex) { setLabel(lblKupRezultat, "✘ Greška: " + ex.getMessage(), Color.RED); }
    }

    @FXML private void direktnaKupovina() {
        int koncertId  = UIUtils.getSelectedId(cbDirKoncert);
        int sektorId   = UIUtils.getSelectedId(cbDirSektor);
        int brojKarata = spDirBroj.getValue();
        int radnikId   = UIUtils.getSelectedId(cbDirRadnik);
        String nacin   = cbDirNacin.getSelectionModel().getSelectedItem();
        if (koncertId < 0 || sektorId < 0) { err("Odaberite koncert i sektor."); return; }
        if (radnikId < 0) { err("Radnik je obavezan za direktnu kupovinu."); return; }
        try {
            KupovinaRezultat kup = servis.direktnaKupovina(koncertId, sektorId, brojKarata, radnikId, nacin);
            setLabel(lblDirRezultat,
                    String.format("✔  Kupovina #%d kreirana! %d karte direktno. Ukupno: %.2f KM",
                            kup.idKupovine, kup.brojKarata, kup.ukupno), Color.GREEN);
        } catch (SQLException ex) { setLabel(lblDirRezultat, "✘ Greška: " + ex.getMessage(), Color.RED); }
    }

    @FXML private void pregledSlobodnihMjesta() {
        int koncertId = UIUtils.getSelectedId(cbSlobKoncert);
        if (koncertId < 0) { err("Odaberite koncert."); return; }
        try { slobodnaData.setAll(servis.pregledSlobodnihMjesta(koncertId)); }
        catch (SQLException ex) { err("Greška: " + ex.getMessage()); }
    }

    private void popuniSektore(ComboBox<ComboItem> cbKoncert, ComboBox<ComboItem> cbSektor) {
        int koncertId = UIUtils.getSelectedId(cbKoncert);
        if (koncertId < 0) return;
        cbSektor.getItems().clear();
        try {
            for (ObservableList<Object> row : servis.getSektoriZaKoncert(koncertId))
                cbSektor.getItems().add(new ComboItem((int) row.get(0), str(row.get(1))));
            if (!cbSektor.getItems().isEmpty()) cbSektor.getSelectionModel().selectFirst();
        } catch (SQLException ex) { err("Greška pri učitavanju sektora: " + ex.getMessage()); }
    }

    private void loadAllCombos() {
        UIUtils.loadCombo(cbRezKupac,
                "SELECT idKupac, CONCAT(Ime,' ',Prezime) FROM Kupac ORDER BY Prezime, Ime", false);
        UIUtils.loadCombo(cbRezAmbasador,
                "SELECT idAmbasador, CONCAT(Ime,' ',Prezime) FROM Ambasador ORDER BY Prezime, Ime", false);
        UIUtils.loadCombo(cbRezKoncert,
                "SELECT idKoncerta, CONCAT(Naziv,' (',DATE(Datum),')') FROM Koncert ORDER BY Datum", false);
        UIUtils.loadCombo(cbKupRadnik,
                "SELECT idRadnika, CONCAT(Ime,' ',Prezime) FROM Radnik ORDER BY Prezime, Ime", false);
        UIUtils.loadCombo(cbDirKoncert,
                "SELECT idKoncerta, CONCAT(Naziv,' (',DATE(Datum),')') FROM Koncert ORDER BY Datum", false);
        UIUtils.loadCombo(cbDirRadnik,
                "SELECT idRadnika, CONCAT(Ime,' ',Prezime) FROM Radnik ORDER BY Prezime, Ime", false);
        UIUtils.loadCombo(cbSlobKoncert,
                "SELECT idKoncerta, CONCAT(Naziv,' (',DATE(Datum),')') FROM Koncert ORDER BY Datum", false);
        loadKupovinaRezervacijeCombo();
        if (!cbRezKoncert.getItems().isEmpty()) popuniSektore(cbRezKoncert, cbRezSektor);
        if (!cbDirKoncert.getItems().isEmpty()) popuniSektore(cbDirKoncert, cbDirSektor);
    }

    private void loadKupovinaRezervacijeCombo() {
        UIUtils.loadCombo(cbKupRezervacija,
                "SELECT r.idRezervacija, " +
                "CONCAT('#',r.idRezervacija,' — ',ku.Ime,' ',ku.Prezime," +
                "' | ',a.Ime,' ',a.Prezime,' (amba) | Prov: ',r.ZaradjenaProvizija,' KM') " +
                "FROM Rezervacija r " +
                "JOIN Kupac ku    ON r.Kupac_idKupac=ku.idKupac " +
                "JOIN Ambasador a ON r.Ambasador_idAmbasador=a.idAmbasador " +
                "WHERE r.StatusRezervacije='aktivna' ORDER BY r.idRezervacija DESC", false);
    }

    private void setLabel(Label lbl, String text, Color color) {
        lbl.setText(text); lbl.setTextFill(color);
    }

    private static String str(Object o) { return o == null ? "" : o.toString(); }
    private void err(String m) { new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait(); }
}
