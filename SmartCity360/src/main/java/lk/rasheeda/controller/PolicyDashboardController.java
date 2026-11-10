package lk.rasheeda.controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import lk.rasheeda.database.PolicyDAO;
import lk.rasheeda.database.PolicyDatabaseInitializer;
import lk.rasheeda.model.policy.PolicyContext;
import lk.rasheeda.model.policy.PolicyRow;
import lk.rasheeda.patterns.policy.Expression;
import lk.rasheeda.patterns.policy.PolicyParser;

import java.sql.SQLException;
import java.util.List;

public class PolicyDashboardController {

    // Policy Editor
    @FXML private TextField policyNameField;
    @FXML private TextArea ruleTextArea;
    @FXML private TextField noiseLevelField;
    @FXML private TextField currentHourField;

    // Evaluation Result
    @FXML private Label policyIdLabel;
    @FXML private Label resultLabel;
    @FXML private TextArea detailsArea;

    // Saved Policies Table
    @FXML private TableView<PolicyRow> policiesTable;

    @FXML private TableColumn<PolicyRow, String> policyIdColumn;
    @FXML private TableColumn<PolicyRow, String> policyNameColumn;
    @FXML private TableColumn<PolicyRow, String> ruleColumn;
    @FXML private TableColumn<PolicyRow, String> createdAtColumn;

    // Database and Interpreter
    private final PolicyDAO policyDAO = new PolicyDAO();
    private final PolicyParser parser = new PolicyParser();

    private boolean loadingSelectedPolicy = false;

