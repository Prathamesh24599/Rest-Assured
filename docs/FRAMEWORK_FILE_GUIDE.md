# Framework File Guide

This document explains every major file category in the framework.

---

## Root Files

### `pom.xml`

Purpose:

```text
Maven dependencies, plugins, profiles, Java version, Surefire config, Allure plugin.
```

Called by:

```text
mvn clean test
GitHub Actions
Jenkins
Docker
```

Common mistakes:

```text
wrong suiteXmlFile path
missing dependency version
using Java version incompatible with dependencies
```

---

### `testng.xml`

Purpose:

```text
Default TestNG suite.
```

Responsibilities:

```text
register listeners
select test groups
run packages
```

---

### `Dockerfile`

Purpose:

```text
Build Docker image for framework execution.
```

Responsibilities:

```text
install Java/Maven base
create non-root user
copy framework
cache dependencies
run default smoke suite
```

---

### `docker-compose.yml`

Purpose:

```text
Run tests locally in Docker.
```

---

### `docker-compose.mock.yml`

Purpose:

```text
Run framework against WireMock.
```

---

### `Jenkinsfile`

Purpose:

```text
Jenkins CI pipeline alternative.
```

---

## Config Files

### `config.properties`

Purpose:

```text
Default framework config.
```

### `config-local.properties`

Purpose:

```text
Local environment overrides.
```

### `config-qa.properties`

Purpose:

```text
QA environment overrides.
```

### `config-stage.properties`

Purpose:

```text
Stage environment overrides.
```

### `config-mock.properties`

Purpose:

```text
WireMock environment overrides.
```

### `application.properties`

Purpose:

```text
Framework metadata.
```

---

## Suite XML Files

### `testng-api-smoke.xml`

Runs:

```text
smoke group
```

### `testng-api-crud.xml`

Runs:

```text
crud group
```

### `testng-api-contract.xml`

Runs:

```text
contract group
```

### `testng-api-negative.xml`

Runs:

```text
negative group
```

### `testng-api-regression.xml`

Runs:

```text
regression group
```

### `testng-api-regression-parallel.xml`

Runs:

```text
regression group in parallel
```

---

## Constants Package

### `ConfigKeys.java`

Purpose:

```text
all config key constants
```

### `ApiConstants.java`

Purpose:

```text
framework defaults
```

### `ApiTestGroups.java`

Purpose:

```text
TestNG group names
```

### `Endpoints.java`

Purpose:

```text
API endpoint paths
```

### `Routes.java`

Purpose:

```text
semantic endpoint route aliases
```

### `HeaderNames.java`

Purpose:

```text
header constants
```

### `HttpStatusCodes.java`

Purpose:

```text
status code constants
```

### `ErrorMessages.java`

Purpose:

```text
shared failure messages
```

---

## Config Package

### `ConfigManager.java`

Purpose:

```text
resolve configuration using override priority
```

Who calls it:

```text
almost all config-aware classes
```

### `RequiredConfigValidator.java`

Purpose:

```text
validate required config before suite
```

### `EnvironmentManager.java`

Purpose:

```text
environment helper methods
```

### `ApiTimingConfig.java`

Purpose:

```text
timing config helper
```

### `OpenApiValidationConfig.java`

Purpose:

```text
OpenAPI validation config helper
```

---

## Base Package

### `RequestSpecificationFactory.java`

Purpose:

```text
build base and authenticated request specifications
```

### `ResponseSpecificationFactory.java`

Purpose:

```text
build reusable response specifications
```

### `ApiSpecFactory.java`

Purpose:

```text
attach framework filters and return ready request specs
```

### `ApiClient.java`

Purpose:

```text
static generic HTTP methods
```

### `BaseTest.java`

Purpose:

```text
suite initialization support for tests
```

---

## Client Package

### `GenericApiClient.java`

Purpose:

```text
generic HTTP client methods
```

### `AuthApiClient.java`

Purpose:

```text
/auth endpoint methods
```

### `BookingApiClient.java`

Purpose:

```text
/booking endpoint methods
```

---

## Services Package

### `AuthService.java`

Purpose:

```text
business-readable auth actions
```

### `BookingService.java`

Purpose:

```text
business-readable booking actions
```

### `HealthService.java`

Purpose:

```text
health endpoint action
```

---

## Models Package

### `AuthRequest.java`

Purpose:

```text
/auth request model
```

### `AuthResponse.java`

Purpose:

```text
/auth response model
```

### `Booking.java`

Purpose:

```text
booking request/response model
```

### `BookingDates.java`

Purpose:

```text
nested booking date model
```

### `BookingResponse.java`

Purpose:

```text
create booking response model
```

### `PartialBookingUpdateRequest.java`

Purpose:

```text
PATCH request model
```

---

## Data Package

### `AuthTestDataFactory.java`

Purpose:

```text
auth payload creation
```

### `BookingTestDataFactory.java`

Purpose:

```text
booking payload creation
```

### `TestDataManager.java`

Purpose:

```text
track created booking IDs for cleanup
```

### `TestDataSeedManager.java`

Purpose:

```text
track seeded enterprise data for cleanup
```

---

## Filters Package

### `RequestCorrelationFilter.java`

Purpose:

```text
ensure X-Correlation-Id exists
```

### `ApiLoggingFilter.java`

Purpose:

```text
safe request/response logging
```

