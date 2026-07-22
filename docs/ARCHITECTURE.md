# Framework Architecture

## 1. Overview

This repository is an enterprise-level REST Assured API automation framework built using:

```text
Java
REST Assured
TestNG
Maven
Jackson
Lombok
Log4j2
Extent Reports
Allure Reports
Apache POI
JSON Schema Validation
OpenAPI Validation
Pact
Docker
GitHub Actions
WireMock
k6
Gatling
OWASP ZAP
```

The framework is designed for:

```text
functional API testing
negative API testing
contract validation
authentication testing
security payload testing
schema validation
POJO serialization/deserialization
data-driven testing
parallel execution
CI/CD execution
API performance visibility
reporting
Docker execution
enterprise quality platform workflows
```

---

## 2. High-level Architecture

```text
TestNG Suite XML
        |
        v
TestNG Listeners
        |
        v
BaseTest / Suite Initialization
        |
        v
Configuration Manager
        |
        v
Service Layer
        |
        v
API Client Layer
        |
        v
REST Assured Specification Factory
        |
        v
Filters
  - Correlation
  - Logging
  - Timing
  - OpenAPI Validation
  - API Exchange Capture
        |
        v
HTTP Request
        |
        v
API Response
        |
        v
Assertions / Schema Validation / POJO Deserialization
        |
        v
Reports / Logs / Artifacts
```

---

## 3. Package Structure

```text
api.assertions
api.base
api.capture
api.client
api.config
api.constants
api.context
api.data
api.data.seed
api.exceptions
api.filters
api.health
api.listeners
api.manager
api.models
api.reporting
api.retry
api.schema
api.services
api.tests
api.timing
api.utils
pact.consumer
pact.provider
performance
```

---

## 4. Layer Responsibilities

### 4.1 Test Layer

Package:

```text
api.tests
```

Responsibilities:

```text
write readable test cases
call service methods
assert status codes
validate business behavior
validate schemas
register cleanup data
```

Tests should not:

```text
hardcode base URI
hardcode credentials
use raw RestAssured.given()
duplicate endpoint strings
duplicate assertion logic
```

---

### 4.2 Service Layer

Package:

```text
api.services
```

Responsibilities:

```text
provide business-readable API actions
add Allure @Step annotations
delegate to API clients
hide low-level request details
```

Example:

```java
BookingService.createBooking(booking)
BookingService.getBookingById(id)
BookingService.deleteBooking(id)
```

---

### 4.3 API Client Layer

Package:

```text
api.client
```

Responsibilities:

```text
map domain operations to endpoints
call generic API methods
support raw JSON for negative testing
support invalid-token flows
```

---

### 4.4 Base Layer

Package:

```text
api.base
```

Responsibilities:

```text
create request specifications
create response specifications
attach filters
provide generic API execution helpers
initialize base test lifecycle
```

---

### 4.5 Configuration Layer

Package:

```text
api.config
```

Responsibilities:

```text
load config.properties
load environment-specific properties
resolve system properties
resolve environment variables
validate required config
provide typed getters
```

Resolution order:

```text
1. Java system property
2. Environment variable
3. Environment-specific config file
4. Common config.properties
```

---

### 4.6 Constants Layer

Package:

```text
api.constants
```

Responsibilities:

```text
centralize config keys
centralize endpoints
centralize TestNG group names
centralize headers
centralize status codes
centralize error messages
```

---

### 4.7 Filters Layer

Package:

```text
api.filters
```

Responsibilities:

```text
add request correlation IDs
log requests and responses safely
capture request and response details
record API timing
apply OpenAPI validation
```

Filter order:

```text
RequestCorrelationFilter
ApiLoggingFilter
ApiTimingFilter
OpenApiValidationFilter
ApiExchangeCaptureFilter
```

---

### 4.8 Reporting Layer

Package:

```text
api.reporting
```

Responsibilities:

```text
create Extent report
write Allure environment metadata
write Allure categories
attach failed API exchanges to Allure
log Extent test status
```

---

### 4.9 Timing Layer

Package:

```text
api.timing
```

Responsibilities:

```text
collect per-request timing
detect slow API calls
write timing JSON artifacts
aggregate endpoint timing
calculate p50/p90/p95
```

---

### 4.10 Capture Layer

Package:

```text
api.capture
```

Responsibilities:

```text
capture API request/response exchanges
format failure details as Markdown
write failed test API artifacts
support Allure attachments
```

---

### 4.11 Retry Layer

Package:

```text
api.retry
```

Responsibilities:

```text
detect infrastructure failures
retry only transient failures
avoid retrying assertion failures
```

---

### 4.12 Data Layer

Package:

```text
api.data
api.data.seed
```

Responsibilities:

```text
generate test data
load CSV/JSON data
track created booking IDs
seed data through enterprise seed APIs
cleanup created/seeded test data
```

---

## 5. Class Diagram — Text View

```text
BaseTest
  └── extended by API test classes

Test Classes
  ├── call AuthService
  ├── call BookingService
  ├── use ApiAssertions
  ├── use BookingAssertions
  └── use SchemaValidator

AuthService
  └── AuthApiClient
        └── GenericApiClient
              └── ApiSpecFactory
                    ├── RequestSpecificationFactory
                    ├── ApiLoggingFilter
                    ├── ApiTimingFilter
                    ├── ApiExchangeCaptureFilter
                    └── OpenApiValidationFilter

BookingService
  └── BookingApiClient
        └── GenericApiClient
              └── ApiSpecFactory

ApiSuiteListener
  ├── ConfigManager
  ├── RequiredConfigValidator
  ├── TokenManager
  ├── ApiTimingCollector
  └── ApiHealthCheckValidator

TestMethodContextListener
  ├── TestExecutionContext
  ├── ApiExchangeCollector
  ├── ApiFailureArtifactWriter
  └── AllureApiAttachmentWriter

ApiTimingReportListener
  ├── ApiTimingCollector
  └── ApiTimingFileWriter
```

