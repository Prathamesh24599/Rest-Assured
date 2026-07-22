package api.config;

public final class EnvironmentManager {

    private EnvironmentManager() {
    }

    public static String getCurrentEnvironment() {
        return ConfigManager.getInstance().getEnvironment();
    }

    public static boolean isLocal() {
        return Environment.LOCAL.getValue().equals(getCurrentEnvironment());
    }

    public static boolean isQa() {
        return Environment.QA.getValue().equals(getCurrentEnvironment());
    }

    public static boolean isStage() {
        return Environment.STAGE.getValue().equals(getCurrentEnvironment());
    }

    public static boolean isMock() {
        return Environment.MOCK.getValue().equals(getCurrentEnvironment());
    }
}
