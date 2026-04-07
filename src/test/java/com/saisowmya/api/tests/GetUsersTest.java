package com.saisowmya.api.tests;

import com.saisowmya.api.builders.ApiRequestBuilder;
import com.saisowmya.api.models.User;
import com.saisowmya.api.models.UserListResponse;
import com.saisowmya.api.utils.ResponseValidator;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * GetUsersTest — tests for GET /users and GET /users/{id} endpoints.
 * Target API: https://reqres.in (free public REST API)
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class GetUsersTest extends BaseApiTest {

    private static final String USERS_ENDPOINT = "/api/users";

    // ── GET /users (list) ─────────────────────────────────────────────────────

    @Test(description = "GET /users — verify 200 status and response structure")
    public void testGetUsersReturns200() {
        Response response = new ApiRequestBuilder()
                .withPath(USERS_ENDPOINT)
                .withQueryParam("page", "1")
                .get();

        ResponseValidator.assertStatusCode(response, 200);
        ResponseValidator.assertContentType(response, "application/json");
        ResponseValidator.assertResponseTimeUnder(response, 3000);
        ResponseValidator.logResponse(response);
    }

    @Test(description = "GET /users — verify pagination fields are present and valid")
    public void testGetUsersContainsPaginationFields() {
        Response response = new ApiRequestBuilder()
                .withPath(USERS_ENDPOINT)
                .withQueryParam("page", "1")
                .get();

        ResponseValidator.assertStatusCode(response, 200);
        ResponseValidator.assertFieldNotNull(response, "page");
        ResponseValidator.assertFieldNotNull(response, "per_page");
        ResponseValidator.assertFieldNotNull(response, "total");
        ResponseValidator.assertFieldNotNull(response, "total_pages");

        // Deserialize and verify
        UserListResponse userList = response.as(UserListResponse.class);

        assertThat(userList.getPage())
                .as("Page number should be 1")
                .isEqualTo(1);
        assertThat(userList.getData())
                .as("User list should not be empty")
                .isNotEmpty();
        assertThat(userList.getPerPage())
                .as("Per-page count should be positive")
                .isPositive();
    }

    @Test(description = "GET /users — verify each user has id, email, first_name, last_name",
          dataProvider = "pageNumbers")
    public void testAllUsersHaveRequiredFields(int page) {
        Response response = new ApiRequestBuilder()
                .withPath(USERS_ENDPOINT)
                .withQueryParam("page", String.valueOf(page))
                .get();

        ResponseValidator.assertStatusCode(response, 200);

        UserListResponse userList = response.as(UserListResponse.class);

        assertThat(userList.getData()).isNotEmpty();

        for (User user : userList.getData()) {
            assertThat(user.getId()).as("User ID must be positive").isPositive();
            assertThat(user.getEmail()).as("Email must not be blank").isNotBlank();
            assertThat(user.getFirstName()).as("First name must not be blank").isNotBlank();
            assertThat(user.getLastName()).as("Last name must not be blank").isNotBlank();
            assertThat(user.getEmail()).as("Email format invalid").contains("@");
        }

        log.info("Verified {} users on page {}", userList.getData().size(), page);
    }

    @Test(description = "GET /users — verify page 2 returns different users than page 1")
    public void testPaginationReturnsDifferentUsers() {
        Response page1 = new ApiRequestBuilder()
                .withPath(USERS_ENDPOINT)
                .withQueryParam("page", "1")
                .get();

        Response page2 = new ApiRequestBuilder()
                .withPath(USERS_ENDPOINT)
                .withQueryParam("page", "2")
                .get();

        UserListResponse list1 = page1.as(UserListResponse.class);
        UserListResponse list2 = page2.as(UserListResponse.class);

        assertThat(list1.getPage()).isEqualTo(1);
        assertThat(list2.getPage()).isEqualTo(2);

        // User IDs on page 1 must not overlap with page 2
        java.util.List<Integer> ids1 = list1.getData().stream().map(User::getId).toList();
        java.util.List<Integer> ids2 = list2.getData().stream().map(User::getId).toList();

        assertThat(ids1).doesNotContainAnyElementsOf(ids2);
        log.info("Page 1 IDs: {} | Page 2 IDs: {}", ids1, ids2);
    }

    // ── GET /users/{id} ───────────────────────────────────────────────────────

    @Test(description = "GET /users/{id} — verify single user returns correct structure")
    public void testGetSingleUserById() {
        int userId = 2;

        Response response = new ApiRequestBuilder()
                .withPath(USERS_ENDPOINT + "/" + userId)
                .get();

        ResponseValidator.assertStatusCode(response, 200);
        ResponseValidator.assertFieldNotNull(response, "data.id");
        ResponseValidator.assertFieldNotNull(response, "data.email");
        ResponseValidator.assertFieldEquals(response, "data.id", userId);

        log.info("Single user response: {}", response.asPrettyString());
    }

    @Test(description = "GET /users/{id} — non-existent user returns 404")
    public void testGetNonExistentUserReturns404() {
        Response response = new ApiRequestBuilder()
                .withPath(USERS_ENDPOINT + "/9999")
                .get();

        ResponseValidator.assertStatusCode(response, 404);
        log.info("404 confirmed for non-existent user ID");
    }

    @Test(description = "GET /users — verify response time SLA < 2000ms")
    public void testGetUsersResponseTimeSLA() {
        Response response = new ApiRequestBuilder()
                .withPath(USERS_ENDPOINT)
                .withQueryParam("page", "1")
                .get();

        ResponseValidator.assertStatusCode(response, 200);
        ResponseValidator.assertResponseTimeUnder(response, 2000);
        log.info("Response time: {}ms", response.getTime());
    }

    // ── Data Provider ─────────────────────────────────────────────────────────

    @DataProvider(name = "pageNumbers")
    public Object[][] pageNumbers() {
        return new Object[][] { {1}, {2} };
    }
}
