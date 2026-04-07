package com.saisowmya.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * User — POJO representing a user resource from the reqres.in API.
 *
 * Author: Sai Sowmya Bhogavilli
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    @JsonProperty("id")
    private int id;

    @JsonProperty("email")
    private String email;

    @JsonProperty("first_name")
    private String firstName;

    @JsonProperty("last_name")
    private String lastName;

    @JsonProperty("avatar")
    private String avatar;

    // Default constructor for Jackson
    public User() {}

    public User(String email, String firstName, String lastName) {
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    // Getters
    public int    getId()        { return id; }
    public String getEmail()     { return email; }
    public String getFirstName() { return firstName; }
    public String getLastName()  { return lastName; }
    public String getAvatar()    { return avatar; }

    // Setters
    public void setId(int id)               { this.id = id; }
    public void setEmail(String email)      { this.email = email; }
    public void setFirstName(String name)   { this.firstName = name; }
    public void setLastName(String name)    { this.lastName = name; }
    public void setAvatar(String avatar)    { this.avatar = avatar; }

    @Override
    public String toString() {
        return String.format("User{id=%d, email='%s', firstName='%s', lastName='%s'}",
                id, email, firstName, lastName);
    }
}
