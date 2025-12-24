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

public class UserRegistrationTest extends TestConfiguration {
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
    }

    @Test
    @DisplayName("Успешная регистрация пользователя с валидными данными")
    @Description("Пользователь может быть создан при заполнении всех обязательных полей корректными данными")
    public void successfulUserRegistration() {
        ValidatableResponse response = userSteps.createUser(testUser).statusCode(SC_OK);
        userAccessToken = userSteps.extractAccessToken(response);
        response.body("accessToken", notNullValue());
    }

    @Test
    @DisplayName("Попытка регистрации дубликата пользователя")
    @Description("Система должна предотвращать создание пользователя с уже существующим email")
    public void duplicateUserRegistrationAttempt() {
        userSteps.createUser(testUser);
        userAccessToken = userSteps.extractAccessToken(userSteps.createUser(testUser));
        userSteps.createUser(testUser).statusCode(SC_FORBIDDEN).body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Попытка регистрации пользователя без указания email")
    @Description("Регистрация должна завершаться ошибкой при отсутствии email")
    public void registrationWithoutEmail() {
        testUser.setEmail("");
        userSteps
                .createUser(testUser)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Попытка регистрации пользователя без указания пароля")
    @Description("Регистрация должна завершаться ошибкой при отсутствии пароля")
    public void registrationWithoutPassword() {
        testUser.setPassword("");
        userSteps
                .createUser(testUser)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Попытка регистрации пользователя без указания имени")
    @Description("Регистрация должна завершаться ошибкой при отсутствии имени")
    public void registrationWithoutName() {
        testUser.setName("");
        userSteps
                .createUser(testUser)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Попытка регистрации пользователя с пустыми обязательными полями")
    @Description("Регистрация должна завершаться ошибкой при отсутствии всех обязательных полей")
    public void registrationWithEmptyRequiredFields() {
        testUser.setEmail("");
        testUser.setPassword("");
        testUser.setName("");
        userSteps
                .createUser(testUser)
                .statusCode(SC_FORBIDDEN)
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @After
    public void cleanUp() {
        if (userAccessToken != null && !userAccessToken.isEmpty()) {
            testUser.setAccessToken(userAccessToken);
            userSteps.deleteUser(testUser).statusCode(SC_ACCEPTED);
            System.out.println("Тестовый пользователь был удален.");
        } else {
            System.out.println("Пользователь не был создан или токен отсутствует. Удаление не требуется.");
        }
    }
}

