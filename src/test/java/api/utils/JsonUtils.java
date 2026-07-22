package api.utils;

import api.exceptions.ApiFrameworkException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

public final class JsonUtils {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .findAndRegisterModules()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private JsonUtils() {
    }

    public static ObjectMapper objectMapper() {
        return OBJECT_MAPPER;
    }

    public static String toJson(Object value) {
        try {
            return OBJECT_MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new ApiFrameworkException("Failed to serialize object to JSON", exception);
        }
    }

    public static <T> T fromJson(String json, Class<T> targetClass) {
        try {
            return OBJECT_MAPPER.readValue(json, targetClass);
        } catch (JsonProcessingException exception) {
            throw new ApiFrameworkException(
                    "Failed to deserialize JSON to " + targetClass.getName(),
                    exception
            );
        }
    }

    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        try {
            return OBJECT_MAPPER.readValue(json, typeReference);
        } catch (JsonProcessingException exception) {
            throw new ApiFrameworkException(
                    "Failed to deserialize JSON using type reference",
                    exception
            );
        }
    }

    public static <T> T responseAs(Response response, Class<T> targetClass) {
        return fromJson(response.asString(), targetClass);
    }

    public static List<Map<String, Object>> readListOfMapsFromClasspath(String resourcePath) {
        String json = FileUtility.readClasspathResourceAsString(resourcePath);

        return fromJson(json, new TypeReference<List<Map<String, Object>>>() {
        });
    }

    public static Map<String, Object> readMapFromClasspath(String resourcePath) {
        String json = FileUtility.readClasspathResourceAsString(resourcePath);

        return fromJson(json, new TypeReference<Map<String, Object>>() {
        });
    }

    public static String prettyPrint(String json) {
        Object parsed = fromJson(json, Object.class);
        return toJson(parsed);
    }
}
