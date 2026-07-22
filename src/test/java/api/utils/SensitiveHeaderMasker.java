package api.utils;

import api.constants.ApiConstants;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public final class SensitiveHeaderMasker {

    private static final Set<String> SENSITIVE_HEADERS = new HashSet<>(
            Arrays.asList(
                    "authorization",
                    "proxy-authorization",
                    "cookie",
                    "set-cookie",
                    "x-api-key",
                    "x-auth-token",
                    "x-access-token",
                    "api-key"
            )
    );

    private SensitiveHeaderMasker() {
    }

    public static String maskHeaderValue(String headerName, String headerValue) {
        if (headerName == null) {
            return headerValue;
        }

        if (isSensitiveHeader(headerName)) {
            return ApiConstants.MASK;
        }

        return headerValue;
    }

    public static boolean isSensitiveHeader(String headerName) {
        if (headerName == null) {
            return false;
        }

        return SENSITIVE_HEADERS.contains(headerName.trim().toLowerCase());
    }
}
