
package lk.rasheeda.database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class ZoneDatabaseInitializer {

    private static final String DB_URL =
            "jdbc:sqlite:data/smartcity360.db";

    public static void initialize() throws Exception {

        Files.createDirectories(Path.of("data"));

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             Statement statement =
                     connection.createStatement()) {

            statement.execute("PRAGMA foreign_keys = ON");

            // City table
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS city (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL
                )
                """);

            // District table
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS district (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    city_id INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    FOREIGN KEY (city_id) REFERENCES city(id)
                )
                """);

            // Street table
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS street (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    district_id INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    FOREIGN KEY (district_id) REFERENCES district(id)
                )
                """);

            // Building table
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS building (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    street_id INTEGER NOT NULL,
                    name TEXT NOT NULL,
                    energy_usage REAL NOT NULL
                        CHECK (energy_usage >= 0),
                    power_on INTEGER NOT NULL DEFAULT 1
                        CHECK (power_on IN (0, 1)),
                    FOREIGN KEY (street_id) REFERENCES street(id)
                )
                """);

            System.out.println(
                    "Zone database tables initialized successfully!"
            );
        }
    }

    public static void main(String[] args) throws Exception {
        initialize();
    }
}
