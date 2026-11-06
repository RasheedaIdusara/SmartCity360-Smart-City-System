package lk.rasheeda.patterns.security;

import java.util.Objects;

public class DemoTokenValidator implements TokenValidator {

    private final String validToken;

    public DemoTokenValidator(String validToken) {
        this.validToken = Objects.requireNonNull(validToken);
    }

    @Override
    public boolean isValid(String token) {

        return validToken.equals(token);

    }

}
