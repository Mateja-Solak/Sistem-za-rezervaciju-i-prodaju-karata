package org.example.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.servis.LokacijaServis;

import java.sql.SQLException;

public class LokacijaController {

    @FXML private TableView<ObservableList<Object>> table;
    @FXML private TextField tfNaziv;
    @FXML private TextField tfAdresa;
    @FXML private TextField tfKapacitet;

    private final ObservableList<ObservableList<Object>> data = FXCollections.observableArrayList();
    private final LokacijaServis servis = new LokacijaServis();
    private int selectedId = -1;

    @FXML
    @SuppressWarnings("unchecked")
    private void initialize() {
        String[] cols = {"ID", "Naziv sale", "Adresa", "Kapacitet"};
        for (int i = 0; i < cols.length; i++) {
            final int ci = i;
            TableColumn<ObservableList<Object>, Object> col = new TableColumn<>(cols[i]);
            col.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(ci)));
            col.setSortable(false);
            table.getColumns().add(col);
        }
        table.getColumns().get(0).setMaxWidth(55);
        table.setItems(data);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, row) -> {
            if (row != null) {
                selectedId = (int) row.get(0);
                tfNaziv.setText(str(row.get(1)));
                tfAdresa.setText(str(row.get(2)));
                tfKapacitet.setText(row.get(3) == null ? "" : String.valueOf(row.get(3)));

            }
        });
        loadData();
    }

    @FXML private void addRecord() {
        if (!valid()) return;
        try {
            servis.add(tfNaziv.getText().trim(), tfAdresa.getText().trim(), parseKapacitet());
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri dodavanju: " + ex.getMessage()); }
    }

    @FXML private void updateRecord() {
        if (selectedId < 0) { err("Odaberite red za izmjenu."); return; }
        if (!valid()) return;
        try {
            servis.update(selectedId, tfNaziv.getText().trim(), tfAdresa.getText().trim(), parseKapacitet());
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri izmjeni: " + ex.getMessage()); }
    }

    @FXML private void deleteRecord() {
        if (selectedId < 0) { err("Odaberite red za brisanje."); return; }
        if (!confirm("Obrisati lokaciju ID=" + selectedId + "?")) return;
        try {
            servis.delete(selectedId);
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri brisanju: " + ex.getMessage()); }
    }

    @FXML private void refreshData() { loadData(); }

    @FXML private void clearForm() {
        selectedId = -1;
        tfNaziv.clear(); tfAdresa.clear(); tfKapacitet.clear();
        table.getSelectionModel().clearSelection();
    }

    private void loadData() {
        try { data.setAll(servis.getAll()); selectedId = -1; }
        catch (SQLException ex) { err("Greška pri učitavanju: " + ex.getMessage()); }
    }

    private Integer parseKapacitet() {
        String kap = tfKapacitet.getText().trim();
        return kap.isEmpty() ? null : Integer.parseInt(kap);
    }

    private boolean valid() {
        if (tfNaziv.getText().trim().isEmpty())  { err("Naziv sale je obavezan."); return false; }
        if (tfAdresa.getText().trim().isEmpty()) { err("Adresa je obavezna."); return false; }
        String kap = tfKapacitet.getText().trim();
        if (!kap.isEmpty()) {
            try { Integer.parseInt(kap); } catch (NumberFormatException e) {
                err("Kapacitet mora biti cijeli broj."); return false;
            }
        }
        return true;
    }

    private static String str(Object o) { return o == null ? "" : o.toString(); }
    private void err(String m) { new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait(); }
    private boolean confirm(String m) {
        return new Alert(Alert.AlertType.CONFIRMATION, m, ButtonType.YES, ButtonType.NO)
                .showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
