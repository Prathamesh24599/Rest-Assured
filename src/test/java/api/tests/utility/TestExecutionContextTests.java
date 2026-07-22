package api.tests.utility;

import api.constants.ApiConstants;
import api.constants.ApiTestGroups;
import api.context.TestExecutionContext;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

public class TestExecutionContextTests {

    @AfterMethod(alwaysRun = true)
    public void cleanup() {
        TestExecutionContext.clear();
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldStoreCurrentTestMethod() {
        TestExecutionContext.setCurrentTestMethod("api.tests.SampleTest.sampleMethod");

        Assert.assertEquals(
                TestExecutionContext.getCurrentTestMethod(),
                "api.tests.SampleTest.sampleMethod"
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldUseUnknownTestWhenValueIsNull() {
        TestExecutionContext.setCurrentTestMethod(null);

        Assert.assertEquals(
                TestExecutionContext.getCurrentTestMethod(),
                ApiConstants.UNKNOWN_TEST
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldClearCurrentTestMethod() {
        TestExecutionContext.setCurrentTestMethod("api.tests.SampleTest.sampleMethod");
        TestExecutionContext.clear();

        Assert.assertEquals(
                TestExecutionContext.getCurrentTestMethod(),
                ApiConstants.UNKNOWN_TEST
        );
    }
}
