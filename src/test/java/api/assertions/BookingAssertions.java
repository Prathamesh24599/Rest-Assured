package api.assertions;

import api.models.booking.Booking;
import api.models.booking.BookingResponse;
import api.utils.DateUtility;
import org.testng.Assert;

public final class BookingAssertions {

    private BookingAssertions() {
    }

    public static void assertBookingResponseMatchesRequest(Booking actual,
                                                           Booking expected) {
        Assert.assertNotNull(actual, "Actual booking response must not be null.");
        Assert.assertNotNull(expected, "Expected booking request must not be null.");

        Assert.assertEquals(actual.getFirstname(), expected.getFirstname(), "Firstname mismatch.");
        Assert.assertEquals(actual.getLastname(), expected.getLastname(), "Lastname mismatch.");
        Assert.assertEquals(actual.getTotalprice(), expected.getTotalprice(), "Total price mismatch.");
        Assert.assertEquals(actual.getDepositpaid(), expected.getDepositpaid(), "Deposit paid mismatch.");

        Assert.assertNotNull(actual.getBookingDates(), "Actual booking dates must not be null.");
        Assert.assertNotNull(expected.getBookingDates(), "Expected booking dates must not be null.");

        Assert.assertEquals(
                actual.getBookingDates().getCheckin(),
                expected.getBookingDates().getCheckin(),
                "Checkin date mismatch."
        );

        Assert.assertEquals(
                actual.getBookingDates().getCheckout(),
                expected.getBookingDates().getCheckout(),
                "Checkout date mismatch."
        );

        Assert.assertEquals(
                actual.getAdditionalneeds(),
                expected.getAdditionalneeds(),
                "Additional needs mismatch."
        );
    }

    public static void assertCreateBookingResponseValid(BookingResponse response) {
        Assert.assertNotNull(response, "Booking creation response must not be null.");
        Assert.assertNotNull(response.getBookingid(), "Booking ID must not be null.");
        Assert.assertTrue(response.getBookingid() > 0, "Booking ID must be positive.");
        Assert.assertNotNull(response.getBooking(), "Booking object must not be null.");
    }

    public static void assertBookingDatesAreValid(Booking booking) {
        Assert.assertNotNull(booking, "Booking must not be null.");
        Assert.assertNotNull(booking.getBookingDates(), "Booking dates must not be null.");

        String checkin = booking.getBookingDates().getCheckin();
        String checkout = booking.getBookingDates().getCheckout();

        Assert.assertTrue(
                DateUtility.isBeforeOrEqual(checkin, checkout),
                "Checkin date must be before or equal to checkout date."
        );
    }

    public static void assertPartialFirstnameUpdated(Booking booking,
                                                    String expectedFirstname) {
        Assert.assertNotNull(booking, "Booking must not be null.");
        Assert.assertEquals(
                booking.getFirstname(),
                expectedFirstname,
                "Firstname was not updated as expected."
        );
    }

    public static void assertBookingHasRequiredFields(Booking booking) {
        Assert.assertNotNull(booking, "Booking must not be null.");
        Assert.assertNotNull(booking.getFirstname(), "Firstname must not be null.");
        Assert.assertNotNull(booking.getLastname(), "Lastname must not be null.");
        Assert.assertNotNull(booking.getTotalprice(), "Total price must not be null.");
        Assert.assertNotNull(booking.getDepositpaid(), "Deposit paid must not be null.");
        Assert.assertNotNull(booking.getBookingDates(), "Booking dates must not be null.");
        Assert.assertNotNull(booking.getBookingDates().getCheckin(), "Checkin must not be null.");
        Assert.assertNotNull(booking.getBookingDates().getCheckout(), "Checkout must not be null.");
    }
}
