package lk.rasheeda.database;

import java.sql.*;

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

}
