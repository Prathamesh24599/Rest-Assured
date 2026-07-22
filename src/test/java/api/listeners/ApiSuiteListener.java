package api.listeners;

import api.config.ConfigManager;
import api.config.RequiredConfigValidator;
import api.health.ApiHealthCheckValidator;
import api.manager.TokenManager;
import api.timing.ApiTimingCollector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteListener;

public class ApiSuiteListener implements ISuiteListener {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ApiSuiteListener.class);

    @Override
    public void onStart(ISuite suite) {
        LOGGER.info("Starting TestNG suite: {}", suite.getName());

        ConfigManager.reload();
        RequiredConfigValidator.validateRequiredConfig();
        TokenManager.clearToken();
        ApiTimingCollector.clear();
        ApiHealthCheckValidator.validateApiHealth();

        LOGGER.info(
                "Suite initialization completed. suite={}, env={}",
                suite.getName(),
                ConfigManager.getInstance().getEnvironment()
        );
    }

    @Override
    public void onFinish(ISuite suite) {
        LOGGER.info("Finished TestNG suite: {}", suite.getName());
    }
}
