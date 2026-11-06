package lk.rasheeda.patterns.security;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;

public class EncryptionDecorator extends DataStreamDecorator {

    private final SecretKey SecretKey;

    private final SecureRandom random = new SecureRandom();


    public EncryptionDecorator(DataStream wrappedStream, SecretKey SecretKey) {
        super(wrappedStream);
        this.SecretKey = SecretKey;
    }

    @Override
    public byte[] readData() {

        byte[] data = wrappedStream.readData();

        byte[] iv = new byte[12];
        random.nextBytes(iv);

        try {

            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

            GCMParameterSpec spec = new GCMParameterSpec(128,iv);

            cipher.init(Cipher.ENCRYPT_MODE,SecretKey,spec);

            byte[] encryptedData = cipher.doFinal(data);

            return ByteBuffer
                    .allocate(iv.length + encryptedData.length)
                    .put(iv)
                    .put(encryptedData)
                    .array();

        }catch(GeneralSecurityException e) {

            throw new IllegalStateException("Encryption failed", e);

        }
    }

    @Override
    public String getDescription() {
        return wrappedStream.getDescription() + " + AES-GCM Encryption";
    }


}
