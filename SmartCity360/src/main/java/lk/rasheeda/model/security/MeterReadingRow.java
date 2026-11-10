package lk.rasheeda.model.security;

public record MeterReadingRow(
        int id,
        String meterId,
        String recordedAt,
        int payloadBytes
) {
}
