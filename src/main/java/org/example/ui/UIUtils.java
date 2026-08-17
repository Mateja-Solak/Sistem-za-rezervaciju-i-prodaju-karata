package org.example.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import org.example.db.DatabaseConnection;

import java.sql.*;

public class UIUtils {

    public static void loadCombo(ComboBox<ComboItem> combo, String sql, boolean nullable) {
        combo.getItems().clear();
        if (nullable) combo.getItems().add(new ComboItem(-1, "-- Nije odabrano --"));
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                combo.getItems().add(new ComboItem(rs.getInt(1), rs.getString(2)));
            if (!combo.getItems().isEmpty())
                combo.getSelectionModel().selectFirst();
        } catch (SQLException ex) {
            new Alert(Alert.AlertType.ERROR, "Greška pri učitavanju: " + ex.getMessage(), ButtonType.OK).showAndWait();
        }
    }

    public static void selectComboById(ComboBox<ComboItem> combo, int id) {
        for (ComboItem item : combo.getItems()) {
            if (item.id == id) { combo.getSelectionModel().select(item); return; }
        }
    }

    public static int getSelectedId(ComboBox<ComboItem> combo) {
        ComboItem item = combo.getSelectionModel().getSelectedItem();
        return item == null ? -1 : item.id;
    }
}
