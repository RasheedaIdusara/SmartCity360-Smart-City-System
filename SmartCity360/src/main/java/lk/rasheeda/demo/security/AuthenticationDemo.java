package lk.rasheeda.demo.security;

import lk.rasheeda.patterns.security.*;

import java.nio.charset.StandardCharsets;

public class AuthenticationDemo {

    public static void main(String[] args) {

        DataStream meter = new EnergyMeterStream("EM001",256.0);

        TokenValidator tokenValidator = new DemoTokenValidator("DEMO123");

        DataStream authorizedStream
                = new AuthenticationDecorator(meter,tokenValidator,"DEMO123");

        System.out.println("Authorized Request...");

        byte[] data = authorizedStream.readData();

        System.out.println(
                new String(data, StandardCharsets.UTF_8)
        );

        // Scenario 2: Invalid token
        DataStream unauthorizedStream =
                new AuthenticationDecorator(
                        meter,
                        tokenValidator,
                        "WRONG_TOKEN"
                );

        System.out.println("\nUnauthorized Request:");

        try {

            unauthorizedStream.readData();

        } catch (SecurityException e) {

            System.out.println(e.getMessage());

        }



    }

}
