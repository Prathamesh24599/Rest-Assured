# Complete Execution Flow

## 1. Maven Command

Example:

```bash
mvn clean test -Papi-smoke -Denv=local
```

Maven loads profile:

```xml
<profile>
    <id>api-smoke</id>
    <properties>
        <suiteXmlFile>src/test/resources/suites/testng-api-smoke.xml</suiteXmlFile>
        <env>local</env>
    </properties>
</profile>
```

Then Surefire runs the suite XML.

---

## 2. TestNG XML

Suite XML registers listeners:

```text
ApiSuiteListener
AllureEnvironmentListener
AllureCategoriesListener
TestDataSeedListener
TestDataCleanupListener
TestMethodContextListener
ApiTimingReportListener
ExtentTestListener
RetryAnnotationTransformer
AllureTestNg
```

Then TestNG selects tests by group.

Example:

```text
smoke
crud
contract
negative
regression
```

---

## 3. Suite Startup Flow

```text
TestNG starts suite
  |
  v
ApiSuiteListener.onStart()
  |
  ├── ConfigManager.reload()
  ├── RequiredConfigValidator.validateRequiredConfig()
  ├── TokenManager.clearToken()
  ├── ApiTimingCollector.clear()
  └── ApiHealthCheckValidator.validateApiHealth()
```

### What each call does

#### `ConfigManager.reload()`

Reloads config files and env/system overrides.

#### `RequiredConfigValidator.validateRequiredConfig()`

Validates:

```text
env
api.base.uri
api.auth.username
api.auth.password
base URI format
```

#### `TokenManager.clearToken()`

Ensures stale token is not reused from previous run.

#### `ApiTimingCollector.clear()`

Resets API timing state.

#### `ApiHealthCheckValidator.validateApiHealth()`

Calls `/ping` and expects configured status code.

---

## 4. Allure Startup Flow

```text
AllureEnvironmentListener.onStart()
  |
  v
AllureEnvironmentWriter.writeEnvironmentInfo()
  |
  v
target/allure-results/environment.properties
```

```text
AllureCategoriesListener.onStart()
  |
  v
AllureCategoriesWriter.writeCategories()
  |
  v
target/allure-results/categories.json
```

---

## 5. Extent Startup Flow

```text
ExtentTestListener.onStart()
  |
  v
ExtentManager.getExtentReports()
  |
  v
target/extent-reports/extent-report.html
```

---

## 6. Test Method Startup Flow

```text
TestNG starts test method
  |
  v
TestMethodContextListener.onTestStart()
  |
  ├── TestExecutionContext.setCurrentTestMethod()
  └── ApiExchangeCollector.clear()
```

The current test method is stored in a ThreadLocal so filters can correlate requests with tests.

---

## 7. Test Calls Service

Example:

```java
Response response = BookingService.createBooking(bookingRequest);
```

Flow:

```text
BookingService.createBooking()
  |
  v
BookingApiClient.createBooking()
  |
  v
GenericApiClient.post()
  |
  v
ApiSpecFactory.getRequestSpec()
  |
  v
REST Assured request
```

---

## 8. Request Specification Flow

```text
ApiSpecFactory.getRequestSpec()
  |
  ├── RequestSpecificationFactory.createBaseRequestSpecification()
  │     ├── base URI
  │     ├── content type
  │     ├── accept
  │     ├── timeout config
  │     └── correlation header
  |
  └── addFilters()
        ├── RequestCorrelationFilter
        ├── ApiLoggingFilter
        ├── ApiTimingFilter
        ├── OpenApiValidationFilter if enabled
        └── ApiExchangeCaptureFilter
```

---

## 9. Authenticated Request Flow

When update/delete requires token:

```text
ApiSpecFactory.getAuthenticatedRequestSpec()
  |
  v
TokenManager.getToken()
  |
  ├── token already cached -> return
  └── token missing -> AuthenticationManager.createToken()
```

Token creation:

```text
AuthenticationManager.createToken()
  |
  v
AuthService.createToken()
  |
  v
AuthApiClient.createToken()
  |
  v
POST /auth
  |
  v
AuthResponse.token
```

Token is added as cookie:

```text
Cookie: token=<token>
```

---

## 10. Filter Flow

### 10.1 RequestCorrelationFilter

Ensures `X-Correlation-Id` header exists.

### 10.2 ApiLoggingFilter

Logs:

```text
method
masked URI
masked headers
masked request body
status code
response time
masked response body
```

### 10.3 ApiTimingFilter

Records:

```text
test method
HTTP method
URI
status code
duration
slow flag
threshold
```

Stores in:

```text
ApiTimingCollector
```

### 10.4 OpenApiValidationFilter

If enabled, validates request/response against:

```text
src/test/resources/openapi/restful-booker-openapi.yaml
```

### 10.5 ApiExchangeCaptureFilter

Captures:

