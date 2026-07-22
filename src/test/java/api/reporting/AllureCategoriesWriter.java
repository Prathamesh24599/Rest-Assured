package api.reporting;

import api.constants.ApiConstants;
import api.exceptions.ApiFrameworkException;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class AllureCategoriesWriter {

    private static final Path ALLURE_RESULTS_DIR =
            Path.of(ApiConstants.ALLURE_RESULTS_DIRECTORY);

    private static final Path TARGET_CATEGORIES_FILE =
            ALLURE_RESULTS_DIR.resolve("categories.json");

    private static final String SOURCE_CATEGORIES_FILE = "categories.json";

    private AllureCategoriesWriter() {
    }

    public static void writeCategories() {
        try {
            Files.createDirectories(ALLURE_RESULTS_DIR);

            try (InputStream inputStream = Thread.currentThread()
                    .getContextClassLoader()
                    .getResourceAsStream(SOURCE_CATEGORIES_FILE)) {

                if (inputStream == null) {
                    throw new ApiFrameworkException(
                            "Allure categories file was not found: " + SOURCE_CATEGORIES_FILE
                    );
                }

                Files.copy(
                        inputStream,
                        TARGET_CATEGORIES_FILE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (Exception exception) {
            if (exception instanceof ApiFrameworkException) {
                throw (ApiFrameworkException) exception;
            }

            throw new ApiFrameworkException(
                    "Failed to write Allure categories file",
                    exception
            );
        }
    }
}
