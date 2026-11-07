
package lk.rasheeda.demo.zone;

import lk.rasheeda.database.ZoneDAO;
import lk.rasheeda.patterns.zone.City;

public class ZoneDatabaseDemo {

    public static void main(String[] args) {

        try {

            ZoneDAO zoneDAO = new ZoneDAO();

            // Load the City hierarchy from SQLite
            City city = zoneDAO.loadCity(1);

            System.out.println("City: " + city.getName());

            // Composite Pattern operation
            System.out.println(
                    "Total Energy Usage: "
                            + city.reportUsage() + " kWh"
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
