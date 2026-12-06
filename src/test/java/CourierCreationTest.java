import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import static org.hamcrest.Matchers.equalTo;

import java.io.File;

import static io.restassured.RestAssured.given;


public class CourierCreationTest {
    private Cuorier courier;
    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
        String login = "SP7" + UUID.randomUUID();
        courier = new Cuorier(login, "test1234", "Иван");
    }

    @Test
    @DisplayName("Курьера можно создать с новым логином")
    public void createNewCourierAndCheckResponse() {
        Response response = given()
                .contentType("application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier");

        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    public void createDoubleCourierAndCheckResponse(){
        given()
                .contentType("application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(201);

        given()
                .contentType("application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется"));
    }


    @ParameterizedTest(name = "Создание курьера без поля {0} возвращает 400")
    @ValueSource(strings = {"login", "password", "firstName"})
    void createCourierWithoutFieldReturnsBadRequest(String missingField) {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", courier.getLogin());
        requestBody.put("password", courier.getPassword());
        requestBody.put("firstName", courier.getFirstName());

        requestBody.remove(missingField);

        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Нельзя создать курьера с уже занятым логином")
    void cannotCreateCourierWithExistingLogin() {
        given()
                .contentType("application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(201);

        Cuorier secondCourier = new Cuorier(
                courier.getLogin(),
                "anotherPassword456",
                "Анна"
        );

        given()
                .contentType("application/json")
                .body(secondCourier)
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(409);
    }
}




