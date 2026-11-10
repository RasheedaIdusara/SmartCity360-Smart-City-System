package lk.rasheeda.demo.security;

import lk.rasheeda.patterns.security.CompressionDecorator;
import lk.rasheeda.patterns.security.DataStream;
import lk.rasheeda.patterns.security.EnergyMeterStream;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;

public class CompressionDemo {

    public static void main(String[] args) {

        DataStream meter = new EnergyMeterStream("EM001",125.5);

        DataStream compressedMeter = new CompressionDecorator(meter);

        byte[] orginalmeterdata = meter.readData();
        byte[] compressedmeterdata = compressedMeter.readData();

        System.out.println("Original Data: " + orginalmeterdata.length);
        System.out.println("Compressed Data: " + compressedmeterdata.length);

        System.out.println("Description:");
        System.out.println(compressedMeter.getDescription());

        byte[] restoredData = new byte[0];

        try (GZIPInputStream gzip =
                     new GZIPInputStream(
                             new ByteArrayInputStream(compressedmeterdata))){
            restoredData = gzip.readAllBytes();

        }catch (IOException e){
            System.out.println("Error reading compressed meter data");
        }

        System.out.println("Restored Data:");
        System.out.println(new String(restoredData, StandardCharsets.UTF_8));

        System.out.println("Data Matches: "
                + Arrays.equals(orginalmeterdata, restoredData));
    


    }

}
