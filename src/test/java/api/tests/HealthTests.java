package api.tests;

import api.assertions.ApiAssertions;
import api.base.BaseTest;
import api.constants.ApiTestGroups;
import api.constants.HttpStatusCodes;
import api.services.HealthService;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.annotations.Test;

@Epic("REST Assured Enterprise Framework")
@Feature("Health API")
public class HealthTests extends BaseTest {

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.SMOKE,
            ApiTestGroups.REGRESSION
    })
    @Story("API health check")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the API health endpoint responds successfully.")
    public void pingEndpointShouldReturnCreated() {
        Response response = HealthService.ping();

        ApiAssertions.assertStatusCode(response, HttpStatusCodes.CREATED);
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.SMOKE,
            ApiTestGroups.PERFORMANCE,
            ApiTestGroups.REGRESSION
    })
    @Story("API health response time")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that the API health endpoint responds within an acceptable response time.")
    public void pingEndpointShouldRespondWithinAcceptableTime() {
        Response response = HealthService.ping();

        ApiAssertions.assertStatusCode(response, HttpStatusCodes.CREATED);
        ApiAssertions.assertResponseTimeLessThan(response, 2_000);
    }
}
