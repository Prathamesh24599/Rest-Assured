# REST Assured Enterprise API Automation Framework

A production-ready Java REST API automation framework built with REST Assured, TestNG, Maven, Jackson, Lombok, Log4j2, Extent Reports, Allure Reports, Apache POI, JSON Schema Validation, OpenAPI validation, Docker, GitHub Actions, Pact, k6, Gatling, WireMock, OWASP ZAP, and enterprise CI/CD integrations.

---

## Project Overview

This framework is designed as a complete enterprise API quality engineering platform.

It supports:

```text
functional API testing
negative API testing
contract testing
consumer-driven contract testing
schema validation
OpenAPI validation
security payload testing
performance smoke testing
load testing
synthetic monitoring
test data cleanup
test data seeding
service virtualization
Docker execution
CI/CD reporting
Allure reporting
Extent reporting
GitHub Pages report publishing
quality scorecards
central dashboard support
Slack/Teams notifications
```

The default API under test is:

```text
https://restful-booker.herokuapp.com
```

---

## Tech Stack

```text
Java 17
Maven
REST Assured
TestNG
Jackson
Lombok
Log4j2
Extent Reports
Allure Reports
Apache POI
JSON Schema Validator
OpenAPI Validator
Pact
k6
Gatling
WireMock
Docker
GitHub Actions
Jenkins
OWASP ZAP
```

---

## API Coverage

Main Restful Booker endpoints:

```text
GET    /ping
POST   /auth
GET    /booking
POST   /booking
GET    /booking/{id}
PUT    /booking/{id}
PATCH  /booking/{id}
DELETE /booking/{id}
```

---

## Folder Structure

```text
src/test/java/api
├── assertions
├── base
├── capture
├── client
├── config
├── constants
├── context
├── data
├── exceptions
├── filters
├── health
├── listeners
├── manager
├── models
├── reporting
├── retry
├── schema
├── services
├── tests
├── timing
└── utils
```

Additional platform folders:

```text
.github/workflows
.github/scripts
scripts
docs
wiremock
performance
synthetics
chaos
canary
dashboard
config
```

---

## Prerequisites

Install:

```text
Java 17+
Maven 3.9+
Git
Docker
Python 3.11+
```

Optional:

```text
Allure CLI
kubectl
Argo Rollouts CLI
k6
Gatling
```

---

## Installation

Clone repository:

```bash
git clone https://github.com/Prathamesh24599/Rest-Assured.git
cd rest-assured-enterprise-framework
```

Install dependencies:

```bash
mvn dependency:resolve
```

---

## Configuration

Default config:

```text
src/test/resources/config.properties
```

Environment configs:

```text
src/test/resources/config-local.properties
src/test/resources/config-qa.properties
src/test/resources/config-stage.properties
src/test/resources/config-mock.properties
```

Configuration resolution order:

```text
1. Java system property
2. Environment variable
3. Environment-specific config file
4. Common config.properties
```

Example system property override:

```bash
mvn clean test -Papi-smoke -Denv=local -Dapi.base.uri=https://restful-booker.herokuapp.com
```

Example environment variable override:

```bash
API_BASE_URI=https://restful-booker.herokuapp.com mvn clean test -Papi-smoke -Denv=local
```

---

## Execution

Run smoke suite:

```bash
mvn clean test -Papi-smoke -Denv=local
```

Run CRUD suite:

```bash
mvn clean test -Papi-crud -Denv=local
```

Run contract suite:

```bash
mvn clean test -Papi-contract -Denv=local
```

Run negative suite:

```bash
mvn clean test -Papi-negative -Denv=local
```

Run regression suite:

```bash
mvn clean test -Papi-regression -Denv=local
```

Run parallel regression suite:

```bash
mvn clean test -Papi-regression-parallel -Denv=local
```

Run mock smoke suite:

```bash
mvn clean test -Papi-mock-smoke -Denv=mock
```

---

## Reports

### Surefire Reports

```text
target/surefire-reports
```

### Allure Results

```text
target/allure-results
```

Generate Allure report:

```bash
mvn allure:report
```

Open:

```text
target/site/allure-maven-plugin/index.html
```

### Extent Report

```text
target/extent-reports/extent-report.html
```

### API Timing Artifacts

```text
target/api-timing/api-timing.json
target/api-timing/slow-api-requests.json
target/api-timing/endpoint-timing.json
```

### API Failure Artifacts

```text
target/api-failures
```

---

## GitHub-style Summary

Run locally:

```bash
python3 .github/scripts/surefire_summary.py api-smoke local
```

Output:

```text
github-step-summary.md
```

---

## Docker Execution

Build image:

```bash
docker build -t api-automation-tests .
```

Run default smoke suite:

```bash
docker run --rm api-automation-tests
```

Run specific suite:

```bash
docker run --rm api-automation-tests mvn clean test -Papi-regression -Denv=local
```

