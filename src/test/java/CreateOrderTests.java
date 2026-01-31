import dto.OrderDTO;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.converter.ConvertWith;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;

@DisplayName("Тесты создания заказа")
public class CreateOrderTests {

    private static OrderDTO orderData;
    private static final String CREATE_ORDER_ENDPOINT = "/api/v1/orders";
    private static final String CANCEL_ORDER_ENDPOINT = "/api/v1/orders/cancel";
    private ArrayList<Integer> orderNumbers = new ArrayList<Integer>();

    @BeforeEach
    @Step("Подготовка данных заказа")
    void setUp(){
        orderData = new OrderDTO("Иван",
                "Иванов",
                "ул. Ленина, 1",
                "4",
                "+79111234567",
                "3",
                "2024-12-31",
                "Позвонить за час",
                new String[]{"BLACK"} );
    }

    @ParameterizedTest
    @MethodSource("orderDataProvider")
    @DisplayName("Создание заказа с различными комбинациями цветов")
    @Description("Заказ можно создать с любыми комбинациями цветов: без цвета, BLACK, GREEN, BLACK+GREEN")
    void allColorCombinationsAllowedRespondCode201(String[] colors){
        orderData.setColor(colors);
        Response response = Requests.postRequest(orderData, CREATE_ORDER_ENDPOINT);
        response.then().statusCode(201);
        orderNumbers.add(response.jsonPath().getInt("track"));
    }

    @Test
    @DisplayName("Проверка наличия track в ответе")
    @Description("При успешном создании заказа в ответе возвращается track номер")
    void trackInResponseBody(){
        Response response =  Requests.postRequest(orderData, CREATE_ORDER_ENDPOINT);
        response.then().assertThat().body("track", notNullValue()).body("track", instanceOf(Integer.class));
        orderNumbers.add(response.jsonPath().getInt("track"));
    }

    public static Stream<Arguments> orderDataProvider(){
        return Stream.of(
                Arguments.of((Object) new String[]{}),
                Arguments.of((Object) new String[]{"BLACK"}),
                Arguments.of((Object) new String[]{"GREEN"}),
                Arguments.of((Object) new String[]{"BLACK", "GREEN"})
        );
    }

    @AfterEach
    @Step("Отмена созданных заказов")
    void tearDown(){
        for (Integer nums : orderNumbers){
            Requests.putRequest(nums, CANCEL_ORDER_ENDPOINT);
        }
    }

}
