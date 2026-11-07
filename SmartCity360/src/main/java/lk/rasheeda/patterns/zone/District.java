package lk.rasheeda.patterns.zone;

import java.util.ArrayList;
import java.util.List;

public class District implements ZoneComponent{

    private final String name;

    private final List<Street> streets = new ArrayList<>();

    public District(String name) {
        this.name = name;
    }

    public void addStreet(Street street) {
        streets.add(street);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void shutdownPower() {

        for (Street street : streets) {
            street.shutdownPower();
        }

    }

    @Override
    public void restorePower() {

        for (Street street : streets) {
            street.restorePower();
        }

    }

    @Override
    public double reportUsage() {

        double total = 0;

        for (Street street : streets) {
            total += street.reportUsage();
        }

        return total;
    }

    public List<Street> getStreets() {
        return List.copyOf(streets);
    }
}
