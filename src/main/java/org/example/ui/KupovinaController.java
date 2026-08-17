package org.example.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.servis.KupovinaServis;

import java.math.BigDecimal;
import java.sql.SQLException;

public class KupovinaController {

    @FXML private TableView<ObservableList<Object>> table;
    @FXML private TableView<ObservableList<Object>> karteTable;
    @FXML private TextField           tfIznos;
    @FXML private ComboBox<String>    cbNacin;
    @FXML private ComboBox<ComboItem> cbRadnik;

    private final ObservableList<ObservableList<Object>> data      = FXCollections.observableArrayList();
    private final ObservableList<ObservableList<Object>> karteData = FXCollections.observableArrayList();
    private final KupovinaServis servis = new KupovinaServis();
    private int selectedId = -1;

    @FXML
    @SuppressWarnings("unchecked")
    private void initialize() {
        cbNacin.getItems().addAll("gotovina", "kartica");
        cbNacin.getSelectionModel().selectFirst();

        String[] cols = {"ID", "Datum kupovine", "Iznos (KM)", "Način plaćanja", "Radnik"};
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
        table.getColumns().get(4).setPrefWidth(160);
        table.setItems(data);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, row) -> {
            if (row != null) {
                selectedId = (int) row.get(0);
                Object iznos = row.get(2);
                tfIznos.setText(iznos == null ? "" : iznos.toString());
                cbNacin.getSelectionModel().select(str(row.get(3)));
                UIUtils.selectComboById(cbRadnik, (int) row.get(5));
                loadKarte(selectedId);
            }
        });

        String[] karteCols = {"ID karte", "Sjedište", "ID agencije", "Status karte", "Koncert / Sektor"};
        for (int i = 0; i < karteCols.length; i++) {
            final int ci = i;
            TableColumn<ObservableList<Object>, Object> col = new TableColumn<>(karteCols[i]);
            col.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(ci)));
            col.setSortable(false);
            karteTable.getColumns().add(col);
        }
        karteTable.getColumns().get(4).setPrefWidth(280);
        karteTable.setItems(karteData);

        UIUtils.loadCombo(cbRadnik,
                "SELECT idRadnika, CONCAT(Ime,' ',Prezime) FROM Radnik ORDER BY Prezime, Ime", false);
        loadData();
    }

    @FXML private void addRecord() {
        if (!valid()) return;
        int radnikId = UIUtils.getSelectedId(cbRadnik);
        if (radnikId < 0) { err("Radnik je obavezan."); return; }
        try {
            servis.add(new BigDecimal(tfIznos.getText().trim()),
                    cbNacin.getSelectionModel().getSelectedItem(), radnikId);
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri dodavanju: " + ex.getMessage()); }
    }

    @FXML private void updateRecord() {
        if (selectedId < 0) { err("Odaberite red za izmjenu."); return; }
        if (!valid()) return;
        int radnikId = UIUtils.getSelectedId(cbRadnik);
        if (radnikId < 0) { err("Radnik je obavezan."); return; }
        try {
            servis.update(selectedId, new BigDecimal(tfIznos.getText().trim()),
                    cbNacin.getSelectionModel().getSelectedItem(), radnikId);
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri izmjeni: " + ex.getMessage()); }
    }

    @FXML private void deleteRecord() {
        if (selectedId < 0) { err("Odaberite red za brisanje."); return; }
        if (!confirm("Obrisati kupovinu ID=" + selectedId + "?\n(Karte ostat će bez kupovine!)")) return;
        try {
            servis.delete(selectedId);
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri brisanju: " + ex.getMessage()); }
    }

    @FXML private void refreshData() {
        UIUtils.loadCombo(cbRadnik,
                "SELECT idRadnika, CONCAT(Ime,' ',Prezime) FROM Radnik ORDER BY Prezime, Ime", false);
        loadData();
    }

    @FXML private void clearForm() {
        selectedId = -1; tfIznos.clear();
        cbNacin.getSelectionModel().selectFirst();
        if (!cbRadnik.getItems().isEmpty()) cbRadnik.getSelectionModel().selectFirst();
        table.getSelectionModel().clearSelection();
        karteData.clear();
    }

    private void loadData() {
        try { data.setAll(servis.getAll()); selectedId = -1; karteData.clear(); }
        catch (SQLException ex) { err("Greška pri učitavanju: " + ex.getMessage()); }
    }

    private void loadKarte(int kupId) {
        try { karteData.setAll(servis.getKarteZaKupovinu(kupId)); }
        catch (SQLException ex) { err("Greška pri učitavanju karata: " + ex.getMessage()); }
    }

    private boolean valid() {
        if (tfIznos.getText().trim().isEmpty()) { err("Iznos je obavezan."); return false; }
        try { new BigDecimal(tfIznos.getText().trim()); }
        catch (NumberFormatException e) { err("Iznos mora biti broj (npr. 50.00)."); return false; }
        return true;
    }


    private static String str(Object o) { return o == null ? "" : o.toString(); }
    private void err(String m) { new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait(); }
    private boolean confirm(String m) {
        return new Alert(Alert.AlertType.CONFIRMATION, m, ButtonType.YES, ButtonType.NO)
                .showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
