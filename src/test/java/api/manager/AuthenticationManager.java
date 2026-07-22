package api.manager;

import api.data.AuthTestDataFactory;
import api.models.auth.AuthRequest;
import api.models.auth.AuthResponse;
import api.services.AuthService;
import io.restassured.response.Response;

public final class AuthenticationManager {

    private AuthenticationManager() {
    }

    public static String createToken() {
        AuthRequest authRequest = AuthTestDataFactory.validAuthRequest();
        Response response = AuthService.createToken(authRequest);

        AuthResponse authResponse = response.as(AuthResponse.class);

        if (authResponse == null || authResponse.getToken() == null || authResponse.getToken().trim().isEmpty()) {
            throw new IllegalStateException(
                    "Authentication token was not created. Status="
                            + response.getStatusCode()
                            + ", Body="
                            + response.asString()
            );
        }

        return authResponse.getToken();
    }
}
