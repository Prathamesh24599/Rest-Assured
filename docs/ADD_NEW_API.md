# How to Add a New API Module

This guide explains how to add a new API to the framework.

Example new API:

```text
Customer API
GET    /customer
POST   /customer
GET    /customer/{id}
PUT    /customer/{id}
DELETE /customer/{id}
```

---

## Step 1 — Add Endpoint Constants

Edit:

```text
src/test/java/api/constants/Endpoints.java
```

Add:

```java
public static final String CUSTOMER = "/customer";
public static final String CUSTOMER_BY_ID = "/customer/{id}";

public static String customerById(int customerId) {
    return CUSTOMER + "/" + customerId;
}
```

Why:

```text
Tests and clients should never hardcode endpoint paths.
```

---

## Step 2 — Add Test Groups If Needed

Edit:

```text
src/test/java/api/constants/ApiTestGroups.java
```

Add:

```java
public static final String CUSTOMER = "customer";
```

Why:

```text
Allows suite XML to include/exclude customer tests.
```

---

## Step 3 — Create Request and Response POJOs

Create package:

```text
src/test/java/api/models/customer
```

Example:

```java
package api.models.customer;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerRequest {
    private String firstname;
    private String lastname;
    private String email;
}
```

Response:

```java
package api.models.customer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomerResponse {
    private Integer id;
    private String firstname;
    private String lastname;
    private String email;
}
```

Why:

```text
POJOs support serialization/deserialization and clean test code.
```

---

## Step 4 — Create Test Data Factory

Create:

```text
src/test/java/api/data/CustomerTestDataFactory.java
```

Example:

```java
package api.data;

import api.models.customer.CustomerRequest;
import api.utils.RandomDataGenerator;

public final class CustomerTestDataFactory {

    private CustomerTestDataFactory() {
    }

    public static CustomerRequest validCustomer() {
        return CustomerRequest.builder()
                .firstname(RandomDataGenerator.firstName())
                .lastname(RandomDataGenerator.lastName())
                .email(RandomDataGenerator.alphaNumeric(8) + "@example.com")
                .build();
    }
}
```

Why:

```text
Test data generation should not live inside test methods.
```

---

## Step 5 — Create API Client

Create:

```text
src/test/java/api/client/CustomerApiClient.java
```

Example:

```java
package api.client;

import api.constants.Endpoints;
import api.models.customer.CustomerRequest;
import io.restassured.response.Response;

public class CustomerApiClient extends GenericApiClient {

    public Response getCustomers() {
        return get(Endpoints.CUSTOMER);
    }

    public Response createCustomer(CustomerRequest request) {
        return post(Endpoints.CUSTOMER, request);
    }

    public Response getCustomerById(int customerId) {
        return get(Endpoints.customerById(customerId));
    }

    public Response updateCustomer(int customerId, CustomerRequest request) {
        return putAuthenticated(Endpoints.customerById(customerId), request);
    }

    public Response deleteCustomer(int customerId) {
        return deleteAuthenticated(Endpoints.customerById(customerId));
    }
}
```

Why:

```text
Client maps HTTP calls to endpoint-specific operations.
```

---

## Step 6 — Create Service Layer

Create:

```text
src/test/java/api/services/CustomerService.java
```

Example:

```java
package api.services;

import api.client.CustomerApiClient;
import api.models.customer.CustomerRequest;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public final class CustomerService {

    private static final CustomerApiClient CLIENT = new CustomerApiClient();

    private CustomerService() {
    }

    @Step("Create customer")
    public static Response createCustomer(CustomerRequest request) {
        return CLIENT.createCustomer(request);
    }

    @Step("Get customer by id: {customerId}")
    public static Response getCustomerById(int customerId) {
        return CLIENT.getCustomerById(customerId);
    }
}
```

Why:

```text
Tests should read like business actions, not low-level HTTP calls.
```

---

## Step 7 — Create Assertions

Create:

```text
src/test/java/api/assertions/CustomerAssertions.java
```

Example:

