
package lk.rasheeda.patterns.policy;

import lk.rasheeda.model.policy.PolicyContext;

public class NoiseLimitExpression implements Expression {

    private final int maxNoiseLevel;

    public NoiseLimitExpression(int maxNoiseLevel) {

        if (maxNoiseLevel < 0) {
            throw new IllegalArgumentException(
                    "Maximum noise level cannot be negative"
            );
        }

        this.maxNoiseLevel = maxNoiseLevel;
    }

    @Override
    public boolean interpret(PolicyContext context) {

        return context.noiseLevel() <= maxNoiseLevel;
    }
}
