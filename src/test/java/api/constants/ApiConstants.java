package api.constants;

/**
 * Centralized, framework-wide constant values that are not naturally owned by
 * any of the other {@code api.constants} classes ({@link Endpoints},
 * {@link Routes}, {@link ConfigKeys}, {@link HeaderNames},
 * {@link HttpStatusCodes}, {@link ErrorMessages}, {@link ApiTestGroups}).
 *
 * <p>This class exists purely to eliminate hardcoded literals across the
 * framework's base, client, filter, utility, reporting, timing, capture,
 * config, retry, and context layers. It holds true compile-time constants
 * only — values that do not vary by environment. Environment-specific values
 * (base URLs, credentials, feature flags) must continue to be resolved
 * through {@code ConfigManager} / {@code EnvironmentManager}, never
 * hardcoded here.</p>
 *
 * <p>Thread safety: this class is stateless and holds only {@code static
 * final} primitive and immutable {@link String} values, so it is inherently
 * thread-safe and requires no synchronization.</p>
 *
 * <p>This class is not meant to be instantiated. All members are static.</p>
 */
public final class ApiConstants {

    private ApiConstants() {
        throw new AssertionError("ApiConstants is a utility class and must not be instantiated.");
    }

    // =====================================================================
    // FRAMEWORK IDENTITY / DEFAULT ENVIRONMENT
    // =====================================================================

    /** Human-readable framework name used in Allure environment info and Extent report titles. */
    public static final String FRAMEWORK_NAME = "rest-assured-enterprise-framework";

    /** Environment used when no {@code -Denv} / config override is supplied at runtime. */
    public static final String DEFAULT_ENVIRONMENT = "qa";

    // =====================================================================
    // OUTPUT / ARTIFACT DIRECTORIES
    // =====================================================================

    /** Directory Allure raw results (categories.json, environment.properties, result JSON) are written to. */
    public static final String ALLURE_RESULTS_DIRECTORY = "target/allure-results";

    /** Directory failed-test API exchange artifacts (request/response Markdown) are written to. */
    public static final String API_FAILURE_DIRECTORY = "target/api-failures";

    /** Directory per-run API timing reports (CSV/JSON aggregates) are written to. */
    public static final String API_TIMING_DIRECTORY = "target/api-timing";

    /** Directory the local human-readable Extent HTML report is written to. */
    public static final String EXTENT_REPORT_DIRECTORY = "target/extent-reports";

    // =====================================================================
    // HTTP CLIENT / CONNECTION TIMEOUT DEFAULTS (milliseconds)
    // =====================================================================

    /** Default connection timeout applied when no environment override is configured. */
    public static final int DEFAULT_CONNECTION_TIMEOUT_MS = 10_000;

    /** Default socket (read) timeout applied when no environment override is configured. */
    public static final int DEFAULT_SOCKET_TIMEOUT_MS = 15_000;

    /** Maximum time to wait for a connection to become available from the connection pool. */
    public static final int DEFAULT_CONNECTION_MANAGER_TIMEOUT_MS = 10_000;

    /** Maximum time allowed for the full pre-suite API health check to complete. */
    public static final int HEALTH_CHECK_TIMEOUT_MS = 20_000;

    // =====================================================================
    // CONTENT TYPE / CHARSET
    // =====================================================================

    /** Standard JSON content type used for all Restful Booker request bodies. */
    public static final String CONTENT_TYPE_JSON = "application/json";

    /** Charset applied to all outgoing requests and response parsing. */
    public static final String DEFAULT_CHARSET = "UTF-8";

    // =====================================================================
    // DATE / TIME FORMATS
    // =====================================================================

    /** Format used for booking check-in/check-out dates sent to the Restful Booker API. */
    public static final String BOOKING_DATE_FORMAT = "yyyy-MM-dd";

    /** Format used for human-readable timestamps in logs, Extent, and Allure attachments. */
    public static final String LOG_TIMESTAMP_FORMAT = "yyyy-MM-dd HH:mm:ss.SSS";

