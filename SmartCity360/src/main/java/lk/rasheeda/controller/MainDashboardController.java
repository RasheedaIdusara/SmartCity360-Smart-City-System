package lk.rasheeda.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Node;
import javafx.scene.Parent;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

import lk.rasheeda.database.ComplaintDAO;
import lk.rasheeda.database.StreetLightDAO;
import lk.rasheeda.database.PolicyDAO;

import java.net.URL;
import java.sql.SQLException;

public class MainDashboardController {

    @FXML private StackPane pageContainer;

    // Navigation Buttons
    @FXML private Button homeNavButton;
    @FXML private Button securityNavButton;
    @FXML private Button zonesNavButton;
    @FXML private Button complaintsNavButton;
    @FXML private Button streetlightsNavButton;
    @FXML private Button policiesNavButton;

    // Statistics
    @FXML private Label complaintCountLabel;
    @FXML private Label streetlightCountLabel;
    @FXML private Label policyCountLabel;
    @FXML private Label overviewStatusLabel;

    private Node homePage;

    private final ComplaintDAO complaintDAO =
            new ComplaintDAO();

    private final StreetLightDAO streetLightDAO =
            new StreetLightDAO();

    private final PolicyDAO policyDAO =
            new PolicyDAO();

    // Existing FXML Screens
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

        // Save original Home screen
        homePage = pageContainer.getChildren().get(0);

        // Select Home navigation
        setActiveNavigation(homeNavButton);

        // Read statistics from SQLite
        refreshHomeStatistics();
    }

    // Home Navigation
    @FXML
    private void showHome() {

        pageContainer.getChildren().setAll(homePage);

        setActiveNavigation(homeNavButton);

        refreshHomeStatistics();
    }

    @FXML
    private void showSecurity() {

        loadModule(
                SECURITY_FXML,
                securityNavButton
        );
    }

    @FXML
    private void showZones() {

        loadModule(
                ZONE_FXML,
                zonesNavButton
        );
    }

    @FXML
    private void showComplaints() {

        loadModule(
                COMPLAINT_FXML,
                complaintsNavButton
        );
    }

    @FXML
    private void showStreetlights() {

        loadModule(
                STREETLIGHT_FXML,
                streetlightsNavButton
        );
    }

    @FXML
    private void showPolicies() {

        loadModule(
                POLICY_FXML,
                policiesNavButton
        );
    }

    // Load selected module
    private void loadModule(
            String fxmlPath,
            Button navigationButton
    ) {

        try {

            URL resource = getClass().getResource(fxmlPath);

            if (resource == null) {

                throw new IllegalArgumentException(
                        "FXML file not found: " + fxmlPath
                );
            }

            FXMLLoader loader = new FXMLLoader(resource);

            Parent page = loader.load();

            // Security CSS was previously loaded by MainApp
            if (fxmlPath.equals(SECURITY_FXML)) {

                URL css = getClass().getResource(
                        "/css/security.css"
                );

                if (css != null) {

                    page.getStylesheets().add(
                            css.toExternalForm()
                    );
                }
            }

            // Remove module-specific header
            // because Main Dashboard already has one
            if (page instanceof BorderPane moduleRoot) {

                moduleRoot.setTop(null);
            }

            // Show selected module
            pageContainer.getChildren().setAll(page);

            setActiveNavigation(navigationButton);

        } catch (Exception e) {

            showError(
                    "Navigation Error",
                    "Unable to open module:\n"
                            + e.getMessage()
            );
        }
    }

    // Active Navigation Highlight
    private void setActiveNavigation(Button activeButton) {

        Button[] buttons = {
                homeNavButton,
                securityNavButton,
                zonesNavButton,
                complaintsNavButton,
                streetlightsNavButton,
                policiesNavButton
        };

        for (Button button : buttons) {

            button.getStyleClass().remove("nav-active");
        }

        activeButton.getStyleClass().add("nav-active");
    }

    // Home Dashboard Statistics
    private void refreshHomeStatistics() {

        boolean allLoaded = true;

        // Part C - Complaints
        try {

            int totalComplaints =
                    complaintDAO.findAllComplaints().size();

            complaintCountLabel.setText(
                    String.valueOf(totalComplaints)
            );

        } catch (SQLException e) {

            complaintCountLabel.setText("--");
            allLoaded = false;
        }

        // Part D - Streetlights
        try {

            int totalStreetlights =
                    streetLightDAO.findAllStreetLights().size();

            streetlightCountLabel.setText(
                    String.valueOf(totalStreetlights)
            );

        } catch (SQLException e) {

            streetlightCountLabel.setText("--");
            allLoaded = false;
        }

        // Part E - Policies
        try {

            int totalPolicies =
                    policyDAO.findAllPolicies().size();

            policyCountLabel.setText(
                    String.valueOf(totalPolicies)
            );

        } catch (SQLException e) {

            policyCountLabel.setText("--");
            allLoaded = false;
        }

        overviewStatusLabel.setText(
                allLoaded
                        ? "Dashboard statistics refreshed from SQLite"
                        : "Some statistics could not be loaded"
        );
    }

    // Error Dialog
    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
