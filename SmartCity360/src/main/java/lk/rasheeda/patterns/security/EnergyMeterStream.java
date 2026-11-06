package lk.rasheeda.patterns.security;

import java.nio.charset.StandardCharsets;

public class EnergyMeterStream implements DataStream{

    private final String meterId;

    private final Double energyUsage;

    public EnergyMeterStream(String meterId, Double energyUsage) {
        this.meterId = meterId;
        this.energyUsage = energyUsage;
    }


    @Override
    public byte[] readData() {

        String data = "MeterId: " + meterId
                + " , EnergyUsage: " + energyUsage + "kWh";

        return data.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String getDescription() {
        return "Energy Meter Data Stream";
    }

}
