package lk.rasheeda.patterns.zone;

import java.util.ArrayList;
import java.util.List;

public class Street implements ZoneComponent{


    private final String name;

    private final List<Building> buildings = new ArrayList<>();

    public Street(String name) {
        this.name = name;
    }

    public void addBuilding(Building building) {
        buildings.add(building);
    }


    @Override
    public String getName() {
        return name;
    }

    @Override
    public void shutdownPower() {

        for (Building building : buildings) {
            building.shutdownPower();
        }

    }

    @Override
    public void restorePower() {

        for (Building building : buildings) {
            building.restorePower();
        }

    }

    @Override
    public double reportUsage() {

        double total = 0;

        for (Building building : buildings) {
            total += building.reportUsage();
        }

        return total;
    }

    public List<Building> getBuildings() {
        return List.copyOf(buildings);
    }
}
