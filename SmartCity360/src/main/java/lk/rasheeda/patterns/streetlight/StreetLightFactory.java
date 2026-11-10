
package lk.rasheeda.patterns.streetlight;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class StreetLightFactory {

    // Shared cache for the entire application
    private static final Map<LightKey, StreetLightType> cache =
            new HashMap<>();

    private record LightKey(
            String technology,
            int wattage,
            int colorTemperature
    ) {}

    public static StreetLightType getLightType(
            String technology,
            int wattage,
            int colorTemperature
    ) {

        Objects.requireNonNull(
                technology,
                "Technology cannot be null"
        );

        String normalizedTechnology =
                technology.trim().toUpperCase(Locale.ROOT);

        if (normalizedTechnology.isEmpty()
                || wattage <= 0
                || colorTemperature <= 0) {

            throw new IllegalArgumentException(
                    "Invalid streetlight configuration"
            );
        }

        LightKey key = new LightKey(
                normalizedTechnology,
                wattage,
                colorTemperature
        );

        // Return existing object or create a new one
        return cache.computeIfAbsent(
                key,
                k -> new StreetLightType(
                        k.technology(),
                        k.wattage(),
                        k.colorTemperature()
                )
        );
    }

    public static int getCachedTypeCount() {
        return cache.size();
    }
}
