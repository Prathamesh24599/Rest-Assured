package api.config;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum Environment {

    LOCAL("local"),
    QA("qa"),
    STAGE("stage"),
    MOCK("mock");

    private final String value;

    Environment(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Optional<Environment> fromValue(String value) {
        if (value == null) {
            return Optional.empty();
        }

        String normalizedValue = value.trim().toLowerCase(Locale.ROOT);

        return Arrays.stream(values())
                .filter(environment -> environment.value.equals(normalizedValue))
                .findFirst();
    }

    public static boolean isValid(String value) {
        return fromValue(value).isPresent();
    }

    public static String allowedValues() {
        return Arrays.toString(
                Arrays.stream(values())
                        .map(Environment::getValue)
                        .toArray(String[]::new)
        );
    }
}
