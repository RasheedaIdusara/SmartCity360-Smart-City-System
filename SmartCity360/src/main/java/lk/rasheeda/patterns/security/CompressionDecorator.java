package lk.rasheeda.patterns.security;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

public class CompressionDecorator extends DataStreamDecorator{

    public CompressionDecorator(DataStream wrappedStream) {
        super(wrappedStream);
    }

    @Override
    public byte[] readData() {

        // Step 1: Get data from wrapped stream
        byte[] data = wrappedStream.readData();

        // Step 2: Create memory output stream
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (GZIPOutputStream gzip = new GZIPOutputStream(output)) {

            // Step 3: Compress the data
            gzip.write(data);

        } catch (IOException e) {
            throw new IllegalStateException("Compression failed", e);
        }

        // Step 4: Return compressed bytes
        return output.toByteArray();
    }

    @Override
    public String getDescription() {
        return wrappedStream.getDescription() + " + GZIP Compression";
    }
}
