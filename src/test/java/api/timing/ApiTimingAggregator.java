package api.timing;

import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ApiTimingAggregator {

    private ApiTimingAggregator() {
    }

    public static List<EndpointTimingStats> aggregateByEndpoint(List<ApiTimingEntry> entries) {
        Map<String, List<ApiTimingEntry>> groupedEntries = new LinkedHashMap<>();

        for (ApiTimingEntry entry : entries) {
            String endpoint = normalizeEndpoint(entry.getHttpMethod(), entry.getUri());
            groupedEntries.computeIfAbsent(endpoint, ignored -> new ArrayList<>()).add(entry);
        }

        List<EndpointTimingStats> stats = new ArrayList<>();

        for (Map.Entry<String, List<ApiTimingEntry>> groupedEntry : groupedEntries.entrySet()) {
            List<Long> durations = groupedEntry.getValue()
                    .stream()
                    .map(ApiTimingEntry::getDurationMs)
                    .sorted()
                    .toList();

            int count = durations.size();
            long sum = durations.stream().mapToLong(Long::longValue).sum();
            int slowCount = (int) groupedEntry.getValue()
                    .stream()
                    .filter(ApiTimingEntry::isSlow)
                    .count();

            stats.add(
                    EndpointTimingStats.builder()
                            .endpoint(groupedEntry.getKey())
                            .count(count)
                            .averageDurationMs(count == 0 ? 0 : Math.round((double) sum / count))
                            .p50DurationMs(percentile(durations, 50))
                            .p90DurationMs(percentile(durations, 90))
                            .p95DurationMs(percentile(durations, 95))
                            .minDurationMs(durations.isEmpty() ? 0 : durations.get(0))
                            .maxDurationMs(durations.isEmpty() ? 0 : durations.get(durations.size() - 1))
                            .slowCount(slowCount)
                            .build()
            );
        }

        stats.sort(
                Comparator.comparingLong(EndpointTimingStats::getMaxDurationMs)
                        .thenComparingLong(EndpointTimingStats::getAverageDurationMs)
                        .reversed()
        );

        return stats;
    }

    private static long percentile(List<Long> sortedValues, int percentile) {
        if (sortedValues == null || sortedValues.isEmpty()) {
            return 0;
        }

        if (sortedValues.size() == 1) {
            return sortedValues.get(0);
        }

        int index = (int) Math.round((percentile / 100.0) * (sortedValues.size() - 1));
        return sortedValues.get(index);
    }

    private static String normalizeEndpoint(String method, String uri) {
        String path = extractPath(uri);
        String normalizedPath = path.replaceAll("/\\d+", "/{id}")
                .replaceAll(
                        "/[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}",
                        "/{id}"
                );

        return method.toUpperCase() + " " + normalizedPath;
    }

    private static String extractPath(String uri) {
        try {
            URI parsedUri = URI.create(uri);

            if (parsedUri.getPath() != null && !parsedUri.getPath().trim().isEmpty()) {
                return parsedUri.getPath();
            }

            return "/unknown";
        } catch (Exception exception) {
            if (uri != null && uri.startsWith("/")) {
                return uri.split("\\?", 2)[0];
            }

            return "/unknown";
        }
    }
}
