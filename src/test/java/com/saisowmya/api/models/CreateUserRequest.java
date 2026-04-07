package com.saisowmya.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * CreateUserRequest — request body for POST /users.
 * CreateUserResponse — response body from POST /users.
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class CreateUserRequest {

    @JsonProperty("name")
    private String name;

    @JsonProperty("job")
    private String job;

    public CreateUserRequest() {}

    public CreateUserRequest(String name, String job) {
        this.name = name;
        this.job = job;
    }

    public String getName() { return name; }
    public String getJob()  { return job; }
    public void setName(String name) { this.name = name; }
    public void setJob(String job)   { this.job = job; }

    // ── Inner response class ──────────────────────────────────────────────────

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CreateUserResponse {

        @JsonProperty("id")
        private String id;

        @JsonProperty("name")
        private String name;

        @JsonProperty("job")
        private String job;

        @JsonProperty("createdAt")
        private String createdAt;

        public String getId()        { return id; }
        public String getName()      { return name; }
        public String getJob()       { return job; }
        public String getCreatedAt() { return createdAt; }

        public void setId(String id)               { this.id = id; }
        public void setName(String name)           { this.name = name; }
        public void setJob(String job)             { this.job = job; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

        @Override
        public String toString() {
            return String.format("CreateUserResponse{id='%s', name='%s', job='%s', createdAt='%s'}",
                    id, name, job, createdAt);
        }
    }
}
