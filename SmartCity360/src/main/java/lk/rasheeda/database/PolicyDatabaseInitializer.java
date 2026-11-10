package lk.rasheeda.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class PolicyDatabaseInitializer {

    private static final String DB_URL =
            "jdbc:sqlite:data/smartcity360.db";

    public static void initialize() throws Exception {

        // Create data directory
        Files.createDirectories(Path.of("data"));

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             Statement statement =
                     connection.createStatement()) {

            String sql = """
                    CREATE TABLE IF NOT EXISTS city_policies (
                        policy_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        policy_name TEXT NOT NULL,
                        rule_text TEXT NOT NULL,
                        created_at TEXT NOT NULL
                            DEFAULT CURRENT_TIMESTAMP
                    )
                    """;

            statement.execute(sql);

            System.out.println(
                    "City Policy database initialized successfully!"
            );
        }
    }

    public static void main(String[] args) throws Exception {
        initialize();
    }
}
