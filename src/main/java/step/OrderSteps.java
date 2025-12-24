package step;

import info.OrderRequest;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import statik.Constants;

import java.util.List;

import static io.restassured.RestAssured.given;
import static step.UserSteps.getSpec;

public class OrderSteps {

    @Step("Создание заказа")
    public ValidatableResponse createOrder(OrderRequest order, String bearerAndToken) {
        return given()
                .spec(getSpec(bearerAndToken))
                .body(order)
                .when()
                .post(Constants.ORDERS_ENDPOINT)
                .then();
    }

    @Step("Получение списка ингредиентов")
    public static ValidatableResponse getIngredients() {
        return given()
                .spec(getSpec()) // Используйте спецификацию запроса
                .when()
                .get(Constants.INGREDIENTS_ENDPOINT) // Константа пути для получения ингредиентов
                .then();
    }

    @Step("Получение списка валидных ингредиентов")
    public static List<String> getValidIngredients() {
        return getIngredients().extract().path("data._id");
    }
}