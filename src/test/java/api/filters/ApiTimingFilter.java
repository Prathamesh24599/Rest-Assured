package api.filters;

import api.config.ApiTimingConfig;
import api.context.TestExecutionContext;
import api.timing.ApiTimingCollector;
import api.timing.ApiTimingEntry;
import api.utils.SensitiveUriMasker;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ApiTimingFilter implements Filter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ApiTimingFilter.class);

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext context) {
        long startTime = System.nanoTime();

        Response response = context.next(requestSpec, responseSpec);

        long durationInMillis = (System.nanoTime() - startTime) / 1_000_000;

        int slowRequestThresholdMs = ApiTimingConfig.getSlowRequestThresholdMs();
        boolean slow = isSlow(durationInMillis, slowRequestThresholdMs);
        String maskedUri = SensitiveUriMasker.mask(requestSpec.getURI());

        ApiTimingEntry timingEntry = new ApiTimingEntry(
                TestExecutionContext.getCurrentTestMethod(),
                requestSpec.getMethod(),
                maskedUri,
                response.getStatusCode(),
                durationInMillis,
                slow,
                slowRequestThresholdMs
        );

        ApiTimingCollector.record(timingEntry);

        logApiTiming(timingEntry);
        handleSlowRequest(timingEntry);

        return response;
    }

    private void logApiTiming(ApiTimingEntry timingEntry) {
        LOGGER.info(
                "API TIMING | {} | {} {} -> {} in {} ms",
                timingEntry.getTestMethod(),
                timingEntry.getHttpMethod(),
                timingEntry.getUri(),
                timingEntry.getStatusCode(),
                timingEntry.getDurationMs()
        );
    }

    private void handleSlowRequest(ApiTimingEntry timingEntry) {
        if (!timingEntry.isSlow()) {
            return;
        }

        String slowRequestMessage = String.format(
                "SLOW API REQUEST | %s | %s %s -> %s in %s ms | threshold=%s ms",
                timingEntry.getTestMethod(),
                timingEntry.getHttpMethod(),
                timingEntry.getUri(),
                timingEntry.getStatusCode(),
                timingEntry.getDurationMs(),
                timingEntry.getThresholdMs()
        );

        LOGGER.warn(slowRequestMessage);

        if (ApiTimingConfig.shouldFailOnSlowRequest()) {
            throw new AssertionError(slowRequestMessage);
        }
    }

    private boolean isSlow(long durationInMillis, int thresholdMs) {
        return thresholdMs > 0 && durationInMillis > thresholdMs;
    }
}
