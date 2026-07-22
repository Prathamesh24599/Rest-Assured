package api.reporting;

import api.capture.ApiExchange;
import api.capture.ApiExchangeMarkdownFormatter;
import api.config.ConfigManager;
import api.constants.ConfigKeys;
import io.qameta.allure.Allure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class AllureApiAttachmentWriter {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AllureApiAttachmentWriter.class);

    private static final String ATTACHMENT_NAME = "API failure details";
    private static final String MARKDOWN_CONTENT_TYPE = "text/markdown";
    private static final String MARKDOWN_EXTENSION = ".md";

    private AllureApiAttachmentWriter() {
    }

    public static void attachFailureDetails(String testMethod,
                                            List<ApiExchange> exchanges) {
        if (!isAttachmentEnabled()) {
            return;
        }

        if (exchanges == null || exchanges.isEmpty()) {
            return;
        }

        try {
            String markdown = ApiExchangeMarkdownFormatter.format(
                    testMethod,
                    exchanges
            );

            Allure.addAttachment(
                    ATTACHMENT_NAME,
                    MARKDOWN_CONTENT_TYPE,
                    markdown,
                    MARKDOWN_EXTENSION
            );

        } catch (Exception exception) {
            LOGGER.warn(
                    "Failed to attach API failure details to Allure for test: {}",
                    testMethod,
                    exception
            );
        }
    }

    private static boolean isAttachmentEnabled() {
        return ConfigManager.getInstance()
                .getBoolean(ConfigKeys.ALLURE_ATTACH_API_EXCHANGES_ENABLED, true);
    }
}
