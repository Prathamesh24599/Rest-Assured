package api.listeners;

import api.reporting.ExtentManager;
import api.reporting.ExtentReportLogger;
import com.aventstack.extentreports.ExtentTest;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class ExtentTestListener implements ITestListener, ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        ExtentManager.getExtentReports();
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentManager.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = ExtentManager.getExtentReports()
                .createTest(buildFullyQualifiedTestName(result));

        test.assignCategory(result.getMethod().getGroups());
        ExtentReportLogger.setTest(test);
        ExtentReportLogger.info("Test started.");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentReportLogger.pass("Test passed.");
        ExtentReportLogger.clear();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Throwable throwable = result.getThrowable();

        if (throwable != null) {
            ExtentReportLogger.fail(throwable.toString());
        } else {
            ExtentReportLogger.fail("Test failed.");
        }

        ExtentReportLogger.clear();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        Throwable throwable = result.getThrowable();

        if (throwable != null) {
            ExtentReportLogger.skip(throwable.toString());
        } else {
            ExtentReportLogger.skip("Test skipped.");
        }

        ExtentReportLogger.clear();
    }

    private String buildFullyQualifiedTestName(ITestResult result) {
        return result.getTestClass().getName()
                + "."
                + result.getMethod().getMethodName();
    }
}
