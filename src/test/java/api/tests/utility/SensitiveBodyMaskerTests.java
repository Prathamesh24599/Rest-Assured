package api.tests.utility;

import api.constants.ApiTestGroups;
import api.utils.SensitiveBodyMasker;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SensitiveBodyMaskerTests {

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldMaskPasswordField() {
        String body = "{\"username\":\"admin\",\"password\":\"secret\"}";

        String maskedBody = SensitiveBodyMasker.mask(body);

        Assert.assertEquals(
                maskedBody,
                "{\"username\":\"admin\",\"password\":\"****\"}"
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldMaskTokenField() {
        String body = "{\"token\":\"abc123\",\"status\":\"ok\"}";

        String maskedBody = SensitiveBodyMasker.mask(body);

        Assert.assertEquals(
                maskedBody,
                "{\"token\":\"****\",\"status\":\"ok\"}"
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldMaskSensitiveFieldCaseInsensitive() {
        String body = "{\"Client_Secret\":\"secret-value\"}";

        String maskedBody = SensitiveBodyMasker.mask(body);

        Assert.assertEquals(
                maskedBody,
                "{\"Client_Secret\":\"****\"}"
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldPreserveNonSensitiveFields() {
        String body = "{\"firstname\":\"John\",\"lastname\":\"Smith\"}";

        String maskedBody = SensitiveBodyMasker.mask(body);

        Assert.assertEquals(maskedBody, body);
    }
}
