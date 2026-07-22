package api.exceptions;

/**
 * Unchecked exception thrown when test data creation, seeding, or cleanup
 * fails — typically raised by {@code TestDataSeedManager},
 * {@code AuthTestDataFactory}, or {@code BookingTestDataFactory} when the
 * underlying seed API call or data generation step cannot complete
 * successfully.
 */
public class TestDataException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public TestDataException(String message) {
        super(message);
    }

    public TestDataException(String message, Throwable cause) {
        super(message, cause);
    }
}