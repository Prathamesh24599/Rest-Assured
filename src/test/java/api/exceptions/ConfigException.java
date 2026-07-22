package api.exceptions;

/**
 * Unchecked exception thrown when required framework configuration is
 * missing, malformed, or fails validation — typically raised by
 * {@code ConfigManager} or {@code RequiredConfigValidator} during
 * environment/property resolution at startup.
 */
public class ConfigException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ConfigException(String message) {
        super(message);
    }

    public ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}