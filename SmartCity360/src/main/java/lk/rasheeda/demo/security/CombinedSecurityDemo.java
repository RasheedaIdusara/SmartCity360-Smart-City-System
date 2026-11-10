package lk.rasheeda.demo.security;

import lk.rasheeda.patterns.security.*;

import javax.crypto.KeyGenerator;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class CombinedSecurityDemo {

    public static void main(String[] args) throws NoSuchAlgorithmException{

        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");

        keyGenerator.init(128);

        javax.crypto.SecretKey key = keyGenerator.generateKey();

        DataStream meterStream = new EnergyMeterStream("EM001", 125.50);

        TokenValidator validator = new DemoTokenValidator("DEMO123");

        // Step 4: Apply compression
        DataStream compressed =
                new CompressionDecorator(meterStream);

        // Step 5: Apply encryption
        DataStream encrypted =
                new EncryptionDecorator(compressed, key);

        // Step 6: Apply authentication
        DataStream secured =
                new AuthenticationDecorator(
                        encrypted,
                        validator,
                        "DEMO123"
                );


        // Step 7: Display original data
        System.out.println("Original Data:");

        System.out.println(
                new String(meterStream.readData(), StandardCharsets.UTF_8)
        );

        // Step 8: Display applied decorators
        System.out.println("\nDescription:");
        System.out.println(secured.getDescription());

        // Step 9: Read protected data
        byte[] protectedData = secured.readData();

        System.out.println("\nProtected Data (Base64):");

        System.out.println(
                Base64.getEncoder().encodeToString(protectedData)
        );

        // Step 10: Test invalid token
        DataStream unauthorized =
                new AuthenticationDecorator(
                        encrypted,
                        validator,
                        "WRONG_TOKEN"
                );

        System.out.println("\nInvalid Token Test:");

        try {

            unauthorized.readData();

        } catch (SecurityException e) {

            System.out.println(e.getMessage());

        }






    }

}
