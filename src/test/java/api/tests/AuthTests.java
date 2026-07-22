package api.tests;

import api.assertions.ApiAssertions;
import api.base.BaseTest;
import api.constants.ApiTestGroups;
import api.constants.HttpStatusCodes;
import api.data.AuthTestDataFactory;
import api.models.auth.AuthRequest;
import api.models.auth.AuthResponse;
import api.schema.SchemaValidator;
import api.services.AuthService;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("REST Assured Enterprise Framework")
@Feature("Authentication API")
public class AuthTests extends BaseTest {

	@Test(groups = { ApiTestGroups.API, ApiTestGroups.SMOKE, ApiTestGroups.AUTH, ApiTestGroups.REGRESSION,
			ApiTestGroups.CONTRACT })
	@Story("Create token")
	@Severity(SeverityLevel.CRITICAL)
	@Description("Verify that valid credentials generate a non-empty authentication token.")
	public void createTokenWithValidCredentialsShouldSucceed() {
		AuthRequest request = AuthTestDataFactory.validAuthRequest();

		Response response = AuthService.createToken(request);

		ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);
		ApiAssertions.assertBodyNotEmpty(response);
		ApiAssertions.assertJsonFieldNotNull(response, "token");

		AuthResponse authResponse = response.as(AuthResponse.class);

		Assert.assertNotNull(authResponse.getToken(), "Token should not be null.");
		Assert.assertFalse(authResponse.getToken().trim().isEmpty(), "Token should not be empty.");

		SchemaValidator.validateResponseAgainstClasspathSchema(response, "schemas/auth-token-response-schema.json");
	}

	@Test(groups = { ApiTestGroups.API, ApiTestGroups.AUTH, ApiTestGroups.NEGATIVE, ApiTestGroups.REGRESSION })
	@Story("Reject invalid username")
	@Severity(SeverityLevel.NORMAL)
	@Description("Verify that authentication with invalid username does not generate a valid token.")
	public void createTokenWithInvalidUsernameShouldNotReturnToken() {
		AuthRequest request = AuthTestDataFactory.invalidUsernameRequest();

		Response response = AuthService.createToken(request);

		ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);

		AuthResponse authResponse = response.as(AuthResponse.class);

		Assert.assertNull(authResponse.getToken(), "Token should not be generated for invalid username.");
		Assert.assertEquals(authResponse.getReason(), "Bad credentials", "Unexpected auth failure reason.");
	}

	@Test(groups = { ApiTestGroups.API, ApiTestGroups.AUTH, ApiTestGroups.NEGATIVE, ApiTestGroups.REGRESSION })
	@Story("Reject invalid password")
	@Severity(SeverityLevel.NORMAL)
	@Description("Verify that authentication with invalid password does not generate a valid token.")
	public void createTokenWithInvalidPasswordShouldNotReturnToken() {
		AuthRequest request = AuthTestDataFactory.invalidPasswordRequest();

		Response response = AuthService.createToken(request);

		ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);

		AuthResponse authResponse = response.as(AuthResponse.class);

		Assert.assertNull(authResponse.getToken(), "Token should not be generated for invalid password.");
		Assert.assertEquals(authResponse.getReason(), "Bad credentials", "Unexpected auth failure reason.");
	}

	@Test(groups = { ApiTestGroups.API, ApiTestGroups.AUTH, ApiTestGroups.NEGATIVE, ApiTestGroups.REGRESSION })
	@Story("Reject empty credentials")
	@Severity(SeverityLevel.NORMAL)
	@Description("Verify that empty credentials are rejected without token creation.")
	public void createTokenWithEmptyCredentialsShouldNotReturnToken() {
		AuthRequest request = AuthTestDataFactory.emptyCredentialsRequest();

		Response response = AuthService.createToken(request);

		ApiAssertions.assertStatusCode(response, HttpStatusCodes.OK);

		AuthResponse authResponse = response.as(AuthResponse.class);

		Assert.assertNull(authResponse.getToken(), "Token should not be generated for empty credentials.");
		Assert.assertEquals(authResponse.getReason(), "Bad credentials", "Unexpected auth failure reason.");
	}

	@Test(groups = { ApiTestGroups.API, ApiTestGroups.AUTH, ApiTestGroups.NEGATIVE, ApiTestGroups.REGRESSION })
	@Story("Malformed auth JSON")
	@Severity(SeverityLevel.NORMAL)
	@Description("Verify that malformed authentication JSON is handled as an error by the API.")
	public void createTokenWithMalformedJsonShouldReturnError() {
		String malformedJson = "{\"username\":\"admin\",\"password\":\"password123\"";

		Response response = AuthService.createTokenWithRawJson(malformedJson);

		Assert.assertTrue(response.getStatusCode() >= 400,
				"Malformed JSON should produce a client/server error. Actual status: " + response.getStatusCode()
						+ ", body=" + response.asString());
	}
}
