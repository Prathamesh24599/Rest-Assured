package api.filters;

import api.constants.HeaderNames;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import java.util.UUID;

public class RequestCorrelationFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext context) {
        if (!requestSpec.getHeaders().hasHeaderWithName(HeaderNames.X_CORRELATION_ID)) {
            requestSpec.header(HeaderNames.X_CORRELATION_ID, UUID.randomUUID().toString());
        }

        return context.next(requestSpec, responseSpec);
    }
}
