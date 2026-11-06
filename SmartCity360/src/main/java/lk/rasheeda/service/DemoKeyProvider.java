
package lk.rasheeda.service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.GeneralSecurityException;
import java.util.Base64;

public final class DemoKeyProvider {

    private static final Path KEY_FILE =
            Path.of("data", "demo-aes.key");

    private DemoKeyProvider() {
    }

    public static SecretKey loadOrCreate()
            throws Exception {

        Files.createDirectories(KEY_FILE.getParent());

        // Reuse existing key
        if (Files.exists(KEY_FILE)) {

            String encoded = Files.readString(
                    KEY_FILE,
                    StandardCharsets.UTF_8
            ).trim();

            byte[] bytes = Base64.getDecoder()
                    .decode(encoded);

            if (bytes.length != 16) {
                throw new GeneralSecurityException(
                        "Invalid demo AES key"
                );
            }

            return new SecretKeySpec(bytes, "AES");
        }

        // Generate key on first launch
        KeyGenerator generator =
                KeyGenerator.getInstance("AES");

        generator.init(128);

        SecretKey key = generator.generateKey();

        String encoded = Base64.getEncoder()
                .encodeToString(key.getEncoded());

        Files.writeString(
                KEY_FILE,
                encoded,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW
        );

        return key;
    }
}
