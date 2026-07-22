package api.exceptions;

/**
 * General-purpose unchecked exception thrown by framework infrastructure
 * code (configuration loading, report generation, artifact writing, timing
 * collection) when a failure occurs outside normal test-assertion flow.
 *
 * <p>This is distinct from TestNG assertion failures — it signals that the
 * framework itself could not complete an operation it depends on, and is
 * treated as a genuine infrastructure/framework failure rather than a
 * product defect.</p>
 */
public class ApiFrameworkException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ApiFrameworkException(String message) {
        super(message);
    }

    public ApiFrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}