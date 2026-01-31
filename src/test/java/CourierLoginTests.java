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
import static org.hamcrest.Matchers.*;

@DisplayName("Тесты авторизации курьера")
public class CourierLoginTests {

    private static String login = "tt76";
    private static String password = "tt76";
    private static String firstName = "tt76";
    private static Integer courierId;
    private static CourierLoginDTO loginData;

    private static final String CREATE_COURIER_ENDPOINT = "/api/v1/courier";
    private static final String LOGIN_ENDPOINT = "/api/v1/courier/login";
    private static final String DELETE_ENDPOINT = "/api/v1/courier/";

    @BeforeAll
    @Step("Создание тестового курьера")
    static void setUp(){
        CourierCreateDTO courierData = new CourierCreateDTO(firstName, password, login);

        Requests.postRequest(courierData, CREATE_COURIER_ENDPOINT);
    }

    @BeforeEach
    @Step("Подготовка данных для авторизации")
    void _setUp(){
        loginData = new CourierLoginDTO(login, password);
    }

    @Test
    @DisplayName("Успешная авторизация курьера")
    @Description("При корректных учетных данных возвращается код 200 и ID курьера")
    void successLoginReturnsCode200AndId(){

        Response response = Requests.postRequest(loginData, LOGIN_ENDPOINT);

        response.then().statusCode(200);
        response.then().assertThat().body("id", notNullValue()).body("id", instanceOf(Integer.class));
    }

    @ParameterizedTest
    @MethodSource("createCourierDataProvider")
    @DisplayName("Авторизация без обязательных полей")
    @Description("При отсутствии обязательных полей login или password возвращается код 400")
    void loginWithoutRequirementFieldsImpossibleRespondCode400(String json){
        Response response = Requests.postRequest(json, LOGIN_ENDPOINT);

        response.then().statusCode(400);
        response.then().assertThat().body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация с некорректным логином")
    @Description("При неверном логине возвращается код 404 и соответствующее сообщение")
    void loginWithIncorrectLoginRespondCode404(){
        loginData.setLogin("asdfghjkl");
        Response response =  Requests.postRequest(loginData, LOGIN_ENDPOINT);

        response.then().statusCode(404);
        response.then().assertThat().body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация с некорректным паролем")
    @Description("При неверном пароле возвращается код 404 и соответствующее сообщение")
    void loginWithIncorrectPasswordRespondCode404(){
        loginData.setPassword("asdfghjkl");
        Response response =  Requests.postRequest(loginData, LOGIN_ENDPOINT);

        response.then().statusCode(404);
        response.then().assertThat().body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация несуществующего пользователя")
    @Description("При указании несуществующих учетных данных возвращается код 404")
    void loginWithNonExistingUserRespondCode404(){
        loginData.setPassword("kaiopfjoeaifjmoif");
        loginData.setLogin("sfkwfjwofjwof");
        Response response =  Requests.postRequest(loginData, LOGIN_ENDPOINT);

        response.then().statusCode(404);
        response.then().assertThat().body("message", equalTo("Учетная запись не найдена"));
    }

    private static Stream<Arguments> createCourierDataProvider(){
        return Stream.of(
                Arguments.of(
                        "{" +
                                "\"password\": \"" + password + "\"" +
                                "}"
                ),
                Arguments.of(
                        "{" +
                                "\"login\": \"" + login + "\"" +
                                "}"
                )

        );
    }

    @AfterAll
    @Step("Удаление тестового курьера")
    static void tearDown(){
        CourierLoginDTO loginData = new CourierLoginDTO(login, password);

        courierId = Requests.postRequest(loginData, LOGIN_ENDPOINT).then().extract().path("id");

        Requests.deleteRequest(DELETE_ENDPOINT + courierId);
    }
}
