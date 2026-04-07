package com.saisowmya.api.utils;

import com.github.javafaker.Faker;
import com.saisowmya.api.models.AuthRequest;
import com.saisowmya.api.models.CreateUserRequest;

import java.util.Locale;

/**
 * TestDataFactory — generates dynamic, realistic test data using Java Faker.
 * Ensures tests are independent and never rely on hardcoded brittle data.
 *
 * Author: Sai Sowmya Bhogavilli
 */
public class TestDataFactory {

    private static final Faker faker = new Faker(new Locale("en"));

    private TestDataFactory() {}

    public static CreateUserRequest createRandomUser() {
        return new CreateUserRequest(
                faker.name().fullName(),
                faker.job().title()
        );
    }

    public static CreateUserRequest createUser(String name, String job) {
        return new CreateUserRequest(name, job);
    }

    public static AuthRequest validLoginCredentials() {
        // reqres.in pre-registered test account
        return new AuthRequest("eve.holt@reqres.in", "cityslicka");
    }

    public static AuthRequest validRegisterCredentials() {
        return new AuthRequest("eve.holt@reqres.in", "pistol");
    }

    public static AuthRequest invalidLoginCredentials() {
        return new AuthRequest(faker.internet().emailAddress(), "wrong_password");
    }

    public static AuthRequest missingPasswordCredentials() {
        return new AuthRequest("eve.holt@reqres.in", null);
    }

    public static String randomName()     { return faker.name().fullName(); }
    public static String randomJob()      { return faker.job().title(); }
    public static String randomEmail()    { return faker.internet().emailAddress(); }
}
