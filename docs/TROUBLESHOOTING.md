# Troubleshooting Guide

## 1. Maven Build Fails

### Symptom

```text
Dependency resolution failed
Compilation failure
Plugin not found
```

### Fix

Run:

```bash
mvn -U clean test -Papi-smoke -Denv=local
```

Check:

```text
Java 17 is installed
Maven 3.9+ is installed
pom.xml dependency versions are valid
network can reach Maven Central
```

---

## 2. TestNG Suite XML Not Found

### Symptom

```text
Suite file src/test/resources/suites/... does not exist
```

### Fix

Check Maven profile in `pom.xml`.

Example:

```xml
<suiteXmlFile>src/test/resources/suites/testng-api-smoke.xml</suiteXmlFile>
```

---

## 3. Required Config Validation Fails

### Symptom

```text
Required API configuration is invalid
```

### Fix

Check:

```text
api.base.uri
api.auth.username
api.auth.password
env
```

Run with overrides:

```bash
mvn clean test -Papi-smoke \
  -Denv=local \
  -Dapi.base.uri=https://restful-booker.herokuapp.com \
  -Dapi.auth.username=admin \
  -Dapi.auth.password=password123
```

---

## 4. API Health Check Fails

### Symptom

```text
API health check failed
```

### Fix

Check:

```text
base URI is reachable
/ping endpoint is working
expected status is correct
network is available
```

Disable temporarily:

```bash
mvn clean test -Papi-smoke -Dapi.health.check.enabled=false
```

---

## 5. Authentication Token Not Created

### Symptom

```text
Authentication token was not created
```

### Fix

Check:

```text
api.auth.username
api.auth.password
/auth endpoint
response body
```

Run auth test only from IDE or suite:

```bash
mvn clean test -Papi-smoke -Denv=local
```

---

## 6. Update/Delete Returns 403

### Cause

Authenticated endpoints require valid token cookie.

### Fix

Check:

```text
TokenManager creates token
AuthService works
ApiSpecFactory.getAuthenticatedRequestSpec() adds cookie
credentials are valid
```

---

## 7. Allure Results Missing

### Symptom

```text
target/allure-results does not exist
```

### Fix

Check:

```text
allure-testng dependency exists
allure.properties exists
io.qameta.allure.testng.AllureTestNg listener is registered
tests actually ran
```

Generate report:

```bash
mvn allure:report
```

---

## 8. Allure Attachments Missing

### Cause

Attachments appear only on failed tests with captured API exchanges.

### Fix

Check:

```text
test actually failed
test made API calls through ApiSpecFactory
ApiExchangeCaptureFilter is attached
TestMethodContextListener is registered
allure.attach.api.exchanges.enabled=true
```

---

## 9. Extent Report Missing

### Symptom

```text
target/extent-reports/extent-report.html missing
```

### Fix

Check:

```text
ExtentTestListener is registered
ExtentManager creates target/extent-reports
tests actually started
```

---

## 10. API Timing Missing

### Symptom

```text
target/api-timing/api-timing.json missing
```

### Fix

Check:

```text
api.timing.enabled=true
ApiTimingFilter is attached
ApiTimingReportListener is registered
tests made API requests through service/client layer
```

---

## 11. Slow API Request Fails Test

### Cause

```text
api.timing.fail.on.slow.request=true
```

### Fix

Disable failure mode:

```bash
mvn clean test -Papi-smoke -Dapi.timing.fail.on.slow.request=false
```

Or increase threshold:

```bash
mvn clean test -Papi-smoke -Dapi.timing.slow.threshold.ms=5000
```

---

## 12. Request/Response Logs Leak Sensitive Data

### Fix

Check that requests use framework filters:

```text
ApiSpecFactory
ApiLoggingFilter
SensitiveUriMasker
SensitiveHeaderMasker
SensitiveBodyMasker
```

Do not call:

```java
RestAssured.given()
```

directly from tests.

---

## 13. JSON Schema Validation Fails

### Fix

Check:

```text
response actually matches expected schema
schema file path is correct
schema is under src/test/resources/schemas
types are correct
required fields are correct
```

---

## 14. OpenAPI Validation Fails

### Cause

OpenAPI spec does not match actual API.

### Fix

Check:

```text
openapi.validation.enabled
openapi.spec.path
actual endpoint status code
actual response schema
OpenAPI response definitions
```

Disable temporarily:

```bash
mvn clean test -Papi-contract -Dopenapi.validation.enabled=false
```

---

## 15. Retry Does Not Happen

### Cause

Only infrastructure failures are retried.

### Fix

Expected retryable issues:

```text
timeout
connection refused
connection reset
UnknownHost
SSL
network unreachable
```

Not retried:

```text
AssertionError
status mismatch
schema validation error
business failure
```

---

## 16. Docker Build Fails

### Fix

Run:

```bash
docker build --no-cache -t api-automation-tests .
```

Check:

```text
Docker is running
pom.xml resolves dependencies
Dockerfile uses Java 17 image
```

---

## 17. Docker Files Are Root-owned

### Fix

Build with UID/GID:

```bash
docker build \
  --build-arg USER_ID="$(id -u)" \
  --build-arg GROUP_ID="$(id -g)" \
  -t api-automation-tests .
```

Run:

```bash
mkdir -p docker-test-output

docker run --rm \
  -v "$PWD/docker-test-output:/workspace/target" \
  api-automation-tests
```

---

## 18. WireMock Tests Fail

### Fix

Run:

```bash
docker compose -f docker-compose.mock.yml up --build --abort-on-container-exit
```

Check:

```text
wiremock service is running
config-mock.properties base URI is http://wiremock:8080
mappings exist under wiremock/mappings
```

---

## 19. GitHub Summary Missing

### Fix

Run locally:

```bash
python3 .github/scripts/surefire_summary.py api-smoke local
```

Check:

```text
target/surefire-reports exists
TEST-*.xml files exist
```

---

## 20. Jenkins Credentials Missing

### Fix

Create Jenkins credentials:

```text
api-base-uri
api-auth-username
api-auth-password
```

---

## 21. Pact Tests Fail

### Fix

Check:

```text
Pact Broker URL/token
consumer pact generated
provider base URI
provider state setup if needed
```

---

## 22. k6 Load Test Fails

### Fix

Check:

```text
API_BASE_URI
endpoint availability
thresholds
public API rate limits
```

---

## 23. ZAP Scan Fails

### Fix

Check:

```text
target URL is reachable
scan rules are tuned
baseline warnings are expected
```

---

## 24. Quality Scorecard Empty

### Fix

Check:

```text
config/service-ownership.json exists
target/flaky-tests.json exists if flaky data needed
.ci-history/endpoint-timing-current.json exists if timing data needed
```

---

## 25. Notification Not Sent

### Fix

Check:

```text
SLACK_WEBHOOK_DEFAULT or routed webhook secret exists
config/notification-routing.json route matches
workflow passes env vars to script
```
