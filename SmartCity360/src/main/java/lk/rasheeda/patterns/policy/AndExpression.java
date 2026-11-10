package lk.rasheeda.patterns.policy;

import lk.rasheeda.model.policy.PolicyContext;

import java.util.Objects;

public class AndExpression implements Expression {

    private final Expression e1;
    private final Expression e2;

    public AndExpression(
            Expression e1,
            Expression e2
    ) {
        this.e1 = Objects.requireNonNull(e1);
        this.e2 = Objects.requireNonNull(e2);
    }

    @Override
    public boolean interpret(PolicyContext context) {

        return e1.interpret(context)
                && e2.interpret(context);

    }
}
