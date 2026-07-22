package api.data.seed;

import api.config.ConfigManager;
import api.constants.ConfigKeys;
import io.restassured.RestAssured;
import io.restassured.response.Response;

public final class TestDataSeedService {

    private TestDataSeedService() {
    }

    public static Response seed(TestDataSeedRequest request) {
        ConfigManager configManager = ConfigManager.getInstance();

        return RestAssured
                .given()
                .baseUri(configManager.getRequiredProperty(ConfigKeys.TEST_DATA_SEED_BASE_URI))
                .header("X-Test-Data-Key", configManager.getRequiredProperty(ConfigKeys.TEST_DATA_SEED_API_KEY))
                .contentType("application/json")
                .accept("application/json")
                .body(request)
                .post("/seed");
    }

    public static Response cleanup(String seedId) {
        ConfigManager configManager = ConfigManager.getInstance();

        return RestAssured
                .given()
                .baseUri(configManager.getRequiredProperty(ConfigKeys.TEST_DATA_SEED_BASE_URI))
                .header("X-Test-Data-Key", configManager.getRequiredProperty(ConfigKeys.TEST_DATA_SEED_API_KEY))
                .accept("application/json")
                .delete("/seed/" + seedId);
    }
}
