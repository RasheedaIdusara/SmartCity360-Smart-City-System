package lk.rasheeda.patterns.zone;

public interface ZoneComponent {

    String getName();

    void shutdownPower();

    void restorePower();

    double reportUsage();

}
