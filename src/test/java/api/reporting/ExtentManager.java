package api.reporting;

import api.constants.ApiConstants;
import api.exceptions.ApiFrameworkException;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ExtentManager {

    private static volatile ExtentReports extentReports;

    private ExtentManager() {
    }

    public static ExtentReports getExtentReports() {
        ExtentReports localReports = extentReports;

        if (localReports == null) {
            synchronized (ExtentManager.class) {
                localReports = extentReports;

                if (localReports == null) {
                    localReports = createExtentReports();
                    extentReports = localReports;
                }
            }
        }

        return localReports;
    }

    public static void flush() {
        ExtentReports reports = extentReports;

        if (reports != null) {
            reports.flush();
        }
    }

    private static ExtentReports createExtentReports() {
        try {
            Path reportDirectory = Path.of(ApiConstants.EXTENT_REPORT_DIRECTORY);
            Files.createDirectories(reportDirectory);

            Path reportPath = reportDirectory.resolve("extent-report.html");

            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter(reportPath.toString());

            sparkReporter.config().setDocumentTitle("API Automation Test Execution");
            sparkReporter.config().setReportName(ApiConstants.FRAMEWORK_NAME);
            sparkReporter.config().setTheme(Theme.STANDARD);
            sparkReporter.config().setEncoding("UTF-8");

            ExtentReports reports = new ExtentReports();
            reports.attachReporter(sparkReporter);
            reports.setSystemInfo("Framework", ApiConstants.FRAMEWORK_NAME);

            return reports;

        } catch (Exception exception) {
            throw new ApiFrameworkException(
                    "Failed to create Extent report",
                    exception
            );
        }
    }
}
