import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;

@DisplayName("Заказы")
public class OrdersTest {

    private static final String BASE_URL = "https://qa-scooter.education-services.ru";
    private static final String ORDERS_PATH = "/api/v1/orders";

    private Integer createdTrack;

    static Stream<List<String>> colorOptions() {
        return Stream.of(
                List.of("BLACK"),
                List.of("GREY"),
                List.of("BLACK", "GREY"),
                List.of()
        );
    }

    @ParameterizedTest(name = "Создание заказа, выбранные цвета: {0}")
    @MethodSource("colorOptions")
    void createOrderReturnsTrack(List<String> colors) {
        Map<String, Object> order = new HashMap<>();
        order.put("firstName", "Иван");
        order.put("lastName", "Тестов");
        order.put("address", "ул. Тестовая, д. 5");
        order.put("metroStation", "4");
        order.put("phone", "+7 000 000 00 00");
        order.put("rentTime", 2);
        order.put("deliveryDate", LocalDate.now().plusDays(1).toString());
        order.put("comment", "Учебный заказ");

        if (!colors.isEmpty()) {
            order.put("color", colors);
        }

        createdTrack = given()
                .baseUri(BASE_URL)
                .contentType(ContentType.JSON)
                .body(order)
                .when()
                .post(ORDERS_PATH)
                .then()
                .statusCode(201)
                .body("track", instanceOf(Integer.class))
                .extract().path("track");
    }

    @Test
    @DisplayName("В теле ответа возвращается список заказов")
    void getOrdersReturnsList() {
        given()
                .baseUri(BASE_URL)
                .queryParam("limit", 1)
                .when()
                .get(ORDERS_PATH)
                .then()
                .statusCode(200)
                .body("orders", instanceOf(List.class));
    }

    @AfterEach
    void cancelCreatedOrder() {
        if (createdTrack != null) {
            given()
                    .baseUri(BASE_URL)
                    .queryParam("track", createdTrack)
                    .when()
                    .put(ORDERS_PATH + "/cancel")
                    .then()
                    .statusCode(200)
                    .body("ok", equalTo(true));
        }
    }
}