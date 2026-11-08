package lk.rasheeda.database;

public record MeterReadingRow(
        int id,
        String meterId,
        String recordedAt,
        int payloadBytes
) {
}
