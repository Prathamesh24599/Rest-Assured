package api.listeners;

import api.reporting.AllureCategoriesWriter;
import org.testng.ISuite;
import org.testng.ISuiteListener;

public class AllureCategoriesListener implements ISuiteListener {

    @Override
    public void onStart(ISuite suite) {
        AllureCategoriesWriter.writeCategories();
    }

    @Override
    public void onFinish(ISuite suite) {
        // No action required.
    }
}
