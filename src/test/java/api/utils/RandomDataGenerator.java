package api.utils;

import com.github.javafaker.Faker;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.UUID;

public final class RandomDataGenerator {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private RandomDataGenerator() {
    }

    public static String firstName() {
        return FAKER.name().firstName();
    }

    public static String lastName() {
        return FAKER.name().lastName();
    }

    public static String fullName() {
        return FAKER.name().fullName();
    }

    public static String alphaNumeric(int length) {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder builder = new StringBuilder(length);

        for (int index = 0; index < length; index++) {
            builder.append(characters.charAt(SECURE_RANDOM.nextInt(characters.length())));
        }

        return builder.toString();
    }

    public static int positiveInt(int minInclusive, int maxInclusive) {
        if (minInclusive > maxInclusive) {
            throw new IllegalArgumentException("minInclusive cannot be greater than maxInclusive");
        }

        return SECURE_RANDOM.nextInt((maxInclusive - minInclusive) + 1) + minInclusive;
    }

    public static boolean randomBoolean() {
        return SECURE_RANDOM.nextBoolean();
    }

    public static String uuid() {
        return UUID.randomUUID().toString();
    }

    public static String specialCharacters() {
        return "O'Connor-测试-🚀-<script>alert('xss')</script>";
    }

    public static String sqlInjectionString() {
        return "' OR '1'='1";
    }

    public static String xssString() {
        return "<script>alert('xss')</script>";
    }

    public static String longString(int length) {
        return "A".repeat(Math.max(length, 0));
    }
}
