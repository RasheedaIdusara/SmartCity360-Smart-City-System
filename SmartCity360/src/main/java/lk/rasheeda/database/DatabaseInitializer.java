package lk.rasheeda.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void main(String[] args) throws Exception {

        Path dbfolder = Path.of("data");
        Files.createDirectories(dbfolder);

        // SQLite database location
        String url = "jdbc:sqlite:data/smartcity360.db";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement()) {

            String sql = """
                    CREATE TABLE IF NOT EXISTS meter_readings (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        meter_id TEXT NOT NULL,
                        protected_payload BLOB NOT NULL,
                        recorded_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
                    )
                    """;

            statement.execute(sql);

            System.out.println("Database initialized successfully!");
        }

    }

}
