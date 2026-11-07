
package lk.rasheeda.database;

import lk.rasheeda.patterns.zone.Building;
import lk.rasheeda.patterns.zone.City;
import lk.rasheeda.patterns.zone.District;
import lk.rasheeda.patterns.zone.Street;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import lk.rasheeda.patterns.zone.ZoneComponent;
import java.util.ArrayList;
import java.util.List;

public class ZoneDAO {

    private static final String DB_URL =
            "jdbc:sqlite:data/smartcity360.db";

    // 1. Load City
    public City loadCity(int cityId) throws SQLException {

        String sql = "SELECT id, name FROM city WHERE id = ?";

        try (Connection connection =
                     DriverManager.getConnection(DB_URL);

             PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setInt(1, cityId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException("City not found: " + cityId);
                }

                City city = new City(rs.getString("name"));

                loadDistricts(connection, city, cityId);

                return city;
            }
        }
    }

    // 2. Load Districts belonging to City
    private void loadDistricts(
            Connection connection,
            City city,
            int cityId
    ) throws SQLException {

        String sql =
                "SELECT id, name FROM district WHERE city_id = ?";

        try (PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setInt(1, cityId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int districtId = rs.getInt("id");

                    District district =
                            new District(rs.getString("name"));

                    city.addDistrict(district);

                    loadStreets(connection, district, districtId);
                }
            }
        }
    }

    // 3. Load Streets belonging to District
    private void loadStreets(
            Connection connection,
            District district,
            int districtId
    ) throws SQLException {

        String sql =
                "SELECT id, name FROM street WHERE district_id = ?";

        try (PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setInt(1, districtId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    int streetId = rs.getInt("id");

                    Street street =
                            new Street(rs.getString("name"));

                    district.addStreet(street);

                    loadBuildings(connection, street, streetId);
                }
            }
        }
    }

    // 4. Load Buildings belonging to Street
    private void loadBuildings(
            Connection connection,
            Street street,
            int streetId
    ) throws SQLException {

        String sql = """
                SELECT id, name, energy_usage, power_on
                FROM building
                WHERE street_id = ?
                """;

        try (PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setInt(1, streetId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Building building = new Building(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getDouble("energy_usage"),
                            rs.getInt("power_on") == 1
                    );

                    street.addBuilding(building);
                }
            }
        }
    }



    public int shutdownZone(ZoneComponent zone) throws SQLException {
        return setZonePower(zone, false);
    }

    public int restoreZone(ZoneComponent zone) throws SQLException {
        return setZonePower(zone, true);
    }

    private int setZonePower(
            ZoneComponent zone,
            boolean powerOn
    ) throws SQLException {

        List<Building> buildings = new ArrayList<>();

        collectBuildings(zone, buildings);

        if (buildings.isEmpty()) {
            throw new IllegalArgumentException(
                    "Selected zone has no buildings."
            );
        }

        String sql = """
            UPDATE building
            SET power_on = ?
            WHERE id = ? AND power_on <> ?
            """;

        try (Connection connection =
                     DriverManager.getConnection(DB_URL)) {

            connection.setAutoCommit(false);

            try (PreparedStatement ps =
                         connection.prepareStatement(sql)) {

                int state = powerOn ? 1 : 0;
                int updated = 0;

                for (Building building : buildings) {

                    if (building.getId() <= 0) {
                        throw new SQLException(
                                "Invalid database building ID."
                        );
                    }

                    ps.setInt(1, state);
                    ps.setInt(2, building.getId());
                    ps.setInt(3, state);

                    updated += ps.executeUpdate();
                }

                connection.commit();

                return updated;

            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        }
    }


    private void collectBuildings(
            ZoneComponent zone,
            List<Building> buildings
    ) {

        if (zone instanceof Building building) {

            buildings.add(building);

        } else if (zone instanceof Street street) {

            for (Building building : street.getBuildings()) {
                collectBuildings(building, buildings);
            }

        } else if (zone instanceof District district) {

            for (Street street : district.getStreets()) {
                collectBuildings(street, buildings);
            }

        } else if (zone instanceof City city) {

            for (District district : city.getDistricts()) {
                collectBuildings(district, buildings);
            }

        } else {
            throw new IllegalArgumentException(
                    "Unsupported zone type."
            );
        }
    }

}
