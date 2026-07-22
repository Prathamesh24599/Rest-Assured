package api.utils;

import api.constants.ApiConstants;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

public final class SensitiveBodyMasker {

    private static final Set<String> SENSITIVE_FIELDS = new HashSet<>(
            Arrays.asList(
                    "password",
                    "passwd",
                    "pwd",
                    "token",
                    "access_token",
                    "refresh_token",
                    "api_key",
                    "apikey",
                    "secret",
                    "client_secret",
                    "authorization"
            )
    );

    private SensitiveBodyMasker() {
    }

    public static String mask(String body) {
        if (body == null || body.trim().isEmpty()) {
            return body;
        }

        String maskedBody = body;

        for (String field : SENSITIVE_FIELDS) {
            maskedBody = maskJsonStringField(maskedBody, field);
            maskedBody = maskJsonPrimitiveField(maskedBody, field);
        }

        return maskedBody;
    }

    private static String maskJsonStringField(String body, String fieldName) {
        Pattern pattern = Pattern.compile(
                "(?i)(\"" + Pattern.quote(fieldName) + "\"\\s*:\\s*\")([^\"]*)(\")"
        );

        return pattern.matcher(body).replaceAll("$1" + ApiConstants.MASK + "$3");
    }

    private static String maskJsonPrimitiveField(String body, String fieldName) {
        Pattern pattern = Pattern.compile(
                "(?i)(\"" + Pattern.quote(fieldName) + "\"\\s*:\\s*)(true|false|null|\\d+)"
        );

        return pattern.matcher(body).replaceAll("$1\"" + ApiConstants.MASK + "\"");
    }
}
