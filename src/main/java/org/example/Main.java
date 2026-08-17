package org.example;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.ui.MainFrame;

public class Main extends Application {

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        new MainFrame(primaryStage);
    }
}
