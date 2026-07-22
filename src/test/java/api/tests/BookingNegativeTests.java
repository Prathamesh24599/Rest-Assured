package api.tests;

import api.assertions.ApiAssertions;
import api.base.BaseTest;
import api.constants.ApiTestGroups;
import api.constants.HttpStatusCodes;
import api.data.BookingTestDataFactory;
import api.data.TestDataManager;
import api.models.booking.Booking;
import api.models.booking.BookingResponse;
import api.models.booking.PartialBookingUpdateRequest;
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

import java.util.Set;

@Epic("REST Assured Enterprise Framework")
@Feature("Booking Negative API Tests")
public class BookingNegativeTests extends BaseTest {

    private static final Set<Integer> ACCEPTABLE_INVALID_PAYLOAD_STATUSES =
            Set.of(400, 405, 418, 500);

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.NEGATIVE,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Get non-existing booking")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that requesting a very large non-existing booking ID returns 404.")
    public void getBookingWithNonExistingIdShouldReturnNotFound() {
        Response response = BookingService.getBookingById(999_999_999);

        ApiAssertions.assertStatusCode(response, HttpStatusCodes.NOT_FOUND);
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.NEGATIVE,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Get booking with invalid ID")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that non-numeric booking ID is handled as not found or error.")
    public void getBookingWithNonNumericIdShouldReturnError() {
        Response response = BookingService.getBookingById("abc-invalid-id");

        Assert.assertTrue(
                response.getStatusCode() == HttpStatusCodes.NOT_FOUND
                        || response.getStatusCode() >= 400,
                "Expected error status for non-numeric ID but got "
                        + response.getStatusCode()
                        + ". Body="
                        + response.asString()
        );
    }

    @Test(
            dataProvider = "invalidBookingPayloads",
            dataProviderClass = TestDataProviders.class,
            groups = {
                    ApiTestGroups.API,
                    ApiTestGroups.NEGATIVE,
                    ApiTestGroups.BOOKING,
                    ApiTestGroups.REGRESSION
            }
    )
    @Story("Create booking invalid payloads")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify invalid booking payload scenarios are handled safely.")
    public void createBookingWithInvalidPayloadShouldNotCauseSuccessfulBusinessFlow(String scenario,
                                                                                   String payload) {
        Response response = BookingService.createBookingWithRawJson(payload);

        Assert.assertTrue(
                ACCEPTABLE_INVALID_PAYLOAD_STATUSES.contains(response.getStatusCode())
                        || response.getStatusCode() >= 400,
                "Scenario should produce an error response. scenario="
                        + scenario
                        + ", status="
                        + response.getStatusCode()
                        + ", body="
                        + response.asString()
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.NEGATIVE,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Malformed create booking JSON")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify malformed JSON does not create a successful booking.")
    public void createBookingWithMalformedJsonShouldReturnError() {
        String malformedJson = "{\"firstname\":\"John\",\"lastname\":\"Smith\"";

        Response response = BookingService.createBookingWithRawJson(malformedJson);

        Assert.assertTrue(
                response.getStatusCode() >= 400,
                "Malformed JSON should return an error. Actual status="
                        + response.getStatusCode()
                        + ", body="
                        + response.asString()
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.NEGATIVE,
            ApiTestGroups.BOOKING,
            ApiTestGroups.AUTH,
            ApiTestGroups.REGRESSION
    })
    @Story("Update with invalid token")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify PUT booking with invalid token is rejected.")
    public void updateBookingWithInvalidTokenShouldReturnForbidden() {
        Booking bookingRequest = BookingTestDataFactory.validBooking();

        Response createResponse = BookingService.createBooking(bookingRequest);
        ApiAssertions.assertStatusCode(createResponse, HttpStatusCodes.OK);

        BookingResponse bookingResponse = createResponse.as(BookingResponse.class);
        TestDataManager.registerBookingId(bookingResponse.getBookingid());

        Response updateResponse = BookingService.updateBookingWithInvalidToken(
                bookingResponse.getBookingid(),
                BookingTestDataFactory.updatedBooking(),
                "invalid-token"
        );

        ApiAssertions.assertStatusCode(updateResponse, HttpStatusCodes.FORBIDDEN);
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.NEGATIVE,
            ApiTestGroups.BOOKING,
            ApiTestGroups.AUTH,
            ApiTestGroups.REGRESSION
    })
    @Story("Patch with invalid token")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify PATCH booking with invalid token is rejected.")
    public void patchBookingWithInvalidTokenShouldReturnForbidden() {
        Booking bookingRequest = BookingTestDataFactory.validBooking();

        Response createResponse = BookingService.createBooking(bookingRequest);
        ApiAssertions.assertStatusCode(createResponse, HttpStatusCodes.OK);

        BookingResponse bookingResponse = createResponse.as(BookingResponse.class);
        TestDataManager.registerBookingId(bookingResponse.getBookingid());

        PartialBookingUpdateRequest patchRequest =
                BookingTestDataFactory.partialFirstnameUpdate();

        Response patchResponse = BookingService.partialUpdateBookingWithInvalidToken(
                bookingResponse.getBookingid(),
                patchRequest,
                "invalid-token"
        );

        ApiAssertions.assertStatusCode(patchResponse, HttpStatusCodes.FORBIDDEN);
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.NEGATIVE,
            ApiTestGroups.BOOKING,
            ApiTestGroups.AUTH,
            ApiTestGroups.REGRESSION
    })
    @Story("Delete with invalid token")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify DELETE booking with invalid token is rejected.")
    public void deleteBookingWithInvalidTokenShouldReturnForbidden() {
        Booking bookingRequest = BookingTestDataFactory.validBooking();

        Response createResponse = BookingService.createBooking(bookingRequest);
        ApiAssertions.assertStatusCode(createResponse, HttpStatusCodes.OK);

        BookingResponse bookingResponse = createResponse.as(BookingResponse.class);
        TestDataManager.registerBookingId(bookingResponse.getBookingid());

        Response deleteResponse = BookingService.deleteBookingWithInvalidToken(
                bookingResponse.getBookingid(),
                "invalid-token"
        );

        ApiAssertions.assertStatusCode(deleteResponse, HttpStatusCodes.FORBIDDEN);
    }
}
