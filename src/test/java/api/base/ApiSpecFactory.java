package api.base;

import api.config.ApiTimingConfig;
import api.config.ConfigManager;
import api.config.OpenApiValidationConfig;
import api.constants.ConfigKeys;
import api.filters.ApiExchangeCaptureFilter;
import api.filters.ApiLoggingFilter;
import api.filters.ApiTimingFilter;
import api.filters.RequestCorrelationFilter;
import api.manager.TokenManager;
import com.atlassian.oai.validator.restassured.OpenApiValidationFilter;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

public final class ApiSpecFactory {

    private ApiSpecFactory() {
    }

    public static RequestSpecification getRequestSpec() {
        RequestSpecification baseSpecification =
                RequestSpecificationFactory.createBaseRequestSpecification();

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .addRequestSpecification(baseSpecification);

        addFilters(builder);

        return builder.build();
    }

    public static RequestSpecification getAuthenticatedRequestSpec() {
        RequestSpecification authenticatedSpecification =
                RequestSpecificationFactory.createAuthenticatedRequestSpecification(
                        TokenManager.getToken()
                );

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .addRequestSpecification(authenticatedSpecification);

        addFilters(builder);

        return builder.build();
    }

    public static RequestSpecification getUnauthenticatedRequestSpec() {
        return getRequestSpec();
    }

    public static RequestSpecification getInvalidTokenRequestSpec(String invalidToken) {
        RequestSpecification baseSpecification =
                RequestSpecificationFactory.createAuthenticatedRequestSpecification(invalidToken);

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .addRequestSpecification(baseSpecification);

        addFilters(builder);

        return builder.build();
    }

    private static void addFilters(RequestSpecBuilder builder) {
        builder.addFilter(new RequestCorrelationFilter());

        if (isRequestOrResponseLoggingEnabled()) {
            builder.addFilter(new ApiLoggingFilter());
        }

        if (ApiTimingConfig.isTimingEnabled()) {
            builder.addFilter(new ApiTimingFilter());
        }

        if (OpenApiValidationConfig.isEnabled()) {
            builder.addFilter(
                    new OpenApiValidationFilter(OpenApiValidationConfig.getSpecPath())
            );
        }

        builder.addFilter(new ApiExchangeCaptureFilter());
    }

    private static boolean isRequestOrResponseLoggingEnabled() {
        ConfigManager configManager = ConfigManager.getInstance();

        boolean masterLoggingEnabled = configManager.getBoolean(
                ConfigKeys.API_LOGGING_ENABLED,
                true
        );

        boolean requestLoggingEnabled = configManager.getBoolean(
                ConfigKeys.API_LOGGING_REQUEST_ENABLED,
                true
        );

        boolean responseLoggingEnabled = configManager.getBoolean(
                ConfigKeys.API_LOGGING_RESPONSE_ENABLED,
                true
        );

        return masterLoggingEnabled && (requestLoggingEnabled || responseLoggingEnabled);
    }
}
