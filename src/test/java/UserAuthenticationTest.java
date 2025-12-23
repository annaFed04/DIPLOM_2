import info.UserData;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import step.UserSteps;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

public class UserAuthenticationTest extends TestConfiguration {
    private final UserSteps userSteps = new UserSteps();
    private UserData testUser;
    private String userAccessToken;

    @Before
    public void setUp() {
        super.setUp();
        testUser = new UserData();
        String randomLocalPart = RandomStringUtils.randomAlphanumeric(5);
        String domain = "example.com";
        String email = randomLocalPart + "+" + System.currentTimeMillis() + "@" + domain;
        testUser
                .setEmail(email)
                .setPassword(RandomStringUtils.randomAlphanumeric(11))
                .setName(RandomStringUtils.randomAlphanumeric(10));
        ValidatableResponse createResponse = userSteps.createUser(testUser).statusCode(SC_OK);
        userAccessToken = userSteps.extractAccessToken(createResponse);

        testUser.setAccessToken(userAccessToken);
    }

    @Test
    @DisplayName("Проверка успешной аутентификации пользователя с валидными данными")
    @Description("Пользователь с корректными учетными данными должен успешно авторизоваться в системе")
    public void successfulUserLoginTest() {
        ValidatableResponse response = userSteps.loginUser(testUser).statusCode(SC_OK);
        response.body("accessToken", notNullValue());
    }

    @Test
    @DisplayName("Проверка ошибки аутентификации при использовании некорректного email")
    @Description("Попытка авторизации с неверным email должна возвращать ошибку")
    public void loginWithIncorrectEmailTest() {
        testUser.setEmail("wrong_email@example.com");
        userSteps
                .loginUser(testUser)
                .statusCode(SC_UNAUTHORIZED)
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Проверка ошибки аутентификации при использовании некорректного пароля")
    @Description("Попытка авторизации с неверным паролем должна возвращать ошибку")
    public void loginWithIncorrectPasswordTest() {
        testUser.setPassword("wrong_password");
        userSteps
                .loginUser(testUser)
                .statusCode(SC_UNAUTHORIZED)
                .body("message", equalTo("email or password are incorrect"));
    }

    @After
    public void cleanUp() {
        if (userAccessToken != null && !userAccessToken.isEmpty()) {
            userSteps.deleteUser(testUser).statusCode(SC_ACCEPTED);
            System.out.println("Тестовый пользователь был удален.");
        } else {
            System.out.println("Токен отсутствует. Удаление пользователя не выполнено.");
        }
    }
}
