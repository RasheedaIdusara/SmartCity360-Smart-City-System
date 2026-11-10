
package lk.rasheeda.demo.zone;

import lk.rasheeda.patterns.zone.*;

public class ZoneDemo {

    public static void main(String[] args) {

        // Create City
        City city = new City("Colombo City");

        // Create Districts
        District central =
                new District("Central District");

        District north =
                new District("North District");

        // District A - Main Street
        Street mainStreet = new Street("Main Street");

        Building buildingA =
                new Building("Building A", 125.5);

        Building buildingB =
                new Building("Building B", 75.0);

        mainStreet.addBuilding(buildingA);
        mainStreet.addBuilding(buildingB);

        central.addStreet(mainStreet);

        // District B - Lake Street
        Street lakeStreet = new Street("Lake Street");

        Building buildingC =
                new Building("Building C", 50.0);

        Building buildingD =
                new Building("Building D", 65.0);

        lakeStreet.addBuilding(buildingC);
        lakeStreet.addBuilding(buildingD);

        north.addStreet(lakeStreet);

        // Add Districts to City
        city.addDistrict(central);
        city.addDistrict(north);

        // Test recorded energy usage
        System.out.println(
                "City recorded usage: "
                        + city.reportUsage() + " kWh"
        );

        System.out.println(
                "Central recorded usage: "
                        + central.reportUsage() + " kWh"
        );

        System.out.println(
                "North recorded usage: "
                        + north.reportUsage() + " kWh"
        );

        // Shutdown District A only
        central.shutdownPower();

        System.out.println(
                "After central shutdown: A="
                        + buildingA.isPowerOn()
                        + ", B=" + buildingB.isPowerOn()
                        + ", C=" + buildingC.isPowerOn()
                        + ", D=" + buildingD.isPowerOn()
        );

        // Verify District B is unaffected
        if (buildingA.isPowerOn()
                || buildingB.isPowerOn()
                || !buildingC.isPowerOn()
                || !buildingD.isPowerOn()) {

            throw new AssertionError(
                    "District-level shutdown affected "
                            + "the wrong buildings!"
            );
        }

        // Restore District A
        central.restorePower();

        if (!buildingA.isPowerOn()
                || !buildingB.isPowerOn()) {

            throw new AssertionError(
                    "District-level restore failed!"
            );
        }

        System.out.println(
                "District isolation and restore: PASS"
        );
    }
}
