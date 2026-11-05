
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
                                "/fxml/security-dashboard.fxml"
                        )
                )
        );

        Parent root = loader.load();

        Scene scene = new Scene(root, 1180, 720);

        scene.getStylesheets().add(
                Objects.requireNonNull(
                        getClass().getResource(
                                "/css/security.css"
                        )
                ).toExternalForm()
        );

        stage.setTitle("SmartCity360 - Security Management");

        stage.setMinWidth(980);
        stage.setMinHeight(650);

        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
