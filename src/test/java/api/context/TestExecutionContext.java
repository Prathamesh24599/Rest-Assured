package api.context;

import api.constants.ApiConstants;

public final class TestExecutionContext {

    private static final ThreadLocal<String> CURRENT_TEST_METHOD =
            ThreadLocal.withInitial(() -> ApiConstants.UNKNOWN_TEST);

    private TestExecutionContext() {
    }

    public static void setCurrentTestMethod(String testMethod) {
        if (testMethod == null || testMethod.trim().isEmpty()) {
            CURRENT_TEST_METHOD.set(ApiConstants.UNKNOWN_TEST);
            return;
        }

        CURRENT_TEST_METHOD.set(testMethod);
    }

    public static String getCurrentTestMethod() {
        return CURRENT_TEST_METHOD.get();
    }

    public static void clear() {
        CURRENT_TEST_METHOD.remove();
    }
}
