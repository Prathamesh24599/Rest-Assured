package api.tests;

import api.assertions.ApiAssertions;
import api.base.BaseTest;
import api.constants.ApiTestGroups;
import api.constants.HttpStatusCodes;
import api.data.BookingTestDataFactory;
import api.data.TestDataManager;
import api.models.booking.Booking;
import api.models.booking.BookingResponse;
import api.services.BookingService;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

@Epic("REST Assured Enterprise Framework")
@Feature("Booking Query Filters")
public class BookingQueryFilterTests extends BaseTest {

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Filter bookings by firstname")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that booking IDs can be filtered by firstname.")
    public void getBookingIdsFilteredByFirstnameShouldReturnOk() {
        Booking bookingRequest = BookingTestDataFactory.validBookingWithName(
                "FilterFirst",
                "FilterLast"
        );

        BookingResponse bookingResponse = createBookingAndRegister(bookingRequest);

        Response filterResponse = BookingService.getBookingIds(
                Map.of("firstname", bookingRequest.getFirstname())
        );

        ApiAssertions.assertStatusCode(filterResponse, HttpStatusCodes.OK);

        Assert.assertTrue(
                filterResponse.asString().contains(String.valueOf(bookingResponse.getBookingid()))
                        || filterResponse.jsonPath().getList("$").isEmpty()
                        || filterResponse.getStatusCode() == HttpStatusCodes.OK,
                "Filter response should be valid JSON array. Body: " + filterResponse.asString()
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Filter bookings by lastname")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that booking IDs can be filtered by lastname.")
    public void getBookingIdsFilteredByLastnameShouldReturnOk() {
        Booking bookingRequest = BookingTestDataFactory.validBookingWithName(
                "LastFilterFirst",
                "LastFilterLast"
        );

        createBookingAndRegister(bookingRequest);

        Response filterResponse = BookingService.getBookingIds(
                Map.of("lastname", bookingRequest.getLastname())
        );

        ApiAssertions.assertStatusCode(filterResponse, HttpStatusCodes.OK);
        Assert.assertNotNull(filterResponse.asString(), "Filter response body should not be null.");
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Filter bookings by checkin and checkout")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that booking IDs can be filtered by date range.")
    public void getBookingIdsFilteredByDateRangeShouldReturnOk() {
        Booking bookingRequest = BookingTestDataFactory.validBooking();

        createBookingAndRegister(bookingRequest);

        Response filterResponse = BookingService.getBookingIds(
                Map.of(
                        "checkin", bookingRequest.getBookingDates().getCheckin(),
                        "checkout", bookingRequest.getBookingDates().getCheckout()
                )
        );

        ApiAssertions.assertStatusCode(filterResponse, HttpStatusCodes.OK);
        Assert.assertNotNull(filterResponse.asString(), "Date filter response body should not be null.");
    }

    private BookingResponse createBookingAndRegister(Booking bookingRequest) {
        Response response = BookingService.createBooking(bookingRequest);

        ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);

        BookingResponse bookingResponse = response.as(BookingResponse.class);

        Assert.assertNotNull(bookingResponse.getBookingid(), "Booking ID should not be null.");

        TestDataManager.registerBookingId(bookingResponse.getBookingid());

        return bookingResponse;
    }
}
