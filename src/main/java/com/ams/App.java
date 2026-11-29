package com.ams;

import com.ams.config.DatabaseConfig;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        switchScene("/com/ams/fxml/login.fxml", "Đăng nhập hệ thống", 400, 320);
        primaryStage.show();
    }

    public static void switchScene(String fxmlPath, String title, double width, double height) throws Exception {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxmlPath));
        Parent root = loader.load();
        primaryStage.setTitle(title);
        primaryStage.setScene(new Scene(root, width, height));
        primaryStage.centerOnScreen();
    }

    @Override
    public void stop() {
        DatabaseConfig.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}