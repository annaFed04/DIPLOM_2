import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.LogConfig;
import io.restassured.http.ContentType;
import org.junit.Before;
import statik.Constants;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.LogConfig;
import io.restassured.http.ContentType;
import org.junit.Before;
import statik.Constants;

public class TestConfiguration {

    @Before
    public void setUp() {
        System.out.println("=== Тестовая конфигурация ===");
        System.out.println("Используется BASE_URL: " + Constants.BASE_URL);
        System.out.println("=============================");

        // Отключаем проверку SSL для тестирования
        RestAssured.useRelaxedHTTPSValidation();

        RestAssured.requestSpecification = new RequestSpecBuilder()
                .setBaseUri(Constants.BASE_URL)
                .setContentType(ContentType.JSON)
                .build();

        RestAssured.config = RestAssured
                .config()
                .logConfig(LogConfig.logConfig().enableLoggingOfRequestAndResponseIfValidationFails());
    }
}
