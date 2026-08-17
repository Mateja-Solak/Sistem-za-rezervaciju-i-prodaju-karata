package org.example.ui;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.db.DatabaseConnection;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame {

    public MainFrame(Stage stage) {
        try (Connection con = DatabaseConnection.getConnection()) {
            // konekcija OK
        } catch (SQLException ex) {
            Alert a = new Alert(Alert.AlertType.ERROR,
                    "GREŠKA" + ex.getMessage(), ButtonType.OK);
            a.setHeaderText("Greška veze s bazom");
            a.showAndWait();
        }

        Map<String, javafx.scene.Node> sections = new LinkedHashMap<>();
        sections.put("Lokacije",      load("/fxml/LokacijaPanel.fxml"));
        sections.put("Sektori",       load("/fxml/SektorPanel.fxml"));
        sections.put("Koncerti",      load("/fxml/KoncertPanel.fxml"));
        sections.put("Konc. Sektori", load("/fxml/KoncertSektorPanel.fxml"));
        sections.put("Rezervacije",   load("/fxml/RezervacijaPanel.fxml"));
        sections.put("Karte",         load("/fxml/KartaPanel.fxml"));
        sections.put("Kupovine",      load("/fxml/KupovinaPanel.fxml"));
        sections.put("Prodaja",       load("/fxml/ProdajaPanel.fxml"));

        StackPane contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: #f0f2f5;");
        contentArea.getChildren().add(sections.values().iterator().next());

        HBox topBar = new HBox(0);

        Label appTitle = new Label("T4F Karte");
        appTitle.setAlignment(Pos.CENTER);
        appTitle.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 0 16 0 16;" +
                "-fx-border-color: transparent #ccc transparent transparent;" +
                "-fx-border-width: 0 1 0 0;");
        topBar.getChildren().add(appTitle);

        ToggleGroup group = new ToggleGroup();
        boolean first = true;
        for (Map.Entry<String, javafx.scene.Node> entry : sections.entrySet()) {
            ToggleButton btn = new ToggleButton(entry.getKey());
            btn.setToggleGroup(group);
            btn.setAlignment(Pos.CENTER);
            btn.getStyleClass().add("nav-btn");
            final javafx.scene.Node panel = entry.getValue();
            btn.setOnAction(e -> contentArea.getChildren().setAll(panel));
            topBar.getChildren().add(btn);
            if (first) { btn.setSelected(true); first = false; }
        }

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(contentArea);

        Scene scene = new Scene(root, 1150, 760);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        stage.setTitle("Agencija za karte - T4F");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    private static javafx.scene.Node load(String fxml) {
        try {
            return new FXMLLoader(MainFrame.class.getResource(fxml)).load();
        } catch (IOException e) {
            throw new RuntimeException("Ne mogu učitati: " + fxml, e);
        }
    }
}
