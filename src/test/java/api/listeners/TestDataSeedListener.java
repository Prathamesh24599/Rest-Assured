package api.listeners;

import api.config.ConfigManager;
import api.constants.ConfigKeys;
import api.data.seed.TestDataSeedManager;
import org.testng.ISuite;
import org.testng.ISuiteListener;

public class TestDataSeedListener implements ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        if (isSeedingEnabled()) {
            TestDataSeedManager.clear();
        }
    }

    @Override
    public void onFinish(ISuite suite) {
        if (isSeedingEnabled()) {
            TestDataSeedManager.cleanupAll();
        }
    }

    private boolean isSeedingEnabled() {
        return ConfigManager.getInstance()
                .getBoolean(ConfigKeys.TEST_DATA_SEEDING_ENABLED, false);
    }
}
