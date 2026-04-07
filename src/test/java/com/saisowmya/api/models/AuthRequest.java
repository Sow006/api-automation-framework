package com.saisowmya.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * LoginRequest / LoginResponse — for POST /login and POST /register endpoints.
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class AuthRequest {

    @JsonProperty("email")
    private String email;

    @JsonProperty("password")
    private String password;

    public AuthRequest() {}

    public AuthRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail()    { return email; }
    public String getPassword() { return password; }
    public void setEmail(String email)       { this.email = email; }
    public void setPassword(String password) { this.password = password; }

    // ── Success response ──────────────────────────────────────────────────────

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AuthSuccessResponse {

        @JsonProperty("token")
        private String token;

        @JsonProperty("id")
        private Integer id;

        public String  getToken() { return token; }
        public Integer getId()    { return id; }
        public void setToken(String token) { this.token = token; }
        public void setId(Integer id)      { this.id = id; }
    }

    // ── Error response ────────────────────────────────────────────────────────

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AuthErrorResponse {

        @JsonProperty("error")
        private String error;

        public String getError() { return error; }
        public void setError(String error) { this.error = error; }
    }
}
