
package lk.rasheeda.demo.zone;

import lk.rasheeda.patterns.zone.*;

public class ZoneDemo {

    public static void main(String[] args) {

        // Create city hierarchy
        City city = new City("Colombo City");

        District district = new District("Central District");

        Street street = new Street("Main Street");

        Building buildingA = new Building("Building A", 125.5);
        Building buildingB = new Building("Building B", 75.0);

        // Connect components
        street.addBuilding(buildingA);
        street.addBuilding(buildingB);

        district.addStreet(street);
        city.addDistrict(district);

        // Test energy reporting
        System.out.println("City Usage: "
                + city.reportUsage() + " kWh");

        // Test power shutdown
        city.shutdownPower();

        System.out.println("Building A: "
                + buildingA.isPowerOn());

        System.out.println("Building B: "
                + buildingB.isPowerOn());
    }
}
