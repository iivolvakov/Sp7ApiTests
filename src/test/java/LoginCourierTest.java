import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static io.restassured.config.HttpClientConfig.httpClientConfig;
import static io.restassured.config.RestAssuredConfig.config;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;

@DisplayName("Логин курьера")
public class LoginCourierTest {

    private static final String BASE_URL = "https://qa-scooter.education-services.ru";
    private static final String COURIER_PATH = "/api/v1/courier";
    private static final String LOGIN_PATH = COURIER_PATH + "/login";
    private static final String NOT_FOUND_MESSAGE = "Учетная запись не найдена";

    private final String login = "sp7_" + UUID.randomUUID();
    private final String password = "test1234";

    private boolean courierCreated;
    private Integer courierId;

    @Test
    @DisplayName("Курьер входит с верными данными и получает id")
    void validCredentialsReturnCourierId() {
        createCourier();

        courierId = signIn(credentials())
                .then()
                .statusCode(200)
                .body("id", greaterThan(0))
                .extract()
                .jsonPath()
                .getInt("id");
    }

    @ParameterizedTest(name = "Без поля {0} сервер возвращает 400")
    @ValueSource(strings = {"login", "password"})
    void missingFieldReturnsBadRequest(String missingField) {
        createCourier();

        Map<String, String> body = credentials();
        body.remove(missingField);

        signIn(body)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @ParameterizedTest(name = "Неверное значение поля {0} даёт 404")
    @ValueSource(strings = {"login", "password"})
    void incorrectFieldReturnsNotFound(String incorrectField) {
        createCourier();

        Map<String, String> body = credentials();
        body.put(incorrectField, body.get(incorrectField) + "_wrong");

        signIn(body)
                .then()
                .statusCode(404)
                .body("message", equalTo(NOT_FOUND_MESSAGE));
    }

    @Test
    @DisplayName("Вход под несуществующим курьером возвращает 404")
    void unregisteredCourierReturnsNotFound() {
        // Логин сгенерирован для этого теста, регистрацию не выполняем.
        signIn(credentials())
                .then()
                .statusCode(404)
                .body("message", equalTo(NOT_FOUND_MESSAGE));
    }

    private void createCourier() {
        Courier courier = new Courier(login, password, "Иван");

        Response response = request()
                .body(courier)
                .post(COURIER_PATH);

        courierCreated = response.statusCode() == 201;
        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));
    }

    private Map<String, String> credentials() {
        return new HashMap<>(Map.of("login", login, "password", password));
    }

    private Response signIn(Map<String, String> body) {
        return request()
                .body(body)
                .post(LOGIN_PATH);
    }

    private RequestSpecification request() {
        return given()
                .baseUri(BASE_URL)
                .config(config().httpClient(httpClientConfig()
                        .setParam("http.connection.timeout", 15000)
                        .setParam("http.socket.timeout", 15000)))
                .contentType(ContentType.JSON);
    }

    @AfterEach
    void deleteCreatedCourier() {
        if (!courierCreated) {
            return;
        }

        if (courierId == null) {
            // После проверки ошибки входим с верными данными и получаем id.
            courierId = signIn(credentials())
                    .then()
                    .statusCode(200)
                    .body("id", greaterThan(0))
                    .extract()
                    .jsonPath()
                    .getInt("id");
        }

        request()
                .delete(COURIER_PATH + "/{id}", courierId)
                .then()
                .statusCode(200)
                .body("ok", equalTo(true));
    }
}