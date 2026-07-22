package api.base;

import api.config.ConfigManager;
import api.config.RequiredConfigValidator;
import api.manager.TokenManager;
import org.testng.annotations.BeforeSuite;

public abstract class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void baseSuiteSetup() {
        ConfigManager.reload();
        RequiredConfigValidator.validateRequiredConfig();
        TokenManager.clearToken();
    }
}
