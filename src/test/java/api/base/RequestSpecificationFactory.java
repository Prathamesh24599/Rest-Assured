package api.base;

import api.config.ConfigManager;
import api.constants.ApiConstants;
import api.constants.ConfigKeys;
import api.constants.HeaderNames;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public final class RequestSpecificationFactory {

    private RequestSpecificationFactory() {
    }

    public static RequestSpecification createBaseRequestSpecification() {
        ConfigManager configManager = ConfigManager.getInstance();

        int connectionTimeoutMs = configManager.getInt(
                ConfigKeys.API_CONNECTION_TIMEOUT_MS,
                ApiConstants.DEFAULT_CONNECTION_TIMEOUT_MS
        );

        int socketTimeoutMs = configManager.getInt(
                ConfigKeys.API_SOCKET_TIMEOUT_MS,
                ApiConstants.DEFAULT_SOCKET_TIMEOUT_MS
        );

        RestAssuredConfig restAssuredConfig = RestAssuredConfig.config()
                .httpClient(
                        HttpClientConfig.httpClientConfig()
                                .setParam("http.connection.timeout", connectionTimeoutMs)
                                .setParam("http.socket.timeout", socketTimeoutMs)
                                .setParam("http.connection-manager.timeout", (long) connectionTimeoutMs)
                );

        return new RequestSpecBuilder()
                .setBaseUri(configManager.getRequiredProperty(ConfigKeys.API_BASE_URI))
                .setConfig(restAssuredConfig)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
//                .addHeader(HeaderNames.USER_AGENT, ApiConstants.DEFAULT_USER_AGENT)
                .addHeader(
                        HeaderNames.X_CORRELATION_ID,
                        java.util.UUID.randomUUID().toString()
                )
                .build();
    }

    public static RequestSpecification createAuthenticatedRequestSpecification(String token) {
        RequestSpecification baseSpecification = createBaseRequestSpecification();

        return new RequestSpecBuilder()
                .addRequestSpecification(baseSpecification)
                .addCookie("token", token)
                .build();
    }
}