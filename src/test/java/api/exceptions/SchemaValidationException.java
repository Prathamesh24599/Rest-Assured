package api.exceptions;

/**
 * Unchecked exception thrown by {@code SchemaValidator} when an API
 * response body fails JSON Schema validation against its expected
 * contract, indicating a schema/contract mismatch between the consumer's
 * expectations and the actual API response.
 */
public class SchemaValidationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public SchemaValidationException(String message) {
        super(message);
    }

    public SchemaValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}