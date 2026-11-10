package lk.rasheeda.model.streetlight;

public record StreetLightRow(
        String lightId,
        double latitude,
        double longitude,
        boolean switchedOn,
        int typeId,
        String technology,
        int wattage,
        int colorTemperature
) {
}
