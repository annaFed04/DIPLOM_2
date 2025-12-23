package step;

import info.UserData;
import io.qameta.allure.Step;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import statik.Constants;

import static io.restassured.RestAssured.given;

public class UserSteps {

    @Step("Создание пользователя")
    public ValidatableResponse createUser(UserData user) {
        return given()
                .body(user)
                .when()
                .post(Constants.REGISTER_ENDPOINT)
                .then();
    }

    @Step("Авторизация пользователя")
    public ValidatableResponse loginUser(UserData user) {
        return given()
                .body(user)
                .when()
                .post(Constants.LOGIN_ENDPOINT)
                .then();
    }

    @Step("Удаление пользователя")
    public ValidatableResponse deleteUser(UserData user) {
        return given()
                .header("Authorization", user.getAccessToken())
                .when()
                .delete(Constants.USER_ENDPOINT)
                .then();
    }

    // Дополнительный метод для извлечения токена из ответа
    public String extractAccessToken(ValidatableResponse response) {
        return response.extract().body().jsonPath().getString("accessToken");
    }

    protected static RequestSpecification getSpec() {
        return new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setBaseUri(Constants.BASE_URL)
                .build();
    }

    protected static RequestSpecification getSpec(String bearerAndToken) {
        return new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .addHeader("authorization", bearerAndToken)
                .setBaseUri(Constants.BASE_URL)
                .build();
    }

}