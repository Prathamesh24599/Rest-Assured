package api.tests.utility;

import api.constants.ApiTestGroups;
import api.timing.ApiTimingCollector;
import api.timing.ApiTimingEntry;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

public class ApiTimingCollectorTests {

    @AfterMethod(alwaysRun = true)
    public void cleanup() {
        ApiTimingCollector.clear();
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldRecordTimingEntry() {
        ApiTimingEntry entry = new ApiTimingEntry(
                "sampleTest",
                "GET",
                "https://example.com/ping",
                200,
                100,
                false,
                2000
        );

        ApiTimingCollector.record(entry);

        Assert.assertEquals(ApiTimingCollector.getEntries().size(), 1);
        Assert.assertEquals(ApiTimingCollector.getEntries().get(0).getHttpMethod(), "GET");
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldReturnOnlySlowEntries() {
        ApiTimingCollector.record(
                new ApiTimingEntry(
                        "fastTest",
                        "GET",
                        "https://example.com/fast",
                        200,
                        100,
                        false,
                        2000
                )
        );

        ApiTimingCollector.record(
                new ApiTimingEntry(
                        "slowTest",
                        "GET",
                        "https://example.com/slow",
                        200,
                        3000,
                        true,
                        2000
                )
        );

        Assert.assertEquals(ApiTimingCollector.getSlowEntries().size(), 1);
        Assert.assertEquals(ApiTimingCollector.getSlowEntries().get(0).getTestMethod(), "slowTest");
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldClearEntries() {
        ApiTimingCollector.record(
                new ApiTimingEntry(
                        "sampleTest",
                        "POST",
                        "https://example.com/auth",
                        200,
                        300,
                        false,
                        2000
                )
        );

        ApiTimingCollector.clear();

        Assert.assertTrue(ApiTimingCollector.getEntries().isEmpty());
    }
}
