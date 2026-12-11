package view;

import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("PARKGREEN : Smart Parking. Greener Cities.");
        changerVue(new ConnexionView().getView());
        primaryStage.setWidth(1050);
        primaryStage.setHeight(700);
        primaryStage.show();
    }

    public static void changerVue(Parent root) {
        if (primaryStage.getScene() == null) {
            Scene scene = new Scene(root);
            var cssUrl = MainApp.class.getResource("/style.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            primaryStage.setScene(scene);
        } else {
            primaryStage.getScene().setRoot(root);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
