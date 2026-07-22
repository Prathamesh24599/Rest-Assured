package api.listeners;

import api.timing.ApiTimingCollector;
import api.timing.ApiTimingEntry;
import api.timing.ApiTimingFileWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteListener;

import java.util.List;

public class ApiTimingReportListener implements ISuiteListener {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(ApiTimingReportListener.class);

    @Override
    public void onStart(ISuite suite) {
        ApiTimingCollector.clear();
    }

    @Override
    public void onFinish(ISuite suite) {
        List<ApiTimingEntry> entries = ApiTimingCollector.getEntries();

        ApiTimingFileWriter.writeTimingArtifacts(entries);

        LOGGER.info(
                "API timing artifacts written. totalRequests={}, slowRequests={}",
                entries.size(),
                entries.stream().filter(ApiTimingEntry::isSlow).count()
        );
    }
}
