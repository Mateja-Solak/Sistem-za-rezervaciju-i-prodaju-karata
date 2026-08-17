package org.example.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.servis.KoncertSektorServis;

import java.math.BigDecimal;
import java.sql.SQLException;

public class KoncertSektorController {

    @FXML private TableView<ObservableList<Object>> table;
    @FXML private ComboBox<ComboItem> cbKoncert;
    @FXML private ComboBox<ComboItem> cbSektor;
    @FXML private TextField tfCijena;

    private final ObservableList<ObservableList<Object>> data = FXCollections.observableArrayList();
    private final KoncertSektorServis servis = new KoncertSektorServis();
    private int selKoncertId = -1;
    private int selSektorId  = -1;

    @FXML
    @SuppressWarnings("unchecked")
    private void initialize() {
        String[] cols = {"Koncert", "Sektor", "Cijena karte (KM)"};
        for (int i = 0; i < cols.length; i++) {
            final int ci = i;
            TableColumn<ObservableList<Object>, Object> col = new TableColumn<>(cols[i]);
            col.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(ci)));
            col.setSortable(false);
            table.getColumns().add(col);
        }
        for (int ci : new int[]{3, 4}) {
            final int c = ci;
            TableColumn<ObservableList<Object>, Object> hid = new TableColumn<>("");
            hid.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(c)));
            hid.setVisible(false);
            table.getColumns().add(hid);
        }
        table.getColumns().get(0).setPrefWidth(250);
        table.getColumns().get(1).setPrefWidth(150);
        table.setItems(data);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, row) -> {
            if (row != null) {
                selKoncertId = (int) row.get(3);
                selSektorId  = (int) row.get(4);
                tfCijena.setText(str(row.get(2)));
                UIUtils.selectComboById(cbKoncert, selKoncertId);
                UIUtils.selectComboById(cbSektor,  selSektorId);
            }
        });
        loadCombos();
        loadData();
    }

    @FXML private void addRecord() {
        if (!valid()) return;
        try {
            servis.add(UIUtils.getSelectedId(cbKoncert), UIUtils.getSelectedId(cbSektor),
                    new BigDecimal(tfCijena.getText().trim()));
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri dodavanju: " + ex.getMessage()); }
    }

    @FXML private void updateRecord() {
        if (selKoncertId < 0 || selSektorId < 0) { err("Odaberite red za izmjenu."); return; }
        if (tfCijena.getText().trim().isEmpty()) { err("Cijena je obavezna."); return; }
        try {
            servis.update(selKoncertId, selSektorId, new BigDecimal(tfCijena.getText().trim()));
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri izmjeni: " + ex.getMessage()); }
    }

    @FXML private void deleteRecord() {
        if (selKoncertId < 0 || selSektorId < 0) { err("Odaberite red za brisanje."); return; }
        if (!confirm("Obrisati vezu Koncert/Sektor?")) return;
        try {
            servis.delete(selKoncertId, selSektorId);
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri brisanju: " + ex.getMessage()); }
    }

    @FXML private void refreshData() { loadCombos(); loadData(); }

    @FXML private void clearForm() {
        selKoncertId = -1; selSektorId = -1; tfCijena.clear();
        if (!cbKoncert.getItems().isEmpty()) cbKoncert.getSelectionModel().selectFirst();
        if (!cbSektor.getItems().isEmpty())  cbSektor.getSelectionModel().selectFirst();
        table.getSelectionModel().clearSelection();
    }

    private void loadCombos() {
        UIUtils.loadCombo(cbKoncert, "SELECT idKoncerta, Naziv FROM Koncert ORDER BY Naziv", false);
        UIUtils.loadCombo(cbSektor,  "SELECT idSektor,   Naziv FROM Sektor  ORDER BY Naziv", false);
    }

    private void loadData() {
        try { data.setAll(servis.getAll()); selKoncertId = -1; selSektorId = -1; }
        catch (SQLException ex) { err("Greška pri učitavanju: " + ex.getMessage()); }
    }

    private boolean valid() {
        if (UIUtils.getSelectedId(cbKoncert) < 0) { err("Odaberite koncert."); return false; }
        if (UIUtils.getSelectedId(cbSektor)  < 0) { err("Odaberite sektor."); return false; }
        if (tfCijena.getText().trim().isEmpty()) { err("Cijena je obavezna."); return false; }
        try { new BigDecimal(tfCijena.getText().trim()); }
        catch (NumberFormatException e) { err("Cijena mora biti broj (npr. 25.00)."); return false; }
        return true;
    }

    private static String str(Object o) { return o == null ? "" : o.toString(); }
    private void err(String m) { new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait(); }
    private boolean confirm(String m) {
        return new Alert(Alert.AlertType.CONFIRMATION, m, ButtonType.YES, ButtonType.NO)
                .showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
