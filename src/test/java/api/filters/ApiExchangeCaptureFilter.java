package api.filters;

import api.capture.ApiExchange;
import api.capture.ApiExchangeCollector;
import api.context.TestExecutionContext;
import api.utils.SensitiveBodyMasker;
import api.utils.SensitiveHeaderMasker;
import api.utils.SensitiveUriMasker;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.http.Header;
import io.restassured.http.Headers;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * REST Assured filter that captures a masked snapshot of every HTTP
 * exchange (request + response) executed during a test and records it into
 * {@link ApiExchangeCollector} for later retrieval.
 *
 * <p>Captured exchanges are consumed by {@code ApiFailureArtifactWriter} on
 * test failure to produce a Markdown attachment (via
 * {@code ApiExchangeMarkdownFormatter}) containing full request/response
 * detail for diagnosis, without ever exposing raw secrets.</p>
 *
 * <p>Thread safety: exchange storage is backed by
 * {@link ApiExchangeCollector}, which uses a {@code ThreadLocal} list
 * internally, so this filter is safe for parallel TestNG execution.</p>
 */
public class ApiExchangeCaptureFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext context) {
        long startTime = System.nanoTime();

        Response response = context.next(requestSpec, responseSpec);

        long durationMs = (System.nanoTime() - startTime) / 1_000_000;

        String maskedUri = SensitiveUriMasker.mask(requestSpec.getURI());
        Map<String, String> maskedRequestHeaders = maskHeaders(requestSpec.getHeaders());
        Map<String, String> maskedResponseHeaders = maskHeaders(response.getHeaders());
        String maskedRequestBody = maskBody(requestSpec.getBody());
        String maskedResponseBody = maskResponseBody(response);

        ApiExchange exchange = new ApiExchange(
                TestExecutionContext.getCurrentTestMethod(),
                requestSpec.getMethod(),
                maskedUri,
                response.getStatusCode(),
                durationMs,
                maskedRequestHeaders,
                maskedResponseHeaders,
                maskedRequestBody,
                maskedResponseBody
        );

        ApiExchangeCollector.record(exchange);

        return response;
    }

    private Map<String, String> maskHeaders(Headers headers) {
        Map<String, String> maskedHeaders = new LinkedHashMap<>();

        if (headers == null) {
            return maskedHeaders;
        }

        for (Header header : headers) {
            maskedHeaders.put(
                    header.getName(),
                    SensitiveHeaderMasker.maskHeaderValue(header.getName(), header.getValue())
            );
        }

        return maskedHeaders;
    }

    private String maskBody(Object body) {
        if (body == null) {
            return null;
        }

        return SensitiveBodyMasker.mask(String.valueOf(body));
    }

    private String maskResponseBody(Response response) {
        if (response == null || response.getBody() == null) {
            return null;
        }

        return SensitiveBodyMasker.mask(response.getBody().asString());
    }
}