package lk.rasheeda.patterns.security;

public class AuthenticationDecorator extends DataStreamDecorator{

    private final TokenValidator tokenValidator;
    private final String token;

    public AuthenticationDecorator(DataStream wrappedStream,TokenValidator tokenValidator, String token) {

        super(wrappedStream);

        this.tokenValidator = tokenValidator;
        this.token = token;
    }

    @Override
    public byte[] readData() {

        if (!tokenValidator.isValid(token)) {

            throw new SecurityException("Invalid token");

        }

        return wrappedStream.readData();
    }

    @Override
    public String getDescription() {

        return wrappedStream.getDescription() + " + Authentication";

    }
}
