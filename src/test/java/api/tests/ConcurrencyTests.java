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

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

@Epic("REST Assured Enterprise Framework")
@Feature("Concurrency API Tests")
public class ConcurrencyTests extends BaseTest {

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.CONCURRENCY,
            ApiTestGroups.BOOKING,
            ApiTestGroups.REGRESSION
    })
    @Story("Concurrent booking creation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify multiple booking creation requests can run concurrently without framework state collision.")
    public void concurrentBookingCreationShouldProduceUniqueIds() {
        int requestCount = 5;
        Set<Integer> bookingIds = ConcurrentHashMap.newKeySet();

        IntStream.range(0, requestCount)
                .parallel()
                .forEach(index -> {
                    Booking booking = BookingTestDataFactory.validBooking();

                    Response response = BookingService.createBooking(booking);
                    ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);

                    BookingResponse bookingResponse = response.as(BookingResponse.class);

                    Assert.assertNotNull(
                            bookingResponse.getBookingid(),
                            "Booking ID should not be null for concurrent request " + index
                    );

                    bookingIds.add(bookingResponse.getBookingid());
                    TestDataManager.registerBookingId(bookingResponse.getBookingid());
                });

        Assert.assertEquals(
                bookingIds.size(),
                requestCount,
                "Concurrent booking creation should produce unique booking IDs."
        );
    }
}
