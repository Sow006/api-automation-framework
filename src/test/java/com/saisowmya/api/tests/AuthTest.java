package com.saisowmya.api.tests;

import com.saisowmya.api.builders.ApiRequestBuilder;
import com.saisowmya.api.models.AuthRequest;
import com.saisowmya.api.models.AuthRequest.AuthSuccessResponse;
import com.saisowmya.api.models.AuthRequest.AuthErrorResponse;
import com.saisowmya.api.utils.ResponseValidator;
import com.saisowmya.api.utils.TestDataFactory;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AuthTest — covers POST /login and POST /register endpoints.
 * Tests valid auth, invalid credentials, and missing password scenarios.
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class AuthTest extends BaseApiTest {

    private static final String LOGIN_ENDPOINT    = "/api/login";
    private static final String REGISTER_ENDPOINT = "/api/register";

    // ── POST /login ───────────────────────────────────────────────────────────

    @Test(description = "POST /login — valid credentials return 200 with token")
    public void testSuccessfulLoginReturnsToken() {
        AuthRequest payload = TestDataFactory.validLoginCredentials();

        Response response = new ApiRequestBuilder()
                .withPath(LOGIN_ENDPOINT)
                .withBody(payload)
                .post();

        ResponseValidator.assertStatusCode(response, 200);
        ResponseValidator.assertContentType(response, "application/json");

        AuthSuccessResponse auth = response.as(AuthSuccessResponse.class);

        assertThat(auth.getToken())
                .as("Token should be present and non-blank on successful login")
                .isNotNull()
                .isNotBlank();

        log.info("Login successful — token received (length: {})", auth.getToken().length());
    }

    @Test(description = "POST /login — invalid credentials return 400 with error message")
    public void testLoginWithInvalidCredentialsReturns400() {
        AuthRequest payload = TestDataFactory.invalidLoginCredentials();

        Response response = new ApiRequestBuilder()
                .withPath(LOGIN_ENDPOINT)
                .withBody(payload)
                .post();

        ResponseValidator.assertStatusCode(response, 400);

        AuthErrorResponse error = response.as(AuthErrorResponse.class);

        assertThat(error.getError())
                .as("Error message should be present on failed login")
                .isNotNull()
                .isNotBlank();

        log.info("Expected error: {}", error.getError());
    }

    @Test(description = "POST /login — missing password returns 400 with error message")
    public void testLoginWithMissingPasswordReturns400() {
        AuthRequest payload = TestDataFactory.missingPasswordCredentials();

        Response response = new ApiRequestBuilder()
                .withPath(LOGIN_ENDPOINT)
                .withBody(payload)
                .post();

        ResponseValidator.assertStatusCode(response, 400);

        String errorMsg = response.jsonPath().getString("error");
        assertThat(errorMsg)
                .as("Should indicate missing password")
                .containsIgnoringCase("Missing password");

        log.info("Missing password error: {}", errorMsg);
    }

    @Test(description = "POST /login — verify response time SLA < 2000ms")
    public void testLoginResponseTimeSLA() {
        AuthRequest payload = TestDataFactory.validLoginCredentials();

        Response response = new ApiRequestBuilder()
                .withPath(LOGIN_ENDPOINT)
                .withBody(payload)
                .post();

        ResponseValidator.assertStatusCode(response, 200);
        ResponseValidator.assertResponseTimeUnder(response, 2000);
        log.info("Login response time: {}ms", response.getTime());
    }

    // ── POST /register ────────────────────────────────────────────────────────

    @Test(description = "POST /register — successful registration returns 200 with token and id")
    public void testSuccessfulRegistrationReturnsTokenAndId() {
        AuthRequest payload = TestDataFactory.validRegisterCredentials();

        Response response = new ApiRequestBuilder()
                .withPath(REGISTER_ENDPOINT)
                .withBody(payload)
                .post();

        ResponseValidator.assertStatusCode(response, 200);

        AuthSuccessResponse auth = response.as(AuthSuccessResponse.class);

        assertThat(auth.getToken()).as("Token should be present").isNotBlank();
        assertThat(auth.getId()).as("ID should be present").isNotNull().isPositive();

        log.info("Registration successful — ID: {}, token length: {}", auth.getId(), auth.getToken().length());
    }

    @Test(description = "POST /register — missing password returns 400 with error")
    public void testRegistrationWithMissingPasswordReturns400() {
        AuthRequest payload = new AuthRequest("sydney@fife.com", null);

        Response response = new ApiRequestBuilder()
                .withPath(REGISTER_ENDPOINT)
                .withBody(payload)
                .post();

        ResponseValidator.assertStatusCode(response, 400);
        ResponseValidator.assertFieldNotNull(response, "error");
    }
}
