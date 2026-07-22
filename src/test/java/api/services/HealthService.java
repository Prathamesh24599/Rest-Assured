package api.services;

import api.base.ApiClient;
import api.constants.Endpoints;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public final class HealthService {

    private HealthService() {
    }

    @Step("Check API health")
    public static Response ping() {
        return ApiClient.get(Endpoints.PING);
    }
}
