package api.tests;

import api.assertions.ApiAssertions;
import api.assertions.BookingAssertions;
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

@Epic("REST Assured Enterprise Framework")
@Feature("Booking End-to-End Lifecycle")
public class BookingLifecycleE2ETests extends BaseTest {

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.SMOKE,
            ApiTestGroups.E2E,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Full booking lifecycle")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify full create-read-update-patch-delete lifecycle for a booking.")
    public void bookingShouldCompleteFullCreateReadUpdatePatchDeleteLifecycle() {
        Booking createRequest = BookingTestDataFactory.validBooking();

        Response createResponse = BookingService.createBooking(createRequest);
        ApiAssertions.assertStatusCode(createResponse, HttpStatusCodes.OK);

        BookingResponse createdBooking = createResponse.as(BookingResponse.class);
        BookingAssertions.assertCreateBookingResponseValid(createdBooking);
        TestDataManager.registerBookingId(createdBooking.getBookingid());

        Response getCreatedResponse =
                BookingService.getBookingById(createdBooking.getBookingid());
        ApiAssertions.assertStatusCode(getCreatedResponse, HttpStatusCodes.OK);

        Booking fetchedBooking = getCreatedResponse.as(Booking.class);
        BookingAssertions.assertBookingResponseMatchesRequest(fetchedBooking, createRequest);

        Booking updateRequest = BookingTestDataFactory.updatedBooking();

        Response updateResponse = BookingService.updateBooking(
                createdBooking.getBookingid(),
                updateRequest
        );
        ApiAssertions.assertStatusCode(updateResponse, HttpStatusCodes.OK);

        Booking updatedBooking = updateResponse.as(Booking.class);
        BookingAssertions.assertBookingResponseMatchesRequest(updatedBooking, updateRequest);

        PartialBookingUpdateRequest patchRequest =
                BookingTestDataFactory.partialAdditionalNeedsUpdate();

        Response patchResponse = BookingService.partialUpdateBooking(
                createdBooking.getBookingid(),
                patchRequest
        );
        ApiAssertions.assertStatusCode(patchResponse, HttpStatusCodes.OK);

        Booking patchedBooking = patchResponse.as(Booking.class);

        Assert.assertEquals(
                patchedBooking.getAdditionalneeds(),
                patchRequest.getAdditionalneeds(),
                "Additional needs should be updated by PATCH."
        );

        Response deleteResponse = BookingService.deleteBooking(createdBooking.getBookingid());
        ApiAssertions.assertStatusCode(deleteResponse, HttpStatusCodes.CREATED);
        TestDataManager.removeBookingId(createdBooking.getBookingid());

        Response getDeletedResponse =
                BookingService.getBookingById(createdBooking.getBookingid());
        ApiAssertions.assertStatusCode(getDeletedResponse, HttpStatusCodes.NOT_FOUND);
    }
}
