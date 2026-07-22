package api.retry;

import api.config.ConfigManager;
import api.constants.ApiConstants;
import api.constants.ConfigKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

public class InfrastructureRetryAnalyzer implements IRetryAnalyzer {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(InfrastructureRetryAnalyzer.class);

    private int retryCount = 0;

    @Override
    public boolean retry(ITestResult result) {
        ConfigManager configManager = ConfigManager.getInstance();

        if (!configManager.getBoolean(ConfigKeys.RETRY_ENABLED, true)) {
            return false;
        }

        int maxRetryCount = configManager.getInt(
                ConfigKeys.RETRY_MAX_COUNT,
                ApiConstants.DEFAULT_RETRY_MAX_COUNT
        );

        Throwable throwable = result.getThrowable();

        if (!InfrastructureFailureDetector.isInfrastructureFailure(throwable)) {
            return false;
        }

        if (retryCount < maxRetryCount) {
            retryCount++;

            LOGGER.warn(
                    "Retrying infrastructure failure. Test: {}. Retry attempt: {}/{}",
                    result.getMethod().getQualifiedName(),
                    retryCount,
                    maxRetryCount,
                    throwable
            );

            return true;
        }

        return false;
    }
}
