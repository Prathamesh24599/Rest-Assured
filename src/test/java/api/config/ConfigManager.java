package api.config;

import api.constants.ApiConstants;
import api.constants.ConfigKeys;
import api.exceptions.ConfigException;

import java.util.Locale;
import java.util.Properties;

public final class ConfigManager {

    private static volatile ConfigManager instance;

    private final Properties properties = new Properties();
    private final String environment;

    private ConfigManager() {
        this.environment = resolveEnvironment();
        loadProperties();
    }

    public static ConfigManager getInstance() {
        ConfigManager localInstance = instance;

        if (localInstance == null) {
            synchronized (ConfigManager.class) {
                localInstance = instance;

                if (localInstance == null) {
                    localInstance = new ConfigManager();
                    instance = localInstance;
                }
            }
        }

        return localInstance;
    }

    public static void reload() {
        synchronized (ConfigManager.class) {
            instance = new ConfigManager();
        }
    }

    public String getEnvironment() {
        return environment;
    }

    public String getProperty(String key) {
        return getProperty(key, null);
    }

    public String getRequiredProperty(String key) {
        String value = getProperty(key);

        if (value == null || value.trim().isEmpty()) {
            throw new ConfigException("Required configuration is missing: " + key);
        }

        return value;
    }

    public String getProperty(String key, String defaultValue) {
        String systemValue = System.getProperty(key);

        if (isNotBlank(systemValue)) {
            return systemValue.trim();
        }

        String environmentValue = System.getenv(toEnvironmentVariableName(key));

        if (isNotBlank(environmentValue)) {
            return environmentValue.trim();
        }

        String propertyValue = properties.getProperty(key);

        if (isNotBlank(propertyValue)) {
            return propertyValue.trim();
        }

        return defaultValue;
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        String value = getProperty(key);

        if (!isNotBlank(value)) {
            return defaultValue;
        }

        return Boolean.parseBoolean(value.trim());
    }

    public int getInt(String key, int defaultValue) {
        String value = getProperty(key);

        if (!isNotBlank(value)) {
            return defaultValue;
        }

        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException exception) {
            throw new ConfigException(
                    "Configuration value must be an integer. key=" + key + ", value=" + value,
                    exception
            );
        }
    }

    public long getLong(String key, long defaultValue) {
        String value = getProperty(key);

        if (!isNotBlank(value)) {
            return defaultValue;
        }

        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException exception) {
            throw new ConfigException(
                    "Configuration value must be a long. key=" + key + ", value=" + value,
                    exception
            );
        }
    }

    private String resolveEnvironment() {
        String systemEnvironment = System.getProperty(ConfigKeys.ENV);

        if (isNotBlank(systemEnvironment)) {
            return systemEnvironment.trim().toLowerCase(Locale.ROOT);
        }

        String environmentVariable = System.getenv("ENV");

        if (isNotBlank(environmentVariable)) {
            return environmentVariable.trim().toLowerCase(Locale.ROOT);
        }

        return ApiConstants.DEFAULT_ENVIRONMENT;
    }

    private void loadProperties() {
        Properties commonProperties = PropertyReader.loadFromClasspath("config.properties");
        properties.putAll(commonProperties);

        Properties environmentProperties =
                PropertyReader.loadFromClasspath("config-" + environment + ".properties");

        properties.putAll(environmentProperties);
        properties.setProperty(ConfigKeys.ENV, environment);
    }

    private String toEnvironmentVariableName(String key) {
        return key.toUpperCase(Locale.ROOT)
                .replace(".", "_")
                .replace("-", "_");
    }

    private boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
