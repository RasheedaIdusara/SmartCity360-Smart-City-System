package lk.rasheeda.patterns.policy;

import lk.rasheeda.model.policy.PolicyContext;

public class ParkingHoursExpression implements Expression {

    private final int startHour;
    private final int endHour;

    public ParkingHoursExpression(
            int startHour,
            int endHour
    ) {

        if (startHour < 0 || startHour > 23
                || endHour < 1 || endHour > 24
                || startHour >= endHour) {

            throw new IllegalArgumentException(
                    "Invalid parking hours"
            );
        }

        this.startHour = startHour;
        this.endHour = endHour;
    }

    @Override
    public boolean interpret(PolicyContext context) {

        int currentHour = context.currentHour();

        return currentHour >= startHour
                && currentHour < endHour;

    }
}
