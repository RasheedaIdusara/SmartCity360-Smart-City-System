package lk.rasheeda.patterns.policy;

import lk.rasheeda.model.policy.PolicyContext;

public interface Expression {

    boolean interpret(PolicyContext context);


}
