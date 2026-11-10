package lk.rasheeda.demo.streetlight;

import lk.rasheeda.patterns.streetlight.StreetLight;
import lk.rasheeda.patterns.streetlight.StreetLightFactory;

import java.util.ArrayList;
import java.util.List;

public class StreetLightScaleDemo {

    public static void main(String[] args) {

        // Step 1: Create a single Flyweight Factory
        StreetLightFactory factory = new StreetLightFactory();

        // Step 2: Store individual streetlight objects
        List<StreetLight> lights = new ArrayList<>();

        int totalLights = 10000;

        // Step 3: Create 10,000 streetlights
        for (int i = 0; i < totalLights; i++) {

            String lightId = String.format(
                    "SL%05d", i + 1
            );

            // Unique location for each light
            double latitude =
                    6.9271 + (i / 100) * 0.0001;

            double longitude =
                    79.8612 + (i % 100) * 0.0001;

            String technology;
            int wattage;
            int colorTemperature;

            // Rotate between three configurations
            if (i % 3 == 0) {

                technology = "LED";
                wattage = 90;
                colorTemperature = 6500;

            } else if (i % 3 == 1) {

                technology = "LED";
                wattage = 60;
                colorTemperature = 5000;

            } else {

                technology = "SOLAR";
                wattage = 40;
                colorTemperature = 4000;
            }

            StreetLight light = new StreetLight(
                    lightId,
                    latitude,
                    longitude,
                    technology,
                    wattage,
                    colorTemperature
            );

            if (i % 2 == 0) {
                light.turnOn();
            }

            lights.add(light);
        }

        // Step 4: Display scalability results
        System.out.println(
                "===== FLYWEIGHT SCALABILITY TEST ====="
        );

        System.out.println(
                "Total Streetlights: " + lights.size()
        );

        System.out.println(
                "Shared Configuration Objects: "
                        + factory.getCachedTypeCount()
        );

        // Step 5: Verify shared object references
        StreetLight light1 = lights.get(0);
        StreetLight light2 = lights.get(1);
        StreetLight light4 = lights.get(3);

        System.out.println(
                "\n===== OBJECT SHARING TEST ====="
        );

        System.out.println(
                "Light 1 and Light 4 share configuration: "
                        + (light1.getLightType()
                        == light4.getLightType())
        );

        System.out.println(
                "Light 1 and Light 2 share configuration: "
                        + (light1.getLightType()
                        == light2.getLightType())
        );

        System.out.println(
                "\n===== UNIQUE STREETLIGHT DATA ====="
        );

        System.out.println(
                "Light 1 ID: " + light1.getLightId()
        );

        System.out.println(
                "Light 4 ID: " + light4.getLightId()
        );

        System.out.println(
                "Light 1 Latitude: " + light1.getLatitude()
        );

        System.out.println(
                "Light 4 Latitude: " + light4.getLatitude()
        );
    }
}
