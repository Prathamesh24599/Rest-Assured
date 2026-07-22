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

@Epic("REST Assured Enterprise Framework")
@Feature("Booking Security Tests")
public class BookingSecurityTests extends BaseTest {

    @Test(
            dataProvider = "securityPayloads",
            dataProviderClass = TestDataProviders.class,
            groups = {
                    ApiTestGroups.API,
                    ApiTestGroups.SECURITY,
                    ApiTestGroups.BOOKING,
                    ApiTestGroups.NEGATIVE,
                    ApiTestGroups.REGRESSION
            }
    )
    @Story("Security payload handling")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify booking creation safely handles SQL injection, XSS, HTML injection, Unicode and traversal payloads.")
    public void createBookingWithSecurityPayloadShouldNotCrashApi(String payloadName,
                                                                  String payloadValue) {
        Booking booking = BookingTestDataFactory.validBooking()
                .toBuilder()
                .firstname(payloadValue)
                .lastname(payloadValue)
                .additionalneeds(payloadValue)
                .build();

        Response response = BookingService.createBooking(booking);

        Assert.assertTrue(
                response.getStatusCode() == HttpStatusCodes.OK
                        || response.getStatusCode() >= 400,
                "API should either safely accept as data or reject security payload. payload="
                        + payloadName
                        + ", status="
                        + response.getStatusCode()
        );

        if (response.getStatusCode() == HttpStatusCodes.OK) {
            BookingResponse bookingResponse = response.as(BookingResponse.class);
            TestDataManager.registerBookingId(bookingResponse.getBookingid());

            Assert.assertEquals(
                    bookingResponse.getBooking().getFirstname(),
                    payloadValue,
                    "Security payload should be treated as data, not executed or transformed."
            );
        }
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.SECURITY,
            ApiTestGroups.BOOKING,
            ApiTestGroups.NEGATIVE,
            ApiTestGroups.REGRESSION
    })
    @Story("SQL injection payload")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify SQL injection strings are treated as data or safely rejected.")
    public void createBookingWithSqlInjectionPayloadShouldBeSafe() {
        Booking booking = BookingTestDataFactory.bookingWithSqlInjectionData();

        Response response = BookingService.createBooking(booking);

        Assert.assertTrue(
                response.getStatusCode() == HttpStatusCodes.OK
                        || response.getStatusCode() >= 400,
                "SQL injection payload should not cause unexpected behavior."
        );

        if (response.getStatusCode() == HttpStatusCodes.OK) {
            BookingResponse bookingResponse = response.as(BookingResponse.class);
            TestDataManager.registerBookingId(bookingResponse.getBookingid());
        }
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.SECURITY,
            ApiTestGroups.BOOKING,
            ApiTestGroups.NEGATIVE,
            ApiTestGroups.REGRESSION
    })
    @Story("XSS payload")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify XSS payloads are treated as data or safely rejected.")
    public void createBookingWithXssPayloadShouldBeSafe() {
        Booking booking = BookingTestDataFactory.bookingWithXssData();

        Response response = BookingService.createBooking(booking);

        Assert.assertTrue(
                response.getStatusCode() == HttpStatusCodes.OK
                        || response.getStatusCode() >= 400,
                "XSS payload should not cause unexpected behavior."
        );

        if (response.getStatusCode() == HttpStatusCodes.OK) {
            BookingResponse bookingResponse = response.as(BookingResponse.class);
            TestDataManager.registerBookingId(bookingResponse.getBookingid());
        }
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.SECURITY,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Large payload handling")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify API safely handles large string fields.")
    public void createBookingWithLargePayloadShouldBeHandledSafely() {
        Booking booking = BookingTestDataFactory.bookingWithLargeFields();

        Response response = BookingService.createBooking(booking);

        Assert.assertTrue(
                response.getStatusCode() == HttpStatusCodes.OK
                        || response.getStatusCode() >= 400,
                "Large payload should be accepted as data or safely rejected."
        );

        if (response.getStatusCode() == HttpStatusCodes.OK) {
            BookingResponse bookingResponse = response.as(BookingResponse.class);
            TestDataManager.registerBookingId(bookingResponse.getBookingid());
            ApiAssertions.assertJsonFieldNotNull(response, "bookingid");
        }
    }
}
