package lk.rasheeda.patterns.zone;

public class Building implements ZoneComponent{

    private final int id;
    private final String name;
    private final double energyUsage;
    private boolean powerOn = true;


    public Building(String name, double energyUsage) {
        this(-1,name, energyUsage, true);
    }

    public Building(int id, String name, double energyUsage, boolean powerOn) {
        this.id = id;
        this.name = name;
        this.energyUsage = energyUsage;
        this.powerOn = powerOn;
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
    public void restorePower() {
        powerOn = true;
        System.out.println(name + " power restored");
    }

    @Override
    public double reportUsage() {
        return energyUsage;
    }

    //return power state
    public boolean isPowerOn() {
        return powerOn;
    }

    public int getId() {
        return id;
    }
}
