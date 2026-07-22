package api.health;

import api.config.ConfigManager;
import api.constants.ConfigKeys;
import io.restassured.RestAssured;
import io.restassured.response.Response;

public final class ApiHealthCheckValidator {

    private ApiHealthCheckValidator() {
    }

    public static void validateApiHealth() {
        ConfigManager configManager = ConfigManager.getInstance();

        boolean enabled = configManager.getBoolean(
                ConfigKeys.API_HEALTH_CHECK_ENABLED,
                true
        );

        if (!enabled) {
            return;
        }

        String baseUri = configManager.getRequiredProperty(ConfigKeys.API_BASE_URI);
        String healthPath = configManager.getProperty(
                ConfigKeys.API_HEALTH_CHECK_PATH,
                "/ping"
        );
        int expectedStatus = configManager.getInt(
                ConfigKeys.API_HEALTH_CHECK_EXPECTED_STATUS,
                201
        );

        try {
            Response response = RestAssured
                    .given()
                    .baseUri(baseUri)
                    .get(healthPath);

            int actualStatus = response.getStatusCode();

            if (actualStatus != expectedStatus) {
                throw new IllegalStateException(
                        "API health check failed. Expected status "
                                + expectedStatus
                                + " but got "
                                + actualStatus
                                + " for "
                                + baseUri
                                + healthPath
                );
            }

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "API health check failed for " + baseUri + healthPath,
                    exception
            );
        }
    }
}
