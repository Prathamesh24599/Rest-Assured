package pact.provider;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

import java.net.URL;

@Provider("booking-api")
@PactBroker
public class BookingProviderPactVerificationTests {

    @BeforeEach
    public void before(PactVerificationContext context) throws Exception {
        String baseUri = System.getProperty(
                "api.base.uri",
                System.getenv().getOrDefault(
                        "API_BASE_URI",
                        "https://restful-booker.herokuapp.com"
                )
        );

        context.setTarget(HttpTestTarget.fromUrl(new URL(baseUri)));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    public void verifyPact(PactVerificationContext context) {
        context.verifyInteraction();
    }
}
