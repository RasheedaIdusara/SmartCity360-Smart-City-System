package lk.rasheeda.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import lk.rasheeda.database.ComplaintDAO;
import lk.rasheeda.database.ComplaintDatabaseInitializer;
import lk.rasheeda.model.complaint.ComplaintRow;
import lk.rasheeda.model.complaint.ComplaintSeverity;
import lk.rasheeda.model.complaint.EscalationEntry;
import lk.rasheeda.patterns.complaint.*;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class ComplaintDashboardController {

    // Form fields
    @FXML private TextField residentNameField;
    @FXML private TextField locationField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<ComplaintSeverity> severityCombo;

    // Result fields
    @FXML private Label complaintIdLabel;
    @FXML private Label statusLabel;
    @FXML private Label assignedToLabel;
    @FXML private TextArea selectedDescriptionArea;
    @FXML private TextArea historyArea;

    // Complaints table
    @FXML private TableView<ComplaintRow> complaintsTable;

    @FXML private TableColumn<ComplaintRow, String> idColumn;
    @FXML private TableColumn<ComplaintRow, String> residentColumn;
    @FXML private TableColumn<ComplaintRow, String> descriptionColumn;
    @FXML private TableColumn<ComplaintRow, String> severityColumn;
    @FXML private TableColumn<ComplaintRow, String> statusColumn;
    @FXML private TableColumn<ComplaintRow, String> assignedColumn;

    private final ComplaintDAO complaintDAO = new ComplaintDAO();

    // Entry point of the handler chain
    private final ComplaintHandler complaintChain = createChain();

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @FXML
    private void initialize() {

        // Load severity values
        severityCombo.getItems().setAll(
                ComplaintSeverity.values()
        );

        // Configure table columns
        idColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().complaintId()
                )
        );

        residentColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().residentName()
                )
        );

        descriptionColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().description()
                )
        );

        severityColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().severity()
                )
        );

        statusColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().status()
                )
        );

        assignedColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().assignedTo()
                )
        );

        // Display details when a table row is selected
        complaintsTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldRow, newRow) -> {

                    if (newRow != null) {
                        showSelectedComplaint(newRow);
                    }
                });

        // Initialize SQLite tables and load records
        try {
            ComplaintDatabaseInitializer.initialize();
            loadComplaints(null);

        } catch (Exception e) {
            showError(
                    "Database Initialization Failed",
                    e.getMessage()
            );
        }
    }

    // Create Chain of Responsibility
    private ComplaintHandler createChain() {

        ComplaintHandler localStaff =
                new LocalStaffHandler();

        ComplaintHandler supervisor =
                new SupervisorHandler();

        ComplaintHandler cityManager =
                new CityManagerHandler();

        localStaff.setNextHandler(supervisor);
        supervisor.setNextHandler(cityManager);

        return localStaff;
    }

    // Submit new complaint
    @FXML
    private void handleSubmit() {

        String residentName =
                residentNameField.getText().trim();

        String location =
                locationField.getText().trim();

        String description =
                descriptionArea.getText().trim();

        ComplaintSeverity severity =
                severityCombo.getValue();

        // Input validation
        if (residentName.isEmpty()
                || location.isEmpty()
                || description.isEmpty()
                || severity == null) {

            showError(
                    "Validation Error",
                    "Please complete all complaint fields."
            );
            return;
        }

        // Generate unique complaint ID
        String complaintId;

        try {
            complaintId = complaintDAO.generateComplaintId();

        } catch (SQLException e) {

            showError(
                    "ID Generation Failed",
                    e.getMessage()
            );

            return;
        }

        // Create complaint request
        Complaint complaint = new Complaint(
                complaintId,
                residentName,
                location,
                description,
                severity
        );

        // Execute Chain of Responsibility
        complaintChain.handle(complaint);

        // Save complaint and escalation history
        try {

            complaintDAO.saveComplaint(complaint);

        } catch (SQLException e) {

            showError(
                    "Save Failed",
                    e.getMessage()
            );
            return;
        }

        // Display successful result
        complaintIdLabel.setText(
                complaint.getComplaintId()
        );

        statusLabel.setText(
                complaint.getStatus().name()
        );

        assignedToLabel.setText(
                complaint.getAssignedTo()
        );

        selectedDescriptionArea.setText(
                complaint.getDescription()
        );

        historyArea.setText(
                formatHistory(complaint.getHistory())
        );

        clearForm();

        // Refresh table and select newly submitted complaint
        try {

            loadComplaints(complaint.getComplaintId());

        } catch (SQLException e) {

            showError(
                    "Refresh Failed",
                    "Complaint was saved, but the table "
                            + "could not be refreshed.\n"
                            + e.getMessage()
            );
        }
    }

    // Load all stored complaints
    private void loadComplaints(String preferredId)
            throws SQLException {

        List<ComplaintRow> complaints =
                complaintDAO.findAllComplaints();

        complaintsTable.getItems().setAll(complaints);

        if (complaints.isEmpty()) {
            complaintsTable.getSelectionModel().clearSelection();
            return;
        }

        ComplaintRow selected = null;

        if (preferredId != null) {

            for (ComplaintRow row : complaints) {

                if (row.complaintId().equals(preferredId)) {
                    selected = row;
                    break;
                }
            }
        }

        if (selected == null) {
            selected = complaints.get(0);
        }

        complaintsTable.getSelectionModel().select(selected);
    }

    // Display selected complaint and history
    private void showSelectedComplaint(ComplaintRow row) {

        complaintIdLabel.setText(
                row.complaintId()
        );

        statusLabel.setText(
                row.status()
        );

        assignedToLabel.setText(
                row.assignedTo()
        );

        selectedDescriptionArea.setText(
                row.description()
        );

        try {

            List<EscalationEntry> history =
                    complaintDAO.findHistoryByComplaintId(
                            row.complaintId()
                    );

            historyArea.setText(
                    formatHistory(history)
            );

        } catch (SQLException e) {

            historyArea.setText(
                    "Unable to load escalation history."
            );

            showError(
                    "History Loading Failed",
                    e.getMessage()
            );
        }
    }

    // Format history for TextArea
    private String formatHistory(
            List<EscalationEntry> history
    ) {

        if (history.isEmpty()) {
            return "No escalation history available.";
        }

        StringBuilder builder = new StringBuilder();

        for (EscalationEntry entry : history) {

            builder.append(
                    entry.timestamp().format(DATE_FORMAT)
            );

            builder.append("\n");

            builder.append(entry.handler())
                    .append(" → ")
                    .append(entry.action());

            builder.append("\n");

            builder.append(entry.message());

            builder.append("\n\n");
        }

        return builder.toString();
    }

    // Refresh stored complaints
    @FXML
    private void handleRefresh() {

        ComplaintRow selected =
                complaintsTable.getSelectionModel()
                        .getSelectedItem();

        String preferredId = selected == null
                ? null
                : selected.complaintId();

        try {

            loadComplaints(preferredId);

        } catch (SQLException e) {

            showError(
                    "Refresh Failed",
                    e.getMessage()
            );
        }
    }

    // Clear input fields
    @FXML
    private void handleClear() {
        clearForm();
    }

    private void clearForm() {

        residentNameField.clear();
        locationField.clear();
        descriptionArea.clear();
        severityCombo.getSelectionModel().clearSelection();
    }

    // Error dialog
    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
