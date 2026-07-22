package api.config;

import api.constants.ConfigKeys;

public final class OpenApiValidationConfig {

    private static final String DEFAULT_SPEC_PATH =
            "src/test/resources/openapi/restful-booker-openapi.yaml";

    private OpenApiValidationConfig() {
    }

    public static boolean isEnabled() {
        return ConfigManager.getInstance()
                .getBoolean(ConfigKeys.OPENAPI_VALIDATION_ENABLED, false);
    }

    public static String getSpecPath() {
        return ConfigManager.getInstance()
                .getProperty(ConfigKeys.OPENAPI_SPEC_PATH, DEFAULT_SPEC_PATH);
    }
}
