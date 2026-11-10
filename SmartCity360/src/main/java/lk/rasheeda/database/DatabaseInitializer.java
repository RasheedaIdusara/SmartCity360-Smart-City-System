package lk.rasheeda.database;

import java.nio.file.Files;
import java.nio.file.Path;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import java.io.IOException;

public final class DatabaseInitializer {

    private static final String DB_URL =
            "jdbc:sqlite:data/smartcity360.db";

    private DatabaseInitializer() {
    }

    public static void initialize()
            throws SQLException, IOException {

        // Create database directory if missing
        Files.createDirectories(Path.of("data"));

        String sql = """
                CREATE TABLE IF NOT EXISTS meter_readings (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    meter_id TEXT NOT NULL,
                    protected_payload BLOB NOT NULL,
                    recorded_at TEXT NOT NULL
                        DEFAULT CURRENT_TIMESTAMP
                )
                """;

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             Statement statement =
                     connection.createStatement()) {

            statement.execute(sql);

            System.out.println(
                    "Meter Readings table initialized!"
            );
        }
    }

    public static void main(String[] args) throws Exception {
        initialize();
    }
}
