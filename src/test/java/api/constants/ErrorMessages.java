package api.constants;

public final class ErrorMessages {

    public static final String CONFIG_VALUE_MISSING =
            "Required configuration value is missing";

    public static final String INVALID_ENVIRONMENT =
            "Invalid environment value";

    public static final String INVALID_BASE_URI =
            "Invalid API base URI. URI must include scheme and host.";

    public static final String TOKEN_NOT_CREATED =
            "Authentication token was not created";

    public static final String BOOKING_ID_NOT_CREATED =
            "Booking ID was not created";

    public static final String RESPONSE_BODY_EMPTY =
            "Response body was empty";

    public static final String SCHEMA_VALIDATION_FAILED =
            "JSON schema validation failed";

    public static final String API_HEALTH_CHECK_FAILED =
            "API health check failed";

    public static final String TEST_DATA_CLEANUP_FAILED =
            "Test data cleanup failed";

    private ErrorMessages() {
    }
}
