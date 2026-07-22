package api.client;

import api.base.ApiSpecFactory;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.Map;

public class GenericApiClient {

    public Response get(String endpoint) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getRequestSpec())
                .get(endpoint);
    }

    public Response get(String endpoint, Map<String, ?> queryParams) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getRequestSpec())
                .queryParams(queryParams)
                .get(endpoint);
    }

    public Response post(String endpoint, Object body) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getRequestSpec())
                .body(body)
                .post(endpoint);
    }

    public Response postRawJson(String endpoint, String rawJson) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getRequestSpec())
                .body(rawJson)
                .post(endpoint);
    }

    public Response putAuthenticated(String endpoint, Object body) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getAuthenticatedRequestSpec())
                .body(body)
                .put(endpoint);
    }

    public Response putAuthenticatedRawJson(String endpoint, String rawJson) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getAuthenticatedRequestSpec())
                .body(rawJson)
                .put(endpoint);
    }

    public Response putWithInvalidToken(String endpoint, Object body, String invalidToken) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getInvalidTokenRequestSpec(invalidToken))
                .body(body)
                .put(endpoint);
    }

    public Response patchAuthenticated(String endpoint, Object body) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getAuthenticatedRequestSpec())
                .body(body)
                .patch(endpoint);
    }

    public Response patchAuthenticatedRawJson(String endpoint, String rawJson) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getAuthenticatedRequestSpec())
                .body(rawJson)
                .patch(endpoint);
    }

    public Response patchWithInvalidToken(String endpoint, Object body, String invalidToken) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getInvalidTokenRequestSpec(invalidToken))
                .body(body)
                .patch(endpoint);
    }

    public Response deleteAuthenticated(String endpoint) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getAuthenticatedRequestSpec())
                .delete(endpoint);
    }

    public Response deleteWithInvalidToken(String endpoint, String invalidToken) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getInvalidTokenRequestSpec(invalidToken))
                .delete(endpoint);
    }

    public Response getWithHeaders(String endpoint, Map<String, String> headers) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getRequestSpec())
                .headers(headers)
                .get(endpoint);
    }

    public Response postWithHeaders(String endpoint,
                                    Object body,
                                    Map<String, String> headers) {
        return RestAssured
                .given()
                .spec(ApiSpecFactory.getRequestSpec())
                .headers(headers)
                .body(body)
                .post(endpoint);
    }
}