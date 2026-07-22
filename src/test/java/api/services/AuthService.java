package api.services;

import api.client.AuthApiClient;
import api.models.auth.AuthRequest;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public final class AuthService {

    private static final AuthApiClient AUTH_API_CLIENT = new AuthApiClient();

    private AuthService() {
    }

    @Step("Create authentication token")
    public static Response createToken(AuthRequest authRequest) {
        return AUTH_API_CLIENT.createToken(authRequest);
    }

    @Step("Create authentication token using raw JSON")
    public static Response createTokenWithRawJson(String rawJson) {
        return AUTH_API_CLIENT.createTokenWithRawJson(rawJson);
    }
}
