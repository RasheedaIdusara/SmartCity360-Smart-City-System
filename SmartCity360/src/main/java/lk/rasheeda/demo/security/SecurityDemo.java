package lk.rasheeda.demo.security;

import lk.rasheeda.patterns.security.DataStream;
import lk.rasheeda.patterns.security.EncryptionDecorator;
import lk.rasheeda.patterns.security.EnergyMeterStream;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class SecurityDemo {

    public static void main(String[] args) throws NoSuchAlgorithmException {
        // Generate AES key for this demonstration
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(128);

        SecretKey key = generator.generateKey();

        // Original meter data
        DataStream meter = new EnergyMeterStream("EM001", 125.50);

        // Wrap with encryption functionality
        DataStream encryptedStream = new EncryptionDecorator(meter, key);

        System.out.println("Original Data:");
        System.out.println(new String(
                meter.readData(),
                java.nio.charset.StandardCharsets.UTF_8
        ));

        System.out.println("\nDescription:");
        System.out.println(encryptedStream.getDescription());

        System.out.println("\nEncrypted Data (Base64 display):");
        System.out.println(
                Base64.getEncoder().encodeToString(
                        encryptedStream.readData()
                )
        );

    }

}
