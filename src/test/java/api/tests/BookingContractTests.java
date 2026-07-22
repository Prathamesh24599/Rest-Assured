package api.tests;

import api.assertions.ApiAssertions;
import api.base.BaseTest;
import api.constants.ApiTestGroups;
import api.constants.HttpStatusCodes;
import api.data.BookingTestDataFactory;
import api.data.TestDataManager;
import api.models.booking.Booking;
import api.models.booking.BookingResponse;
import api.schema.SchemaValidator;
import api.services.BookingService;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.annotations.Test;

@Epic("REST Assured Enterprise Framework")
@Feature("Booking Contract Validation")
public class BookingContractTests extends BaseTest {

	@Test(groups = { ApiTestGroups.API, ApiTestGroups.CONTRACT, ApiTestGroups.BOOKING, ApiTestGroups.REGRESSION })
	@Story("Booking ID list schema")
	@Severity(SeverityLevel.CRITICAL)
	@Description("Verify GET /booking returns a list matching the booking ID schema.")
	public void getBookingIdsShouldMatchSchema() {
		Response response = BookingService.getBookingIds();

		ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);

		SchemaValidator.validateResponseAgainstClasspathSchema(response,
				"schemas/booking-id-list-response-schema.json");
	}

	@Test(groups = { ApiTestGroups.API, ApiTestGroups.CONTRACT, ApiTestGroups.BOOKING, ApiTestGroups.REGRESSION })
	@Story("Create booking response schema")
	@Severity(SeverityLevel.CRITICAL)
	@Description("Verify POST /booking response matches booking-created schema.")
	public void createBookingShouldMatchCreatedBookingSchema() {
		Booking bookingRequest = BookingTestDataFactory.validBooking();

		Response response = BookingService.createBooking(bookingRequest);

		ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);

		BookingResponse bookingResponse = response.as(BookingResponse.class);
		TestDataManager.registerBookingId(bookingResponse.getBookingid());

		SchemaValidator.validateResponseAgainstClasspathSchema(response,
				"schemas/booking-created-response-schema.json");
	}

	@Test(groups = { ApiTestGroups.API, ApiTestGroups.CONTRACT, ApiTestGroups.BOOKING, ApiTestGroups.REGRESSION })
	@Story("Get booking response schema")
	@Severity(SeverityLevel.CRITICAL)
	@Description("Verify GET /booking/{id} response matches booking schema.")
	public void getBookingByIdShouldMatchBookingSchema() {
		Booking bookingRequest = BookingTestDataFactory.validBooking();

		Response createResponse = BookingService.createBooking(bookingRequest);
		ApiAssertions.assertStatusCode(createResponse, HttpStatusCodes.OK);

		BookingResponse bookingResponse = createResponse.as(BookingResponse.class);
		TestDataManager.registerBookingId(bookingResponse.getBookingid());

		Response getResponse = BookingService.getBookingById(bookingResponse.getBookingid());

		ApiAssertions.assertStatusCode(getResponse, HttpStatusCodes.OK);

		SchemaValidator.validateResponseAgainstClasspathSchema(getResponse, "schemas/booking-response-schema.json");
	}

	@Test(groups = { ApiTestGroups.API, ApiTestGroups.CONTRACT, ApiTestGroups.AUTH, ApiTestGroups.REGRESSION })
	@Story("Auth token response schema")
	@Severity(SeverityLevel.CRITICAL)
	@Description("Verify POST /auth response matches token schema.")
	public void authTokenResponseShouldMatchSchema() {
		Response response = api.services.AuthService.createToken(api.data.AuthTestDataFactory.validAuthRequest());

		ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);

		SchemaValidator.validateResponseAgainstClasspathSchema(response, "schemas/auth-token-response-schema.json");
	}
}
