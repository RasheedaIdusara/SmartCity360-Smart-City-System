package lk.rasheeda.demo.security;

import lk.rasheeda.patterns.security.*;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;

public class PartAEndToEndDemo {

    public static void main(String[] args) throws Exception {

        // Step 1: Generate AES key
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(128);
        SecretKey key = generator.generateKey();

        // Step 2: Create meter
        DataStream meter =
                new EnergyMeterStream("EM001", 125.5);

        // Step 3: Create token validator
        TokenValidator validator =
                new DemoTokenValidator("DEMO123");

        // Step 4: Apply decorators
        DataStream secured =
                new AuthenticationDecorator(
                        new EncryptionDecorator(
                                new CompressionDecorator(meter),
                                key
                        ),
                        validator,
                        "DEMO123"
                );

        // Step 5: Read protected data
        byte[] protectedData = secured.readData();

        // Step 6: Decrypt data
        byte[] compressedData = decrypt(protectedData, key);

        // Step 7: Decompress data
        byte[] restoredData = decompress(compressedData);

        // Step 8: Compare results
        System.out.println("Original Data:");
        System.out.println(new String(
                meter.readData(), StandardCharsets.UTF_8));

        System.out.println("\nRestored Data:");
        System.out.println(new String(
                restoredData, StandardCharsets.UTF_8));

        System.out.println("\nData Matches: " +
                Arrays.equals(meter.readData(), restoredData));

        System.out.println("\nApplied Layers:");
        System.out.println(secured.getDescription());

        // Step 9: Verify access denial
        DataStream denied = new AuthenticationDecorator(
                meter, validator, "WRONG_TOKEN");

        try {
            denied.readData();
            throw new AssertionError("Invalid token was accepted!");
        } catch (SecurityException e) {
            System.out.println("\nInvalid Token: " + e.getMessage());
        }
    }

    private static byte[] decrypt(byte[] encryptedData,
                                  SecretKey key)
            throws GeneralSecurityException {

        // The first 12 bytes contain the IV
        if (encryptedData.length < 28) {
            throw new IllegalArgumentException("Invalid encrypted data");
        }

        byte[] iv = Arrays.copyOfRange(encryptedData, 0, 12);

        // Remaining bytes contain ciphertext and GCM tag
        byte[] cipherText = Arrays.copyOfRange(
                encryptedData, 12, encryptedData.length);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        GCMParameterSpec spec = new GCMParameterSpec(128, iv);

        cipher.init(Cipher.DECRYPT_MODE, key, spec);

        return cipher.doFinal(cipherText);
    }

    private static byte[] decompress(byte[] compressedData)
            throws IOException {

        try (GZIPInputStream gzip = new GZIPInputStream(
                new ByteArrayInputStream(compressedData))) {

            return gzip.readAllBytes();
        }
    }
}
