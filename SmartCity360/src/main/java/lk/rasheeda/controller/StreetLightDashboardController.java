package lk.rasheeda.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import lk.rasheeda.database.StreetLightDAO;
import lk.rasheeda.database.StreetLightDatabaseInitializer;
import lk.rasheeda.model.streetlight.StreetLightRow;
import lk.rasheeda.patterns.streetlight.StreetLight;
import lk.rasheeda.patterns.streetlight.StreetLightFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class StreetLightDashboardController {

    // Add Streetlight Form
    @FXML private ComboBox<String> technologyCombo;
    @FXML private TextField wattageField;
    @FXML private TextField temperatureField;
    @FXML private TextField latitudeField;
    @FXML private TextField longitudeField;

    // Statistics
    @FXML private Label totalLightsLabel;
    @FXML private Label databaseTypesLabel;
    @FXML private Label cachedTypesLabel;

    // Selected Streetlight Details
    @FXML private Label selectedLightIdLabel;
    @FXML private Label selectedStatusLabel;
    @FXML private Label selectedTypeLabel;
    @FXML private Label selectedLocationLabel;

    // Streetlights Table
    @FXML private TableView<StreetLightRow> lightsTable;

    @FXML private TableColumn<StreetLightRow, String> idColumn;
    @FXML private TableColumn<StreetLightRow, String> technologyColumn;
    @FXML private TableColumn<StreetLightRow, String> wattageColumn;
    @FXML private TableColumn<StreetLightRow, String> temperatureColumn;
    @FXML private TableColumn<StreetLightRow, String> latitudeColumn;
    @FXML private TableColumn<StreetLightRow, String> longitudeColumn;
    @FXML private TableColumn<StreetLightRow, String> statusColumn;

    private final StreetLightDAO lightDAO =
            new StreetLightDAO();

    @FXML
    private void initialize() {

        // Step 1: Load technology options
        technologyCombo.getItems().setAll(
                "LED",
                "SOLAR",
                "HPS",
                "HALOGEN"
        );

        // Step 2: Configure TableView
        configureTable();

        // Step 3: Handle table selection
        lightsTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldValue, newValue) -> {

                    if (newValue != null) {
                        showSelectedLight(newValue);
                    } else {
                        clearSelectedDetails();
                    }
                });

        // Step 4: Initialize database
        try {

            StreetLightDatabaseInitializer.initialize();

            loadStreetLights(null);

        } catch (Exception e) {

            showError(
                    "Initialization Failed",
                    e.getMessage()
            );
        }
    }

    // Configure Table Columns
    private void configureTable() {

        idColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().lightId()
                )
        );

        technologyColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().technology()
                )
        );

        wattageColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().wattage() + " W"
                )
        );

        temperatureColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().colorTemperature() + " K"
                )
        );

        latitudeColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(
                                data.getValue().latitude()
                        )
                )
        );

        longitudeColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(
                                data.getValue().longitude()
                        )
                )
        );

        statusColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().switchedOn()
                                ? "ON" : "OFF"
                )
        );
    }

    // Add New Streetlight
    @FXML
    private void handleAddLight() {

        String technology = technologyCombo.getValue();

        if (technology == null
                || wattageField.getText().isBlank()
                || temperatureField.getText().isBlank()
                || latitudeField.getText().isBlank()
                || longitudeField.getText().isBlank()) {

            showError(
                    "Validation Error",
                    "Please complete all streetlight fields."
            );

            return;
        }

        try {

            // Read numeric values
            int wattage = Integer.parseInt(
                    wattageField.getText().trim()
            );

            int colorTemperature = Integer.parseInt(
                    temperatureField.getText().trim()
            );

            double latitude = Double.parseDouble(
                    latitudeField.getText().trim()
            );

            double longitude = Double.parseDouble(
                    longitudeField.getText().trim()
            );

            // Validate configuration
            if (wattage <= 0 || colorTemperature <= 0) {
                throw new IllegalArgumentException(
                        "Wattage and color temperature "
                                + "must be greater than zero."
                );
            }

            // Validate coordinates
            if (!Double.isFinite(latitude)
                    || latitude < -90
                    || latitude > 90) {

                throw new IllegalArgumentException(
                        "Latitude must be between -90 and 90."
                );
            }

            if (!Double.isFinite(longitude)
                    || longitude < -180
                    || longitude > 180) {

                throw new IllegalArgumentException(
                        "Longitude must be between -180 and 180."
                );
            }

            // Generate Streetlight ID
            String lightId =
                    lightDAO.generateStreetLightId();

            // Create StreetLight object
            // Constructor uses static Flyweight Factory
            StreetLight light = new StreetLight(
                    lightId,
                    latitude,
                    longitude,
                    technology,
                    wattage,
                    colorTemperature
            );

            // Save to SQLite
            lightDAO.saveStreetLight(light);

            clearForm();

            // Refresh and select the new Streetlight
            try {
                loadStreetLights(lightId);

            } catch (SQLException e) {
                showError(
                        "Refresh Failed",
                        "Streetlight was saved, but refreshing "
                                + "the table failed.\n"
                                + e.getMessage()
                );
            }

        } catch (NumberFormatException e) {

            showError(
                    "Invalid Number",
                    "Please enter valid numeric values."
            );

        } catch (IllegalArgumentException e) {

            showError(
                    "Validation Error",
                    e.getMessage()
            );

        } catch (SQLException e) {

            showError(
                    "Database Error",
                    e.getMessage()
            );
        }
    }

    // Load All Streetlights
    private void loadStreetLights(String preferredId)
            throws SQLException {

        List<StreetLightRow> lights =
                lightDAO.findAllStreetLights();

        // Populate Flyweight cache using stored configurations
        for (StreetLightRow light : lights) {

            StreetLightFactory.getLightType(
                    light.technology(),
                    light.wattage(),
                    light.colorTemperature()
            );
        }

        lightsTable.getItems().setAll(lights);

        // Update statistics
        updateStatistics(lights);

        // Select the requested Streetlight
        StreetLightRow selected = null;

        if (preferredId != null) {

            for (StreetLightRow light : lights) {

                if (light.lightId().equals(preferredId)) {
                    selected = light;
                    break;
                }
            }
        }

        if (selected == null && !lights.isEmpty()) {
            selected = lights.get(0);
        }

        if (selected != null) {

            lightsTable.getSelectionModel().select(selected);
            showSelectedLight(selected);

        } else {

            lightsTable.getSelectionModel().clearSelection();
            clearSelectedDetails();
        }
    }

    // Update Flyweight Statistics
    private void updateStatistics(
            List<StreetLightRow> lights
    ) throws SQLException {

        totalLightsLabel.setText(
                String.valueOf(lights.size())
        );

        databaseTypesLabel.setText(
                String.valueOf(
                        lightDAO.countStoredConfigurations()
                )
        );

        cachedTypesLabel.setText(
                String.valueOf(
                        StreetLightFactory.getCachedTypeCount()
                )
        );
    }

    // Display Selected Streetlight Details
    private void showSelectedLight(StreetLightRow light) {

        selectedLightIdLabel.setText(
                light.lightId()
        );

        selectedStatusLabel.setText(
                light.switchedOn() ? "ON" : "OFF"
        );

        selectedTypeLabel.setText(
                light.technology()
                        + " | " + light.wattage() + " W"
                        + " | " + light.colorTemperature() + " K"
        );

        selectedLocationLabel.setText(
                String.format(
                        Locale.ROOT,
                        "%.6f, %.6f",
                        light.latitude(),
                        light.longitude()
                )
        );
    }

    // Turn ON
    @FXML
    private void handleTurnOn() {
        updateSelectedStatus(true);
    }

    // Turn OFF
    @FXML
    private void handleTurnOff() {
        updateSelectedStatus(false);
    }

    // Update Status in Database
    private void updateSelectedStatus(boolean switchedOn) {

        StreetLightRow selected =
                lightsTable.getSelectionModel()
                        .getSelectedItem();

        if (selected == null) {

            showError(
                    "No Selection",
                    "Please select a streetlight first."
            );

            return;
        }

        // No update needed if status is already correct
        if (selected.switchedOn() == switchedOn) {
            return;
        }

        try {

            boolean updated =
                    lightDAO.updateStreetLightStatus(
                            selected.lightId(),
                            switchedOn
                    );

            if (!updated) {

                showError(
                        "Update Failed",
                        "Streetlight not found in database."
                );

                return;
            }

            // Refresh and retain selection
            loadStreetLights(selected.lightId());

        } catch (SQLException e) {

            showError(
                    "Update Failed",
                    e.getMessage()
            );
        }
    }

    // Refresh Button
    @FXML
    private void handleRefresh() {

        StreetLightRow selected =
                lightsTable.getSelectionModel()
                        .getSelectedItem();

        String preferredId = selected == null
                ? null
                : selected.lightId();

        try {

            loadStreetLights(preferredId);

        } catch (SQLException e) {

            showError(
                    "Refresh Failed",
                    e.getMessage()
            );
        }
    }

    // Clear Button
    @FXML
    private void handleClear() {
        clearForm();
    }

    private void clearForm() {

        technologyCombo.getSelectionModel()
                .clearSelection();

        wattageField.clear();
        temperatureField.clear();
        latitudeField.clear();
        longitudeField.clear();
    }

    private void clearSelectedDetails() {

        selectedLightIdLabel.setText("--");

        selectedStatusLabel.setText(
                "No streetlight selected"
        );

        selectedTypeLabel.setText("--");
        selectedLocationLabel.setText("--");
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
