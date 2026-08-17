package org.example.ui;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.servis.KartaServis;

import java.sql.SQLException;

public class KartaController {

    @FXML
    private TableView<ObservableList<Object>> table;
    @FXML
    private TextField tfSjediste;
    @FXML
    private TextField tfIdAgencija;
    @FXML
    private ComboBox<String> cbStatus;
    @FXML
    private ComboBox<ComboItem> cbKoncertSektor;
    @FXML
    private ComboBox<ComboItem> cbKupovina;
    @FXML
    private ComboBox<ComboItem> cbRezervacija;

    private final ObservableList<ObservableList<Object>> data = FXCollections.observableArrayList();
    private final KartaServis servis = new KartaServis();
    private int selectedId = -1;

    @FXML
    @SuppressWarnings("unchecked")
    private void initialize() {
        cbStatus.getItems().addAll("slobodna", "rezervisana", "prodata");
        cbStatus.getSelectionModel().selectFirst();

        String[] cols = {"ID", "Sjedište", "ID Agencija", "Status", "Koncert / Sektor", "Kupovina", "Rezervacija"};
        for (int i = 0; i < cols.length; i++) {
            final int ci = i;
            TableColumn<ObservableList<Object>, Object> col = new TableColumn<>(cols[i]);
            col.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(ci)));
            col.setSortable(false);
            table.getColumns().add(col);
        }
        for (int ci : new int[]{7, 8, 9}) {
            final int c = ci;
            TableColumn<ObservableList<Object>, Object> hid = new TableColumn<>("");
            hid.setCellValueFactory(p -> new SimpleObjectProperty<>(p.getValue().get(c)));
            hid.setVisible(false);
            table.getColumns().add(hid);
        }
        table.getColumns().get(0).setMaxWidth(55);
        table.getColumns().get(4).setPrefWidth(240);
        table.setItems(data);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, row) -> {
            if (row != null) {
                selectedId = (int) row.get(0);
                tfSjediste.setText(str(row.get(1)));
                tfIdAgencija.setText(str(row.get(2)));
                cbStatus.getSelectionModel().select(str(row.get(3)));
                UIUtils.selectComboById(cbKoncertSektor, (int) row.get(7));
                UIUtils.selectComboById(cbKupovina, (int) row.get(8));
                UIUtils.selectComboById(cbRezervacija, (int) row.get(9));
            }
        });
        loadCombos();
        loadData();
    }

    @FXML
    private void addRecord() {
        if (cbKoncertSektor.getItems().isEmpty() || UIUtils.getSelectedId(cbKoncertSektor) < 0) {
            err("Odaberite koncert/sektor.");
            return;
        }
        int encId = UIUtils.getSelectedId(cbKoncertSektor);
        int koncId = encId / 10000;
        int sekId = encId % 10000;
        String status = cbStatus.getSelectionModel().getSelectedItem();
        int kupId = UIUtils.getSelectedId(cbKupovina);
        int rezId = UIUtils.getSelectedId(cbRezervacija);
        if (!validStatusKombinacija(status, kupId, rezId)) return;
        try {
            servis.add(tfSjediste.getText().trim(), tfIdAgencija.getText().trim(),
                    status, koncId, sekId, kupId, rezId);
            loadData();
            clearForm();
        } catch (SQLException ex) {
            err("Greška pri dodavanju: " + ex.getMessage());
        }
    }

    @FXML
    private void updateRecord() {
        if (selectedId < 0) {
            err("Odaberite red za izmjenu.");
            return;
        }
        int encId = UIUtils.getSelectedId(cbKoncertSektor);
        int koncId = encId / 10000;
        int sekId = encId % 10000;
        String status = cbStatus.getSelectionModel().getSelectedItem();
        int kupId = UIUtils.getSelectedId(cbKupovina);
        int rezId = UIUtils.getSelectedId(cbRezervacija);
        if (!validStatusKombinacija(status, kupId, rezId)) return;
        try {
            servis.update(selectedId, tfSjediste.getText().trim(), tfIdAgencija.getText().trim(),
                    status, koncId, sekId, kupId, rezId);
            loadData();
            clearForm();
        } catch (SQLException ex) {
            err("Greška pri izmjeni: " + ex.getMessage());
        }
    }

    @FXML private void deleteRecord() {
        if (selectedId < 0) { err("Odaberite red za brisanje."); return; }
        if (!confirm("Obrisati kartu ID=" + selectedId + "?")) return;
        try {
            servis.delete(selectedId);
            loadData(); clearForm();
        } catch (SQLException ex) { err("Greška pri brisanju: " + ex.getMessage()); }
    }

    @FXML private void refreshData() { loadCombos(); loadData(); }

    @FXML private void clearForm() {
        selectedId = -1; tfSjediste.clear(); tfIdAgencija.clear();
        cbStatus.getSelectionModel().selectFirst();
        if (!cbKoncertSektor.getItems().isEmpty()) cbKoncertSektor.getSelectionModel().selectFirst();
        if (!cbKupovina.getItems().isEmpty())      cbKupovina.getSelectionModel().selectFirst();
        if (!cbRezervacija.getItems().isEmpty())   cbRezervacija.getSelectionModel().selectFirst();
        table.getSelectionModel().clearSelection();
    }

    private void loadCombos() {
        cbKoncertSektor.getItems().clear();
        try {
            for (ObservableList<Object> row : servis.getKoncertSektori())
                cbKoncertSektor.getItems().add(new ComboItem((int) row.get(0), str(row.get(1))));
            if (!cbKoncertSektor.getItems().isEmpty()) cbKoncertSektor.getSelectionModel().selectFirst();
        } catch (SQLException ex) { err("Greška pri učitavanju KoncertSektor: " + ex.getMessage()); }

        UIUtils.loadCombo(cbKupovina,
                "SELECT idKupovina, CONCAT('#',idKupovina,' - ',NacinPlacanja,' ',UkupanIznos,' KM') " +
                "FROM Kupovina ORDER BY idKupovina DESC", true);
        UIUtils.loadCombo(cbRezervacija,
                "SELECT r.idRezervacija, CONCAT('#',r.idRezervacija," +
                "IF(ku.idKupac IS NOT NULL,CONCAT(' - ',ku.Ime,' ',ku.Prezime),'')," +
                "' (',r.StatusRezervacije,')') " +
                "FROM Rezervacija r LEFT JOIN Kupac ku ON r.Kupac_idKupac=ku.idKupac " +
                "ORDER BY r.idRezervacija DESC", true);
    }

    private void loadData() {
        try { data.setAll(servis.getAll()); selectedId = -1; }
        catch (SQLException ex) { err("Greška pri učitavanju: " + ex.getMessage()); }
    }

    private boolean validStatusKombinacija(String status, int kupId, int rezId) {
        switch (status) {
            case "slobodna":
                if (kupId >= 0 || rezId >= 0) {
                    err("Slobodna karta ne smije imati Kupovinu ni Rezervaciju.");
                    return false;
                }
                break;
            case "rezervisana":
                if (rezId < 0) {
                    err("Rezervisana karta mora imati odabranu Rezervaciju.");
                    return false;
                }
                if (kupId >= 0) {
                    err("Rezervisana karta još nije kupljena - ne smije imati Kupovinu.");
                    return false;
                }
                break;
            case "prodata":
                if (kupId < 0) {
                    err("Prodata karta mora imati odabranu Kupovinu.");
                    return false;
                }
                break;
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
