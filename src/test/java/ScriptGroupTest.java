import utils.ConfigurationReader;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ScriptGroupTest {

    private static String token;

    @BeforeAll
    public static void setup() {
        // Base URL
        baseURI = ConfigurationReader.getProperty("base.url");
    }

    @Test
    @Order(1)
    @DisplayName("Should Login")
    public void itShouldAuthenticate() {
        Map<String, Object> loginBody = new HashMap<>();
        loginBody.put("email", ConfigurationReader.getProperty("user.email"));
        loginBody.put("password", ConfigurationReader.getProperty("user.password"));

        token = given()
                .header("User-Agent", "Mozilla/5.0")
                .contentType(ContentType.JSON)
                .body(loginBody)
        .when()
                .post("/auth/Login")
        .then()
                .statusCode(200)
                .body("success", is(true))
                .body("token", notNullValue())
        .extract()
                .path("token");
    }

    @Test
    @Order(2)
    @DisplayName("Should list all script groups for the autenticated user")
    public void itShouldListAllScriptGroups(){
        given()
                .header("Authorization","Bearer " + token)
                .contentType(ContentType.JSON)
                .queryParam("limit", 50)
                .queryParam("offset", 0)
        .when()
                .get("/v1/script-groups")
        .then()
                .statusCode(200)
                .body("success", is (true))
                .body("data", is(not(empty())))
                .body("data[0]", hasKey("id"))
                .log().all();

    }

    @Test
    @Order(3)
    @DisplayName("Should create a new group")
    public void itShouldCreateANewScriptGroup(){
        Map<String, Object> scriptParameter = new HashMap<>();
        scriptParameter.put("name", "url");
        scriptParameter.put("value", "https://example.com");
        scriptParameter.put("type", "string");

        Map<String, Object> script = new HashMap<>();
        script.put("name", "Login Script");
        script.put("description", "First automated script");
        script.put("stopOnError", true);
        script.put("parameters", java.util.Arrays.asList(scriptParameter));

        Map<String, Object> groupRequest = new HashMap<>();
        groupRequest.put("name", "Senior QA Automation Group");
        groupRequest.put("description", "Created via REST Assured");
        groupRequest.put("environmentId", "env123");
        groupRequest.put("environmentName", "Development");
        groupRequest.put("robotId", "robot001");
        groupRequest.put("scripts", java.util.Arrays.asList(script));

        given()
                .header("Authorization", "Bearer " + token)
                .contentType(ContentType.JSON)
                .body(groupRequest)
        .when()
                .post("/v1/script-groups")
        .then()
                .statusCode(201)
                .body("success", is(true))
                .body("message", containsString("sucesso"))
                .body("id", notNullValue())
                .log().all();



    }





}
