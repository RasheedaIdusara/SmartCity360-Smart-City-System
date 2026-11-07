package lk.rasheeda.patterns.zone;

import java.util.ArrayList;
import java.util.List;

public class City implements ZoneComponent{

    private final String name;

    private final List<District> districts = new ArrayList<>();

    public City(String name) {
        this.name = name;
    }

    public void addDistrict(District district) {
        districts.add(district);
    }


    @Override
    public String getName() {
        return name;
    }

    @Override
    public void shutdownPower() {

        for (District district : districts) {
            district.shutdownPower();
        }

    }

    @Override
    public void restorePower() {
        for (District district : districts) {
            district.restorePower();
        }
    }

    @Override
    public double reportUsage() {

        double total = 0;

        for (District district : districts) {
            total += district.reportUsage();
        }

        return total;
    }

    public List<District> getDistricts() {
        return List.copyOf(districts);
    }
}