```java
package api.assertions;

import api.models.customer.CustomerRequest;
import api.models.customer.CustomerResponse;
import org.testng.Assert;

public final class CustomerAssertions {

    private CustomerAssertions() {
    }

    public static void assertCustomerMatches(CustomerResponse actual,
                                             CustomerRequest expected) {
        Assert.assertNotNull(actual, "Customer response must not be null.");
        Assert.assertEquals(actual.getFirstname(), expected.getFirstname());
        Assert.assertEquals(actual.getLastname(), expected.getLastname());
        Assert.assertEquals(actual.getEmail(), expected.getEmail());
    }
}
```

Why:

```text
Domain-specific assertions keep tests clean and readable.
```

---

## Step 8 — Add JSON Schema

Create:

```text
src/test/resources/schemas/customer-response-schema.json
```

Example:

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "type": "object",
  "required": ["id", "firstname", "lastname", "email"],
  "properties": {
    "id": { "type": "integer" },
    "firstname": { "type": "string" },
    "lastname": { "type": "string" },
    "email": { "type": "string" }
  },
  "additionalProperties": true
}
```

Why:

```text
Schemas protect response contract structure.
```

---

## Step 9 — Update OpenAPI Spec

Edit:

```text
src/test/resources/openapi/restful-booker-openapi.yaml
```

Add customer paths and schemas.

Why:

```text
OpenAPI validation and endpoint normalization rely on this spec.
```

---

## Step 10 — Write Tests

Create:

```text
src/test/java/api/tests/CustomerTests.java
```

Example:

```java
package api.tests;

import api.assertions.ApiAssertions;
import api.assertions.CustomerAssertions;
import api.base.BaseTest;
import api.constants.ApiTestGroups;
import api.constants.HttpStatusCodes;
import api.data.CustomerTestDataFactory;
import api.models.customer.CustomerRequest;
import api.models.customer.CustomerResponse;
import api.schema.SchemaValidator;
import api.services.CustomerService;
import io.restassured.response.Response;
import org.testng.annotations.Test;

public class CustomerTests extends BaseTest {

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.SMOKE,
            ApiTestGroups.REGRESSION,
            "customer"
    })
    public void createCustomerShouldSucceed() {
        CustomerRequest request = CustomerTestDataFactory.validCustomer();

        Response response = CustomerService.createCustomer(request);

        ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);

        CustomerResponse customerResponse = response.as(CustomerResponse.class);
        CustomerAssertions.assertCustomerMatches(customerResponse, request);

        SchemaValidator.validateResponseAgainstClasspathSchema(
                response,
                "schemas/customer-response-schema.json"
        );
    }
}
```

---

## Step 11 — Add Cleanup If Needed

If the API creates persistent data:

```text
create CustomerDataManager
create CustomerCleanupListener
or extend existing TestDataManager
```

Why:

```text
Tests should not pollute shared environments.
```

---

## Step 12 — Add Data Providers If Needed

For CSV:

```text
src/test/resources/testdata/customer-test-data.csv
```

Then add a provider in:

```text
api.tests.TestDataProviders
```

---

## Step 13 — Add Suite XML Group

If needed, create:

```text
src/test/resources/suites/testng-api-customer.xml
```

Then add Maven profile in:

```text
pom.xml
```

---

## Step 14 — Run

```bash
mvn clean test -Papi-regression -Denv=local
```

---

## Internal Flow for New API

```text
CustomerTests
  |
  v
CustomerService
  |
  v
CustomerApiClient
  |
  v
GenericApiClient
  |
  v
ApiSpecFactory
  |
  v
REST Assured + filters
  |
  v
Response
  |
  v
Assertions + SchemaValidator + Reports
```

---

## Common Mistakes

```text
hardcoding endpoints in tests
calling RestAssured.given() directly
forgetting TestNG groups
forgetting schema file
forgetting cleanup
forgetting to register created IDs
forgetting to add Allure @Step in service
using Map payloads when POJOs are better
committing secrets
```

---

## Best Practices

```text
use POJOs
use builders
use service layer
use client layer
use schema validation
register cleanup data
use external test data
keep tests readable
add negative cases
add contract cases
add security payload cases
```
