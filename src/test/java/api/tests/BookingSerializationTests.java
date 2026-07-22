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
import api.services.BookingService;
import api.utils.JsonUtils;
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
@Feature("POJO Serialization and Deserialization")
public class BookingSerializationTests extends BaseTest {

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.SERIALIZATION,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Booking POJO serialization")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify Booking POJO serializes to JSON with expected API field names.")
    public void bookingPojoShouldSerializeToExpectedJson() {
        Booking booking = BookingTestDataFactory.validBooking();

        String json = JsonUtils.toJson(booking);

        Assert.assertTrue(json.contains("firstname"), "Serialized JSON should contain firstname.");
        Assert.assertTrue(json.contains("lastname"), "Serialized JSON should contain lastname.");
        Assert.assertTrue(json.contains("totalprice"), "Serialized JSON should contain totalprice.");
        Assert.assertTrue(json.contains("depositpaid"), "Serialized JSON should contain depositpaid.");
        Assert.assertTrue(json.contains("bookingdates"), "Serialized JSON should contain bookingdates.");
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.SERIALIZATION,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Booking POJO deserialization")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify Booking response can deserialize into Booking POJO.")
    public void bookingResponseShouldDeserializeToBookingPojo() {
        Booking bookingRequest = BookingTestDataFactory.validBooking();

        Response createResponse = BookingService.createBooking(bookingRequest);
        ApiAssertions.assertStatusCode(createResponse, HttpStatusCodes.OK);

        BookingResponse bookingResponse = createResponse.as(BookingResponse.class);
        TestDataManager.registerBookingId(bookingResponse.getBookingid());

        Response getResponse = BookingService.getBookingById(bookingResponse.getBookingid());
        ApiAssertions.assertStatusCode(getResponse, HttpStatusCodes.OK);

        Booking actualBooking = JsonUtils.responseAs(getResponse, Booking.class);

        BookingAssertions.assertBookingResponseMatchesRequest(actualBooking, bookingRequest);
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.SERIALIZATION,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Round-trip serialization")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify Booking POJO can serialize and deserialize without losing data.")
    public void bookingPojoShouldRoundTripSerializeAndDeserialize() {
        Booking expectedBooking = BookingTestDataFactory.validBooking();

        String json = JsonUtils.toJson(expectedBooking);
        Booking actualBooking = JsonUtils.fromJson(json, Booking.class);

        BookingAssertions.assertBookingResponseMatchesRequest(actualBooking, expectedBooking);
    }
}
