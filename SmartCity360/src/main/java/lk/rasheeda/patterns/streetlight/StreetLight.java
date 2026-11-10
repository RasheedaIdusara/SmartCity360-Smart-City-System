package lk.rasheeda.patterns.streetlight;

public class StreetLight extends AbstractStreetLight {

    // Extrinsic State - unique to each streetlight
    private final String lightId;
    private final double latitude;
    private final double longitude;
    private boolean switchedOn;

    // Intrinsic State - shared configuration
    private final StreetLightType lightType;

    public StreetLight(
            String lightId,
            double latitude,
            double longitude,
            String technology,
            int wattage,
            int colorTemperature
    ) {
        this.lightId = lightId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.switchedOn = false;

        // Obtain shared configuration from static Factory
        this.lightType = StreetLightFactory.getLightType(
                technology,
                wattage,
                colorTemperature
        );
    }

    public String getLightId() {
        return lightId;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public boolean isSwitchedOn() {
        return switchedOn;
    }

    public StreetLightType getLightType() {
        return lightType;
    }

    public void turnOn() {
        switchedOn = true;
    }

    public void turnOff() {
        switchedOn = false;
    }

    @Override
    public void display() {

        System.out.println("Streetlight ID: " + lightId);

        System.out.println("Latitude: " + latitude);
        System.out.println("Longitude: " + longitude);

        System.out.println(
                "Status: " + (switchedOn ? "ON" : "OFF")
        );

        lightType.displayConfiguration();

        System.out.println();
    }

}
