package api.timing;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ApiTimingEntry {

    private String testMethod;
    private String httpMethod;
    private String uri;
    private int statusCode;
    private long durationMs;
    private boolean slow;
    private int thresholdMs;
}
