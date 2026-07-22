package api.base;

import io.restassured.response.Response;

public abstract class BaseApi {

    protected Response get(String endpoint) {
        return ApiClient.get(endpoint);
    }

    protected Response getAuthenticated(String endpoint) {
        return ApiClient.getAuthenticated(endpoint);
    }

    protected Response post(String endpoint, Object body) {
        return ApiClient.post(endpoint, body);
    }

    protected Response putAuthenticated(String endpoint, Object body) {
        return ApiClient.putAuthenticated(endpoint, body);
    }

    protected Response patchAuthenticated(String endpoint, Object body) {
        return ApiClient.patchAuthenticated(endpoint, body);
    }

    protected Response deleteAuthenticated(String endpoint) {
        return ApiClient.deleteAuthenticated(endpoint);
    }
}
