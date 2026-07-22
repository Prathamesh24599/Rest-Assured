package api.manager;

public final class TokenManager {

    private static volatile String token;

    private TokenManager() {
    }

    public static String getToken() {
        if (token == null) {
            synchronized (TokenManager.class) {
                if (token == null) {
                    token = AuthenticationManager.createToken();
                }
            }
        }

        return token;
    }

    public static void clearToken() {
        synchronized (TokenManager.class) {
            token = null;
        }
    }

    public static void refreshToken() {
        synchronized (TokenManager.class) {
            token = AuthenticationManager.createToken();
        }
    }
}
