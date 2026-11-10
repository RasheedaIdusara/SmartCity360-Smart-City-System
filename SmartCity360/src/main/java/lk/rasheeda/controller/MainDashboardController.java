package lk.rasheeda.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.layout.StackPane;

import java.net.URL;

public class MainDashboardController {

    @FXML
    private StackPane pageContainer;

    private Node homePage;

    private static final String SECURITY_FXML =
            "/fxml/security-dashboard.fxml";

    private static final String ZONE_FXML =
            "/fxml/zone-dashboard.fxml";

    private static final String COMPLAINT_FXML =
            "/fxml/complaint-dashboard.fxml";

    private static final String STREETLIGHT_FXML =
            "/fxml/streetlight-dashboard.fxml";

    private static final String POLICY_FXML =
            "/fxml/policy-dashboard.fxml";

    @FXML
    private void initialize() {

        // Keep the original Home Dashboard
        homePage = pageContainer.getChildren().get(0);
    }

    // Navigate to Home
    @FXML
    private void showHome() {

        pageContainer.getChildren().setAll(homePage);
    }

    // Part A - Decorator
    @FXML
    private void showSecurity() {
        loadPage(SECURITY_FXML);
    }

    // Part B - Composite
    @FXML
    private void showZones() {
        loadPage(ZONE_FXML);
    }

    // Part C - Chain of Responsibility
    @FXML
    private void showComplaints() {
        loadPage(COMPLAINT_FXML);
    }

    // Part D - Flyweight
    @FXML
    private void showStreetlights() {
        loadPage(STREETLIGHT_FXML);
    }

    // Part E - Interpreter
    @FXML
    private void showPolicies() {
        loadPage(POLICY_FXML);
    }

    // Load an existing JavaFX FXML screen
    private void loadPage(String fxmlPath) {

        try {

            URL resource = getClass().getResource(fxmlPath);

            if (resource == null) {
                throw new IllegalArgumentException(
                        "FXML not found: " + fxmlPath
                );
            }

            FXMLLoader loader = new FXMLLoader(resource);

            Parent page = loader.load();

            // Security CSS was originally added in MainApp
            if (fxmlPath.equals(SECURITY_FXML)) {

                URL securityCss = getClass().getResource(
                        "/css/security.css"
                );

                if (securityCss != null) {
                    page.getStylesheets().add(
                            securityCss.toExternalForm()
                    );
                }
            }

            // Replace only the content area
            pageContainer.getChildren().setAll(page);

        } catch (Exception e) {

            Alert alert = new Alert(
                    Alert.AlertType.ERROR
            );

            alert.setTitle("Navigation Error");

            alert.setHeaderText(
                    "Unable to open this module"
            );

            alert.setContentText(e.getMessage());

            alert.showAndWait();
        }
    }
}
