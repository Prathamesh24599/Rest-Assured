package api.reporting;

import api.config.ConfigManager;
import api.constants.ApiConstants;
import api.constants.ConfigKeys;
import api.exceptions.ApiFrameworkException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AllureEnvironmentWriter {

    private static final Path ALLURE_RESULTS_DIR =
            Path.of(ApiConstants.ALLURE_RESULTS_DIRECTORY);

    private static final Path ENVIRONMENT_FILE =
            ALLURE_RESULTS_DIR.resolve("environment.properties");

    private AllureEnvironmentWriter() {
    }

    public static void writeEnvironmentInfo() {
        try {
            Files.createDirectories(ALLURE_RESULTS_DIR);

            ConfigManager configManager = ConfigManager.getInstance();

            String content = ""
                    + "Framework=" + ApiConstants.FRAMEWORK_NAME + System.lineSeparator()
                    + "Environment=" + configManager.getEnvironment() + System.lineSeparator()
                    + "Base URI=" + configManager.getProperty(ConfigKeys.API_BASE_URI) + System.lineSeparator()
                    + "API Timing Enabled=" + configManager.getBoolean(ConfigKeys.API_TIMING_ENABLED, true) + System.lineSeparator()
                    + "Slow API Threshold Ms=" + configManager.getInt(ConfigKeys.API_TIMING_SLOW_THRESHOLD_MS, 2000) + System.lineSeparator()
                    + "OpenAPI Validation Enabled=" + configManager.getBoolean(ConfigKeys.OPENAPI_VALIDATION_ENABLED, false) + System.lineSeparator();

            Files.writeString(
                    ENVIRONMENT_FILE,
                    content,
                    StandardCharsets.UTF_8
            );

        } catch (Exception exception) {
            throw new ApiFrameworkException(
                    "Failed to write Allure environment information",
                    exception
            );
        }
    }
}
