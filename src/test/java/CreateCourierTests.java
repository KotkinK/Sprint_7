import dto.CourierCreateDTO;
import dto.CourierLoginDTO;
import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import spec.RestAssuredSpec;

import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@DisplayName("Тесты создания курьера")
public class CreateCourierTests {

    private static String login = "tt76";
    private static String password = "tt76";
    private static String firstName = "tt76";
    private Integer courierId;
    private static CourierCreateDTO courierData;

    private static final String LOGIN_ENDPOINT = "/api/v1/courier/login";
    private static final String CREATE_COURIER_ENDPOINT = "/api/v1/courier";
    private static final String DELETE_ENDPOINT = "/api/v1/courier/";

    @BeforeAll
    @Step("Подготовка тестовых данных")
    static void setUp(){
        courierData = new CourierCreateDTO(firstName, password, login);
    }

    @Test
    @DisplayName("Тест успешного создания курьера")
    @Description("Курьера можно создать. При успешном создании код ответа 201 и сообщение ok: true")
    void createCourierSuccessRespondCode201MessageOkTrue(){

        Response response = Requests.postRequest(courierData, CREATE_COURIER_ENDPOINT);

        response.then().statusCode(201);

        response.then().assertThat().body("ok", equalTo(true));

        CourierLoginDTO loginData = new CourierLoginDTO(login, password);

        courierId = Requests.postRequest(loginData, LOGIN_ENDPOINT).then().extract().path("id");
    }

    @Test
    @DisplayName("Тест попытки создать 2-х одинаковых курьеров")
    @Description("Невозможно создать 2 одинаковых курьеров. При попытке будет возвращен код 409")
    void createTwoExactSameCouriersImpossible(){

        Requests.postRequest(courierData, CREATE_COURIER_ENDPOINT);

        Response response = Requests.postRequest(courierData, CREATE_COURIER_ENDPOINT);

        response.then().statusCode(409);
        response.then().assertThat().body("message", equalTo("Этот логин уже используется"));


        CourierLoginDTO loginData = new CourierLoginDTO(login, password);

        courierId = Requests.postRequest(loginData, LOGIN_ENDPOINT).then().extract().path("id");
    }

    @ParameterizedTest
    @MethodSource("createCourierDataProvider")
    @DisplayName("Тест попытки создания курьера не со всеми обязательными полями")
    @Description("Курьера невозможно создать. Будет возвращен код 400 и сообщение 'Недостаточно данных для создания учетной записи' ")
    void createCourierWithoutRequirementFieldsRespondCode400(String json){

        Response response = Requests.postRequest(json, CREATE_COURIER_ENDPOINT);

        response.then().statusCode(400);

        response.then().assertThat().body("message", equalTo("Недостаточно данных для создания учетной записи"));

    }

   private static Stream<Arguments> createCourierDataProvider(){
        return Stream.of(
                Arguments.of(
                        "{" +
                                       "\"password\": \"" + password + "\"," +
                                       "\"firstName\": \"" + firstName + "\"" +
                                   "}"
                ),
                Arguments.of(
                        "{" +
                                "\"login\": \"" + login + "\"," +
                                "\"firstName\": \"" + firstName + "\"" +
                                "}"
                )

        );
    }

    @AfterEach
    @Step("Очистка тестовых данных")
    void tearDown(){
        if (courierId != null) {
            Requests.deleteRequest(DELETE_ENDPOINT + courierId);

            courierId = null;
        }
    }

}
