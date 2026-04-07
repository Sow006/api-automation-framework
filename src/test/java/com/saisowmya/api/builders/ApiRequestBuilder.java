package com.saisowmya.api.builders;

import com.saisowmya.api.config.SpecFactory;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * ApiRequestBuilder — fluent builder pattern for constructing and executing API requests.
 *
 * Usage example:
 * <pre>
 *   Response response = new ApiRequestBuilder()
 *       .withPath("/users")
 *       .withQueryParam("page", "2")
 *       .get();
 * </pre>
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class ApiRequestBuilder {

    private static final Logger log = LogManager.getLogger(ApiRequestBuilder.class);

    private String path;
    private Object body;
    private String token;
    private final Map<String, String> queryParams  = new HashMap<>();
    private final Map<String, String> pathParams   = new HashMap<>();
    private final Map<String, String> headers      = new HashMap<>();

    public ApiRequestBuilder withPath(String path) {
        this.path = path;
        return this;
    }

    public ApiRequestBuilder withBody(Object body) {
        this.body = body;
        return this;
    }

    public ApiRequestBuilder withAuthToken(String token) {
        this.token = token;
        return this;
    }

    public ApiRequestBuilder withQueryParam(String key, String value) {
        this.queryParams.put(key, value);
        return this;
    }

    public ApiRequestBuilder withPathParam(String key, String value) {
        this.pathParams.put(key, value);
        return this;
    }

    public ApiRequestBuilder withHeader(String key, String value) {
        this.headers.put(key, value);
        return this;
    }

    // ── HTTP Method Execution ─────────────────────────────────────────────────

    public Response get() {
        log.info("GET {}", path);
        return buildSpec()
                .queryParams(queryParams)
                .pathParams(pathParams)
                .when()
                .get(path)
                .then()
                .extract().response();
    }

    public Response post() {
        log.info("POST {}", path);
        var spec = buildSpec().queryParams(queryParams);
        if (body != null) spec = spec.body(body);
        return spec.when().post(path).then().extract().response();
    }

    public Response put() {
        log.info("PUT {}", path);
        var spec = buildSpec().pathParams(pathParams);
        if (body != null) spec = spec.body(body);
        return spec.when().put(path).then().extract().response();
    }

    public Response patch() {
        log.info("PATCH {}", path);
        var spec = buildSpec().pathParams(pathParams);
        if (body != null) spec = spec.body(body);
        return spec.when().patch(path).then().extract().response();
    }

    public Response delete() {
        log.info("DELETE {}", path);
        return buildSpec()
                .pathParams(pathParams)
                .when()
                .delete(path)
                .then()
                .extract().response();
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private RequestSpecification buildSpec() {
        RequestSpecification spec = token != null
                ? given().spec(SpecFactory.getAuthRequestSpec(token))
                : given().spec(SpecFactory.getBaseRequestSpec());

        if (!headers.isEmpty()) {
            spec = spec.headers(headers);
        }
        return spec;
    }
}
