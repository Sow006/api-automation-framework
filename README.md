# 🔌 API Automation Framework
### RestAssured + TestNG + Builder Pattern

[![CI](https://github.com/saisowmya/api-automation-framework/actions/workflows/api-regression.yml/badge.svg)](https://github.com/saisowmya/api-automation-framework/actions)
[![Java](https://img.shields.io/badge/Java-11-orange)](https://openjdk.org/projects/jdk/11/)
[![RestAssured](https://img.shields.io/badge/RestAssured-5.4-green)](https://rest-assured.io/)
[![TestNG](https://img.shields.io/badge/TestNG-7.9-blue)](https://testng.org/)

> **Author:** Sai Sowmya Bhogavilli | Test Automation Engineer | ISTQB Certified  
> **Target API:** [reqres.in](https://reqres.in) — free public REST API for testing

---

## 📋 Framework Overview

Production-grade REST API test automation framework demonstrating senior-level engineering:

- **Fluent Builder Pattern** — `ApiRequestBuilder` chains readable, reusable requests
- **POJO-based deserialization** — Jackson maps responses to typed Java objects
- **Centralised assertions** — `ResponseValidator` provides DRY, reusable assertions
- **Schema validation** — JSON Schema validation via `json-schema-validator`
- **Dynamic test data** — Java Faker generates realistic, unique data per test run
- **Parallel execution** — TestNG runs test classes concurrently (thread-count: 3)
- **Rich HTML reports** — ExtentReports with category grouping per test class
- **CI/CD pipeline** — GitHub Actions with JUnit XML result publishing

---

## 🏗️ Project Structure

```
api-automation-framework/
├── src/test/java/com/saisowmya/api/
│   ├── config/
│   │   ├── ApiConfig.java              # Centralised config (env-aware, CLI override)
│   │   └── SpecFactory.java            # Reusable RestAssured request/response specs
│   ├── models/
│   │   ├── User.java                   # User POJO (GET /users response)
│   │   ├── UserListResponse.java       # Paginated list response wrapper
│   │   ├── CreateUserRequest.java      # POST /users request + response POJOs
│   │   └── AuthRequest.java            # Login/register request + response POJOs
│   ├── builders/
│   │   └── ApiRequestBuilder.java      # Fluent builder for GET/POST/PUT/PATCH/DELETE
│   ├── utils/
│   │   ├── ResponseValidator.java      # Reusable assertions (status, schema, fields, SLA)
│   │   ├── TestDataFactory.java        # Dynamic test data via Java Faker
│   │   └── ApiExtentReportManager.java # HTML report lifecycle
│   └── tests/
│       ├── BaseApiTest.java            # Suite hooks, RestAssured config, reporting
│       ├── GetUsersTest.java           # GET /users + GET /users/{id} scenarios
│       ├── CreateUserTest.java         # POST /users scenarios
│       ├── UpdateDeleteUserTest.java   # PUT, PATCH, DELETE scenarios
│       └── AuthTest.java              # POST /login + POST /register scenarios
├── src/test/resources/
│   ├── config/
│   │   └── api-config-staging.properties
│   └── testng-api.xml
├── .github/workflows/
│   └── api-regression.yml
└── pom.xml
```

---

## ✅ Test Scenarios Covered

### GET Users (`GetUsersTest.java`) — 6 tests
| Test | Validates |
|------|-----------|
| `testGetUsersReturns200` | Status 200, content-type, response time |
| `testGetUsersContainsPaginationFields` | page, per_page, total, total_pages fields |
| `testAllUsersHaveRequiredFields` | All users have id, email, name fields (data-driven) |
| `testPaginationReturnsDifferentUsers` | Page 1 and Page 2 have non-overlapping IDs |
| `testGetSingleUserById` | Single user structure and correct ID echo |
| `testGetNonExistentUserReturns404` | 404 for unknown user ID |

### Create User (`CreateUserTest.java`) — 5 tests
| Test | Validates |
|------|-----------|
| `testCreateUserReturns201` | 201 status on creation |
| `testCreateUserResponseHasIdAndTimestamp` | id and createdAt present in response |
| `testCreateUserResponseEchoesRequestBody` | name and job echoed back correctly |
| `testEachCreatedUserHasUniqueId` | Two concurrent creations produce unique IDs |
| `testCreateUserWithNameOnly` | Partial payload handled gracefully |

### Update & Delete (`UpdateDeleteUserTest.java`) — 5 tests
| Test | Validates |
|------|-----------|
| `testPutUserReturns200WithUpdatedFields` | Full update returns new values |
| `testPutUserReturnsUpdatedAtTimestamp` | updatedAt timestamp present after PUT |
| `testPatchUserJobOnly` | Partial update (PATCH) updates only specified fields |
| `testDeleteUserReturns204` | 204 No Content with empty body |
| `testDeleteResponseTimeSLA` | Delete completes under 1500ms |

### Authentication (`AuthTest.java`) — 6 tests
| Test | Validates |
|------|-----------|
| `testSuccessfulLoginReturnsToken` | Valid login returns non-blank token |
| `testLoginWithInvalidCredentialsReturns400` | Bad credentials → 400 + error message |
| `testLoginWithMissingPasswordReturns400` | Missing password → 400 |
| `testLoginResponseTimeSLA` | Login completes under 2000ms |
| `testSuccessfulRegistrationReturnsTokenAndId` | Registration returns token + ID |
| `testRegistrationWithMissingPasswordReturns400` | Missing password on register → 400 |

---

## 🚀 How to Run

### Prerequisites
- Java 11+
- Maven 3.8+
- Internet access (tests call reqres.in)

### Run all tests
```bash
mvn clean test
```

### Run specific test class
```bash
mvn clean test -Dtest=AuthTest
```

### Run against specific environment
```bash
mvn clean test -Denv=staging
```

### Run in parallel
Parallel execution is configured in `testng-api.xml` (`thread-count="3"`).

---

## 📊 Reports

HTML reports generated at:
```
test-output/reports/API_Report_<timestamp>.html
```

---

## 🛠️ Tech Stack

| Tool | Version | Purpose |
|------|---------|---------|
| RestAssured | 5.4.0 | REST API testing DSL |
| TestNG | 7.9 | Test framework & parallel execution |
| Jackson | 2.16 | POJO serialization/deserialization |
| JSON Schema Validator | 5.4 | Contract / schema validation |
| AssertJ | 3.25 | Fluent, readable assertions |
| Java Faker | 1.0.2 | Dynamic test data generation |
| ExtentReports | 5.1.1 | HTML test reports |
| GitHub Actions | — | CI/CD pipeline |

---

## 💡 Design Patterns Used

- **Builder Pattern** — `ApiRequestBuilder` for fluent, readable request construction
- **Factory Pattern** — `TestDataFactory` centralises all test data creation
- **Spec Pattern** — `SpecFactory` provides shared RestAssured request/response specs
- **POJO Deserialization** — Typed response mapping instead of raw JSON parsing
