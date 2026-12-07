import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;

public class CourierCreationTest {

    private static final String BASE_URI =
            "https://qa-scooter.education-services.ru";
    private static final String COURIER_PATH = "/api/v1/courier";
    private static final String LOGIN_PATH = COURIER_PATH + "/login";

    private static final String LOGIN_ALREADY_USED =
            "Этот логин уже используется";
    private static final String MISSING_DATA =
            "Недостаточно данных для создания учетной записи";

    private Courier courier;
    private boolean courierCreated;

    @BeforeEach
    void setUp() {
        String login = "SP7" + UUID.randomUUID();
        courier = new Courier(login, "test1234", "Иван");
        courierCreated = false;
    }

    @Test
    @DisplayName("Курьера можно создать с новым логином")
    void createNewCourierAndCheckResponse() {
        createCourier(courier)
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    void createDoubleCourierAndCheckResponse() {
        createCourier(courier)
                .then()
                .statusCode(201);

        createCourier(courier)
                .then()
                .statusCode(409)
                .body("message", equalTo(LOGIN_ALREADY_USED));
    }

    @ParameterizedTest(name = "Создание курьера без поля {0} возвращает 400")
    @ValueSource(strings = {"login", "password", "firstName"})
    void createCourierWithoutFieldReturnsBadRequest(String missingField) {
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("login", courier.getLogin());
        requestBody.put("password", courier.getPassword());
        requestBody.put("firstName", courier.getFirstName());
        requestBody.remove(missingField);

        createCourier(requestBody)
                .then()
                .statusCode(400)
                .body("message", equalTo(MISSING_DATA));
    }

    @Test
    @DisplayName("Нельзя создать курьера с занятым логином и другим паролем")
    void cannotCreateCourierWithExistingLogin() {
        createCourier(courier)
                .then()
                .statusCode(201);

        Courier secondCourier = new Courier(
                courier.getLogin(),
                "anotherPassword456",
                "Анна"
        );

        createCourier(secondCourier)
                .then()
                .statusCode(409);
    }

    @AfterEach
    void deleteCreatedCourier() {
        if (!courierCreated) {
            return;
        }

        Map<String, String> credentials = new HashMap<>();
        credentials.put("login", courier.getLogin());
        credentials.put("password", courier.getPassword());

        int courierId = request()
                .body(credentials)
                .post(LOGIN_PATH)
                .then()
                .statusCode(200)
                .body("id", greaterThan(0))
                .extract()
                .jsonPath()
                .getInt("id");

        request()
                .delete(COURIER_PATH + "/{id}", courierId)
                .then()
                .statusCode(200)
                .body("ok", equalTo(true));
    }

    private Response createCourier(Object requestBody) {
        Response response = request()
                .body(requestBody)
                .post(COURIER_PATH);

        if (response.statusCode() == 201) {
            courierCreated = true;
        }

        return response;
    }

    private RequestSpecification request() {
        return given()
                .baseUri(BASE_URI)
                .contentType(ContentType.JSON);
    }
}