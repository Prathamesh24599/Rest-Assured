package api.utils;

import api.constants.ApiConstants;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public final class SensitiveUriMasker {

    private static final Set<String> SENSITIVE_QUERY_PARAMS = new HashSet<>(
            Arrays.asList(
                    "token",
                    "access_token",
                    "refresh_token",
                    "api_key",
                    "apikey",
                    "key",
                    "password",
                    "passwd",
                    "pwd",
                    "secret",
                    "client_secret",
                    "auth",
                    "authorization"
            )
    );

    private SensitiveUriMasker() {
    }

    public static String mask(String uri) {
        if (uri == null || uri.trim().isEmpty()) {
            return uri;
        }

        int queryStartIndex = uri.indexOf("?");

        if (queryStartIndex < 0 || queryStartIndex == uri.length() - 1) {
            return uri;
        }

        String baseUri = uri.substring(0, queryStartIndex);
        String queryString = uri.substring(queryStartIndex + 1);

        String[] queryParts = queryString.split("&", -1);
        StringBuilder maskedQuery = new StringBuilder();

        for (int index = 0; index < queryParts.length; index++) {
            if (index > 0) {
                maskedQuery.append("&");
            }

            maskedQuery.append(maskQueryPart(queryParts[index]));
        }

        return baseUri + "?" + maskedQuery;
    }

    private static String maskQueryPart(String queryPart) {
        if (queryPart == null || queryPart.isEmpty()) {
            return queryPart;
        }

        int equalsIndex = queryPart.indexOf("=");

        if (equalsIndex < 0) {
            if (isSensitiveParamName(queryPart)) {
                return queryPart + "=" + ApiConstants.MASK;
            }

            return queryPart;
        }

        String paramName = queryPart.substring(0, equalsIndex);
        String paramValue = queryPart.substring(equalsIndex + 1);

        if (isSensitiveParamName(paramName)) {
            return paramName + "=" + ApiConstants.MASK;
        }

        return paramName + "=" + paramValue;
    }

    private static boolean isSensitiveParamName(String paramName) {
        if (paramName == null) {
            return false;
        }

        return SENSITIVE_QUERY_PARAMS.contains(paramName.trim().toLowerCase());
    }
}
