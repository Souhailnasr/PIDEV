package com.souhail.events.util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public final class SceneRouter {

    private static Stage primaryStage;

    private SceneRouter() {}

    public static void init(Stage stage) { primaryStage = stage; }

    public static Stage stage() { return primaryStage; }

    public static void goTo(String fxmlPath) throws IOException {
        URL url = SceneRouter.class.getResource(fxmlPath);
        if (url == null) throw new IOException("FXML introuvable: " + fxmlPath);
        Parent root = FXMLLoader.load(url);
        Scene scene = new Scene(root);
        URL css = SceneRouter.class.getResource("/css/style.css");
        if (css != null) scene.getStylesheets().add(css.toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }
}
