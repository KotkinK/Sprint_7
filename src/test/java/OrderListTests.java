import io.qameta.allure.Description;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DisplayName("Тесты получения списка заказов")
public class OrderListTests {

    private static final String GET_ORDERS_ENDPOINT = "/api/v1/orders";

    @Test
    @DisplayName("Получение списка заказов")
    @Description("Запрос списка заказов возвращает код 200 и корректную структуру ответа")
    void getOrdersListReturns200AndCorrectStructure() {
        Response response = Requests.getRequest(GET_ORDERS_ENDPOINT);

        response.then()
                .statusCode(200)
                .body("orders", notNullValue())
                .body("pageInfo", notNullValue())
                .body("availableStations", notNullValue());

        List<Map<String, Object>> orders = response.jsonPath().getList("orders");
        assertNotNull(orders, "Список заказов не должен быть null");

    }
}
