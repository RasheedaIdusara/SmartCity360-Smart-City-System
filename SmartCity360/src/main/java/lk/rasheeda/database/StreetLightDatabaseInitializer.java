package lk.rasheeda.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class StreetLightDatabaseInitializer {

    private static final String DB_URL =
            "jdbc:sqlite:data/smartcity360.db";

    public static void initialize() throws Exception {

        // Create data folder if it does not exist
        Files.createDirectories(Path.of("data"));

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             Statement statement =
                     connection.createStatement()) {

            // Enable foreign key constraints
            statement.execute("PRAGMA foreign_keys = ON");

            // Table 01: Shared streetlight configurations
            String typeTable = """
                    CREATE TABLE IF NOT EXISTS streetlight_types (
                        type_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        technology TEXT NOT NULL,
                        wattage INTEGER NOT NULL CHECK(wattage > 0),
                        color_temperature INTEGER NOT NULL
                            CHECK(color_temperature > 0),

                        UNIQUE (
                            technology,
                            wattage,
                            color_temperature
                        )
                    )
                    """;

            statement.execute(typeTable);

            // Table 02: Individual streetlights
            String lightTable = """
                    CREATE TABLE IF NOT EXISTS streetlights (
                        light_id TEXT PRIMARY KEY,

                        latitude REAL NOT NULL
                            CHECK(latitude BETWEEN -90 AND 90),

                        longitude REAL NOT NULL
                            CHECK(longitude BETWEEN -180 AND 180),

                        is_on INTEGER NOT NULL DEFAULT 0
                            CHECK(is_on IN (0, 1)),

                        type_id INTEGER NOT NULL,

                        FOREIGN KEY (type_id)
                            REFERENCES streetlight_types(type_id)
                    )
                    """;

            statement.execute(lightTable);

            System.out.println(
                    "Streetlight database initialized successfully!"
            );
        }
    }

    public static void main(String[] args) throws Exception {
        initialize();
    }
}
