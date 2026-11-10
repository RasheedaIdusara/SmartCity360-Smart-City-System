package lk.rasheeda.demo.streetlight;

import lk.rasheeda.database.StreetLightDAO;
import lk.rasheeda.model.streetlight.StreetLightRow;

import java.util.List;

public class StreetLightReadDemo {

    public static void main(String[] args) throws Exception {

        StreetLightDAO dao = new StreetLightDAO();

        // Step 1: Read all stored streetlights
        List<StreetLightRow> lights =
                dao.findAllStreetLights();

        System.out.println(
                "===== STORED STREETLIGHTS ====="
        );

        for (StreetLightRow light : lights) {

            System.out.println(
                    "\nLight ID: " + light.lightId()
            );

            System.out.println(
                    "Location: "
                            + light.latitude()
                            + ", "
                            + light.longitude()
            );

            System.out.println(
                    "Technology: " + light.technology()
            );

            System.out.println(
                    "Wattage: " + light.wattage() + "W"
            );

            System.out.println(
                    "Type ID: " + light.typeId()
            );

            System.out.println(
                    "Status: "
                            + (light.switchedOn() ? "ON" : "OFF")
            );
        }

        if (lights.isEmpty()) {

            System.out.println(
                    "No streetlights found in database."
            );

            return;
        }

        // Step 2: Select first streetlight
        StreetLightRow selected = lights.get(0);

        String lightId = selected.lightId();
        boolean originalStatus = selected.switchedOn();

        // Step 3: Toggle status
        boolean newStatus = !originalStatus;

        boolean updated = dao.updateStreetLightStatus(
                lightId,
                newStatus
        );

        if (!updated) {
            System.out.println("Streetlight not found.");
            return;
        }

        System.out.println(
                "\n===== STATUS UPDATE TEST ====="
        );

        System.out.println("Light ID: " + lightId);

        System.out.println(
                "New Status: "
                        + (newStatus ? "ON" : "OFF")
        );

        // Step 4: Verify status from database
        StreetLightRow verified = dao.findAllStreetLights()
                .stream()
                .filter(light -> light.lightId().equals(lightId))
                .findFirst()
                .orElseThrow();

        System.out.println(
                "Database Status: "
                        + (verified.switchedOn() ? "ON" : "OFF")
        );

        // Step 5: Restore original status for testing
        dao.updateStreetLightStatus(
                lightId,
                originalStatus
        );

        System.out.println(
                "Original Status Restored: "
                        + (originalStatus ? "ON" : "OFF")
        );
    }
}
