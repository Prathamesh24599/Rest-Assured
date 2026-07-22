package api.data.seed;

import api.exceptions.TestDataException;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class TestDataSeedManager {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(TestDataSeedManager.class);

    private static final Set<String> SEED_IDS =
            Collections.newSetFromMap(new ConcurrentHashMap<>());

    private TestDataSeedManager() {
    }

    public static TestDataSeedResponse seedScenario(TestDataSeedRequest request) {
        Response response = TestDataSeedService.seed(request);

        if (response.getStatusCode() != 201 && response.getStatusCode() != 200) {
            throw new TestDataException(
                    "Seed API failed. status="
                            + response.getStatusCode()
                            + ", body="
                            + response.asString()
            );
        }

        TestDataSeedResponse seedResponse =
                response.as(TestDataSeedResponse.class);

        if (seedResponse != null && seedResponse.getSeedId() != null) {
            SEED_IDS.add(seedResponse.getSeedId());
        }

        return seedResponse;
    }

    public static void cleanupAll() {
        for (String seedId : SEED_IDS) {
            cleanup(seedId);
        }

        SEED_IDS.clear();
    }

    public static void clear() {
        SEED_IDS.clear();
    }

    private static void cleanup(String seedId) {
        try {
            Response response = TestDataSeedService.cleanup(seedId);

            LOGGER.info(
                    "Seed cleanup completed. seedId={}, status={}",
                    seedId,
                    response.getStatusCode()
            );

        } catch (Exception exception) {
            LOGGER.warn(
                    "Failed to cleanup seeded data. seedId={}",
                    seedId,
                    exception
            );
        }
    }
}
