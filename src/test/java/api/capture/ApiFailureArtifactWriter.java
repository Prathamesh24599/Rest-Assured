package api.capture;

import api.constants.ApiConstants;
import api.exceptions.ApiFrameworkException;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ApiFailureArtifactWriter {

    private static final Path OUTPUT_DIR = Path.of(ApiConstants.API_FAILURE_DIRECTORY);

    private ApiFailureArtifactWriter() {
    }

    public static void writeFailureArtifact(String testMethod,
                                            List<ApiExchange> exchanges) {
        if (exchanges == null || exchanges.isEmpty()) {
            return;
        }

        try {
            Files.createDirectories(OUTPUT_DIR);

            Path outputFile = OUTPUT_DIR.resolve(toSafeFileName(testMethod) + ".md");

            Files.writeString(
                    outputFile,
                    ApiExchangeMarkdownFormatter.format(testMethod, exchanges),
                    StandardCharsets.UTF_8
            );

        } catch (Exception exception) {
            throw new ApiFrameworkException(
                    "Failed to write API failure artifact for " + testMethod,
                    exception
            );
        }
    }

    private static String toSafeFileName(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "unknown-test";
        }

        return value.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
