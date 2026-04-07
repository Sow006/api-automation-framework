package com.saisowmya.api.utils;

import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ResponseValidator — reusable response assertion helpers.
 * Centralises status code, header, body, and schema assertions.
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class ResponseValidator {

    private static final Logger log = LogManager.getLogger(ResponseValidator.class);

    private ResponseValidator() {}

    public static void assertStatusCode(Response response, int expected) {
        log.debug("Asserting status code: expected={}, actual={}", expected, response.getStatusCode());
        assertThat(response.getStatusCode())
                .as("Expected HTTP status %d but got %d.\nBody: %s",
                        expected, response.getStatusCode(), response.getBody().asPrettyString())
                .isEqualTo(expected);
    }

    public static void assertResponseTimeUnder(Response response, long maxMillis) {
        long actual = response.getTime();
        log.debug("Response time: {}ms (limit: {}ms)", actual, maxMillis);
        assertThat(actual)
                .as("Response time %dms exceeded limit of %dms", actual, maxMillis)
                .isLessThan(maxMillis);
    }

    public static void assertContentType(Response response, String expectedType) {
        assertThat(response.getContentType())
                .as("Content-Type mismatch")
                .contains(expectedType);
    }

    public static void assertFieldNotNull(Response response, String jsonPath) {
        Object value = response.jsonPath().get(jsonPath);
        assertThat(value)
                .as("Expected field '%s' to be non-null", jsonPath)
                .isNotNull();
    }

    public static void assertFieldEquals(Response response, String jsonPath, Object expected) {
        Object actual = response.jsonPath().get(jsonPath);
        assertThat(actual)
                .as("Field '%s' mismatch — expected '%s' but got '%s'", jsonPath, expected, actual)
                .isEqualTo(expected);
    }

    public static void assertFieldContains(Response response, String jsonPath, String substring) {
        String actual = response.jsonPath().getString(jsonPath);
        assertThat(actual)
                .as("Field '%s' value '%s' does not contain '%s'", jsonPath, actual, substring)
                .contains(substring);
    }

    public static void assertListNotEmpty(Response response, String jsonPath) {
        java.util.List<?> list = response.jsonPath().getList(jsonPath);
        assertThat(list)
                .as("List at '%s' should not be empty", jsonPath)
                .isNotEmpty();
    }

    public static void assertListSize(Response response, String jsonPath, int expectedSize) {
        java.util.List<?> list = response.jsonPath().getList(jsonPath);
        assertThat(list)
                .as("List at '%s' should have size %d but was %d", jsonPath, expectedSize, list.size())
                .hasSize(expectedSize);
    }

    /**
     * JSON Schema validation — validates response body against a schema file from resources.
     *
     * @param response     the API response
     * @param schemaFile   filename inside src/test/resources/schemas/ (e.g. "user-schema.json")
     */
    public static void assertMatchesSchema(Response response, String schemaFile) {
        log.info("Validating response against schema: {}", schemaFile);
        response.then().assertThat()
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/" + schemaFile));
    }

    public static void logResponse(Response response) {
        log.info("Status: {} | Time: {}ms | Body: {}",
                response.getStatusCode(), response.getTime(), response.getBody().asPrettyString());
    }
}