---

## 6. Sequence Diagram — Request Flow

```text
Test Method
  |
  | calls
  v
BookingService.createBooking()
  |
  | delegates
  v
BookingApiClient.createBooking()
  |
  | delegates
  v
GenericApiClient.post()
  |
  | gets spec
  v
ApiSpecFactory.getRequestSpec()
  |
  | attaches filters
  v
REST Assured Request
  |
  | passes through filters
  v
RequestCorrelationFilter
  |
  v
ApiLoggingFilter
  |
  v
ApiTimingFilter
  |
  v
OpenApiValidationFilter
  |
  v
ApiExchangeCaptureFilter
  |
  v
HTTP API
  |
  v
Response
  |
  | returns through filters
  v
Test Method
  |
  | validates
  v
Assertions + SchemaValidator + POJO Deserialization
```

---

## 7. Reporting Flow

```text
TestNG starts test
  |
  v
ExtentTestListener creates ExtentTest
  |
  v
Allure TestNG listener starts Allure test
  |
  v
Test executes API requests
  |
  v
If test fails:
  |
  v
TestMethodContextListener
  ├── writes target/api-failures/<test>.md
  └── attaches API failure details to Allure
  |
  v
ApiTimingReportListener writes timing artifacts
  |
  v
ExtentTestListener flushes report
  |
  v
Allure report generated by mvn allure:report
```

---

## 8. Configuration Flow

```text
ConfigManager.getProperty(key)
  |
  | checks
  v
System.getProperty(key)
  |
  | fallback
  v
System.getenv(KEY_AS_ENV_VAR)
  |
  | fallback
  v
config-{env}.properties
  |
  | fallback
  v
config.properties
  |
  | fallback
  v
default value
```

Example:

```text
api.base.uri -> API_BASE_URI
api.auth.username -> API_AUTH_USERNAME
api.timing.slow.threshold.ms -> API_TIMING_SLOW_THRESHOLD_MS
```

---

## 9. Retry Flow

```text
Test fails
  |
  v
InfrastructureRetryAnalyzer.retry()
  |
  v
InfrastructureFailureDetector checks throwable cause chain
  |
  ├── if timeout/network/SSL/DNS issue: retry
  └── if assertion/functional issue: do not retry
```

---

## 10. Exception Flow

```text
ConfigException
  └── invalid or missing configuration

SchemaValidationException
  └── JSON schema validation failure

TestDataException
  └── invalid test data or seed API issue

ApiFrameworkException
  └── generic framework-level failure
```

---

## 11. Test Data Flow

```text
TestDataProviders
  ├── reads CSV through CsvUtility
  ├── reads JSON through JsonUtils
  └── creates Booking objects through BookingTestDataFactory

BookingTestDataFactory
  ├── creates valid payloads
  ├── creates boundary payloads
  ├── creates security payloads
  └── creates partial update payloads

TestDataManager
  ├── registers created booking IDs
  └── cleanup listener deletes them after suite
```

---

## 12. Authentication Flow

```text
Authenticated request needed
  |
  v
ApiSpecFactory.getAuthenticatedRequestSpec()
  |
  v
TokenManager.getToken()
  |
  ├── if token exists: return cached token
  └── if token missing:
        AuthenticationManager.createToken()
          -> AuthService.createToken()
          -> AuthApiClient
          -> /auth
```

---

## 13. Design Patterns Used

| Pattern | Usage |
|---|---|
| Singleton | `ConfigManager`, `ExtentManager`, `TokenManager` cache |
| Factory | `RequestSpecificationFactory`, `ResponseSpecificationFactory`, data factories |
| Builder | Lombok builders for request models |
| Facade | Service layer over API clients |
| Strategy | Retry analyzer / infrastructure failure detector |
| Observer | TestNG listeners |
| DTO | Models, timing entries, API exchanges |
| Utility | JSON, CSV, Excel, File, Date, Masking utilities |

---

## 14. SOLID Principles

### Single Responsibility

Each class has one clear job:

```text
ConfigManager -> resolve config
ApiTimingFilter -> record request timing
SchemaValidator -> validate schema
BookingService -> booking business API actions
```

### Open/Closed

New APIs can be added by adding new clients/services/tests without modifying existing framework internals.

### Liskov Substitution

Test classes extend `BaseTest` without changing base behavior.

### Interface Segregation

TestNG listener interfaces are implemented only where needed.

### Dependency Inversion

Tests depend on service abstractions instead of raw REST Assured calls.

---

## 15. Scalability

The framework scales by:

```text
adding more service classes
adding more API clients
adding more suite XML files
adding more data providers
adding more schema files
running suites in parallel
publishing Docker images
storing metrics externally
```

---

## 16. Maintainability

Maintainability is achieved through:

```text
centralized config
centralized endpoints
centralized assertions
centralized data factories
centralized utilities
listener-based lifecycle
service/client separation
clear reports and artifacts
```

---

## 17. Extensibility

To add a new API module:

```text
1. Add constants
2. Add models
3. Add client
4. Add service
5. Add schema
6. Add data factory
7. Add tests
8. Add suite group if needed
```

No framework internals should need major changes.

---

## 18. Advantages

```text
enterprise-grade structure
CI/CD ready
reporting rich
parallel-safe
secure logging
failure artifacts
performance visibility
contract validation
Docker-ready
mock-server ready
quality platform extensions
```

