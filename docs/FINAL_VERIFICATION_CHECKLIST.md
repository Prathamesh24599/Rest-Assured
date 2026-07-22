# Final Verification Checklist

Use this checklist before pushing or releasing the framework.

---

## 1. Compile and Dependency Check

Run:

```bash
mvn clean test -Papi-smoke -Denv=local -DskipTests=false
```

Expected:

```text
project compiles
smoke tests execute
target/surefire-reports generated
```

---

## 2. Smoke Suite

Run:

```bash
mvn clean test -Papi-smoke -Denv=local
```

Expected:

```text
auth smoke passes
booking smoke passes
health/performance smoke passes
```

---

## 3. CRUD Suite

Run:

```bash
mvn clean test -Papi-crud -Denv=local
```

Expected:

```text
create booking passes
get booking passes
update booking passes
patch booking passes
delete booking passes
data cleanup passes
```

---

## 4. Contract Suite

Run:

```bash
mvn clean test -Papi-contract -Denv=local
```

Expected:

```text
JSON schemas validate
auth schema validates
booking schema validates
booking list schema validates
```

Optional OpenAPI validation:

```bash
mvn clean test -Papi-contract -Denv=local -Dopenapi.validation.enabled=true
```

---

## 5. Negative Suite

Run:

```bash
mvn clean test -Papi-negative -Denv=local
```

Expected:

```text
invalid ID tests pass
invalid token tests pass
malformed JSON tests pass
invalid payload tests pass
```

---

## 6. Regression Suite

Run:

```bash
mvn clean test -Papi-regression -Denv=local
```

Expected:

```text
full stable regression passes
timing artifacts generated
failure artifacts generated only for failures
```

---

## 7. Parallel Regression Suite

Run:

```bash
mvn clean test -Papi-regression-parallel -Denv=local
```

Expected:

```text
parallel execution works
ThreadLocal context works
test data registry remains safe
timing collector remains safe
```

---

## 8. GitHub Summary Script

Run after any test suite:

```bash
python3 .github/scripts/surefire_summary.py api-regression local
```

Expected:

```text
github-step-summary.md generated
test counts visible
slowest tests visible
API timing by endpoint visible
API timing trend section visible
```

---

## 9. Allure Report

Run:

```bash
mvn allure:report
```

Expected:

```text
target/site/allure-maven-plugin/index.html exists
environment.properties exists
categories.json exists
failed tests contain API failure attachments
```

---

## 10. Extent Report

After test execution, check:

```text
target/extent-reports/extent-report.html
```

Expected:

```text
Extent report exists
test status is recorded
test categories are recorded
```

---

## 11. API Timing Artifacts

Check:

```text
target/api-timing/api-timing.json
target/api-timing/slow-api-requests.json
target/api-timing/endpoint-timing.json
```

Expected:

```text
all API calls are recorded
slow calls are recorded if threshold exceeded
endpoint summary is generated
```

---

## 12. Failure Artifact Test

Temporarily fail one assertion.

Run:

```bash
mvn clean test -Papi-smoke -Denv=local
```

Expected:

```text
target/api-failures/<test>.md exists
Allure attachment exists
request headers are masked
response headers are masked
request body is masked
response body is masked
URI query params are masked
```

Restore the assertion after validation.

---

## 13. Docker Build

Run:

```bash
docker build -t api-automation-tests .
```

Expected:

```text
image builds successfully
dependencies resolve
non-root user exists
```

---

## 14. Docker Run

Run:

```bash
docker run --rm api-automation-tests
```

Expected:

```text
smoke suite runs inside container
```

---

## 15. Docker Mounted Reports

Run:

```bash
mkdir -p docker-test-output

docker run --rm \
  -v "$PWD/docker-test-output:/workspace/target" \
  api-automation-tests \
  mvn clean test allure:report -Papi-smoke -Denv=local
```

Expected:

```text
docker-test-output/surefire-reports exists
docker-test-output/allure-results exists
docker-test-output/site/allure-maven-plugin exists
```

---

## 16. WireMock Mock Execution

Run:

```bash
docker compose -f docker-compose.mock.yml up --build --abort-on-container-exit
```

Expected:

```text
wiremock starts
mock smoke tests pass
reports are written to docker-test-output
```

---

## 17. Pact Consumer Tests

Run:

```bash
mvn test -Ppact-consumer
```

Expected:

```text
consumer pact test passes
pact file generated under target/pacts or build output
```

---

## 18. Pact Provider Tests

Run:

```bash
mvn test -Ppact-provider
```

Expected:

```text
provider verification runs
provider base URI is configurable
```

---

## 19. Gatling Smoke Load Test

Run:

```bash
mvn gatling:test -Dgatling.simulationClass=performance.RestfulBookerSimulation
```

Expected:

```text
Gatling simulation runs
reports are generated under target/gatling
```

---

## 20. k6 Smoke Load Test

If k6 is installed:

```bash
k6 run performance/k6/smoke-load.js
```

Expected:

```text
thresholds pass
/ping and /booking checks pass
```

---

## 21. Python Scripts Syntax Check

Run:

```bash
python3 -m py_compile scripts/*.py
python3 -m py_compile .github/scripts/surefire_summary.py
```

Expected:

```text
all Python scripts compile
```

---

## 22. Full Local Verification

Run:

```bash
chmod +x scripts/verify-framework.sh
./scripts/verify-framework.sh
```

Expected:

```text
all core verification steps pass
```

---

## 23. GitHub Actions Verification

Manually run:

```text
API Tests
Publish Docker Image
Publish Allure Report to GitHub Pages
Flaky Test Analysis
Quality Scorecard
```

Expected:

```text
workflows start successfully
required secrets are present
artifacts are uploaded
```

---

## 24. Do Not Commit Generated Files

Before commit:

```bash
git status
```

Do not commit:

```text
target/
docker-test-output/
github-step-summary.md
.ci-history/
*.log
```

---

## 25. Final Commit

Run:

```bash
git add .
git status
git commit -m "Create enterprise REST Assured API automation framework"
git push
