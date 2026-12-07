package com.ams;

import com.ams.config.DatabaseConfig;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Screen;
import javafx.geometry.Rectangle2D;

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
        Rectangle2D bounds = Screen.getScreensForRectangle(primaryStage.getX(), primaryStage.getY(), 1, 1)
                .stream().findFirst().orElse(Screen.getPrimary()).getVisualBounds();
        // JavaFX screen bounds already account for Windows display scaling and the taskbar.
        double windowWidth = Math.min(width, bounds.getWidth() * 0.92);
        double windowHeight = Math.min(height + 40, bounds.getHeight() * 0.90);
        primaryStage.setMaximized(false);
        primaryStage.setMinWidth(0);
        primaryStage.setMinHeight(0);
        primaryStage.setScene(new Scene(root));
        primaryStage.setWidth(windowWidth);
        primaryStage.setHeight(windowHeight);
        boolean mainView = fxmlPath.endsWith("main_layout.fxml");
        primaryStage.setMinWidth(Math.min(mainView ? 900 : 400, windowWidth));
        primaryStage.setMinHeight(Math.min(mainView ? 540 : 350, windowHeight));
        primaryStage.setX(bounds.getMinX() + (bounds.getWidth() - windowWidth) / 2);
        primaryStage.setY(bounds.getMinY() + (bounds.getHeight() - windowHeight) / 2);
    }

    @Override
    public void stop() {
        DatabaseConfig.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