### `ApiTimingFilter.java`

Purpose:

```text
API timing capture
```

### `ApiExchangeCaptureFilter.java`

Purpose:

```text
request/response capture for failed tests
```

---

## Listeners Package

### `ApiSuiteListener.java`

Purpose:

```text
suite config validation, health check, token/timing reset
```

### `TestMethodContextListener.java`

Purpose:

```text
test method context and failure artifact handling
```

### `ApiTimingReportListener.java`

Purpose:

```text
write timing artifacts after suite
```

### `TestDataCleanupListener.java`

Purpose:

```text
delete created booking data
```

### `TestDataSeedListener.java`

Purpose:

```text
cleanup seeded test data
```

### `AllureEnvironmentListener.java`

Purpose:

```text
write Allure environment file
```

### `AllureCategoriesListener.java`

Purpose:

```text
write Allure categories
```

### `ExtentTestListener.java`

Purpose:

```text
create Extent report test entries
```

### `RetryAnnotationTransformer.java`

Purpose:

```text
attach retry analyzer globally
```

---

## Retry Package

### `InfrastructureFailureDetector.java`

Purpose:

```text
detect retryable infrastructure failures
```

### `InfrastructureRetryAnalyzer.java`

Purpose:

```text
retry only infrastructure failures
```

---

## Timing Package

### `ApiTimingEntry.java`

Purpose:

```text
one timing measurement
```

### `ApiTimingCollector.java`

Purpose:

```text
thread-safe timing collection
```

### `ApiTimingFileWriter.java`

Purpose:

```text
write timing JSON artifacts
```

### `ApiTimingAggregator.java`

Purpose:

```text
aggregate endpoint timings
```

### `EndpointTimingStats.java`

Purpose:

```text
endpoint timing summary DTO
```

---

## Capture Package

### `ApiExchange.java`

Purpose:

```text
captured request/response exchange
```

### `ApiExchangeCollector.java`

Purpose:

```text
thread-local exchange collection
```

### `ApiExchangeMarkdownFormatter.java`

Purpose:

```text
format exchange details as Markdown
```

### `ApiFailureArtifactWriter.java`

Purpose:

```text
write target/api-failures/<test>.md
```

---

## Reporting Package

### `AllureApiAttachmentWriter.java`

Purpose:

```text
attach API failure details to Allure
```

### `AllureEnvironmentWriter.java`

Purpose:

```text
write Allure environment.properties
```

### `AllureCategoriesWriter.java`

Purpose:

```text
write Allure categories.json
```

### `ExtentManager.java`

Purpose:

```text
create ExtentReports instance
```

### `ExtentReportLogger.java`

Purpose:

```text
thread-local Extent test logging
```

---

## Utils Package

### `JsonUtils.java`

Purpose:

```text
JSON serialization/deserialization
```

### `CsvUtility.java`

Purpose:

```text
CSV test data loading
```

### `ExcelUtility.java`

Purpose:

```text
Excel test data loading
```

### `FileUtility.java`

Purpose:

```text
file and classpath resource IO
```

### `DateUtility.java`

Purpose:

```text
API date formatting/parsing
```

### `RandomDataGenerator.java`

Purpose:

```text
random and edge-case data generation
```

### `SensitiveUriMasker.java`

Purpose:

```text
mask sensitive query params
```

### `SensitiveHeaderMasker.java`

Purpose:

```text
mask sensitive headers
```

### `SensitiveBodyMasker.java`

Purpose:

```text
mask sensitive body fields
```

---

## Tests Package

### `AuthTests.java`

Purpose:

```text
authentication tests
```

### `BookingCrudTests.java`

Purpose:

```text
booking CRUD tests
```

### `BookingLifecycleE2ETests.java`

Purpose:

```text
full create-read-update-patch-delete lifecycle
```

### `BookingContractTests.java`

Purpose:

```text
JSON schema contract validation
```

### `BookingNegativeTests.java`

Purpose:

```text
invalid payload, invalid ID, invalid token tests
```

### `BookingSecurityTests.java`

Purpose:

```text
security payload tests
```

### `BookingSerializationTests.java`

Purpose:

```text
POJO serialization/deserialization tests
```

### `BookingPerformanceSmokeTests.java`

Purpose:

```text
basic response time checks
```

### `ConcurrencyTests.java`

Purpose:

```text
parallel booking creation/framework thread safety
```

---

## CI/CD Files

### `.github/scripts/surefire_summary.py`

Purpose:

```text
parse Surefire XML and timing JSON into GitHub Markdown summary
```

### `.github/workflows/api-tests.yml`

Purpose:

```text
main API CI workflow
```

### `.github/workflows/docker-publish.yml`

Purpose:

```text
multi-arch Docker publish workflow
```

### `.github/workflows/allure-pages.yml`

Purpose:

```text
publish Allure to GitHub Pages
```

### `.github/workflows/release.yml`

Purpose:

```text
release automation
```

### `.github/workflows/zap-security-scan.yml`

Purpose:

```text
OWASP ZAP baseline scan
```

### `.github/workflows/k6-load-tests.yml`

Purpose:

```text
k6 load tests
```

---

## Common File-level Mistakes

```text
placing endpoint strings in tests
placing credentials in code
calling RestAssured directly from tests
forgetting listener registration
forgetting cleanup registration
forgetting TestNG groups
forgetting schema files
committing generated target files
```
