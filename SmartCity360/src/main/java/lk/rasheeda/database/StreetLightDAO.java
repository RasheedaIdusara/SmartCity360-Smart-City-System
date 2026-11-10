package lk.rasheeda.database;

import lk.rasheeda.patterns.streetlight.StreetLight;
import lk.rasheeda.patterns.streetlight.StreetLightType;

import lk.rasheeda.model.streetlight.StreetLightRow;
import java.util.ArrayList;
import java.util.List;

import java.sql.*;
import java.util.Locale;
import java.util.Objects;

public class StreetLightDAO {

    private static final String DB_URL =
            "jdbc:sqlite:data/smartcity360.db";

    // Find existing configuration or create a new one
    public int findOrCreateLightType(
            String technology,
            int wattage,
            int colorTemperature
    ) throws SQLException {

        try (Connection connection =
                     DriverManager.getConnection(DB_URL)) {

            return findOrCreateLightType(
                    connection,
                    technology,
                    wattage,
                    colorTemperature
            );
        }
    }

    // Use the same connection during a transaction
    private int findOrCreateLightType(
            Connection connection,
            String technology,
            int wattage,
            int colorTemperature
    ) throws SQLException {

        Objects.requireNonNull(
                technology,
                "Technology cannot be null"
        );

        String normalizedTechnology =
                technology.trim().toUpperCase(Locale.ROOT);

        if (normalizedTechnology.isEmpty()
                || wattage <= 0
                || colorTemperature <= 0) {

            throw new IllegalArgumentException(
                    "Invalid streetlight configuration"
            );
        }

        // Insert only if configuration does not exist
        String insertSql = """
                INSERT INTO streetlight_types (
                    technology,
                    wattage,
                    color_temperature
                )
                VALUES (?, ?, ?)

                ON CONFLICT (
                    technology,
                    wattage,
                    color_temperature
                ) DO NOTHING
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(insertSql)) {

            statement.setString(1, normalizedTechnology);
            statement.setInt(2, wattage);
            statement.setInt(3, colorTemperature);

            statement.executeUpdate();
        }

        // Retrieve the existing or newly created type ID
        String selectSql = """
                SELECT type_id
                FROM streetlight_types
                WHERE technology = ?
                  AND wattage = ?
                  AND color_temperature = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(selectSql)) {

            statement.setString(1, normalizedTechnology);
            statement.setInt(2, wattage);
            statement.setInt(3, colorTemperature);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt("type_id");
                }
            }
        }

        throw new SQLException(
                "Unable to find or create streetlight type"
        );
    }

    // Save an individual streetlight
    public void saveStreetLight(StreetLight light)
            throws SQLException {

        Objects.requireNonNull(
                light,
                "Streetlight cannot be null"
        );

        StreetLightType type = light.getLightType();

        try (Connection connection =
                     DriverManager.getConnection(DB_URL)) {

            // Enable foreign key constraints
            try (Statement statement =
                         connection.createStatement()) {

                statement.execute(
                        "PRAGMA foreign_keys = ON"
                );
            }

            // Begin transaction
            connection.setAutoCommit(false);

            try {

                // Step 1: Find or create shared configuration
                int typeId = findOrCreateLightType(
                        connection,
                        type.getTechnology(),
                        type.getWattage(),
                        type.getColorTemperature()
                );

                // Step 2: Save individual streetlight
                String sql = """
                        INSERT INTO streetlights (
                            light_id,
                            latitude,
                            longitude,
                            is_on,
                            type_id
                        )
                        VALUES (?, ?, ?, ?, ?)
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    statement.setString(
                            1, light.getLightId()
                    );

                    statement.setDouble(
                            2, light.getLatitude()
                    );

                    statement.setDouble(
                            3, light.getLongitude()
                    );

                    statement.setInt(
                            4, light.isSwitchedOn() ? 1 : 0
                    );

                    statement.setInt(5, typeId);

                    statement.executeUpdate();
                }

                // Step 3: Commit
                connection.commit();

                System.out.println(
                        "Streetlight saved: "
                                + light.getLightId()
                                + " | Type ID: " + typeId
                );

            } catch (SQLException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }


    public List<StreetLightRow> findAllStreetLights()
            throws SQLException {

        String sql = """
            SELECT
                s.light_id,
                s.latitude,
                s.longitude,
                s.is_on,
                s.type_id,
                t.technology,
                t.wattage,
                t.color_temperature
            FROM streetlights s
            INNER JOIN streetlight_types t
                ON s.type_id = t.type_id
            ORDER BY s.light_id
            """;

        List<StreetLightRow> lights = new ArrayList<>();

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet =
                     statement.executeQuery()) {

            while (resultSet.next()) {

                StreetLightRow row = new StreetLightRow(
                        resultSet.getString("light_id"),
                        resultSet.getDouble("latitude"),
                        resultSet.getDouble("longitude"),
                        resultSet.getInt("is_on") == 1,
                        resultSet.getInt("type_id"),
                        resultSet.getString("technology"),
                        resultSet.getInt("wattage"),
                        resultSet.getInt("color_temperature")
                );

                lights.add(row);
            }
        }

        return lights;
    }


    public boolean updateStreetLightStatus(
            String lightId,
            boolean switchedOn
    ) throws SQLException {

        if (lightId == null || lightId.isBlank()) {
            throw new IllegalArgumentException(
                    "Streetlight ID cannot be empty"
            );
        }

        String sql = """
            UPDATE streetlights
            SET is_on = ?
            WHERE light_id = ?
            """;

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(
                    1, switchedOn ? 1 : 0
            );

            statement.setString(
                    2, lightId.trim()
            );

            int updatedRows = statement.executeUpdate();

            return updatedRows > 0;
        }
    }


    public String generateStreetLightId() throws SQLException {

        String sql = """
            SELECT COALESCE(
                MAX(CAST(SUBSTR(light_id, 3) AS INTEGER)),
                0
            ) AS last_number
            FROM streetlights
            WHERE light_id GLOB 'SL[0-9]*'
              AND SUBSTR(light_id, 3)
                  NOT GLOB '*[^0-9]*'
            """;

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet =
                     statement.executeQuery()) {

            if (resultSet.next()) {

                int nextNumber =
                        resultSet.getInt("last_number") + 1;

                return String.format(
                        java.util.Locale.ROOT,
                        "SL%05d",
                        nextNumber
                );
            }
        }

        throw new SQLException(
                "Unable to generate streetlight ID"
        );
    }


    public int countStoredConfigurations()
            throws SQLException {

        String sql = """
            SELECT COUNT(*) AS total
            FROM streetlight_types
            """;

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet resultSet =
                     statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt("total");
            }
        }

        return 0;
    }




}
