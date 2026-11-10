
package lk.rasheeda.demo.policy;

import lk.rasheeda.model.policy.PolicyContext;
import lk.rasheeda.patterns.policy.Expression;
import lk.rasheeda.patterns.policy.PolicyParser;

public class DynamicPolicyDemo {

    public static void main(String[] args) {

        PolicyParser parser = new PolicyParser();

        // Rule 1: AND
        Expression rule1 = parser.parse(
                "NOISE <= 60 AND PARKING BETWEEN 8 AND 18"
        );

        // Rule 2: OR
        Expression rule2 = parser.parse(
                "NOISE <= 60 OR PARKING BETWEEN 8 AND 18"
        );

        // Rule 3: Parentheses
        Expression rule3 = parser.parse(
                "(NOISE <= 60 OR PARKING BETWEEN 8 AND 18)"
                        + " AND NOISE <= 70"
        );

        // Current city conditions
        PolicyContext context1 =
                new PolicyContext(55, 14);

        PolicyContext context2 =
                new PolicyContext(75, 14);

        PolicyContext context3 =
                new PolicyContext(55, 20);

        System.out.println("===== AND RULE =====");
        System.out.println(rule1.interpret(context1));
        System.out.println(rule1.interpret(context2));
        System.out.println(rule1.interpret(context3));

        System.out.println("\n===== OR RULE =====");
        System.out.println(rule2.interpret(context2));
        System.out.println(rule2.interpret(
                new PolicyContext(75, 20)
        ));

        System.out.println("\n===== GROUPED RULE =====");
        System.out.println(rule3.interpret(context1));
        System.out.println(rule3.interpret(context2));
    }
}
