package api.base;

import io.restassured.RestAssured;
import io.restassured.response.Response;

public final class ApiClient {

    private ApiClient() {
    }

    public static Response get(String endpoint) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getRequestSpec())
                .get(endpoint);
    }

    public static Response getAuthenticated(String endpoint) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getAuthenticatedRequestSpec())
                .get(endpoint);
    }

    public static Response post(String endpoint, Object body) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getRequestSpec())
                .body(body)
                .post(endpoint);
    }

    public static Response postAuthenticated(String endpoint, Object body) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getAuthenticatedRequestSpec())
                .body(body)
                .post(endpoint);
    }

    public static Response putAuthenticated(String endpoint, Object body) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getAuthenticatedRequestSpec())
                .body(body)
                .put(endpoint);
    }

    public static Response patchAuthenticated(String endpoint, Object body) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getAuthenticatedRequestSpec())
                .body(body)
                .patch(endpoint);
    }

    public static Response deleteAuthenticated(String endpoint) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getAuthenticatedRequestSpec())
                .delete(endpoint);
    }

    public static Response deleteWithInvalidToken(String endpoint, String invalidToken) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getInvalidTokenRequestSpec(invalidToken))
                .delete(endpoint);
    }

    public static Response putWithInvalidToken(String endpoint,
                                               Object body,
                                               String invalidToken) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getInvalidTokenRequestSpec(invalidToken))
                .body(body)
                .put(endpoint);
    }

    public static Response patchWithInvalidToken(String endpoint,
                                                 Object body,
                                                 String invalidToken) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getInvalidTokenRequestSpec(invalidToken))
                .body(body)
                .patch(endpoint);
    }
}
