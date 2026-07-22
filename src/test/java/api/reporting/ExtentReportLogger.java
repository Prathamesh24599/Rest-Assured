package api.reporting;

import com.aventstack.extentreports.ExtentTest;

public final class ExtentReportLogger {

    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentReportLogger() {
    }

    public static void setTest(ExtentTest test) {
        CURRENT_TEST.set(test);
    }

    public static ExtentTest getTest() {
        return CURRENT_TEST.get();
    }

    public static void pass(String message) {
        ExtentTest test = CURRENT_TEST.get();

        if (test != null) {
            test.pass(message);
        }
    }

    public static void fail(String message) {
        ExtentTest test = CURRENT_TEST.get();

        if (test != null) {
            test.fail(message);
        }
    }

    public static void skip(String message) {
        ExtentTest test = CURRENT_TEST.get();

        if (test != null) {
            test.skip(message);
        }
    }

    public static void info(String message) {
        ExtentTest test = CURRENT_TEST.get();

        if (test != null) {
            test.info(message);
        }
    }

    public static void clear() {
        CURRENT_TEST.remove();
    }
}
