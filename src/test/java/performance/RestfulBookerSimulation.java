package performance;

import io.gatling.javaapi.core.Simulation;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.constantUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

public class RestfulBookerSimulation extends Simulation {

    private static final String BASE_URI =
            System.getProperty(
                    "api.base.uri",
                    System.getenv().getOrDefault(
                            "API_BASE_URI",
                            "https://restful-booker.herokuapp.com"
                    )
            );

    public RestfulBookerSimulation() {
        var httpProtocol = http
                .baseUrl(BASE_URI)
                .acceptHeader("application/json")
                .contentTypeHeader("application/json");

        var pingScenario = scenario("Ping API load")
                .exec(
                        http("GET /ping")
                                .get("/ping")
                                .check(status().is(201))
                );

        var bookingListScenario = scenario("Booking list load")
                .exec(
                        http("GET /booking")
                                .get("/booking")
                                .check(status().is(200))
                );

        setUp(
                pingScenario.injectOpen(
                        constantUsersPerSec(2).during(Duration.ofSeconds(60))
                ),
                bookingListScenario.injectOpen(
                        constantUsersPerSec(2).during(Duration.ofSeconds(60))
                )
        ).protocols(httpProtocol);
    }
}
