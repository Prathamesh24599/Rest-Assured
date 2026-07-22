package api.data.seed;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TestDataSeedResponse {

    private String seedId;
    private String scenarioName;
    private Map<String, Object> createdData = new HashMap<>();
}
