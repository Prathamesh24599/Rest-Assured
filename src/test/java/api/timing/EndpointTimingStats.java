package api.timing;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EndpointTimingStats {

    private String endpoint;
    private int count;
    private long averageDurationMs;
    private long p50DurationMs;
    private long p90DurationMs;
    private long p95DurationMs;
    private long minDurationMs;
    private long maxDurationMs;
    private int slowCount;
}
