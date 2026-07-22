package api.data;

import api.config.ConfigManager;
import api.constants.ConfigKeys;
import api.models.auth.AuthRequest;
import api.utils.RandomDataGenerator;

public final class AuthTestDataFactory {

    private AuthTestDataFactory() {
    }

    public static AuthRequest validAuthRequest() {
        ConfigManager configManager = ConfigManager.getInstance();

        return AuthRequest.builder()
                .username(configManager.getRequiredProperty(ConfigKeys.API_AUTH_USERNAME))
                .password(configManager.getRequiredProperty(ConfigKeys.API_AUTH_PASSWORD))
                .build();
    }

    public static AuthRequest invalidUsernameRequest() {
        ConfigManager configManager = ConfigManager.getInstance();

        return AuthRequest.builder()
                .username("invalid-" + RandomDataGenerator.alphaNumeric(8))
                .password(configManager.getRequiredProperty(ConfigKeys.API_AUTH_PASSWORD))
                .build();
    }

    public static AuthRequest invalidPasswordRequest() {
        ConfigManager configManager = ConfigManager.getInstance();

        return AuthRequest.builder()
                .username(configManager.getRequiredProperty(ConfigKeys.API_AUTH_USERNAME))
                .password("invalid-" + RandomDataGenerator.alphaNumeric(8))
                .build();
    }

    public static AuthRequest emptyCredentialsRequest() {
        return AuthRequest.builder()
                .username("")
                .password("")
                .build();
    }

    public static AuthRequest nullCredentialsRequest() {
        return AuthRequest.builder()
                .username(null)
                .password(null)
                .build();
    }
}