    @FXML
    private void initialize() {

        configureTable();

        // Load a selected policy into the editor
        policiesTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldRow, newRow) -> {

                    if (newRow != null) {
                        showSelectedPolicy(newRow);
                    }
                });

        // Mark edited policies as unsaved
        policyNameField.textProperty()
                .addListener((obs, oldText, newText) ->
                        markAsEdited()
                );

        ruleTextArea.textProperty()
                .addListener((obs, oldText, newText) ->
                        markAsEdited()
                );

        try {

            PolicyDatabaseInitializer.initialize();

            loadPolicies(null);

        } catch (Exception e) {

            showError(
                    "Initialization Failed",
                    e.getMessage()
            );
        }
    }

    // Configure TableView columns
    private void configureTable() {

        policyIdColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        String.valueOf(
                                data.getValue().policyId()
                        )
                )
        );

        policyNameColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().policyName()
                )
        );

        ruleColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().ruleText()
                )
        );

        createdAtColumn.setCellValueFactory(data ->
                new ReadOnlyStringWrapper(
                        data.getValue().createdAt()
                )
        );
    }

    // Evaluate DSL Policy
    @FXML
    private void handleEvaluate() {

        String rule = ruleTextArea.getText().trim();

        if (rule.isEmpty()) {

            showError(
                    "Validation Error",
                    "Please enter a DSL policy rule."
            );

            return;
        }

        try {

            // Step 1: Read current city conditions
            int noiseLevel = Integer.parseInt(
                    noiseLevelField.getText().trim()
            );

            int currentHour = Integer.parseInt(
                    currentHourField.getText().trim()
            );

            // Step 2: Create evaluation context
            PolicyContext context = new PolicyContext(
                    noiseLevel,
                    currentHour
            );

            // Step 3: Parse DSL into Expression Tree
            Expression expression = parser.parse(rule);

            // Step 4: Evaluate Expression Tree
            boolean result = expression.interpret(context);

            // Step 5: Display result
            displayEvaluationResult(
                    rule,
                    context,
                    result
            );

        } catch (NumberFormatException e) {

            showError(
                    "Invalid Input",
                    "Noise Level and Current Hour "
                            + "must be valid integers."
            );

        } catch (IllegalArgumentException e) {

            showError(
                    "Invalid Policy",
                    e.getMessage()
            );
        }
    }

    // Display TRUE or FALSE result
    private void displayEvaluationResult(
            String rule,
            PolicyContext context,
            boolean result
    ) {

        resultLabel.getStyleClass().removeAll(
                "result-true",
                "result-false"
        );

        if (result) {

            resultLabel.setText("TRUE");

            resultLabel.getStyleClass().add(
                    "result-true"
            );

        } else {

            resultLabel.setText("FALSE");

            resultLabel.getStyleClass().add(
                    "result-false"
            );
        }

        String details = """
                ===== POLICY EVALUATION =====

                DSL Rule:
                %s

                Current City Conditions:
                Noise Level: %d dB
                Current Hour: %02d:00

                Interpretation Result:
                %s

                %s
                """.formatted(
                rule,
                context.noiseLevel(),
                context.currentHour(),
                result ? "TRUE" : "FALSE",
                result
                        ? "All required policy conditions are satisfied."
                        : "The policy conditions are not satisfied."
        );

        detailsArea.setText(details);
    }

    // Save Policy to SQLite
    @FXML
    private void handleSavePolicy() {

        String policyName =
                policyNameField.getText().trim();

        String rule =
                ruleTextArea.getText().trim();

        if (policyName.isEmpty() || rule.isEmpty()) {

            showError(
                    "Validation Error",
                    "Policy Name and DSL Rule are required."
            );

            return;
        }

        try {

            // Validate rule syntax before saving
            parser.parse(rule);

            // Store DSL string in SQLite
            long policyId = policyDAO.savePolicy(
                    policyName,
                    rule
            );

            // Refresh and select new policy
            loadPolicies(policyId);

            showInfo(
                    "Policy Saved",
                    "City Policy saved successfully!\n"
                            + "Policy ID: " + policyId
            );

        } catch (IllegalArgumentException e) {

            showError(
                    "Invalid DSL Rule",
                    e.getMessage()
            );

        } catch (SQLException e) {

            showError(
                    "Database Error",
                    e.getMessage()
            );
        }
    }

    // Retrieve saved policies from SQLite
    private void loadPolicies(Long preferredId)
            throws SQLException {

        List<PolicyRow> policies =
                policyDAO.findAllPolicies();

        policiesTable.getItems().setAll(policies);

        PolicyRow selected = null;

        // Find preferred policy
        if (preferredId != null) {

            for (PolicyRow policy : policies) {

                if (policy.policyId() == preferredId) {
                    selected = policy;
                    break;
                }
            }
        }

        // Otherwise select the first available policy
        if (selected == null && !policies.isEmpty()) {
            selected = policies.get(0);
        }

        if (selected != null) {

            policiesTable.getSelectionModel().select(selected);

            showSelectedPolicy(selected);

        } else {

            policiesTable.getSelectionModel().clearSelection();
        }
    }

    // Load selected policy into editor
    private void showSelectedPolicy(PolicyRow policy) {

        loadingSelectedPolicy = true;

        try {

            policyIdLabel.setText(
                    String.valueOf(policy.policyId())
            );

            policyNameField.setText(
                    policy.policyName()
            );

            ruleTextArea.setText(
                    policy.ruleText()
            );

            resetEvaluationResult();

        } finally {

            loadingSelectedPolicy = false;
        }
    }

    // Detect changes to an existing policy
    private void markAsEdited() {

        if (loadingSelectedPolicy) {
            return;
        }

        if (policiesTable.getSelectionModel()
                .getSelectedItem() != null) {

            policiesTable.getSelectionModel()
                    .clearSelection();

            policyIdLabel.setText("Not saved");

            resetEvaluationResult();
        }
    }

    // Reset evaluation details
    private void resetEvaluationResult() {

        resultLabel.setText("Not evaluated");

        resultLabel.getStyleClass().removeAll(
                "result-true",
                "result-false"
        );

        detailsArea.clear();
    }

    // Refresh saved policies
    @FXML
    private void handleRefresh() {

        PolicyRow selected =
                policiesTable.getSelectionModel()
                        .getSelectedItem();

        Long selectedId = selected == null
                ? null
                : selected.policyId();

        try {

            loadPolicies(selectedId);

        } catch (SQLException e) {

            showError(
                    "Refresh Failed",
                    e.getMessage()
            );
        }
    }

    // Clear editor
    @FXML
    private void handleClear() {

        loadingSelectedPolicy = true;

        try {

            policiesTable.getSelectionModel()
                    .clearSelection();

            policyNameField.clear();
            ruleTextArea.clear();

            noiseLevelField.clear();
            currentHourField.clear();

            policyIdLabel.setText("Not saved");

            resetEvaluationResult();

        } finally {

            loadingSelectedPolicy = false;
        }
    }

    // Error Dialog
    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    // Information Dialog
    private void showInfo(String title, String message) {

        Alert alert = new Alert(
                Alert.AlertType.INFORMATION
        );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
