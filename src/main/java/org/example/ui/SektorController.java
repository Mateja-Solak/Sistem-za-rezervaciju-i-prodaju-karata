package org.example.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.servis.SektorServis;

import java.sql.SQLException;

public class SektorController {

    @FXML private TableView<ObservableList<Object>> table;
    @FXML private TextField tfNaziv;
    @FXML private TextField tfKapacitet;
    @FXML private ComboBox<ComboItem> cbLokacija;

    private final ObservableList<ObservableList<Object>> data = FXCollections.observableArrayList();
    private final SektorServis servis = new SektorServis();
    private int selectedId = -1;

    @FXML
    @SuppressWarnings("unchecked")
    private void initialize() {
        String[] cols = {"ID", "Naziv", "Kapacitet", "Lokacija"};
        for (int i = 0; i < cols.length; i++) {
            final int ci = i;
            TableColumn<ObservableList<Object>, Object> col = new TableColumn<>(cols[i]);
            col.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(ci)));
            col.setSortable(false);
            table.getColumns().add(col);
        }
        TableColumn<ObservableList<Object>, Object> hid = new TableColumn<>("");
        hid.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(4)));
        hid.setVisible(false);
        table.getColumns().add(hid);
        table.getColumns().get(0).setMaxWidth(55);
        table.setItems(data);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, row) -> {
            if (row != null) {
                selectedId = (int) row.get(0);
                tfNaziv.setText(str(row.get(1)));
                tfKapacitet.setText(str(row.get(2)));
                UIUtils.selectComboById(cbLokacija, (int) row.get(4));
            }
        });
        UIUtils.loadCombo(cbLokacija, "SELECT idLokacija, NazivSale FROM lokacija ORDER BY NazivSale", false);
        loadData();
    }

    @FXML private void addRecord() {
        if (!valid()) return;
        try {
            servis.add(tfNaziv.getText().trim(), Integer.parseInt(tfKapacitet.getText().trim()),
                    UIUtils.getSelectedId(cbLokacija));
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri dodavanju: " + ex.getMessage()); }
    }

    @FXML private void updateRecord() {
        if (selectedId < 0) { err("Odaberite red za izmjenu."); return; }
        if (!valid()) return;
        try {
            servis.update(selectedId, tfNaziv.getText().trim(), Integer.parseInt(tfKapacitet.getText().trim()),
                    UIUtils.getSelectedId(cbLokacija));
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri izmjeni: " + ex.getMessage()); }
    }

    @FXML private void deleteRecord() {
        if (selectedId < 0) { err("Odaberite red za brisanje."); return; }
        if (!confirm("Obrisati sektor ID=" + selectedId + "?")) return;
        try {
            servis.delete(selectedId);
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri brisanju: " + ex.getMessage()); }
    }

    @FXML private void refreshData() {
        UIUtils.loadCombo(cbLokacija, "SELECT idLokacija, NazivSale FROM lokacija ORDER BY NazivSale", false);
        loadData();
    }

    @FXML private void clearForm() {
        selectedId = -1; tfNaziv.clear(); tfKapacitet.clear();
        if (!cbLokacija.getItems().isEmpty()) cbLokacija.getSelectionModel().selectFirst();
        table.getSelectionModel().clearSelection();
    }

    private void loadData() {
        try { data.setAll(servis.getAll()); selectedId = -1; }
        catch (SQLException ex) { err("Greška pri učitavanju: " + ex.getMessage()); }
    }

    private boolean valid() {
        if (tfNaziv.getText().trim().isEmpty()) { err("Naziv je obavezan."); return false; }
        try { Integer.parseInt(tfKapacitet.getText().trim()); }
        catch (NumberFormatException e) { err("Kapacitet mora biti cijeli broj."); return false; }
        if (UIUtils.getSelectedId(cbLokacija) < 0) { err("Odaberite lokaciju."); return false; }
        return true;
    }

    private static String str(Object o) { return o == null ? "" : o.toString(); }
    private void err(String m) { new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait(); }
    private boolean confirm(String m) {
        return new Alert(Alert.AlertType.CONFIRMATION, m, ButtonType.YES, ButtonType.NO)
                .showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
