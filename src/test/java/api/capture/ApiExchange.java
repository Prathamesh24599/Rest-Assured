package api.capture;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Map;

@Data
@AllArgsConstructor
public class ApiExchange {

    private String testMethod;
    private String httpMethod;
    private String uri;
    private int statusCode;
    private long durationMs;
    private Map<String, String> requestHeaders;
    private Map<String, String> responseHeaders;
    private String requestBody;
    private String responseBody;
}