    /** Format used for file-safe timestamps (e.g. timing report file names, failure artifacts). */
    public static final String FILE_TIMESTAMP_FORMAT = "yyyyMMdd_HHmmss";

    // =====================================================================
    // SECRET / PII MASKING
    // =====================================================================

    /**
     * Single generic placeholder substituted by {@code SensitiveHeaderMasker},
     * {@code SensitiveBodyMasker}, and {@code SensitiveUriMasker} for any
     * value identified as sensitive (tokens, passwords, cookies, auth
     * headers).
     */
    public static final String MASK = "***MASKED***";

    /** Minimum length a value must have before masking logic is applied (avoids masking trivial values). */
    public static final int MIN_MASKABLE_VALUE_LENGTH = 3;

    // =====================================================================
    // CORRELATION ID
    // =====================================================================

    /** Prefix applied to every generated correlation ID for easy log/report identification. */
    public static final String CORRELATION_ID_PREFIX = "RAEF-";

    /** Total length of the random suffix appended to the correlation ID prefix. */
    public static final int CORRELATION_ID_RANDOM_SUFFIX_LENGTH = 12;

    // =====================================================================
    // RETRY / THREAD POOL DEFAULTS
    // =====================================================================

    /** Maximum number of retry attempts for infra-classified transient failures. */
    public static final int DEFAULT_RETRY_MAX_COUNT = 2;

    /** Base delay between infra-only retries, used as the seed for exponential backoff. */
    public static final long RETRY_BASE_DELAY_MS = 1_000L;

    /** Default TestNG parallel thread-pool size when not overridden by suite XML. */
    public static final int DEFAULT_PARALLEL_THREAD_COUNT = 5;

    // =====================================================================
    // API TIMING THRESHOLDS
    // =====================================================================

    /**
     * Default response-time threshold (ms) above which an API call is
     * flagged as slow. Declared as {@code int} (not {@code long}) because it
     * is passed directly into {@code ConfigManager.getInt(String, int)} by
     * {@code ApiTimingConfig.getSlowRequestThresholdMs()}.
     */
    public static final int DEFAULT_SLOW_API_THRESHOLD_MS = 2_000;

    // =====================================================================
    // TEST DATA GENERATION BOUNDS
    // =====================================================================

    /** Minimum synthetic booking price (in whole currency units) generated by test data factories. */
    public static final int MIN_BOOKING_PRICE = 50;

    /** Maximum synthetic booking price (in whole currency units) generated by test data factories. */
    public static final int MAX_BOOKING_PRICE = 5_000;

    /** Maximum character length allowed for synthetic first/last names in generated payloads. */
    public static final int MAX_NAME_LENGTH = 50;

    /** Number of days from "today" used as the default booking check-in offset in synthetic data. */
    public static final int DEFAULT_CHECKIN_OFFSET_DAYS = 1;

    /** Number of days from check-in used as the default booking check-out offset in synthetic data. */
    public static final int DEFAULT_CHECKOUT_OFFSET_DAYS = 5;

    // =====================================================================
    // MISCELLANEOUS
    // =====================================================================

    /** Default number of booking IDs to seed via {@code TestDataSeedManager} for lifecycle/E2E suites. */
    public static final int DEFAULT_SEED_BOOKING_COUNT = 3;

    /** Value used to indicate "not applicable" / unset numeric identifiers in logs and reports. */
    public static final int UNSET_ID = -1;

    /**
     * Sentinel test-method name used by {@code TestExecutionContext} as the
     * {@code ThreadLocal} default before a TestNG listener has populated the
     * real test method name for the current thread.
     */
    public static final String UNKNOWN_TEST = "UNKNOWN_TEST";
    
 // =====================================================================
    // HTTP CLIENT IDENTITY
    // =====================================================================

    /**
     * User-Agent header sent with every outgoing request. Restful Booker's
     * hosting layer (Heroku) applies basic bot-detection fingerprinting and
     * returns HTTP 418 for requests carrying a bare/default HTTP client
     * User-Agent, so a realistic browser-style value is used instead.
     */
    public static final String DEFAULT_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36";
}