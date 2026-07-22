package api.listeners;

import api.data.TestDataManager;
import api.services.BookingService;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteListener;

public class TestDataCleanupListener implements ISuiteListener {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(TestDataCleanupListener.class);

    @Override
    public void onStart(ISuite suite) {
        TestDataManager.clear();
    }

    @Override
    public void onFinish(ISuite suite) {
        for (Integer bookingId : TestDataManager.getBookingIds()) {
            cleanupBooking(bookingId);
        }

        TestDataManager.clear();
    }

    private void cleanupBooking(Integer bookingId) {
        if (bookingId == null || bookingId <= 0) {
            return;
        }

        try {
            Response response = BookingService.deleteBooking(bookingId);
            int statusCode = response.getStatusCode();

            if (statusCode == 200 || statusCode == 201 || statusCode == 404) {
                LOGGER.info("Cleaned up booking id: {}. status={}", bookingId, statusCode);
                return;
            }

            LOGGER.warn(
                    "Unexpected cleanup status for booking id: {}. status={}, body={}",
                    bookingId,
                    statusCode,
                    response.asString()
            );

        } catch (Exception exception) {
            LOGGER.warn(
                    "Failed to cleanup booking id: {}",
                    bookingId,
                    exception
            );
        }
    }
}
