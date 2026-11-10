package lk.rasheeda;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                Objects.requireNonNull(
                        getClass().getResource(
                                "/fxml/main-dashboard.fxml"
                        )
                )
        );

        Parent root = loader.load();

        Scene scene = new Scene(root, 1280, 740);

        stage.setTitle(
                "SmartCity360 - Urban Infrastructure Management"
        );

        stage.setMinWidth(1080);
        stage.setMinHeight(640);

        stage.setScene(scene);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
