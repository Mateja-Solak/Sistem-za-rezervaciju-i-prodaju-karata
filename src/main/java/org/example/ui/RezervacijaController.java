package org.example.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.servis.RezervacijaServis;

import java.math.BigDecimal;
import java.sql.SQLException;

public class RezervacijaController {

    @FXML private TableView<ObservableList<Object>> table;
    @FXML private ComboBox<String>    cbStatus;
    @FXML private TextField           tfProvizija;
    @FXML private ComboBox<ComboItem> cbKupac;
    @FXML private ComboBox<ComboItem> cbAmbasador;

    private final ObservableList<ObservableList<Object>> data = FXCollections.observableArrayList();
    private final RezervacijaServis servis = new RezervacijaServis();
    private int selectedId = -1;

    @FXML
    @SuppressWarnings("unchecked")
    private void initialize() {
        cbStatus.getItems().addAll("aktivna", "istekla", "potvrdjena", "otkazana");
        cbStatus.getSelectionModel().selectFirst();
        tfProvizija.setText("0.00");

        String[] cols = {"ID", "Vrijeme rezervacije", "Rok isteka", "Status", "Provizija (KM)", "Kupac", "Ambasador"};
        for (int i = 0; i < cols.length; i++) {
            final int ci = i;
            TableColumn<ObservableList<Object>, Object> col = new TableColumn<>(cols[i]);
            col.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(ci)));
            col.setSortable(false);
            table.getColumns().add(col);
        }
        for (int ci : new int[]{7, 8}) {
            final int c = ci;
            TableColumn<ObservableList<Object>, Object> hid = new TableColumn<>("");
            hid.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(c)));
            hid.setVisible(false);
            table.getColumns().add(hid);
        }
        table.getColumns().get(0).setMaxWidth(55);
        table.getColumns().get(1).setPrefWidth(140);
        table.getColumns().get(2).setPrefWidth(140);
        table.getColumns().get(5).setPrefWidth(140);
        table.setItems(data);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, row) -> {
            if (row != null) {
                selectedId = (int) row.get(0);
                Object prov = row.get(4);
                tfProvizija.setText(prov == null ? "0.00" : prov.toString());
                cbStatus.getSelectionModel().select(str(row.get(3)));
                UIUtils.selectComboById(cbKupac,     (int) row.get(7));
                UIUtils.selectComboById(cbAmbasador, (int) row.get(8));
            }
        });
        loadCombos();
        loadData();
    }

    @FXML private void addRecord() {
        int kupacId     = UIUtils.getSelectedId(cbKupac);
        int ambasadorId = UIUtils.getSelectedId(cbAmbasador);
        if (kupacId < 0)     { err("Kupac je obavezan."); return; }
        if (ambasadorId < 0) { err("Ambasador je obavezan."); return; }
        try {
            String prov = tfProvizija.getText().trim();
            servis.add(cbStatus.getSelectionModel().getSelectedItem(),
                    new BigDecimal(prov.isEmpty() ? "0" : prov), kupacId, ambasadorId);
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri dodavanju: " + ex.getMessage()); }
    }

    @FXML private void updateRecord() {
        if (selectedId < 0) { err("Odaberite red za izmjenu."); return; }
        int kupacId     = UIUtils.getSelectedId(cbKupac);
        int ambasadorId = UIUtils.getSelectedId(cbAmbasador);
        if (kupacId < 0)     { err("Kupac je obavezan."); return; }
        if (ambasadorId < 0) { err("Ambasador je obavezan."); return; }
        try {
            String prov = tfProvizija.getText().trim();
            servis.update(selectedId, cbStatus.getSelectionModel().getSelectedItem(),
                    new BigDecimal(prov.isEmpty() ? "0" : prov), kupacId, ambasadorId);
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri izmjeni: " + ex.getMessage()); }
    }

    @FXML private void deleteRecord() {
        if (selectedId < 0) { err("Odaberite red za brisanje."); return; }
        if (!confirm("Obrisati rezervaciju ID=" + selectedId + "?")) return;
        try {
            servis.delete(selectedId);
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri brisanju: " + ex.getMessage()); }
    }

    @FXML private void refreshData() { loadCombos(); loadData(); }

    @FXML private void clearForm() {
        selectedId = -1;
        tfProvizija.setText("0.00");
        cbStatus.getSelectionModel().selectFirst();
        if (!cbKupac.getItems().isEmpty())     cbKupac.getSelectionModel().selectFirst();
        if (!cbAmbasador.getItems().isEmpty()) cbAmbasador.getSelectionModel().selectFirst();
        table.getSelectionModel().clearSelection();
    }

    private void loadCombos() {
        UIUtils.loadCombo(cbKupac,
                "SELECT idKupac, CONCAT(Ime, ' ', Prezime) FROM Kupac ORDER BY Prezime, Ime", false);
        UIUtils.loadCombo(cbAmbasador,
                "SELECT idAmbasador, CONCAT(Ime, ' ', Prezime) FROM Ambasador ORDER BY Prezime, Ime", false);
    }

    private void loadData() {
        try { data.setAll(servis.getAll()); selectedId = -1; }
        catch (SQLException ex) { err("Greška pri učitavanju: " + ex.getMessage()); }
    }

    private static String str(Object o) { return o == null ? "" : o.toString(); }
    private void err(String m) { new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait(); }
    private boolean confirm(String m) {
        return new Alert(Alert.AlertType.CONFIRMATION, m, ButtonType.YES, ButtonType.NO)
                .showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
