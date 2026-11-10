package lk.rasheeda.patterns.streetlight;

public final class StreetLightType {

    private final String technology;
    private final int wattage;
    private final int colorTemperature;

    StreetLightType(
            String technology,
            int wattage,
            int colorTemperature
    ) {
        this.technology = technology;
        this.wattage = wattage;
        this.colorTemperature = colorTemperature;
    }

    public String getTechnology() {
        return technology;
    }

    public int getWattage() {
        return wattage;
    }

    public int getColorTemperature() {
        return colorTemperature;
    }

    public void displayConfiguration() {

        System.out.println(
                "Technology: " + technology
        );

        System.out.println(
                "Wattage: " + wattage + "W"
        );

        System.out.println(
                "Color Temperature: "
                        + colorTemperature + "K"
        );
    }

}
