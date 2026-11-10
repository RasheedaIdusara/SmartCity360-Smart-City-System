
package lk.rasheeda.database;

import lk.rasheeda.model.complaint.ComplaintRow;
import lk.rasheeda.patterns.complaint.Complaint;
import lk.rasheeda.model.complaint.EscalationEntry;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAO {

    private static final String DB_URL =
            "jdbc:sqlite:data/smartcity360.db";

    public void saveComplaint(Complaint complaint)
            throws SQLException {

        if (complaint == null) {
            throw new IllegalArgumentException(
                    "Complaint cannot be null"
            );
        }

        try (Connection connection =
                     DriverManager.getConnection(DB_URL)) {

            // Step 1: Enable foreign keys
            try (Statement statement =
                         connection.createStatement()) {

                statement.execute(
                        "PRAGMA foreign_keys = ON"
                );
            }

            // Step 2: Start transaction
            connection.setAutoCommit(false);

            try {

                // Step 3: Save complaint details
                String complaintSql = """
                        INSERT INTO complaints (
                            complaint_id,
                            resident_name,
                            location,
                            description,
                            severity,
                            status,
                            assigned_to
                        )
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     complaintSql
                             )) {

                    statement.setString(
                            1, complaint.getComplaintId()
                    );

                    statement.setString(
                            2, complaint.getResidentName()
                    );

                    statement.setString(
                            3, complaint.getLocation()
                    );

                    statement.setString(
                            4, complaint.getDescription()
                    );

                    statement.setString(
                            5, complaint.getSeverity().name()
                    );

                    statement.setString(
                            6, complaint.getStatus().name()
                    );

                    statement.setString(
                            7, complaint.getAssignedTo()
                    );

                    statement.executeUpdate();
                }

                // Step 4: Save escalation history
                String historySql = """
                        INSERT INTO complaint_history (
                            complaint_id,
                            event_time,
                            handler,
                            action,
                            message
                        )
                        VALUES (?, ?, ?, ?, ?)
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     historySql
                             )) {

                    for (EscalationEntry entry :
                            complaint.getHistory()) {

                        statement.setString(
                                1, complaint.getComplaintId()
                        );

                        statement.setString(
                                2, entry.timestamp().toString()
                        );

                        statement.setString(
                                3, entry.handler()
                        );

                        statement.setString(
                                4, entry.action()
                        );

                        statement.setString(
                                5, entry.message()
                        );

                        statement.addBatch();
                    }

                    statement.executeBatch();
                }

                // Step 5: Commit transaction
                connection.commit();

                System.out.println(
                        "Complaint and history saved successfully!"
                );

            } catch (SQLException e) {

                // Step 6: Rollback on failure
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }


    public List<ComplaintRow> findAllComplaints()
            throws SQLException {

        String sql = """
            SELECT
                complaint_id,
                resident_name,
                location,
                description,
                severity,
                status,
                assigned_to,
                created_at
            FROM complaints
            ORDER BY created_at DESC, complaint_id DESC
            """;

        List<ComplaintRow> complaints = new ArrayList<>();

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet =
                     statement.executeQuery()) {

            while (resultSet.next()) {

                ComplaintRow row = new ComplaintRow(
                        resultSet.getString("complaint_id"),
                        resultSet.getString("resident_name"),
                        resultSet.getString("location"),
                        resultSet.getString("description"),
                        resultSet.getString("severity"),
                        resultSet.getString("status"),
                        resultSet.getString("assigned_to"),
                        resultSet.getString("created_at")
                );

                complaints.add(row);
            }
        }

        return complaints;
    }


    public List<EscalationEntry> findHistoryByComplaintId(
            String complaintId
    ) throws SQLException {

        String sql = """
            SELECT
                event_time,
                handler,
                action,
                message
            FROM complaint_history
            WHERE complaint_id = ?
            ORDER BY id ASC
            """;

        List<EscalationEntry> history = new ArrayList<>();

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, complaintId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {

                    EscalationEntry entry =
                            new EscalationEntry(
                                    LocalDateTime.parse(
                                            resultSet.getString(
                                                    "event_time"
                                            )
                                    ),
                                    resultSet.getString("handler"),
                                    resultSet.getString("action"),
                                    resultSet.getString("message")
                            );

                    history.add(entry);
                }
            }
        }

        return history;
    }


    public String generateComplaintId() throws SQLException {

        String sql = """
            SELECT COALESCE(
                MAX(CAST(SUBSTR(complaint_id, 4) AS INTEGER)),
                0
            ) AS last_number
            FROM complaints
            WHERE complaint_id GLOB 'CMP[0-9]*'
              AND SUBSTR(complaint_id, 4)
                  NOT GLOB '*[^0-9]*'
            """;

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet =
                     statement.executeQuery()) {

            int lastNumber = resultSet.getInt("last_number");

            int nextNumber = lastNumber + 1;

            return String.format("CMP%04d", nextNumber);
        }
    }



}
