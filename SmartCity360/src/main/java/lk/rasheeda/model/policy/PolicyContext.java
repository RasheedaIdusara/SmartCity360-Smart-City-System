package lk.rasheeda.model.policy;

public record PolicyContext(
        int noiseLevel,
        int currentHour
) {
    public PolicyContext {

        if (noiseLevel < 0) {
            throw new IllegalArgumentException(
                    "Noise level cannot be negative"
            );
        }

        if (currentHour < 0 || currentHour > 23) {
            throw new IllegalArgumentException(
                    "Hour must be between 0 and 23"
            );
        }
    }
}
