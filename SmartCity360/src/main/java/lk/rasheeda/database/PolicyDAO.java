package lk.rasheeda.database;

import lk.rasheeda.model.policy.PolicyRow;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PolicyDAO {

    private static final String DB_URL =
            "jdbc:sqlite:data/smartcity360.db";

    // Save a new City Policy
    public long savePolicy(
            String policyName,
            String ruleText
    ) throws SQLException {

        if (policyName == null || policyName.isBlank()
                || ruleText == null || ruleText.isBlank()) {

            throw new IllegalArgumentException(
                    "Policy name and rule cannot be empty"
            );
        }

        String sql = """
                INSERT INTO city_policies (
                    policy_name,
                    rule_text
                )
                VALUES (?, ?)
                """;

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, policyName.trim());
            statement.setString(2, ruleText.trim());

            statement.executeUpdate();

            // Get the auto-generated Policy ID
            try (Statement idStatement =
                         connection.createStatement();

                 ResultSet resultSet =
                         idStatement.executeQuery(
                                 "SELECT last_insert_rowid()"
                         )) {

                if (resultSet.next()) {
                    return resultSet.getLong(1);
                }
            }
        }

        throw new SQLException(
                "Unable to retrieve generated Policy ID"
        );
    }

    // Retrieve all saved City Policies
    public List<PolicyRow> findAllPolicies()
            throws SQLException {

        String sql = """
                SELECT
                    policy_id,
                    policy_name,
                    rule_text,
                    created_at
                FROM city_policies
                ORDER BY policy_id DESC
                """;

        List<PolicyRow> policies = new ArrayList<>();

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet =
                     statement.executeQuery()) {

            while (resultSet.next()) {

                PolicyRow policy = new PolicyRow(
                        resultSet.getLong("policy_id"),
                        resultSet.getString("policy_name"),
                        resultSet.getString("rule_text"),
                        resultSet.getString("created_at")
                );

                policies.add(policy);
            }
        }

        return policies;
    }
}
