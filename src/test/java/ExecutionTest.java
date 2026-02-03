import io.restassured.http.ContentType;
import org.junit.jupiter.api.*;
import utils.ConfigurationReader;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ExecutionTest {

    private static String token;

    @BeforeAll
    public static void setup() {
        // Using our hidden Base URL from properties file
        baseURI = ConfigurationReader.getProperty("base.url");
    }

    @Test
    @Order(1)
    @DisplayName("Should authenticate user to get the token")
    public void itShouldAuthenticate() {
        Map<String, Object> authBody = new HashMap<>();
        authBody.put("email", ConfigurationReader.getProperty("user.email"));
        authBody.put("password", ConfigurationReader.getProperty("user.password"));

        token = given()
                .contentType(ContentType.JSON)
                .body(authBody)
        .when()
                .post("/auth/login")
        .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

    @Test
    @Order(2)
    @DisplayName("Should list all executions for the authenticated user")
    public void itShouldListAllExecutions(){
         given()
                 .header("Authorization", "Bearer " + token)
                 .queryParam("limit", 50)
         .when()
                 .get("/v1/executions")
         .then()
                 .statusCode(200)
                 .body("success", is (true))
                 .log().all();
    }

    @Test
    @Order(3)
    @DisplayName("Should start a new execution")
    public void itShouldManageExecutionFlow() {
        String groupId = "Nci9wbFNKdtPijJixxjV";

        Map<String, Object> executionRequest = new HashMap<>();
        executionRequest.put("groupId", groupId);

        // --- TEST CASE: START EXECUTION (202 ACCEPTED) ---
        String executionId = given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(executionRequest)
        .when()
                .post("/v1/executions")
        .then()
                .statusCode(202) // Accepted
                .body("success", is(true))
                .body("executionId", notNullValue())
        .extract()
                .path("executionId");

        System.out.println("EXECUTION STARTED - ID: " + executionId);

        // --- TEST CASE: CONFLICT (409 CONFLICT) ---
        // Trying to start the same execution while one is already running
        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(executionRequest)
        .when()
                .post("/v1/executions")
        .then()
                .statusCode(409) // Conflict
                .body("success", is(false))
                .body("error", containsString("andamento"))
                .log().all();
    }
}