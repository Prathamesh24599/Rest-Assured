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
import api.schema.SchemaValidator;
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
@Feature("Booking CRUD API")
public class BookingCrudTests extends BaseTest {

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.SMOKE,
            ApiTestGroups.CRUD,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION,
            ApiTestGroups.CONTRACT
    })
    @Story("Create booking")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a valid booking can be created and response matches the request.")
    public void createBookingWithValidPayloadShouldSucceed() {
        Booking bookingRequest = BookingTestDataFactory.validBooking();

        Response response = BookingService.createBooking(bookingRequest);

        ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);
        ApiAssertions.assertBodyNotEmpty(response);

        BookingResponse bookingResponse = response.as(BookingResponse.class);
        BookingAssertions.assertCreateBookingResponseValid(bookingResponse);
        BookingAssertions.assertBookingResponseMatchesRequest(
                bookingResponse.getBooking(),
                bookingRequest
        );

        TestDataManager.registerBookingId(bookingResponse.getBookingid());

        SchemaValidator.validateResponseAgainstClasspathSchema(
                response,
                "schemas/booking-created-response-schema.json"
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.CRUD,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Get booking by ID")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a created booking can be fetched by ID.")
    public void getBookingByIdShouldReturnCreatedBooking() {
        Booking bookingRequest = BookingTestDataFactory.validBooking();
        BookingResponse createdBooking = createBookingAndRegister(bookingRequest);

        Response getResponse = BookingService.getBookingById(createdBooking.getBookingid());

        ApiAssertions.assertStatusCode(getResponse, HttpStatusCodes.OK);
        ApiAssertions.assertBodyNotEmpty(getResponse);

        Booking actualBooking = getResponse.as(Booking.class);
        BookingAssertions.assertBookingResponseMatchesRequest(actualBooking, bookingRequest);
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.CRUD,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Update booking")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing booking can be fully updated using PUT.")
    public void updateBookingShouldReplaceExistingBooking() {
        Booking originalBooking = BookingTestDataFactory.validBooking();
        BookingResponse createdBooking = createBookingAndRegister(originalBooking);

        Booking updatedBookingRequest = BookingTestDataFactory.updatedBooking();

        Response updateResponse = BookingService.updateBooking(
                createdBooking.getBookingid(),
                updatedBookingRequest
        );

        ApiAssertions.assertStatusCode(updateResponse, HttpStatusCodes.OK);

        Booking updatedBookingResponse = updateResponse.as(Booking.class);
        BookingAssertions.assertBookingResponseMatchesRequest(
                updatedBookingResponse,
                updatedBookingRequest
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.CRUD,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Patch booking")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that an existing booking can be partially updated using PATCH.")
    public void patchBookingShouldUpdateOnlyProvidedFields() {
        Booking originalBooking = BookingTestDataFactory.validBooking();
        BookingResponse createdBooking = createBookingAndRegister(originalBooking);

        PartialBookingUpdateRequest patchRequest =
                BookingTestDataFactory.partialFirstnameUpdate();

        Response patchResponse = BookingService.partialUpdateBooking(
                createdBooking.getBookingid(),
                patchRequest
        );

        ApiAssertions.assertStatusCode(patchResponse, HttpStatusCodes.OK);

        Booking patchedBooking = patchResponse.as(Booking.class);
        BookingAssertions.assertPartialFirstnameUpdated(
                patchedBooking,
                patchRequest.getFirstname()
        );

        Assert.assertEquals(
                patchedBooking.getLastname(),
                originalBooking.getLastname(),
                "Lastname should not change during firstname-only patch."
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.CRUD,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Delete booking")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a booking can be deleted and is no longer retrievable.")
    public void deleteBookingShouldRemoveBooking() {
        Booking bookingRequest = BookingTestDataFactory.validBooking();
        BookingResponse createdBooking = createBookingAndRegister(bookingRequest);

        Response deleteResponse = BookingService.deleteBooking(createdBooking.getBookingid());

        ApiAssertions.assertStatusCode(deleteResponse, HttpStatusCodes.CREATED);
        TestDataManager.removeBookingId(createdBooking.getBookingid());

        Response getAfterDeleteResponse =
                BookingService.getBookingById(createdBooking.getBookingid());

        ApiAssertions.assertStatusCode(getAfterDeleteResponse, HttpStatusCodes.NOT_FOUND);
    }

    @Test(
            dataProvider = "bookingCsvData",
            dataProviderClass = TestDataProviders.class,
            groups = {
                    ApiTestGroups.API,
                    ApiTestGroups.CRUD,
                    ApiTestGroups.BOOKING,
                    ApiTestGroups.DATA_DRIVEN,
                    ApiTestGroups.REGRESSION
            }
    )
    @Story("Data-driven booking creation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify booking creation using CSV-driven test data.")
    public void createBookingUsingCsvDataShouldSucceed(Booking bookingRequest) {
        Response response = BookingService.createBooking(bookingRequest);

        ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);

        BookingResponse bookingResponse = response.as(BookingResponse.class);
        BookingAssertions.assertCreateBookingResponseValid(bookingResponse);
        BookingAssertions.assertBookingResponseMatchesRequest(
                bookingResponse.getBooking(),
                bookingRequest
        );

        TestDataManager.registerBookingId(bookingResponse.getBookingid());
    }

    private BookingResponse createBookingAndRegister(Booking bookingRequest) {
        Response response = BookingService.createBooking(bookingRequest);

        ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);

        BookingResponse bookingResponse = response.as(BookingResponse.class);
        BookingAssertions.assertCreateBookingResponseValid(bookingResponse);

        TestDataManager.registerBookingId(bookingResponse.getBookingid());

        return bookingResponse;
    }
}
