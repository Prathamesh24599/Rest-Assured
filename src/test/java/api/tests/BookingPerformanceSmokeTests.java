package api.tests;

import api.assertions.ApiAssertions;
import api.base.BaseTest;
import api.constants.ApiTestGroups;
import api.constants.HttpStatusCodes;
import api.services.BookingService;
import api.services.HealthService;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.annotations.Test;

@Epic("REST Assured Enterprise Framework")
@Feature("Performance Smoke Tests")
public class BookingPerformanceSmokeTests extends BaseTest {

    private static final long HEALTH_MAX_RESPONSE_TIME_MS = 2_000;
    private static final long BOOKING_LIST_MAX_RESPONSE_TIME_MS = 5_000;

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.PERFORMANCE,
            ApiTestGroups.SMOKE,
            ApiTestGroups.REGRESSION
    })
    @Story("Health endpoint response time")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify /ping responds within a basic performance threshold.")
    public void pingEndpointShouldRespondWithinThreshold() {
        Response response = HealthService.ping();

        ApiAssertions.assertStatusCode(response, HttpStatusCodes.CREATED);
        ApiAssertions.assertResponseTimeLessThan(response, HEALTH_MAX_RESPONSE_TIME_MS);
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.PERFORMANCE,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Booking list response time")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify GET /booking responds within a basic performance threshold.")
    public void bookingListShouldRespondWithinThreshold() {
        Response response = BookingService.getBookingIds();

        ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);
        ApiAssertions.assertResponseTimeLessThan(response, BOOKING_LIST_MAX_RESPONSE_TIME_MS);
    }
}
