package com.saisowmya.api.config;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import static org.hamcrest.Matchers.lessThan;

/**
 * SpecFactory — builds reusable RestAssured RequestSpec and ResponseSpec.
 * All tests share these specs, ensuring consistent headers, base URL, and logging.
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class SpecFactory {

    private static final Logger log = LogManager.getLogger(SpecFactory.class);
    private static final ApiConfig config = ApiConfig.getInstance();

    private SpecFactory() {}

    /**
     * Base request spec: base URL, JSON content-type, logging on failure.
     */
    public static RequestSpecification getBaseRequestSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(config.getBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .log(LogDetail.ALL)
                .build();
    }

    /**
     * Authenticated request spec — includes Bearer token.
     */
    public static RequestSpecification getAuthRequestSpec(String token) {
        return new RequestSpecBuilder()
                .addRequestSpecification(getBaseRequestSpec())
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    /**
     * Base response spec: expect 200, response time < 3s.
     */
    public static ResponseSpecification getBaseResponseSpec() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(3000L))
                .log(LogDetail.ALL)
                .build();
    }

    /**
     * Call once in @BeforeSuite to apply globally.
     */
    public static void configureRestAssured() {
        RestAssured.baseURI = config.getBaseUrl();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        log.info("RestAssured configured — baseURI: {}", config.getBaseUrl());
    }
}
