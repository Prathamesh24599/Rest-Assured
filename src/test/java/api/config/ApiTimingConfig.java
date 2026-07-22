package api.config;

import api.constants.ApiConstants;
import api.constants.ConfigKeys;

public final class ApiTimingConfig {

    private ApiTimingConfig() {
    }

    public static boolean isTimingEnabled() {
        return ConfigManager.getInstance()
                .getBoolean(ConfigKeys.API_TIMING_ENABLED, true);
    }

    public static int getSlowRequestThresholdMs() {
        return ConfigManager.getInstance()
                .getInt(
                        ConfigKeys.API_TIMING_SLOW_THRESHOLD_MS,
                        ApiConstants.DEFAULT_SLOW_API_THRESHOLD_MS
                );
    }

    public static boolean shouldFailOnSlowRequest() {
        return ConfigManager.getInstance()
                .getBoolean(ConfigKeys.API_TIMING_FAIL_ON_SLOW_REQUEST, false);
    }
}
