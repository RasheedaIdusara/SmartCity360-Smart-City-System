package lk.rasheeda.database;

import lk.rasheeda.model.security.MeterReadingRow;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MeterReadingDAO {

    private static final String DB_URL =
            "jdbc:sqlite:data/smartcity360.db";

    public int saveReading(String meterID, byte[] protectedData) {

        String sql = """
                INSERT INTO meter_readings
                (meter_id, protected_payload)
                VALUES (?, ?)
                """;

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, meterID);
            statement.setBytes(2, protectedData);

            return statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }


    }

    public byte[] findLatestProtectedData(String meterId){

        String sql = """
                SELECT protected_payload
                FROM meter_readings
                WHERE meter_id = ?
                ORDER BY id DESC
                LIMIT 1
                """;


        try (Connection connection = DriverManager.getConnection(DB_URL);

        PreparedStatement statement = connection.prepareStatement(sql)){

            statement.setString(1, meterId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getBytes("protected_payload");
                }

                return null;
            }

        }catch (SQLException e){

            throw new RuntimeException(e);

        }
    }


    public byte[] findProtectedDataById(int readingId)
            throws SQLException {

        String sql = """
            SELECT protected_payload
            FROM meter_readings
            WHERE id = ?
            """;

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, readingId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getBytes("protected_payload");
                }

                return null;
            }
        }
    }


    public List<MeterReadingRow> findRecent()
            throws SQLException {

        String sql = """
            SELECT id, meter_id, recorded_at,
                   length(protected_payload) AS payload_bytes
            FROM meter_readings
            ORDER BY id DESC
            LIMIT 30
            """;

        List<MeterReadingRow> rows = new ArrayList<>();

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                rows.add(new MeterReadingRow(
                        result.getInt("id"),
                        result.getString("meter_id"),
                        result.getString("recorded_at"),
                        result.getInt("payload_bytes")
                ));
            }
        }

        return rows;
    }

}
