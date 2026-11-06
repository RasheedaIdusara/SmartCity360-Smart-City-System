package lk.rasheeda.patterns.zone;

public class Building implements ZoneComponent{

    private final String name;
    private final double energyUsage;
    private boolean powerOn = true;

    public Building(String name, double energyUsage) {
        this.name = name;
        this.energyUsage = energyUsage;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void shutdownPower() {
        powerOn = false;
        System.out.println(name + " power shutdown");
    }

    @Override
    public double reportUsage() {
        return energyUsage;
    }

    //return power state
    public boolean isPowerOn() {
        return powerOn;
    }
}
