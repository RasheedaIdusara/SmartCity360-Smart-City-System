
package lk.rasheeda.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;

import javafx.stage.Stage;
import lk.rasheeda.patterns.security.DemoTokenValidator;

import java.util.Base64;

import lk.rasheeda.service.SecurityService;
import lk.rasheeda.model.security.SecurityResult;

import lk.rasheeda.database.MeterReadingDAO;
import lk.rasheeda.model.security.MeterReadingRow;

import lk.rasheeda.config.DemoKeyProvider;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;

import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.List;

public class SecurityDashboardController {

    @FXML
    private TextField meterIdField;

    @FXML
    private TextField usageField;

    @FXML
    private PasswordField tokenField;

    @FXML
    private CheckBox authenticationCheck;

    @FXML
    private CheckBox compressionCheck;

    @FXML
    private CheckBox encryptionCheck;

    @FXML
    private TextArea outputArea;

    @FXML
    private Label statusLabel;

    @FXML
    private Label layerSummaryLabel;

    @FXML
    private Button saveButton;

    @FXML
    private Button recoverButton;

    @FXML
    private Label executionLabel;

    @FXML
    private TableView<MeterReadingRow> readingsTable;

    @FXML
    private TableColumn<MeterReadingRow, Number> idColumn;
    @FXML
    private TableColumn<MeterReadingRow, String> meterIdColumn;
    @FXML
    private TableColumn<MeterReadingRow, String> recordedAtColumn;
    @FXML
    private TableColumn<MeterReadingRow, Number> payloadSizeColumn;

    private SecurityService securityService;
    private SecurityResult lastResult;

    @FXML
    private void handleLoadDemo() {

        lastResult = null;

        meterIdField.setText("EM001");
        usageField.setText("125.5");
        tokenField.setText("DEMO123");

        authenticationCheck.setSelected(true);
        compressionCheck.setSelected(true);
        encryptionCheck.setSelected(true);

        statusLabel.setText("Demo data loaded");
    }

    @FXML
    private void handleClear() {

        lastResult = null;

        meterIdField.clear();
        usageField.clear();
        tokenField.clear();
        outputArea.clear();

        authenticationCheck.setSelected(true);
        compressionCheck.setSelected(true);
        encryptionCheck.setSelected(true);

        layerSummaryLabel.setText("No processing performed yet.");
        statusLabel.setText("Ready to process");
    }

    @FXML
    private void handleProcess() {

        lastResult = null;

        outputArea.clear();
        saveButton.setDisable(true);
        recoverButton.setDisable(true);

        try {

            String meterId = meterIdField.getText().trim();

            double usage = Double.parseDouble(
                    usageField.getText().trim()
            );

            SecurityResult result =
                    securityService.processReading(
                            meterId,
                            usage,
                            tokenField.getText(),
                            authenticationCheck.isSelected(),
                            compressionCheck.isSelected(),
                            encryptionCheck.isSelected()
                    );

            lastResult = result;

            saveButton.setDisable(
                    !(result.authenticated()
                            && result.compressed()
                            && result.encrypted())
            );


            String displayData;

// If data is compressed or encrypted,
// display the binary payload as Base64.
            if (result.compressed() || result.encrypted()) {

                displayData = Base64.getEncoder()
                        .encodeToString(result.payload());

            } else {

                // Original stream or Authentication Only
                // Both return readable UTF-8 text.
                displayData = new String(
                        result.payload(),
                        StandardCharsets.UTF_8
                );
            }

            outputArea.setText(displayData);


            layerSummaryLabel.setText(
                    result.description()
            );

            statusLabel.setText(
                    "Processed " + result.payload().length
                            + " bytes (not saved)"
            );

        } catch (NumberFormatException e) {

            statusLabel.setText(
                    "Enter a valid numeric energy usage."
            );

        } catch (SecurityException e) {

            statusLabel.setText(
                    "Access Denied: Invalid Token"
            );

        } catch (IllegalArgumentException e) {

            statusLabel.setText(e.getMessage());

        } catch (Exception e) {

            statusLabel.setText(
                    "Processing failed: " + e.getMessage()
            );
        }
    }

