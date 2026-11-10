package lk.rasheeda.demo.streetlight;

import lk.rasheeda.patterns.streetlight.*;

public class StreetLightDemo {

    public static void main(String[] args) {

        StreetLight light1 = new StreetLight(
                "SL001", 6.9271, 79.8612,
                "LED", 90, 6500
        );

        StreetLight light2 = new StreetLight(
                "SL002", 6.9275, 79.8615,
                "SOLAR", 60, 5000
        );

        StreetLight light3 = new StreetLight(
                "SL003", 6.9280, 79.8620,
                "LED", 90, 6500
        );

        StreetLight light4 = new StreetLight(
                "SL004", 6.9285, 79.8625,
                "LED", 90, 6500
        );

        light1.turnOn();
        light3.turnOn();

        light1.display();
        light2.display();
        light3.display();
        light4.display();

        System.out.println(
                "Total Streetlights: 4"
        );

        System.out.println(
                "Shared Configuration Objects: "
                        + StreetLightFactory.getCachedTypeCount()
        );

        // Verify object reuse
        System.out.println(
                "Light 1 and Light 3 share configuration: "
                        + (light1.getLightType()
                        == light3.getLightType())
        );

        System.out.println(
                "Light 1 and Light 2 share configuration: "
                        + (light1.getLightType()
                        == light2.getLightType())
        );
    }
}
