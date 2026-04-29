package com.souhail.events;

import com.souhail.events.config.SeedData;
import com.souhail.events.config.StripeConfig;
import com.souhail.events.util.SceneRouter;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        StripeConfig.init();
        SeedData.run();
        SceneRouter.init(primaryStage);
        primaryStage.setTitle("Souhail Events - Gestion d'evenements");
        SceneRouter.goTo("/com/souhail/events/view/login.fxml");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