    @FXML
    private void initialize() {

        readingsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        idColumn.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<Number>(c.getValue().id()));

        meterIdColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().meterId()));

        recordedAtColumn.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().recordedAt()));

        payloadSizeColumn.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<Number>(
                        c.getValue().payloadBytes()));

        try {
            securityService = new SecurityService(
                    DemoKeyProvider.loadOrCreate(),
                    new DemoTokenValidator("DEMO123"),
                    new MeterReadingDAO()
            );

            refreshTable();

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Dashboard initialization failed", e
            );
        }

        setupInputListeners();
        updateLayerPreview();
    }

    private void refreshTable() throws Exception {

        readingsTable.setItems(
                FXCollections.observableArrayList(
                        securityService.getRecentReadings()
                )
        );
    }

    @FXML
    private void handleSave() {

        try {
            int rows = securityService.saveReading(lastResult);

            refreshTable();

            statusLabel.setText(
                    "Saved successfully: " + rows + " row"
            );

            saveButton.setDisable(true);

        } catch (Exception e) {
            statusLabel.setText(
                    "Save failed: " + e.getMessage()
            );
        }
    }

    @FXML
    private void handleRecover() {

        try {
            String originalData = securityService.recoverLatest(
                    meterIdField.getText(),
                    tokenField.getText()
            );

            outputArea.setText(originalData);

            statusLabel.setText("Reading recovered successfully");

        } catch (SecurityException e) {

            statusLabel.setText("Access Denied: Invalid Token");

        } catch (Exception e) {

            statusLabel.setText(
                    "Recovery failed: " + e.getMessage()
            );
        }
    }


    @FXML
    private void handleRecoverSelected() {

        // Get the selected table row
        MeterReadingRow selected =
                readingsTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            statusLabel.setText("Please select a reading first.");
            return;
        }

        try {
            String restoredData = securityService.recoverById(
                    selected.id(),
                    tokenField.getText()
            );

            outputArea.setText(restoredData);

            meterIdField.setText(selected.meterId());

            statusLabel.setText(
                    "Reading #" + selected.id() + " recovered successfully"
            );

        } catch (SecurityException e) {

            statusLabel.setText("Access Denied: Invalid Token");

        } catch (Exception e) {

            statusLabel.setText(
                    "Recovery failed: " + e.getMessage()
            );
        }
    }


    @FXML
    private void handleOpenZones(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/fxml/zone-dashboard.fxml"
                    )
            );

            Parent root = loader.load();

            Scene scene = new Scene(root, 1180, 720);

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene()
                    .getWindow();

            stage.setScene(scene);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void updateLayerPreview() {

        List<String> layers = new ArrayList<>();

        if (authenticationCheck.isSelected()) {
            layers.add("Authenticate");
        }

        if (compressionCheck.isSelected()) {
            layers.add("Compress");
        }

        if (encryptionCheck.isSelected()) {
            layers.add("Encrypt");
        }

        if (layers.isEmpty()) {

            executionLabel.setText(
                    "No security layers selected"
            );

        } else {

            executionLabel.setText(
                    String.join(" → ", layers)
            );
        }
    }


    private void invalidateProcessedResult() {

        lastResult = null;

        saveButton.setDisable(true);

        outputArea.clear();

        layerSummaryLabel.setText(
                "No processing performed yet."
        );

        statusLabel.setText(
                "Input changed. Process the reading again."
        );
    }

    private void setupInputListeners() {

        // Detect input changes
        meterIdField.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        invalidateProcessedResult()
        );

        usageField.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        invalidateProcessedResult()
        );

        tokenField.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        invalidateProcessedResult()
        );

        // Detect layer changes
        authenticationCheck.selectedProperty().addListener(
                (obs, oldValue, newValue) -> {

                    updateLayerPreview();
                    invalidateProcessedResult();
                }
        );

        compressionCheck.selectedProperty().addListener(
                (obs, oldValue, newValue) -> {

                    updateLayerPreview();
                    invalidateProcessedResult();
                }
        );

        encryptionCheck.selectedProperty().addListener(
                (obs, oldValue, newValue) -> {

                    updateLayerPreview();
                    invalidateProcessedResult();
                }
        );
    }


}
