package com.saisowmya.api.tests;

import com.saisowmya.api.builders.ApiRequestBuilder;
import com.saisowmya.api.models.CreateUserRequest;
import com.saisowmya.api.utils.ResponseValidator;
import com.saisowmya.api.utils.TestDataFactory;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * UpdateDeleteUserTest — covers PUT, PATCH, and DELETE operations on /users/{id}.
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class UpdateDeleteUserTest extends BaseApiTest {

    private static final String USER_BY_ID = "/api/users/2";

    // ── PUT /users/{id} ───────────────────────────────────────────────────────

    @Test(description = "PUT /users/{id} — full update returns 200 with updated fields")
    public void testPutUserReturns200WithUpdatedFields() {
        String newName = TestDataFactory.randomName();
        String newJob  = TestDataFactory.randomJob();

        CreateUserRequest payload = new CreateUserRequest(newName, newJob);

        Response response = new ApiRequestBuilder()
                .withPath(USER_BY_ID)
                .withBody(payload)
                .put();

        ResponseValidator.assertStatusCode(response, 200);
        ResponseValidator.assertFieldEquals(response, "name", newName);
        ResponseValidator.assertFieldEquals(response, "job", newJob);
        ResponseValidator.assertFieldNotNull(response, "updatedAt");

        log.info("PUT response: {}", response.asPrettyString());
    }

    @Test(description = "PUT /users/{id} — verify updatedAt timestamp is returned")
    public void testPutUserReturnsUpdatedAtTimestamp() {
        CreateUserRequest payload = TestDataFactory.createRandomUser();

        Response response = new ApiRequestBuilder()
                .withPath(USER_BY_ID)
                .withBody(payload)
                .put();

        ResponseValidator.assertStatusCode(response, 200);

        String updatedAt = response.jsonPath().getString("updatedAt");
        assertThat(updatedAt)
                .as("updatedAt timestamp must be present after PUT")
                .isNotNull()
                .isNotBlank();
    }

    // ── PATCH /users/{id} ─────────────────────────────────────────────────────

    @Test(description = "PATCH /users/{id} — partial update (job only) returns 200")
    public void testPatchUserJobOnly() {
        String updatedJob = TestDataFactory.randomJob();
        CreateUserRequest payload = new CreateUserRequest(null, updatedJob);

        Response response = new ApiRequestBuilder()
                .withPath(USER_BY_ID)
                .withBody(payload)
                .patch();

        ResponseValidator.assertStatusCode(response, 200);
        ResponseValidator.assertFieldEquals(response, "job", updatedJob);
        ResponseValidator.assertFieldNotNull(response, "updatedAt");

        log.info("PATCH job updated to: {}", updatedJob);
    }

    @Test(description = "PATCH /users/{id} — verify updatedAt changes after PATCH")
    public void testPatchReturnsUpdatedAtTimestamp() {
        CreateUserRequest payload = new CreateUserRequest(TestDataFactory.randomName(), null);

        Response response = new ApiRequestBuilder()
                .withPath(USER_BY_ID)
                .withBody(payload)
                .patch();

        ResponseValidator.assertStatusCode(response, 200);
        assertThat(response.jsonPath().getString("updatedAt")).isNotBlank();
    }

    // ── DELETE /users/{id} ────────────────────────────────────────────────────

    @Test(description = "DELETE /users/{id} — verify 204 No Content response")
    public void testDeleteUserReturns204() {
        Response response = new ApiRequestBuilder()
                .withPath(USER_BY_ID)
                .delete();

        ResponseValidator.assertStatusCode(response, 204);
        ResponseValidator.assertResponseTimeUnder(response, 2000);

        assertThat(response.getBody().asString())
                .as("DELETE response body should be empty")
                .isEmpty();

        log.info("DELETE confirmed: 204 No Content");
    }

    @Test(description = "DELETE /users/{id} — verify response time SLA < 1500ms")
    public void testDeleteResponseTimeSLA() {
        Response response = new ApiRequestBuilder()
                .withPath(USER_BY_ID)
                .delete();

        ResponseValidator.assertStatusCode(response, 204);
        ResponseValidator.assertResponseTimeUnder(response, 1500);
        log.info("DELETE response time: {}ms", response.getTime());
    }
}
