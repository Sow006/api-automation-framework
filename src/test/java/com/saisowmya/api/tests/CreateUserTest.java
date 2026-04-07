package com.saisowmya.api.tests;

import com.saisowmya.api.builders.ApiRequestBuilder;
import com.saisowmya.api.models.CreateUserRequest;
import com.saisowmya.api.models.CreateUserRequest.CreateUserResponse;
import com.saisowmya.api.utils.ResponseValidator;
import com.saisowmya.api.utils.TestDataFactory;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * CreateUserTest — tests for POST /users (create user) endpoint.
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class CreateUserTest extends BaseApiTest {

    private static final String USERS_ENDPOINT = "/api/users";

    @Test(description = "POST /users — verify 201 status and response body on user creation")
    public void testCreateUserReturns201() {
        CreateUserRequest payload = TestDataFactory.createRandomUser();

        Response response = new ApiRequestBuilder()
                .withPath(USERS_ENDPOINT)
                .withBody(payload)
                .post();

        ResponseValidator.assertStatusCode(response, 201);
        ResponseValidator.assertContentType(response, "application/json");
        ResponseValidator.logResponse(response);
    }

    @Test(description = "POST /users — verify response contains generated id and createdAt timestamp")
    public void testCreateUserResponseHasIdAndTimestamp() {
        CreateUserRequest payload = TestDataFactory.createRandomUser();

        Response response = new ApiRequestBuilder()
                .withPath(USERS_ENDPOINT)
                .withBody(payload)
                .post();

        ResponseValidator.assertStatusCode(response, 201);

        CreateUserResponse created = response.as(CreateUserResponse.class);

        assertThat(created.getId())
                .as("Created user should have a non-null ID")
                .isNotNull()
                .isNotBlank();

        assertThat(created.getCreatedAt())
                .as("createdAt timestamp should be present")
                .isNotNull()
                .isNotBlank();

        log.info("Created user: {}", created);
    }

    @Test(description = "POST /users — verify request name and job are echoed back in response")
    public void testCreateUserResponseEchoesRequestBody() {
        String name = TestDataFactory.randomName();
        String job  = TestDataFactory.randomJob();
        CreateUserRequest payload = TestDataFactory.createUser(name, job);

        Response response = new ApiRequestBuilder()
                .withPath(USERS_ENDPOINT)
                .withBody(payload)
                .post();

        ResponseValidator.assertStatusCode(response, 201);
        ResponseValidator.assertFieldEquals(response, "name", name);
        ResponseValidator.assertFieldEquals(response, "job", job);

        log.info("Name '{}' and job '{}' echoed correctly", name, job);
    }

    @Test(description = "POST /users — verify each creation generates a unique id")
    public void testEachCreatedUserHasUniqueId() {
        CreateUserRequest payload1 = TestDataFactory.createRandomUser();
        CreateUserRequest payload2 = TestDataFactory.createRandomUser();

        Response r1 = new ApiRequestBuilder().withPath(USERS_ENDPOINT).withBody(payload1).post();
        Response r2 = new ApiRequestBuilder().withPath(USERS_ENDPOINT).withBody(payload2).post();

        ResponseValidator.assertStatusCode(r1, 201);
        ResponseValidator.assertStatusCode(r2, 201);

        String id1 = r1.jsonPath().getString("id");
        String id2 = r2.jsonPath().getString("id");

        assertThat(id1)
                .as("Each POST should return a unique ID")
                .isNotEqualTo(id2);

        log.info("User 1 ID: {} | User 2 ID: {}", id1, id2);
    }

    @Test(description = "POST /users — verify creation with minimal fields (name only)")
    public void testCreateUserWithNameOnly() {
        // Some APIs accept partial payloads — verifying graceful handling
        CreateUserRequest payload = new CreateUserRequest(TestDataFactory.randomName(), null);

        Response response = new ApiRequestBuilder()
                .withPath(USERS_ENDPOINT)
                .withBody(payload)
                .post();

        // reqres.in returns 201 even for partial payloads
        ResponseValidator.assertStatusCode(response, 201);
        ResponseValidator.assertFieldNotNull(response, "id");
    }
}
