
package lk.rasheeda.service;

import lk.rasheeda.database.MeterReadingDAO;
import lk.rasheeda.model.security.MeterReadingRow;
import lk.rasheeda.model.security.SecurityResult;
import lk.rasheeda.patterns.security.*;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.zip.GZIPInputStream;

public class SecurityService {

    private final SecretKey secretKey;
    private final TokenValidator tokenValidator;
    private final MeterReadingDAO dao;

    public SecurityService(
            SecretKey secretKey,
            TokenValidator tokenValidator,
            MeterReadingDAO dao) {

        this.secretKey = Objects.requireNonNull(secretKey);
        this.tokenValidator = Objects.requireNonNull(tokenValidator);
        this.dao = Objects.requireNonNull(dao);
    }

    public SecurityResult processReading(
            String meterId,
            double usage,
            String token,
            boolean useAuthentication,
            boolean useCompression,
            boolean useEncryption) {

        // Step 1: Validate meter input
        if (meterId == null || meterId.isBlank()) {
            throw new IllegalArgumentException(
                    "Meter ID is required."
            );
        }

        if (!Double.isFinite(usage) || usage < 0) {
            throw new IllegalArgumentException(
                    "Invalid energy usage."
            );
        }

        // Step 2: Create original stream
        DataStream stream =
                new EnergyMeterStream(meterId.trim(), usage);

        // Step 3: Apply compression
        if (useCompression) {
            stream = new CompressionDecorator(stream);
        }

        // Step 4: Apply encryption
        if (useEncryption) {
            stream = new EncryptionDecorator(
                    stream, secretKey
            );
        }

        // Step 5: Apply authentication
        if (useAuthentication) {
            stream = new AuthenticationDecorator(
                    stream,
                    tokenValidator,
                    token
            );
        }

        // Step 6: Process data
        byte[] processedData = stream.readData();

        // Step 7: Return result
        return new SecurityResult(
                meterId.trim(),
                processedData,
                stream.getDescription(),
                useAuthentication,
                useCompression,
                useEncryption
        );
    }

    public int saveReading(SecurityResult result)
            throws SQLException {

        if (result == null ||
                !result.authenticated() ||
                !result.compressed() ||
                !result.encrypted()) {

            throw new IllegalArgumentException(
                    "All security layers are required for storage."
            );
        }

        return dao.saveReading(
                result.meterId(),
                result.payload()
        );
    }

    public String recoverLatest(String meterId, String token)
            throws SQLException, GeneralSecurityException, IOException {

        if (!tokenValidator.isValid(token)) {
            throw new SecurityException("Invalid token");
        }

        if (meterId == null || meterId.isBlank()) {
            throw new IllegalArgumentException("Meter ID is required");
        }

        byte[] storedData =
                dao.findLatestProtectedData(meterId.trim());

        if (storedData == null) {
            throw new IllegalStateException("No reading found");
        }

        if (storedData.length < 28) {
            throw new IllegalArgumentException("Invalid protected payload");
        }

        // Extract IV
        byte[] iv = Arrays.copyOfRange(storedData, 0, 12);

        byte[] cipherText = Arrays.copyOfRange(
                storedData, 12, storedData.length
        );

        // Decrypt
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        cipher.init(
                Cipher.DECRYPT_MODE,
                secretKey,
                new GCMParameterSpec(128, iv)
        );

        byte[] compressedData = cipher.doFinal(cipherText);

        // Decompress
        try (GZIPInputStream gzip = new GZIPInputStream(
                new ByteArrayInputStream(compressedData))) {

            byte[] originalData = gzip.readAllBytes();

            return new String(
                    originalData,
                    StandardCharsets.UTF_8
            );
        }
    }

    public List<MeterReadingRow> getRecentReadings()
            throws SQLException {

        return dao.findRecent();
    }


    public String recoverById(int readingId, String token)
            throws SQLException, GeneralSecurityException, IOException {

        // 1. Verify token
        if (!tokenValidator.isValid(token)) {
            throw new SecurityException("Invalid token");
        }

        // 2. Retrieve the selected record
        byte[] storedData = dao.findProtectedDataById(readingId);

        if (storedData == null) {
            throw new IllegalStateException("Reading not found");
        }

        // 3. Recover original reading
        return decryptAndDecompress(storedData);
    }


    private String decryptAndDecompress(byte[] storedData)
            throws GeneralSecurityException, IOException {

        if (storedData.length < 28) {
            throw new IllegalArgumentException("Invalid payload");
        }

        byte[] iv = Arrays.copyOfRange(storedData, 0, 12);

        byte[] cipherText = Arrays.copyOfRange(
                storedData, 12, storedData.length
        );

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        cipher.init(
                Cipher.DECRYPT_MODE,
                secretKey,
                new GCMParameterSpec(128, iv)
        );

        byte[] compressedData = cipher.doFinal(cipherText);

        try (GZIPInputStream gzip = new GZIPInputStream(
                new ByteArrayInputStream(compressedData))) {

            return new String(
                    gzip.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }
    }



}
