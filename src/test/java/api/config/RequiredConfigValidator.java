package api.config;

import api.constants.ConfigKeys;
import api.exceptions.ConfigException;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

public final class RequiredConfigValidator {

	private RequiredConfigValidator() {
	}

	public static void validateRequiredConfig() {
		ConfigManager configManager = ConfigManager.getInstance();

		List<String> errors = new ArrayList<>();

		validateEnvironment(configManager, errors);
		validateRequiredValue(configManager, ConfigKeys.API_BASE_URI, errors);
		validateRequiredValue(configManager, ConfigKeys.API_AUTH_USERNAME, errors);
		validateRequiredValue(configManager, ConfigKeys.API_AUTH_PASSWORD, errors);
		validateBaseUri(configManager.getProperty(ConfigKeys.API_BASE_URI), errors);

		if (!errors.isEmpty()) {
			throw new ConfigException("Required API configuration is invalid:" + System.lineSeparator() + "- "
					+ String.join(System.lineSeparator() + "- ", errors));
		}
	}

	private static void validateEnvironment(ConfigManager configManager, List<String> errors) {
		String env = configManager.getEnvironment();

		if (!Environment.isValid(env)) {
			errors.add("Invalid env value: " + env + ". Allowed values: " + Environment.allowedValues());
		}
	}

	private static void validateRequiredValue(ConfigManager configManager, String key, List<String> errors) {
		String value = configManager.getProperty(key);

		if (value == null || value.trim().isEmpty()) {
			errors.add("Missing required config key: " + key);
		}
	}

	private static void validateBaseUri(String value, List<String> errors) {
		if (value == null || value.trim().isEmpty()) {
			return;
		}

		try {
			URI uri = new URI(value.trim());

			if (uri.getScheme() == null || uri.getHost() == null) {
				errors.add("Invalid API base URI: " + value + ". URI must include scheme and host.");
			}

		} catch (URISyntaxException exception) {
			errors.add("Invalid API base URI: " + value + ". URI must include scheme and host.");
		}
	}
}
