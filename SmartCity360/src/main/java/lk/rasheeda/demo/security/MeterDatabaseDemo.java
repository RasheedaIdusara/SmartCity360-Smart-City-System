
package lk.rasheeda.demo.security;

import lk.rasheeda.database.MeterReadingDAO;
import lk.rasheeda.patterns.security.*;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.util.Arrays;

public class MeterDatabaseDemo {

    public static void main(String[] args) throws Exception {

        // Step 1: Generate AES key
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        generator.init(128);

        SecretKey key = generator.generateKey();

        // Step 2: Create original meter
        DataStream meter =
                new EnergyMeterStream("EM001", 125.5);

        // Step 3: Prepare authentication
        TokenValidator validator =
                new DemoTokenValidator("DEMO123");

        // Step 4: Apply security layers
        DataStream secured =
                new AuthenticationDecorator(
                        new EncryptionDecorator(
                                new CompressionDecorator(meter),
                                key
                        ),
                        validator,
                        "DEMO123"
                );

        // Step 5: Read protected bytes
        byte[] protectedData = secured.readData();

        // Step 6: Save to database
        MeterReadingDAO dao = new MeterReadingDAO();

        int rows = dao.saveReading("EM001", protectedData);

        System.out.println("Saved Rows: " + rows);

        // Step 7: Retrieve from database
        byte[] storedData =
                dao.findLatestProtectedData("EM001");

        // Step 8: Compare binary data
        System.out.println("Database Data Matches: "
                + Arrays.equals(protectedData, storedData));
    }
}
