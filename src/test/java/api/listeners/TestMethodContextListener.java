package api.listeners;

import api.capture.ApiExchange;
import api.capture.ApiExchangeCollector;
import api.capture.ApiFailureArtifactWriter;
import api.context.TestExecutionContext;
import api.reporting.AllureApiAttachmentWriter;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.util.List;

public class TestMethodContextListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        TestExecutionContext.setCurrentTestMethod(buildFullyQualifiedTestName(result));
        ApiExchangeCollector.clear();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        cleanup();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testMethod = TestExecutionContext.getCurrentTestMethod();
        List<ApiExchange> exchanges = ApiExchangeCollector.getCurrentTestExchanges();

        ApiFailureArtifactWriter.writeFailureArtifact(testMethod, exchanges);
        AllureApiAttachmentWriter.attachFailureDetails(testMethod, exchanges);

        cleanup();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        cleanup();
    }

    private void cleanup() {
        ApiExchangeCollector.clear();
        TestExecutionContext.clear();
    }

    private String buildFullyQualifiedTestName(ITestResult result) {
        String className = result.getTestClass().getName();
        String methodName = result.getMethod().getMethodName();

        return className + "." + methodName;
    }
}
