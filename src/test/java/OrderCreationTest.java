import info.OrderRequest;
import info.UserData;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.Before;
import org.junit.Test;
import statik.Constants;
import step.OrderSteps;
import step.UserSteps;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.*;
import org.junit.After;


public class OrderCreationTest extends TestConfiguration {

    private final UserSteps userSteps = new UserSteps();
    private final OrderSteps orderSteps = new OrderSteps();
    private UserData testUser;
    private String userAccessToken;

    @Before
    public void setUp() {
        // ВАЖНО: Вызов родительского метода для настройки RestAssured
        super.setUp();

        testUser = new UserData();
        String randomLocalPart = RandomStringUtils.randomAlphanumeric(5);
        String domain = "example.com";
        String email = randomLocalPart + "+" + System.currentTimeMillis() + "@" + domain;
        testUser
                .setEmail(email)
                .setPassword(RandomStringUtils.randomAlphanumeric(11))
                .setName(RandomStringUtils.randomAlphanumeric(10));
        userSteps.createUser(testUser);
    }

    @Test
    @DisplayName("Проверка успешного создания заказа с аутентификацией и валидными ингредиентами")
    @Description("Авторизованный пользователь может создать заказ, указав корректные ингредиенты")
    public void createOrderWithAuthenticationAndValidIngredients() {
        List<String> validIngredients = OrderSteps.getValidIngredients();
        OrderRequest order = new OrderRequest(validIngredients);
        ValidatableResponse loginResponse = userSteps.loginUser(testUser);
        userAccessToken = userSteps.extractAccessToken(loginResponse);
        testUser.setAccessToken(userAccessToken);

        ValidatableResponse response = orderSteps.createOrder(order, testUser.getAccessToken());
        response
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Попытка создания заказа без аутентификации")
    @Description("Создание заказа без предоставления токена авторизации")
    public void createOrderWithoutAuthentication() {
        List<String> validIngredients = OrderSteps.getValidIngredients();

        OrderRequest order = new OrderRequest(List.of(validIngredients.get(0)));
        RequestSpecification requestSpec = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setBaseUri(Constants.BASE_URL)
                .build();
        ValidatableResponse response = given(requestSpec)
                .body(order)
                .when()
                .post(Constants.ORDERS_ENDPOINT)
                .then();
        response
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Попытка создания заказа без указания ингредиентов")
    @Description("Создание заказа с пустым списком ингредиентов должно возвращать ошибку")
    public void createOrderWithoutIngredients() {
        OrderRequest emptyOrder = new OrderRequest();
        ValidatableResponse loginResponse = userSteps.loginUser(testUser);
        userAccessToken = userSteps.extractAccessToken(loginResponse);
        testUser.setAccessToken(userAccessToken);
        ValidatableResponse response = orderSteps.createOrder(emptyOrder, userAccessToken);
        response
                .statusCode(SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Попытка создания заказа с некорректными идентификаторами ингредиентов")
    @Description("Создание заказа с несуществующими хешами ингредиентов должно возвращать ошибку")
    public void createOrderWithInvalidIngredientHash() {
        List<String> invalidIngredients = List.of("invalid_ingredient_hash");
        OrderRequest fakeOrder = new OrderRequest(invalidIngredients);
        ValidatableResponse loginResponse = userSteps.loginUser(testUser);
        userAccessToken = userSteps.extractAccessToken(loginResponse);
        testUser.setAccessToken(userAccessToken);
        ValidatableResponse response = orderSteps.createOrder(fakeOrder, userAccessToken);
        response
                .statusCode(SC_INTERNAL_SERVER_ERROR)
                .body(containsString("Internal Server Error"));
    }

    @After
    public void cleanUp() {
        // Авторизуемся, чтобы получить токен для удаления
        try {
            ValidatableResponse loginResponse = userSteps.loginUser(testUser);
            if (loginResponse.extract().statusCode() == 200) {
                String token = userSteps.extractAccessToken(loginResponse);
                if (token != null && !token.isEmpty()) {
                    testUser.setAccessToken(token);
                    userSteps.deleteUser(testUser);
                    System.out.println("Тестовый пользователь удален.");
                }
            }
        } catch (Exception e) {
            System.out.println("Не удалось удалить тестового пользователя: " + e.getMessage());
        }
    }
}