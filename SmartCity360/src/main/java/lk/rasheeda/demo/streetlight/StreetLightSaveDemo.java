package lk.rasheeda.demo.streetlight;

import lk.rasheeda.database.StreetLightDAO;
import lk.rasheeda.database.StreetLightDatabaseInitializer;
import lk.rasheeda.patterns.streetlight.StreetLight;
import lk.rasheeda.patterns.streetlight.StreetLightFactory;

public class StreetLightSaveDemo {

    public static void main(String[] args) throws Exception {

        // Initialize database tables
        StreetLightDatabaseInitializer.initialize();

        StreetLightDAO dao = new StreetLightDAO();

        // Unique IDs for repeated demo runs
        String batchId = String.valueOf(
                System.currentTimeMillis()
        );

        // Streetlight 1 - LED
        StreetLight light1 = new StreetLight(
                "SL-" + batchId + "-1",
                6.9271,
                79.8612,
                "LED",
                90,
                6500
        );

        // Streetlight 2 - SOLAR
        StreetLight light2 = new StreetLight(
                "SL-" + batchId + "-2",
                6.9275,
                79.8615,
                "SOLAR",
                60,
                5000
        );

        // Streetlight 3 - Same LED configuration
        StreetLight light3 = new StreetLight(
                "SL-" + batchId + "-3",
                6.9280,
                79.8620,
                "LED",
                90,
                6500
        );

        light1.turnOn();
        light3.turnOn();

        // Save all streetlights
        dao.saveStreetLight(light1);
        dao.saveStreetLight(light2);
        dao.saveStreetLight(light3);

        System.out.println(
                "\n===== FLYWEIGHT DATABASE TEST ====="
        );

        // Check Java object sharing
        System.out.println(
                "Light 1 and Light 3 share configuration: "
                        + (light1.getLightType()
                        == light3.getLightType())
        );

        System.out.println(
                "Cached Configuration Types: "
                        + StreetLightFactory.getCachedTypeCount()
        );

        System.out.println(
                "Streetlights saved successfully!"
        );
    }
}
