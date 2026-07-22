package api.listeners;

import api.reporting.AllureEnvironmentWriter;
import org.testng.ISuite;
import org.testng.ISuiteListener;

public class AllureEnvironmentListener implements ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        AllureEnvironmentWriter.writeEnvironmentInfo();
    }

    @Override
    public void onFinish(ISuite suite) {
        // No action required.
    }
}
