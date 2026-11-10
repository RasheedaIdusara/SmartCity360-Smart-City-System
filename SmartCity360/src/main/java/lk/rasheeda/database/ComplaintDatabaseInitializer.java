
package lk.rasheeda.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class ComplaintDatabaseInitializer {

    private static final String DB_URL =
            "jdbc:sqlite:data/smartcity360.db";

    public static void initialize() throws Exception {

        // Create database folder if it does not exist
        Files.createDirectories(Path.of("data"));

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             Statement statement =
                     connection.createStatement()) {

            // Enable foreign key constraints
            statement.execute("PRAGMA foreign_keys = ON");

            // Create complaints table
            String complaintTable = """
                    CREATE TABLE IF NOT EXISTS complaints (
                        complaint_id TEXT PRIMARY KEY,
                        resident_name TEXT NOT NULL,
                        location TEXT NOT NULL,
                        description TEXT NOT NULL,
                        severity TEXT NOT NULL,
                        status TEXT NOT NULL,
                        assigned_to TEXT NOT NULL,
                        created_at TEXT NOT NULL
                            DEFAULT CURRENT_TIMESTAMP
                    )
                    """;

            statement.execute(complaintTable);

            // Create complaint history table
            String historyTable = """
                    CREATE TABLE IF NOT EXISTS complaint_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        complaint_id TEXT NOT NULL,
                        event_time TEXT NOT NULL,
                        handler TEXT NOT NULL,
                        action TEXT NOT NULL,
                        message TEXT NOT NULL,

                        FOREIGN KEY (complaint_id)
                            REFERENCES complaints(complaint_id)
                            ON DELETE CASCADE
                    )
                    """;

            statement.execute(historyTable);

            System.out.println(
                    "Complaint database initialized successfully!"
            );
        }
    }

    public static void main(String[] args) throws Exception {
        initialize();
    }
}
