package api.filters;

import api.config.ConfigManager;
import api.constants.ConfigKeys;
import api.utils.SensitiveBodyMasker;
import api.utils.SensitiveHeaderMasker;
import api.utils.SensitiveUriMasker;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.http.Header;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ApiLoggingFilter implements Filter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ApiLoggingFilter.class);

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext context) {
        ConfigManager configManager = ConfigManager.getInstance();

        boolean masterEnabled = configManager.getBoolean(
                ConfigKeys.API_LOGGING_ENABLED,
                true
        );

        if (!masterEnabled) {
            return context.next(requestSpec, responseSpec);
        }

        boolean requestEnabled = configManager.getBoolean(
                ConfigKeys.API_LOGGING_REQUEST_ENABLED,
                true
        );

        boolean responseEnabled = configManager.getBoolean(
                ConfigKeys.API_LOGGING_RESPONSE_ENABLED,
                true
        );

        if (requestEnabled) {
            logRequest(requestSpec);
        }

        Response response = context.next(requestSpec, responseSpec);

        if (responseEnabled) {
            logResponse(response);
        }

        return response;
    }

    private void logRequest(FilterableRequestSpecification requestSpec) {
        LOGGER.info("REQUEST | {} {}", requestSpec.getMethod(), SensitiveUriMasker.mask(requestSpec.getURI()));

        for (Header header : requestSpec.getHeaders()) {
            LOGGER.info(
                    "REQUEST HEADER | {}={}",
                    header.getName(),
                    SensitiveHeaderMasker.maskHeaderValue(
                            header.getName(),
                            header.getValue()
                    )
            );
        }

        Object body = requestSpec.getBody();

        if (body != null) {
            LOGGER.info("REQUEST BODY | {}", SensitiveBodyMasker.mask(String.valueOf(body)));
        }
    }

    private void logResponse(Response response) {
        LOGGER.info(
                "RESPONSE | status={} time={}ms",
                response.getStatusCode(),
                response.getTime()
        );

        for (Header header : response.getHeaders()) {
            LOGGER.info(
                    "RESPONSE HEADER | {}={}",
                    header.getName(),
                    SensitiveHeaderMasker.maskHeaderValue(
                            header.getName(),
                            header.getValue()
                    )
            );
        }

        try {
            String responseBody = response.asString();

            if (responseBody != null && !responseBody.trim().isEmpty()) {
                LOGGER.info("RESPONSE BODY | {}", SensitiveBodyMasker.mask(responseBody));
            }
        } catch (Exception exception) {
            LOGGER.warn("Unable to log response body: {}", exception.getMessage());
        }
    }
}