```text
request headers
response headers
request body
response body
status code
duration
URI
method
test method
```

Stores in:

```text
ApiExchangeCollector
```

---

## 11. Response Flow

Response returns to test.

Test validates:

```text
status code
headers
JSONPath fields
POJO deserialization
schema
business rules
response time
```

Example:

```java
ApiAssertions.assertStatusCode(response, 200);
BookingResponse bookingResponse = response.as(BookingResponse.class);
BookingAssertions.assertCreateBookingResponseValid(bookingResponse);
SchemaValidator.validateResponseAgainstClasspathSchema(response, "schemas/booking-created-response-schema.json");
```

---

## 12. Test Success Flow

```text
Test passes
  |
  v
TestMethodContextListener.onTestSuccess()
  |
  └── cleanup ThreadLocal context
```

```text
ExtentTestListener.onTestSuccess()
  |
  └── mark Extent test passed
```

---

## 13. Test Failure Flow

```text
Test fails
  |
  v
RetryAnnotationTransformer / InfrastructureRetryAnalyzer
  |
  ├── infrastructure failure -> retry if count remains
  └── assertion failure -> no retry
```

If final failure:

```text
TestMethodContextListener.onTestFailure()
  |
  ├── ApiExchangeCollector.getCurrentTestExchanges()
  ├── ApiFailureArtifactWriter.writeFailureArtifact()
  ├── AllureApiAttachmentWriter.attachFailureDetails()
  └── cleanup ThreadLocal context
```

Artifacts:

```text
target/api-failures/<test>.md
target/allure-results/<attachment>.md
```

Extent:

```text
ExtentTestListener.onTestFailure()
  |
  └── mark Extent test failed
```

---

## 14. Suite Finish Flow

```text
ApiTimingReportListener.onFinish()
  |
  v
ApiTimingFileWriter.writeTimingArtifacts()
  |
  ├── target/api-timing/api-timing.json
  ├── target/api-timing/slow-api-requests.json
  └── target/api-timing/endpoint-timing.json
```

```text
TestDataCleanupListener.onFinish()
  |
  v
delete registered booking IDs
```

```text
TestDataSeedListener.onFinish()
  |
  v
cleanup seeded data if enabled
```

```text
ExtentTestListener.onFinish()
  |
  v
ExtentManager.flush()
```

---

## 15. GitHub Actions Flow

```text
Checkout
  |
  v
Restore timing baseline
  |
  v
Setup Java
  |
  v
Provision environment
  |
  v
Run Maven tests
  |
  v
Generate GitHub summary
  |
  v
Generate Allure report
  |
  v
Save timing baseline
  |
  v
Store performance DB baseline
  |
  v
Deprovision environment
  |
  v
Send routed notification
  |
  v
Upload artifacts
```

---

## 16. Reporting Flow

### Surefire

Generated automatically by Maven Surefire:

```text
target/surefire-reports
```

### Allure

Generated by:

```bash
mvn allure:report
```

Output:

```text
target/site/allure-maven-plugin/index.html
```

### Extent

Generated during TestNG run:

```text
target/extent-reports/extent-report.html
```

### Markdown Summary

Generated by:

```bash
python3 .github/scripts/surefire_summary.py api-smoke local
```

Output:

```text
github-step-summary.md
```

---

## 17. Docker Flow

```text
docker build -t api-automation-tests .
  |
  v
Dockerfile
  |
  ├── uses Maven + Java 17 image
  ├── creates non-root appuser
  ├── downloads Maven dependencies
  └── copies framework
```

Run:

```bash
docker run --rm api-automation-tests
```

Mounted reports:

```bash
docker run --rm \
  -v "$PWD/docker-test-output:/workspace/target" \
  api-automation-tests \
  mvn clean test -Papi-smoke -Denv=local
```

---

## 18. Complete Method Call Example

Test:

```java
createBookingWithValidPayloadShouldSucceed()
```

Call stack:

```text
BookingCrudTests.createBookingWithValidPayloadShouldSucceed()
  |
  ├── BookingTestDataFactory.validBooking()
  |
  ├── BookingService.createBooking()
  |     |
  |     └── BookingApiClient.createBooking()
  |           |
  |           └── GenericApiClient.post()
  |                 |
  |                 ├── ApiSpecFactory.getRequestSpec()
  |                 |     ├── RequestSpecificationFactory.createBaseRequestSpecification()
  |                 |     └── addFilters()
  |                 |
  |                 └── RestAssured.given().spec(...).body(...).post("/booking")
  |
  ├── ApiAssertions.assertStatusCode()
  ├── response.as(BookingResponse.class)
  ├── BookingAssertions.assertCreateBookingResponseValid()
  ├── BookingAssertions.assertBookingResponseMatchesRequest()
  ├── TestDataManager.registerBookingId()
  └── SchemaValidator.validateResponseAgainstClasspathSchema()
```
