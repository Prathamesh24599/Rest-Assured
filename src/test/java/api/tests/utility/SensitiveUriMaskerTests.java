package api.tests.utility;

import api.constants.ApiTestGroups;
import api.utils.SensitiveUriMasker;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SensitiveUriMaskerTests {

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldMaskTokenAndApiKeyQueryParams() {
        String uri = "https://api.example.com/users?token=abc123&api_key=secret&page=1";

        String maskedUri = SensitiveUriMasker.mask(uri);

        Assert.assertEquals(
                maskedUri,
                "https://api.example.com/users?token=****&api_key=****&page=1"
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldMaskSensitiveParamsCaseInsensitive() {
        String uri = "https://api.example.com/users?Access_Token=abc123&Password=secret";

        String maskedUri = SensitiveUriMasker.mask(uri);

        Assert.assertEquals(
                maskedUri,
                "https://api.example.com/users?Access_Token=****&Password=****"
        );
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldPreserveUriWithoutQueryString() {
        String uri = "https://api.example.com/users";

        String maskedUri = SensitiveUriMasker.mask(uri);

        Assert.assertEquals(maskedUri, uri);
    }

    @Test(groups = {
            ApiTestGroups.API,
            ApiTestGroups.UTILITY,
            ApiTestGroups.REGRESSION
    })
    public void shouldPreserveNonSensitiveQueryParams() {
        String uri = "https://api.example.com/users?page=1&size=10";

        String maskedUri = SensitiveUriMasker.mask(uri);

        Assert.assertEquals(maskedUri, uri);
    }
}
