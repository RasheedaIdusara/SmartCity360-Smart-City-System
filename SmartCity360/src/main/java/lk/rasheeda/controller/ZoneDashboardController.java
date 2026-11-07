
package lk.rasheeda.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.stage.Stage;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import lk.rasheeda.database.ZoneDAO;
import lk.rasheeda.patterns.zone.*;

import java.util.Locale;

public class ZoneDashboardController {

    @FXML
    private TreeView<ZoneComponent> zoneTree;

    @FXML
    private Label selectedZoneLabel;

    @FXML
    private Label usageLabel;

    @FXML
    private Label statusLabel;

    private final ZoneDAO zoneDAO = new ZoneDAO();

    @FXML
    private void initialize() {

        // Display friendly names in the TreeView

        zoneTree.setCellFactory(view -> new TreeCell<>() {

            @Override
            protected void updateItem(
                    ZoneComponent component, boolean empty
            ) {
                super.updateItem(component, empty);

                if (empty || component == null ||
                        getTreeItem() == null) {

                    setText(null);
                    setStyle("");
                    return;
                }

                String state = getPowerStatus(getTreeItem());

                setText(
                        component.getClass().getSimpleName()
                                + " - " + component.getName()
                                + "   |   " + state
                );

                if (state.equals("Power OFF")) {
                    setStyle("-fx-text-fill: #DC2626;");
                } else {
                    setStyle("");
                }
            }
        });


        // Track selected zone
        zoneTree.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldItem, newItem) -> {

                    if (newItem != null) {
                        selectedZoneLabel.setText(
                                newItem.getValue().getName()
                        );

                        usageLabel.setText("-- kWh");
                    }
                });

        loadZones();
    }

    // Load Composite hierarchy from SQLite
    private void loadZones() {

        try {
            City city = zoneDAO.loadCity(1);

            TreeItem<ZoneComponent> root = buildTree(city);

            zoneTree.setRoot(root);

            expandAll(root);

            zoneTree.getSelectionModel().select(root);

            statusLabel.setText(
                    "Zone hierarchy loaded successfully."
            );

        } catch (Exception e) {
            statusLabel.setText(
                    "Failed to load zones: " + e.getMessage()
            );
        }
    }

    // Convert Composite objects to JavaFX TreeItems
    private TreeItem<ZoneComponent> buildTree(
            ZoneComponent component
    ) {

        TreeItem<ZoneComponent> item =
                new TreeItem<>(component);

        if (component instanceof City city) {

            for (District district : city.getDistricts()) {
                item.getChildren().add(buildTree(district));
            }

        } else if (component instanceof District district) {

            for (Street street : district.getStreets()) {
                item.getChildren().add(buildTree(street));
            }

        } else if (component instanceof Street street) {

            for (Building building : street.getBuildings()) {
                item.getChildren().add(buildTree(building));
            }
        }

        return item;
    }

    // Expand all levels
    private void expandAll(TreeItem<ZoneComponent> item) {

        item.setExpanded(true);

        for (TreeItem<ZoneComponent> child : item.getChildren()) {
            expandAll(child);
        }
    }

    // Composite Pattern operation
    @FXML
    private void handleReportUsage() {

        TreeItem<ZoneComponent> selected =
                zoneTree.getSelectionModel().getSelectedItem();

        if (selected == null) {
            statusLabel.setText("Please select a zone.");
            return;
        }

        ZoneComponent component = selected.getValue();

        double total = component.reportUsage();

        usageLabel.setText(
                String.format(Locale.US, "%.1f kWh", total)
        );

        statusLabel.setText(
                "Usage report generated for " + component.getName()
        );
    }

    @FXML
    private void handleBack(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/fxml/security-dashboard.fxml"
                    )
            );

            Parent root = loader.load();

            Scene scene = new Scene(root, 1180, 720);

            scene.getStylesheets().add(
                    getClass().getResource(
                            "/css/security.css"
                    ).toExternalForm()
            );

            Stage stage = (Stage) ((Node) event.getSource())
                    .getScene()
                    .getWindow();

            stage.setScene(scene);

        } catch (Exception e) {
            statusLabel.setText(
                    "Navigation failed: " + e.getMessage()
            );
        }
    }


    @FXML
    private void handleShutdownPower() {

        TreeItem<ZoneComponent> selected =
                zoneTree.getSelectionModel().getSelectedItem();

        if (selected == null) {
            statusLabel.setText("Please select a zone first.");
            return;
        }

        ZoneComponent zone = selected.getValue();

        // Ask before changing the power state
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);

        confirm.setTitle("Confirm Power Shutdown");

        confirm.setHeaderText(
                "Shutdown power for " + zone.getName() + "?"
        );

        confirm.setContentText(
                "All buildings inside this zone will be powered OFF."
        );

        confirm.getButtonTypes().setAll(
                ButtonType.YES,
                ButtonType.CANCEL
        );

        if (confirm.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.YES) {
            return;
        }

        try {
            // Step 1: Save changes in SQLite
            int updated = zoneDAO.shutdownZone(zone);

            // Step 2: Execute Composite Pattern operation
            zone.shutdownPower();

            // Step 3: Refresh TreeView labels
            zoneTree.refresh();

            if (updated == 0) {
                statusLabel.setText(
                        zone.getName() + " is already powered OFF."
                );
            } else {
                statusLabel.setText(
                        "Power shutdown successful: "
                                + updated + " building(s) updated."
                );
            }

        } catch (Exception e) {
            statusLabel.setText(
                    "Shutdown failed: " + e.getMessage()
            );
        }
    }


    private String getPowerStatus(
            TreeItem<ZoneComponent> item
    ) {

        int[] counts = countPowerStates(item);

        int on = counts[0];
        int off = counts[1];

        if (on == 0 && off == 0) {
            return "No Buildings";
        }

        if (off == 0) {
            return "Power ON";
        }

        if (on == 0) {
            return "Power OFF";
        }

        return "Partially OFF";
    }

    private int[] countPowerStates(
            TreeItem<ZoneComponent> item
    ) {

        // Leaf Component
        if (item.getValue() instanceof Building building) {

            if (building.isPowerOn()) {
                return new int[]{1, 0};
            }

            return new int[]{0, 1};
        }

        // Composite Component
        int on = 0;
        int off = 0;

        for (TreeItem<ZoneComponent> child : item.getChildren()) {

            int[] childCounts = countPowerStates(child);

            on += childCounts[0];
            off += childCounts[1];
        }

        return new int[]{on, off};
    }


    @FXML
    private void handleRestorePower() {

        TreeItem<ZoneComponent> selected =
                zoneTree.getSelectionModel().getSelectedItem();

        if (selected == null) {
            statusLabel.setText("Please select a zone first.");
            return;
        }

        ZoneComponent zone = selected.getValue();

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);

        confirm.setTitle("Restore Power");
        confirm.setHeaderText(
                "Restore power for " + zone.getName() + "?"
        );
        confirm.setContentText(
                "All buildings inside this zone will be powered ON."
        );

        confirm.getButtonTypes().setAll(
                ButtonType.YES,
                ButtonType.CANCEL
        );

        if (confirm.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.YES) {
            return;
        }

        try {
            // Update SQLite first
            int updated = zoneDAO.restoreZone(zone);

            // Execute Composite Pattern operation
            zone.restorePower();

            // Update TreeView display
            zoneTree.refresh();

            if (updated == 0) {
                statusLabel.setText(
                        zone.getName() + " is already powered ON."
                );
            } else {
                statusLabel.setText(
                        "Power restored: "
                                + updated + " building(s) updated."
                );
            }

        } catch (Exception e) {
            statusLabel.setText(
                    "Restore failed: " + e.getMessage()
            );
        }
    }



}
