package api.timing;

import api.constants.ApiConstants;
import api.exceptions.ApiFrameworkException;
import api.utils.JsonUtils;

import java.nio.file.Path;
import java.util.List;

public final class ApiTimingFileWriter {

    private static final Path OUTPUT_DIR =
            Path.of(ApiConstants.API_TIMING_DIRECTORY);

    private static final Path ALL_TIMINGS_FILE =
            OUTPUT_DIR.resolve("api-timing.json");

    private static final Path SLOW_TIMINGS_FILE =
            OUTPUT_DIR.resolve("slow-api-requests.json");

    private static final Path ENDPOINT_TIMINGS_FILE =
            OUTPUT_DIR.resolve("endpoint-timing.json");

    private ApiTimingFileWriter() {
    }

    public static void writeTimingArtifacts(List<ApiTimingEntry> entries) {
        try {
            java.nio.file.Files.createDirectories(OUTPUT_DIR);

            java.nio.file.Files.writeString(
                    ALL_TIMINGS_FILE,
                    JsonUtils.toJson(entries),
                    java.nio.charset.StandardCharsets.UTF_8
            );

            List<ApiTimingEntry> slowEntries = entries.stream()
                    .filter(ApiTimingEntry::isSlow)
                    .toList();

            java.nio.file.Files.writeString(
                    SLOW_TIMINGS_FILE,
                    JsonUtils.toJson(slowEntries),
                    java.nio.charset.StandardCharsets.UTF_8
            );

            List<EndpointTimingStats> endpointTimingStats =
                    ApiTimingAggregator.aggregateByEndpoint(entries);

            java.nio.file.Files.writeString(
                    ENDPOINT_TIMINGS_FILE,
                    JsonUtils.toJson(endpointTimingStats),
                    java.nio.charset.StandardCharsets.UTF_8
            );

        } catch (Exception exception) {
            throw new ApiFrameworkException(
                    "Failed to write API timing artifacts",
                    exception
            );
        }
    }
}