Persist reports:

```bash
mkdir -p docker-test-output

docker run --rm \
  -v "$PWD/docker-test-output:/workspace/target" \
  api-automation-tests \
  mvn clean test allure:report -Papi-smoke -Denv=local
```

Build with host UID/GID:

```bash
docker build \
  --build-arg USER_ID="$(id -u)" \
  --build-arg GROUP_ID="$(id -g)" \
  -t api-automation-tests .
```

Run with Docker Compose:

```bash
USER_ID="$(id -u)" GROUP_ID="$(id -g)" docker compose up --build --abort-on-container-exit
```

---

## Mock Server Execution

Run with WireMock:

```bash
docker compose -f docker-compose.mock.yml up --build --abort-on-container-exit
```

Mock mappings:

```text
wiremock/mappings
```

Mock config:

```text
src/test/resources/config-mock.properties
```

---

## Pact Contract Testing

Run consumer tests:

```bash
mvn test -Ppact-consumer
```

Run provider verification:

```bash
mvn test -Ppact-provider
```

---

## Gatling Load Test

Run Gatling simulation:

```bash
mvn gatling:test -Dgatling.simulationClass=performance.RestfulBookerSimulation
```

---

## k6 Load Test

Run locally if k6 is installed:

```bash
k6 run performance/k6/smoke-load.js
```

---

## ZAP Security Scan

Run from GitHub Actions:

```text
Actions -> OWASP ZAP Security Scan -> Run workflow
```

---

## Framework Flow

```text
TestNG XML
  |
  v
Listeners
  |
  v
BaseTest / Suite Init
  |
  v
ConfigManager
  |
  v
Service Layer
  |
  v
API Client Layer
  |
  v
ApiSpecFactory
  |
  v
REST Assured Filters
  |
  v
HTTP API
  |
  v
Response
  |
  v
Assertions / Schema Validation
  |
  v
Reports / Logs / Artifacts
```

---

## Adding a New API

Read:

```text
docs/ADD_NEW_API.md
```

Short version:

```text
1. Add endpoint in Endpoints.java
2. Add POJOs
3. Add data factory
4. Add client
5. Add service
6. Add assertions
7. Add schema
8. Add tests
9. Add cleanup if data is created
10. Run suite
```

---

## Adding a New Test Case

Read:

```text
docs/ADD_NEW_TEST_CASE.md
```

Short version:

```text
1. Create or reuse test data
2. Call service method
3. Assert status code
4. Deserialize response
5. Assert business fields
6. Validate schema if needed
7. Register cleanup
8. Run Maven profile
```

---

## Coding Standards

```text
Use service layer in tests
Do not call RestAssured.given() directly in tests
Use POJOs for payloads
Use data factories
Use constants for endpoints/groups/status codes
Use schema validation for contract tests
Register created data for cleanup
Do not commit secrets
Do not commit target/ or reports
Use meaningful test names
Use Allure descriptions for important tests
```

---

## CI/CD

Primary workflow:

```text
.github/workflows/api-tests.yml
```

Other workflows:

```text
docker-publish.yml
allure-pages.yml
release.yml
impact-tests.yml
zap-security-scan.yml
k6-load-tests.yml
pact-contract-tests.yml
quality-scorecard.yml
publish-central-dashboard.yml
chaos-tests.yml
canary-validation.yml
deploy-synthetic-check.yml
flaky-test-analysis.yml
```

---

## Required GitHub Secrets

For normal API tests:

```text
API_BASE_URI
API_AUTH_USERNAME
API_AUTH_PASSWORD
```

For optional integrations:

```text
TEST_DATA_SEED_API_KEY
PERFORMANCE_DB_URL
SLACK_WEBHOOK_DEFAULT
SLACK_WEBHOOK_AUTH
SLACK_WEBHOOK_BOOKING
SLACK_WEBHOOK_RELEASE
SLACK_WEBHOOK_SECURITY
ENV_PROVISIONER_URL
ENV_PROVISIONER_TOKEN
CONTRACT_REGISTRY_URL
CONTRACT_REGISTRY_TOKEN
PACT_BROKER_BASE_URL
PACT_BROKER_TOKEN
ZAP_TARGET_URL
KUBE_CONFIG
```

---

## Troubleshooting

Read:

```text
docs/TROUBLESHOOTING.md
```

Most common checks:

```text
Java 17 installed
Maven dependencies resolve
suite XML exists
listeners registered
config values present
API health check passes
Allure listener exists
tests use service layer
```

---

## Final Verification

Run:

```bash
chmod +x scripts/verify-framework.sh
./scripts/verify-framework.sh
```

This validates:

```text
smoke suite
contract suite
negative suite
regression suite
GitHub-style summary
Allure report
Docker image build
Docker smoke execution
```

---

## License

This framework is designed for professional learning, portfolio use, and enterprise automation architecture reference.
