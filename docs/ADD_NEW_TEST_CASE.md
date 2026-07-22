# How to Add a New Test Case

This guide explains how to add a new API test case from scratch.

---

## Example Requirement

```text
Verify that a booking can be created with Unicode characters in firstname and lastname.
```

---

## Step 1 — Identify API and Test Type

Ask:

```text
Which API?
Booking API

Which endpoint?
POST /booking

Which type?
Positive + edge case

Which suite?
regression

Which group?
booking, regression
```

---

## Step 2 — Check Existing Endpoint

File:

```text
src/test/java/api/constants/Endpoints.java
```

Existing endpoint:

```java
public static final String BOOKING = "/booking";
```

No change needed.

---

## Step 3 — Check Existing POJO

File:

```text
src/test/java/api/models/booking/Booking.java
```

The Booking POJO already supports:

```text
firstname
lastname
totalprice
depositpaid
bookingdates
additionalneeds
```

No new model is needed.

---

## Step 4 — Add Test Data Factory Method

File:

```text
src/test/java/api/data/BookingTestDataFactory.java
```

Add or reuse:

```java
public static Booking bookingWithSpecialCharacters() {
    return validBooking()
            .toBuilder()
            .firstname("Zoë")
            .lastname("O'Connor-测试-🚀")
            .additionalneeds("特殊字符 🚀")
            .build();
}
```

Why:

```text
Test data belongs in factory, not directly in tests.
```

---

## Step 5 — Confirm Service Method Exists

File:

```text
src/test/java/api/services/BookingService.java
```

Existing:

```java
public static Response createBooking(Booking booking) {
    return BOOKING_API_CLIENT.createBooking(booking);
}
```

No change needed.

---

## Step 6 — Add Test Method

File:

```text
src/test/java/api/tests/BookingCrudTests.java
```

Example:

```java
@Test(groups = {
        ApiTestGroups.API,
        ApiTestGroups.BOOKING,
        ApiTestGroups.REGRESSION
})
public void createBookingWithUnicodeCharactersShouldSucceed() {
    Booking bookingRequest = BookingTestDataFactory.bookingWithSpecialCharacters();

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
```

---

## Step 7 — Add Schema Validation If Applicable

For contract tests:

```java
SchemaValidator.validateResponseAgainstClasspathSchema(
        response,
        "schemas/booking-created-response-schema.json"
);
```

Use schema validation when:

```text
response structure matters
new endpoint added
contract coverage is required
consumer compatibility matters
```

---

## Step 8 — Add Negative Test Case

Example invalid ID:

```java
@Test(groups = {
        ApiTestGroups.API,
        ApiTestGroups.NEGATIVE,
        ApiTestGroups.BOOKING,
        ApiTestGroups.REGRESSION
})
public void getBookingWithInvalidIdShouldReturnNotFound() {
    Response response = BookingService.getBookingById("invalid-id");

    Assert.assertTrue(response.getStatusCode() >= 400);
}
```

---

## Step 9 — Add Data-driven Test

Create CSV:

```text
src/test/resources/testdata/booking-test-data.csv
```

Add data provider:

```java
@DataProvider(name = "bookingCsvData")
public static Object[][] bookingCsvData() {
    ...
}
```

Use test:

```java
@Test(dataProvider = "bookingCsvData", dataProviderClass = TestDataProviders.class)
public void createBookingUsingCsvDataShouldSucceed(Booking bookingRequest) {
    ...
}
```

---

## Step 10 — Add Edge Cases

Good edge cases:

```text
special characters
Unicode
large strings
minimum price
maximum price
empty additionalneeds
same checkin and checkout
future dates
```

Security cases:

```text
SQL injection string
XSS string
HTML injection
path traversal string
```

---

## Step 11 — Understand Internal Execution

When your test runs:

```text
Test method
  |
  v
BookingTestDataFactory
  |
  v
BookingService
  |
  v
BookingApiClient
  |
  v
GenericApiClient
  |
  v
ApiSpecFactory
  |
  v
REST Assured filters
  |
  v
API
  |
  v
Response
  |
  v
Assertions
  |
  v
Reports
```

---

## Step 12 — How Reports Are Generated

Allure:

```text
Allure TestNG listener captures test lifecycle.
Service methods annotated with @Step appear as steps.
Failure API details are attached by TestMethodContextListener.
```

Extent:

```text
ExtentTestListener creates one Extent test per TestNG method.
Pass/fail/skip status is written on method completion.
```

GitHub Summary:

```text
Surefire XML is parsed by .github/scripts/surefire_summary.py.
```

---

## Step 13 — How Logs Work

Every API request goes through:

```text
ApiLoggingFilter
```

It logs:

```text
masked URI
masked request headers
masked request body
status code
masked response headers
masked response body
```

Sensitive data is masked by:

```text
SensitiveUriMasker
SensitiveHeaderMasker
SensitiveBodyMasker
```

---

## Step 14 — How Retry Works

If test fails:

```text
InfrastructureRetryAnalyzer
```

Retries only:

```text
timeout
connection reset
connection refused
DNS failure
SSL/network failures
```

Does not retry:

```text
assertion failures
status code mismatches
schema failures
business failures
```

---

## Step 15 — How Authentication Works

Authenticated calls use:

```text
ApiSpecFactory.getAuthenticatedRequestSpec()
```

This calls:

```text
TokenManager.getToken()
```

If token is missing:

```text
AuthenticationManager.createToken()
```

Token is cached and sent as cookie.

---

## Step 16 — How to Debug Failures

Check in this order:

```text
1. GitHub summary
2. Surefire XML
3. Allure report
4. Allure API failure attachment
5. target/api-failures/<test>.md
6. target/logs/api.log
7. target/api-timing/api-timing.json
8. target/api-timing/slow-api-requests.json
```

---

## Step 17 — Screenshot Placeholders

When documenting a new test in PR, include screenshots if relevant:

```text
[SCREENSHOT: Allure test result]
[SCREENSHOT: Extent report test result]
[SCREENSHOT: GitHub Actions summary]
[SCREENSHOT: API failure attachment]
```

---

## Step 18 — Test Case Checklist

Before committing:

```text
[ ] Test name is descriptive
[ ] Correct TestNG groups are added
[ ] Uses service layer
[ ] Uses data factory
[ ] Uses POJO request
[ ] Validates status code
[ ] Validates response body
[ ] Validates schema if contract-related
[ ] Registers created data for cleanup
[ ] No secrets hardcoded
[ ] Logs and reports are readable
[ ] Test passes locally
```

---

## Complete Example Test

```java
@Test(groups = {
        ApiTestGroups.API,
        ApiTestGroups.BOOKING,
        ApiTestGroups.REGRESSION
})
public void createBookingWithSpecialCharactersShouldSucceed() {
    Booking bookingRequest = BookingTestDataFactory.bookingWithSpecialCharacters();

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
```
