package org.example.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.servis.KoncertServis;

import java.sql.SQLException;
import java.util.Optional;

public class KoncertController {

    @FXML private TableView<ObservableList<Object>> table;
    @FXML private TableView<ObservableList<Object>> izvTable;
    @FXML private TextField tfNaziv;
    @FXML private TextField tfDatum;
    @FXML private TextField tfVrijeme;
    @FXML private ComboBox<ComboItem> cbLokacija;

    private final ObservableList<ObservableList<Object>> data    = FXCollections.observableArrayList();
    private final ObservableList<ObservableList<Object>> izvData = FXCollections.observableArrayList();
    private final KoncertServis servis = new KoncertServis();
    private int selectedId = -1;

    @FXML
    @SuppressWarnings("unchecked")
    private void initialize() {
        String[] cols = {"ID", "Naziv", "Datum", "Vrijeme", "Lokacija"};
        for (int i = 0; i < cols.length; i++) {
            final int ci = i;
            TableColumn<ObservableList<Object>, Object> col = new TableColumn<>(cols[i]);
            col.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(ci)));
            col.setSortable(false);
            table.getColumns().add(col);
        }
        TableColumn<ObservableList<Object>, Object> hid = new TableColumn<>("");
        hid.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(5)));
        hid.setVisible(false);
        table.getColumns().add(hid);
        table.getColumns().get(0).setMaxWidth(55);
        table.setItems(data);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, row) -> {
            if (row != null) {
                selectedId = (int) row.get(0);
                tfNaziv.setText(str(row.get(1)));
                tfDatum.setText(str(row.get(2)));
                tfVrijeme.setText(str(row.get(3)));
                UIUtils.selectComboById(cbLokacija, (int) row.get(5));
                loadIzvodjaci();
            }
        });

        String[] izvCols = {"ID", "Naziv izvodjača"};
        for (int i = 0; i < izvCols.length; i++) {
            final int ci = i;
            TableColumn<ObservableList<Object>, Object> col = new TableColumn<>(izvCols[i]);
            col.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(ci)));
            col.setSortable(false);
            izvTable.getColumns().add(col);
        }
        izvTable.getColumns().get(0).setMaxWidth(55);
        izvTable.setItems(izvData);

        UIUtils.loadCombo(cbLokacija,
                "SELECT idLokacija, NazivSale FROM lokacija ORDER BY NazivSale", false);
        loadData();
    }

    @FXML private void addRecord() {
        if (!valid()) return;
        try {
            servis.add(tfNaziv.getText().trim(), tfDatum.getText().trim(),
                    tfVrijeme.getText().trim(), UIUtils.getSelectedId(cbLokacija));
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri dodavanju: " + ex.getMessage()); }
    }

    @FXML private void updateRecord() {
        if (selectedId < 0) { err("Odaberite red za izmjenu."); return; }
        if (!valid()) return;
        try {
            servis.update(selectedId, tfNaziv.getText().trim(), tfDatum.getText().trim(),
                    tfVrijeme.getText().trim(), UIUtils.getSelectedId(cbLokacija));
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri izmjeni: " + ex.getMessage()); }
    }

    @FXML private void deleteRecord() {
        if (selectedId < 0) { err("Odaberite red za brisanje."); return; }
        if (!confirm("Obrisati koncert ID=" + selectedId + "?")) return;
        try {
            servis.delete(selectedId);
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri brisanju: " + ex.getMessage()); }
    }

    @FXML private void refreshData() {
        UIUtils.loadCombo(cbLokacija,
                "SELECT idLokacija, NazivSale FROM lokacija ORDER BY NazivSale", false);
        loadData();
    }

    @FXML private void clearForm() {
        selectedId = -1;
        tfNaziv.clear(); tfDatum.clear(); tfVrijeme.clear();
        if (!cbLokacija.getItems().isEmpty()) cbLokacija.getSelectionModel().selectFirst();
        table.getSelectionModel().clearSelection();
        izvData.clear();
    }

    @FXML private void dodajIzvodjaca() {
        if (selectedId < 0) { err("Najprije odaberite koncert."); return; }
        try {
            ObservableList<ObservableList<Object>> dostupni = servis.getAvailableIzvodjaci(selectedId);
            if (dostupni.isEmpty()) {
                new Alert(Alert.AlertType.INFORMATION, "Nema dostupnih izvodjača.", ButtonType.OK).showAndWait();
                return;
            }
            ComboBox<ComboItem> combo = new ComboBox<>();
            for (ObservableList<Object> row : dostupni)
                combo.getItems().add(new ComboItem((int) row.get(0), str(row.get(1))));
            combo.getSelectionModel().selectFirst();
            combo.setPrefWidth(250);
            Dialog<ButtonType> dlg = new Dialog<>();
            dlg.setTitle("Dodaj izvodjača"); dlg.setHeaderText(null);
            dlg.getDialogPane().setContent(combo);
            dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            Optional<ButtonType> res = dlg.showAndWait();
            if (res.isEmpty() || res.get() != ButtonType.OK) return;
            ComboItem item = combo.getSelectionModel().getSelectedItem();
            if (item == null) return;
            servis.dodajIzvodjaca(selectedId, item.id);
            loadIzvodjaci();
        } catch (SQLException ex) { err("Greška: " + ex.getMessage()); }
    }

    @FXML private void ukloniIzvodjaca() {
        if (selectedId < 0) { err("Odaberite koncert."); return; }
        ObservableList<Object> row = izvTable.getSelectionModel().getSelectedItem();
        if (row == null) { err("Odaberite izvodjača za uklanjanje."); return; }
        int izvId = (int) row.get(0);
        String naziv = str(row.get(1));
        if (!confirm("Ukloniti izvodjača '" + naziv + "' s koncerta?")) return;
        try {
            servis.ukloniIzvodjaca(selectedId, izvId);
            loadIzvodjaci();
        } catch (SQLException ex) { err("Greška pri uklanjanju: " + ex.getMessage()); }
    }

    private void loadData() {
        try { data.setAll(servis.getAll()); selectedId = -1; izvData.clear(); }
        catch (SQLException ex) { err("Greška pri učitavanju: " + ex.getMessage()); }
    }

    private void loadIzvodjaci() {
        try { izvData.setAll(servis.getIzvodjaci(selectedId)); }
        catch (SQLException ex) { err("Greška pri učitavanju izvodjača: " + ex.getMessage()); }
    }

    private boolean valid() {
        if (tfNaziv.getText().trim().isEmpty())   { err("Naziv je obavezan."); return false; }
        if (tfDatum.getText().trim().isEmpty())   { err("Datum je obavezan (YYYY-MM-DD)."); return false; }
        if (tfVrijeme.getText().trim().isEmpty()) { err("Vrijeme je obavezno (HH:MM:SS)."); return false; }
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
