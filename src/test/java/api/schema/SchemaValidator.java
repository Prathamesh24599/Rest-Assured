package api.schema;

import api.exceptions.SchemaValidationException;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;

public final class SchemaValidator {

    private SchemaValidator() {
    }

    public static void validateResponseAgainstClasspathSchema(Response response,
                                                              String schemaPath) {
        try {
            response.then()
                    .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(schemaPath));
        } catch (AssertionError assertionError) {
            throw new SchemaValidationException(
                    "JSON schema validation failed for schema: " + schemaPath,
                    assertionError
            );
        }
    }

    public static void validateJsonAgainstClasspathSchema(String json,
                                                          String schemaPath) {
        try {
            io.restassured.module.jsv.JsonSchemaValidator
                    .matchesJsonSchemaInClasspath(schemaPath)
                    .matches(json);
        } catch (AssertionError assertionError) {
            throw new SchemaValidationException(
                    "JSON schema validation failed for schema: " + schemaPath,
                    assertionError
            );
        }
    }
}
