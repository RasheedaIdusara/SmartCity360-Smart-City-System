package lk.rasheeda;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        Button button = new Button("SmartCity360");

        StackPane root = new StackPane(button);

        Scene scene = new Scene(root, 800, 600);

        stage.setScene(scene);
        stage.setTitle("SmartCity360");
        stage.show();

    }

    public static void main(String[] args) {
        launch(args);
    }
}
