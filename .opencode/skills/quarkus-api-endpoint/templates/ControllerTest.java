package {{PACKAGE}};

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;

@QuarkusTest
class {{RESOURCE}}ControllerTest {

    @Test
    void createAndGet() {
        Long id = given()
                .contentType("application/json")
                .body("{\"name\":\"example\"}")
                .when().post("/api/{{PATH}}")
                .then()
                .statusCode(200)
                .body("id", notNullValue())
                .extract().jsonPath().getLong("id");

        given()
                .when().get("/api/{{PATH}}/" + id)
                .then()
                .statusCode(200)
                .body("name", is("example"));
    }

    @Test
    void missingReturnsProblemDetail() {
        given()
                .when().get("/api/{{PATH}}/999999")
                .then()
                .statusCode(404)
                .contentType("application/problem+json")
                .body("title", is("Not Found"));
    }
}
