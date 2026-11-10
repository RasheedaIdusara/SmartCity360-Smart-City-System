package lk.rasheeda.demo.policy;

import lk.rasheeda.model.policy.PolicyContext;
import lk.rasheeda.patterns.policy.AndExpression;
import lk.rasheeda.patterns.policy.Expression;
import lk.rasheeda.patterns.policy.NoiseLimitExpression;
import lk.rasheeda.patterns.policy.ParkingHoursExpression;

public class PolicyDemo {

    public static void main(String[] args) {

        // Terminal Expressions
        Expression noiseRule =
                new NoiseLimitExpression(60);

        Expression parkingRule =
                new ParkingHoursExpression(8, 18);

        // Non-Terminal Expression
        Expression cityPolicy =
                new AndExpression(
                        noiseRule,
                        parkingRule
                );

        // Test 1: Both rules are true
        PolicyContext context1 =
                new PolicyContext(55, 14);

        // Test 2: Noise level exceeds limit
        PolicyContext context2 =
                new PolicyContext(75, 14);

        // Test 3: Outside parking hours
        PolicyContext context3 =
                new PolicyContext(55, 20);

        System.out.println(
                "Test 1: " + cityPolicy.interpret(context1)
        );

        System.out.println(
                "Test 2: " + cityPolicy.interpret(context2)
        );

        System.out.println(
                "Test 3: " + cityPolicy.interpret(context3)
        );

    }

}
