
package lk.rasheeda.demo.security;

import lk.rasheeda.database.MeterReadingDAO;
import lk.rasheeda.patterns.security.*;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;

public class MeterDatabaseRecoveryDemo {

    public static void main(String[] args) throws Exception {

        // 1. Generate a key for this test
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(128);
        SecretKey key = generator.generateKey();

        // 2. Create original stream
        DataStream meter =
                new EnergyMeterStream("EM001", 125.5);

        // 3. Apply decorators
        TokenValidator validator =
                new DemoTokenValidator("DEMO123");

        DataStream secured =
                new AuthenticationDecorator(
                        new EncryptionDecorator(
                                new CompressionDecorator(meter),
                                key
                        ),
                        validator,
                        "DEMO123"
                );

        // 4. Save protected data
        MeterReadingDAO dao = new MeterReadingDAO();

        byte[] protectedData = secured.readData();

        dao.saveReading("EM001", protectedData);

        // 5. Retrieve latest saved data
        byte[] storedData =
                dao.findLatestProtectedData("EM001");

        if (storedData == null) {
            throw new IllegalStateException("Reading not found");
        }

        // 6. Decrypt retrieved data
        byte[] compressedData = decrypt(storedData, key);

        // 7. Decompress recovered bytes
        byte[] restoredData = decompress(compressedData);

        // 8. Verify original and restored data
        byte[] originalData = meter.readData();

        System.out.println("Original Data:");
        System.out.println(
                new String(originalData, StandardCharsets.UTF_8));

        System.out.println("\nRestored Data:");
        System.out.println(
                new String(restoredData, StandardCharsets.UTF_8));

        System.out.println("\nDatabase Recovery: "
                + Arrays.equals(originalData, restoredData));
    }

    private static byte[] decrypt(byte[] encrypted,
                                  SecretKey key) throws Exception {

        if (encrypted.length < 28) {
            throw new IllegalArgumentException("Invalid payload");
        }

        byte[] iv = Arrays.copyOfRange(encrypted, 0, 12);
        byte[] cipherText =
                Arrays.copyOfRange(encrypted, 12, encrypted.length);

        Cipher cipher =
                Cipher.getInstance("AES/GCM/NoPadding");

        cipher.init(
                Cipher.DECRYPT_MODE,
                key,
                new GCMParameterSpec(128, iv)
        );

        return cipher.doFinal(cipherText);
    }

    private static byte[] decompress(byte[] data)
            throws Exception {

        try (GZIPInputStream gzip = new GZIPInputStream(
                new ByteArrayInputStream(data))) {

            return gzip.readAllBytes();
        }
    }
}
