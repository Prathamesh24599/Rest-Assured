package pact.consumer;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.RequestResponsePact;
import au.com.dius.pact.core.model.annotations.Pact;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Map;

import static org.hamcrest.Matchers.equalTo;

@ExtendWith(PactConsumerTestExt.class)
public class BookingConsumerPactTests {

    @Pact(consumer = "booking-ui", provider = "booking-api")
    public RequestResponsePact getBookingByIdPact(PactDslWithProvider builder) {
        PactDslJsonBody responseBody = new PactDslJsonBody()
                .stringValue("firstname", "John")
                .stringValue("lastname", "Smith")
                .integerType("totalprice", 100)
                .booleanValue("depositpaid", true)
                .stringValue("additionalneeds", "Breakfast");

        ((PactDslJsonBody) responseBody.object("bookingdates"))
                .stringValue("checkin", "2026-01-01")
                .stringValue("checkout", "2026-01-02")
                .closeObject();

        return builder
                .given("booking with id 123 exists")
                .uponReceiving("a request to get booking by id")
                .path("/booking/123")
                .method("GET")
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(responseBody)
                .toPact();
    }

    @Test
    @PactTestFor(pactMethod = "getBookingByIdPact")
    public void consumerShouldReadBooking(MockServer mockServer) {
        RestAssured
                .given()
                .baseUri(mockServer.getUrl())
                .get("/booking/123")
                .then()
                .statusCode(200)
                .body("firstname", equalTo("John"))
                .body("lastname", equalTo("Smith"))
                .body("totalprice", equalTo(100))
                .body("depositpaid", equalTo(true))
                .body("bookingdates.checkin", equalTo("2026-01-01"))
                .body("bookingdates.checkout", equalTo("2026-01-02"))
                .body("additionalneeds", equalTo("Breakfast"));
    }
}