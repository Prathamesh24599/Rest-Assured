package api.config;

import api.exceptions.ConfigException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class PropertyReader {

    private PropertyReader() {
    }

    public static Properties loadFromClasspath(String resourceName) {
        Properties properties = new Properties();

        try (InputStream inputStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(resourceName)) {

            if (inputStream == null) {
                return properties;
            }

            properties.load(inputStream);
            return properties;

        } catch (IOException exception) {
            throw new ConfigException(
                    "Failed to load properties file from classpath: " + resourceName,
                    exception
            );
        }
    }
}
