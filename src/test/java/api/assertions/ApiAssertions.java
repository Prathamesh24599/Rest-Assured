package api.assertions;

import io.restassured.response.Response;
import org.testng.Assert;

public final class ApiAssertions {

    private ApiAssertions() {
    }

    public static void assertStatusCode(Response response, int expectedStatusCode) {
        Assert.assertEquals(
                response.getStatusCode(),
                expectedStatusCode,
                "Unexpected HTTP status code. Response body: " + safeBody(response)
        );
    }

    public static void assertResponseTimeLessThan(Response response, long maxMilliseconds) {
        Assert.assertTrue(
                response.getTime() <= maxMilliseconds,
                "Response time exceeded threshold. actual="
                        + response.getTime()
                        + " ms, expected<="
                        + maxMilliseconds
                        + " ms"
        );
    }

    public static void assertHeaderExists(Response response, String headerName) {
        Assert.assertNotNull(
                response.getHeader(headerName),
                "Expected response header was missing: " + headerName
        );
    }

    public static void assertHeaderEquals(Response response,
                                          String headerName,
                                          String expectedValue) {
        Assert.assertEquals(
                response.getHeader(headerName),
                expectedValue,
                "Unexpected response header value for header: " + headerName
        );
    }

    public static void assertBodyNotEmpty(Response response) {
        String body = response.asString();

        Assert.assertNotNull(body, "Response body was null.");
        Assert.assertFalse(body.trim().isEmpty(), "Response body was empty.");
    }

    public static void assertJsonFieldNotNull(Response response, String jsonPath) {
        Object value = response.jsonPath().get(jsonPath);

        Assert.assertNotNull(
                value,
                "Expected JSON field to be present and non-null: " + jsonPath
        );
    }

    public static void assertJsonFieldEquals(Response response,
                                             String jsonPath,
                                             Object expectedValue) {
        Object actualValue = response.jsonPath().get(jsonPath);

        Assert.assertEquals(
                actualValue,
                expectedValue,
                "Unexpected JSON field value for path: " + jsonPath
        );
    }

    private static String safeBody(Response response) {
        try {
            return response.asString();
        } catch (Exception exception) {
            return "<body unavailable: " + exception.getMessage() + ">";
        }
    }
}
