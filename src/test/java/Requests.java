import io.qameta.allure.Step;
import io.restassured.response.Response;
import spec.RestAssuredSpec;

import static io.restassured.RestAssured.given;

public class Requests {

    @Step("Отправка POST запроса на endPoint")
    public static Response postRequest(Object data, String endPoint){
        return given()
                .spec(RestAssuredSpec.getRequestSpec())
                .body(data)
                .when()
                .post(endPoint);
    }

    @Step("Отправка DELETE запроса на endPoint")
    public static Response deleteRequest(String endPoint){
        return given()
                    .spec(RestAssuredSpec.getRequestSpec())
                    .when()
                    .delete(endPoint);
    }

    @Step("Отправка PUT запроса на endpoint")
    public static Response putRequest(Object data,String endpoint){
        return given()
                .spec(RestAssuredSpec.getRequestSpec())
                .body(data)
                .when()
                .put(endpoint);
    }

    @Step("Отправка GET запроса на endPoint")
    public static Response getRequest(String endpoint){
        return given()
                .spec(RestAssuredSpec.getRequestSpec())
                .when()
                .get(endpoint);
    }

}
