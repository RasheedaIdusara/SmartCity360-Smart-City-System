package lk.rasheeda.database;

import lk.rasheeda.database.ZoneDatabaseInitializer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ZoneDemoDataSeeder {

    private static final String DB_URL =
            "jdbc:sqlite:data/smartcity360.db";

    public static void main(String[] args) throws Exception {
        ZoneDatabaseInitializer.initialize();
        seed();

        System.out.println("Zone demo hierarchy is ready.");
    }

    public static void seed() throws SQLException {

        try (Connection connection =
                     DriverManager.getConnection(DB_URL)) {

            connection.setAutoCommit(false);

            try {

                // Create or find city
                int cityId = getOrCreate(
                        connection,
                        "SELECT id FROM city WHERE name = ? ORDER BY id LIMIT 1",
                        new Object[]{"Colombo City"},
                        "INSERT INTO city(name) VALUES (?)",
                        new Object[]{"Colombo City"}
                );

                // District A
                int centralId = getOrCreate(
                        connection,
                        "SELECT id FROM district WHERE city_id = ? AND name = ?",
                        new Object[]{cityId, "Central District"},
                        "INSERT INTO district(city_id, name) VALUES (?, ?)",
                        new Object[]{cityId, "Central District"}
                );

                int mainStreetId = getOrCreate(
                        connection,
                        "SELECT id FROM street WHERE district_id = ? AND name = ?",
                        new Object[]{centralId, "Main Street"},
                        "INSERT INTO street(district_id, name) VALUES (?, ?)",
                        new Object[]{centralId, "Main Street"}
                );

                ensureBuilding(
                        connection, mainStreetId,
                        "Building A", 125.5
                );

                ensureBuilding(
                        connection, mainStreetId,
                        "Building B", 75.0
                );

                // District B
                int northId = getOrCreate(
                        connection,
                        "SELECT id FROM district WHERE city_id = ? AND name = ?",
                        new Object[]{cityId, "North District"},
                        "INSERT INTO district(city_id, name) VALUES (?, ?)",
                        new Object[]{cityId, "North District"}
                );

                int lakeStreetId = getOrCreate(
                        connection,
                        "SELECT id FROM street WHERE district_id = ? AND name = ?",
                        new Object[]{northId, "Lake Street"},
                        "INSERT INTO street(district_id, name) VALUES (?, ?)",
                        new Object[]{northId, "Lake Street"}
                );

                ensureBuilding(
                        connection, lakeStreetId,
                        "Building C", 50.0
                );

                ensureBuilding(
                        connection, lakeStreetId,
                        "Building D", 65.0
                );

                connection.commit();

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                throw e;
            }
        }
    }

    // Add building only if missing
    private static void ensureBuilding(
            Connection connection,
            int streetId,
            String name,
            double energyUsage
    ) throws SQLException {

        getOrCreate(
                connection,
                "SELECT id FROM building WHERE street_id = ? AND name = ?",
                new Object[]{streetId, name},
                """
                INSERT INTO building(
                    street_id, name, energy_usage, power_on
                ) VALUES (?, ?, ?, 1)
                """,
                new Object[]{streetId, name, energyUsage}
        );
    }

    // Find existing record or create a new one
    private static int getOrCreate(
            Connection connection,
            String findSql,
            Object[] findArgs,
            String insertSql,
            Object[] insertArgs
    ) throws SQLException {

        try (PreparedStatement query =
                     connection.prepareStatement(findSql)) {

            bind(query, findArgs);

            try (ResultSet results = query.executeQuery()) {

                if (results.next()) {
                    return results.getInt(1);
                }
            }
        }

        try (PreparedStatement insert =
                     connection.prepareStatement(insertSql)) {

            bind(insert, insertArgs);
            insert.executeUpdate();
        }

        try (Statement statement =
                     connection.createStatement();

             ResultSet results =
                     statement.executeQuery(
                             "SELECT last_insert_rowid()"
                     )) {

            if (results.next()) {
                return results.getInt(1);
            }
        }

        throw new SQLException(
                "Cannot determine new zone record ID"
        );
    }

    private static void bind(
            PreparedStatement statement,
            Object[] values
    ) throws SQLException {

        for (int i = 0; i < values.length; i++) {
            statement.setObject(i + 1, values[i]);
        }
    }
}
