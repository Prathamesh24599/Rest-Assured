package api.constants;

public final class ConfigKeys {

    public static final String ENV = "env";

    public static final String API_BASE_URI = "api.base.uri";
    public static final String API_AUTH_USERNAME = "api.auth.username";
    public static final String API_AUTH_PASSWORD = "api.auth.password";

    public static final String API_DEFAULT_CONTENT_TYPE = "api.default.content.type";
    public static final String API_DEFAULT_ACCEPT = "api.default.accept";

    public static final String API_CONNECTION_TIMEOUT_MS = "api.connection.timeout.ms";
    public static final String API_SOCKET_TIMEOUT_MS = "api.socket.timeout.ms";

    public static final String API_LOGGING_ENABLED = "api.logging.enabled";
    public static final String API_LOGGING_REQUEST_ENABLED = "api.logging.request.enabled";
    public static final String API_LOGGING_RESPONSE_ENABLED = "api.logging.response.enabled";
    public static final String API_LOGGING_PRETTY_PRINT = "api.logging.pretty.print";

    public static final String API_TIMING_ENABLED = "api.timing.enabled";
    public static final String API_TIMING_SLOW_THRESHOLD_MS = "api.timing.slow.threshold.ms";
    public static final String API_TIMING_FAIL_ON_SLOW_REQUEST = "api.timing.fail.on.slow.request";

    public static final String API_HEALTH_CHECK_ENABLED = "api.health.check.enabled";
    public static final String API_HEALTH_CHECK_PATH = "api.health.check.path";
    public static final String API_HEALTH_CHECK_EXPECTED_STATUS = "api.health.check.expected.status";

    public static final String RETRY_ENABLED = "retry.enabled";
    public static final String RETRY_MAX_COUNT = "retry.max.count";

    public static final String ALLURE_ATTACH_API_EXCHANGES_ENABLED =
            "allure.attach.api.exchanges.enabled";

    public static final String OPENAPI_VALIDATION_ENABLED = "openapi.validation.enabled";
    public static final String OPENAPI_SPEC_PATH = "openapi.spec.path";

    public static final String TEST_DATA_SEEDING_ENABLED = "test.data.seeding.enabled";
    public static final String TEST_DATA_SEED_BASE_URI = "test.data.seed.base.uri";
    public static final String TEST_DATA_SEED_API_KEY = "test.data.seed.api.key";

    public static final String API_READ_ONLY_MODE = "api.read.only.mode";

    private ConfigKeys() {
    }
}
