package api.tests.utility;

import api.constants.ApiTestGroups;
import api.utils.SensitiveHeaderMasker;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SensitiveHeaderMaskerTests {

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldMaskAuthorizationHeader() {
        String maskedValue = SensitiveHeaderMasker.maskHeaderValue(
                "Authorization",
                "Bearer secret-token"
        );

        Assert.assertEquals(maskedValue, "****");
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldMaskCookieHeader() {
        String maskedValue = SensitiveHeaderMasker.maskHeaderValue(
                "Cookie",
                "token=secret"
        );

        Assert.assertEquals(maskedValue, "****");
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldPreserveNonSensitiveHeader() {
        String value = SensitiveHeaderMasker.maskHeaderValue(
                "Content-Type",
                "application/json"
        );

        Assert.assertEquals(value, "application/json");
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldDetectSensitiveHeaderCaseInsensitive() {
        Assert.assertTrue(SensitiveHeaderMasker.isSensitiveHeader("x-api-key"));
        Assert.assertTrue(SensitiveHeaderMasker.isSensitiveHeader("X-API-KEY"));
    }
}
