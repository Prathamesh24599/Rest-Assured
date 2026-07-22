package api.client;

import api.constants.Endpoints;
import api.models.auth.AuthRequest;
import io.restassured.response.Response;

public class AuthApiClient extends GenericApiClient {

    public Response createToken(AuthRequest authRequest) {
        return post(Endpoints.AUTH, authRequest);
    }

    public Response createTokenWithRawJson(String rawJson) {
        return postRawJson(Endpoints.AUTH, rawJson);
    }
}
