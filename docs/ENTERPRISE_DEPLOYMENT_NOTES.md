# Enterprise Deployment Notes

This document lists real infrastructure values that must be configured outside source control.

No secrets should be committed to this repository.

---

## 1. GitHub Secrets

Required for normal API test workflows:

```text
API_BASE_URI
API_AUTH_USERNAME
API_AUTH_PASSWORD
```

Recommended default values for Restful Booker learning environment:

```text
API_BASE_URI=https://restful-booker.herokuapp.com
API_AUTH_USERNAME=admin
API_AUTH_PASSWORD=password123
```

---

## 2. Optional Environment-specific API Secrets

For synthetic or stage/prod workflows:

```text
QA_API_BASE_URI
STAGE_API_BASE_URI
PROD_API_BASE_URI
```

The synthetic workflow uses:

```text
PROD_API_BASE_URI
STAGE_API_BASE_URI
API_BASE_URI
```

---

## 3. Notification Secrets

Slack routing secrets:

```text
SLACK_WEBHOOK_DEFAULT
SLACK_WEBHOOK_AUTH
SLACK_WEBHOOK_BOOKING
SLACK_WEBHOOK_RELEASE
SLACK_WEBHOOK_SECURITY
```

Rules are defined in:

```text
config/notification-routing.json
```

---

## 4. Environment Provisioning Secrets

```text
ENV_PROVISIONER_URL
ENV_PROVISIONER_TOKEN
```

Used by:

```text
scripts/provision_environment.py
scripts/deprovision_environment.py
```

---

## 5. Test Data Seeding Secrets

```text
TEST_DATA_SEED_API_KEY
```

Config keys:

```text
test.data.seeding.enabled
test.data.seed.base.uri
test.data.seed.api.key
```

---

## 6. Performance Baseline Database

```text
PERFORMANCE_DB_URL
```

Expected database:

```text
PostgreSQL-compatible database
```

Used by:

```text
scripts/store_performance_baseline.py
```

---

## 7. Contract Registry

```text
CONTRACT_REGISTRY_URL
CONTRACT_REGISTRY_TOKEN
```

Used by:

```text
scripts/publish_contract.py
```

---

## 8. Pact Broker

```text
PACT_BROKER_BASE_URL
PACT_BROKER_TOKEN
```

Used by:

```text
.github/workflows/pact-contract-tests.yml
```

---

## 9. OWASP ZAP

```text
ZAP_TARGET_URL
```

Used by:

```text
.github/workflows/zap-security-scan.yml
```

---

## 10. Kubernetes / Chaos / Canary

```text
KUBE_CONFIG
```

Required for:

```text
chaos-tests.yml
canary-validation.yml
```

Cluster requirements:

```text
kubectl access
LitmusChaos installed for chaos workflows
Argo Rollouts installed for canary workflows
Prometheus available for rollout analysis
```

---

## 11. Docker / GHCR

The Docker publish workflow uses:

```text
GITHUB_TOKEN
```

No extra token is required for publishing to the current repository package registry when GitHub Actions package permissions are enabled.

Workflow permissions:

```yaml
permissions:
  contents: read
  packages: write
  security-events: write
```

---

## 12. GitHub Pages

Required repository setting:

```text
Settings -> Pages -> Build and deployment -> Source -> GitHub Actions
```

Used by:

```text
allure-pages.yml
publish-central-dashboard.yml
```

---

## 13. Jenkins Credentials

If using Jenkins, create credentials:

```text
api-base-uri
api-auth-username
api-auth-password
```

Used by:

```text
Jenkinsfile
```

---

## 14. Source Control Rules

Commit:

```text
source code
test data
schemas
OpenAPI spec
workflow definitions
docs
WireMock mappings
scripts
```

Do not commit:

```text
target/
docker-test-output/
github-step-summary.md
.ci-history/
.env
secrets.properties
*.log
```

---

## 15. Production Safety Rules

For production or canary validation:

```text
use read-only tests only
do not create/update/delete production data
use isolated synthetic tenant if mutation is required
protect prod environment in GitHub Actions
require manual approval
use canary rollout metrics
roll back automatically on error rate or latency issues
```

---

## 16. Security Rules

```text
never print secrets
never commit webhook URLs
never commit API keys
mask request/response logs
mask headers
mask body fields
mask URI query params
review ZAP results before enabling strict failure mode
scan Docker images before publishing
```

---

## 17. Recommended First CI Setup

Start with these workflows:

```text
api-tests.yml
docker-publish.yml
allure-pages.yml
```

Then add:

```text
impact-tests.yml
flaky-test-analysis.yml
quality-scorecard.yml
```

Finally enable advanced workflows:

```text
zap-security-scan.yml
k6-load-tests.yml
pact-contract-tests.yml
chaos-tests.yml
canary-validation.yml
deploy-synthetic-check.yml
```

---

## 18. Recommended Branch Protection

Enable:

```text
Require pull request
Require API Tests workflow
Require smoke suite
Require contract suite for API changes
Require branch up to date before merge
Restrict force pushes
Require code owner review for workflows and config
```
