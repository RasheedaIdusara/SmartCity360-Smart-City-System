
package lk.rasheeda.patterns.policy;

import java.util.Locale;

public class PolicyParser {

    public Expression parse(String rule) {

        if (rule == null || rule.isBlank()) {
            throw new IllegalArgumentException(
                    "Policy rule cannot be empty"
            );
        }

        // Normalize the input
        String normalized = rule
                .toUpperCase(Locale.ROOT)
                .replace("(", " ( ")
                .replace(")", " ) ")
                .trim();

        String[] tokens = normalized.split("\\s+");

        Parser parser = new Parser(tokens);

        Expression expression = parser.parseOr();

        if (parser.hasNext()) {
            throw new IllegalArgumentException(
                    "Unexpected token: " + parser.peek()
            );
        }

        return expression;
    }

    private static class Parser {

        private final String[] tokens;
        private int position = 0;

        public Parser(String[] tokens) {
            this.tokens = tokens;
        }

        private boolean hasNext() {
            return position < tokens.length;
        }

        private String peek() {
            return hasNext() ? tokens[position] : "END";
        }

        private String next() {

            if (!hasNext()) {
                throw new IllegalArgumentException(
                        "Unexpected end of policy rule"
                );
            }

            return tokens[position++];
        }

        private boolean match(String expected) {

            if (hasNext()
                    && tokens[position].equals(expected)) {

                position++;
                return true;
            }

            return false;
        }

        private void expect(String expected) {

            if (!match(expected)) {
                throw new IllegalArgumentException(
                        "Expected '" + expected
                                + "' but found '" + peek() + "'"
                );
            }
        }

        // OR has lower precedence than AND
        private Expression parseOr() {

            Expression left = parseAnd();

            while (match("OR")) {

                Expression right = parseAnd();

                left = new OrExpression(left, right);
            }

            return left;
        }

        // AND expressions
        private Expression parseAnd() {

            Expression left = parsePrimary();

            while (match("AND")) {

                Expression right = parsePrimary();

                left = new AndExpression(left, right);
            }

            return left;
        }

        // Terminal expressions and parentheses
        private Expression parsePrimary() {

            if (match("(")) {

                Expression expression = parseOr();

                expect(")");

                return expression;
            }

            if (match("NOISE")) {

                expect("<=");

                int maxNoise = readNumber();

                return new NoiseLimitExpression(maxNoise);
            }

            if (match("PARKING")) {

                expect("BETWEEN");

                int startHour = readNumber();

                expect("AND");

                int endHour = readNumber();

                return new ParkingHoursExpression(
                        startHour,
                        endHour
                );
            }

            throw new IllegalArgumentException(
                    "Unknown or invalid expression: " + peek()
            );
        }

        private int readNumber() {

            String token = next();

            try {
                return Integer.parseInt(token);

            } catch (NumberFormatException e) {

                throw new IllegalArgumentException(
                        "Expected an integer but found: " + token,
                        e
                );
            }
        }
    }
}
