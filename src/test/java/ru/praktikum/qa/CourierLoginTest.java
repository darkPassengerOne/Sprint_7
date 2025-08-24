package ru.praktikum.qa;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.praktikum.qa.helpers.CourierClient;
import ru.praktikum.qa.helpers.Endpoints;
import ru.praktikum.qa.models.Courier;

import static org.hamcrest.Matchers.*;

public class CourierLoginTest {
    private CourierClient courierClient;
    private Courier courier;
    private int courierId;

    @Before
    public void setUp() {
        RestAssured.baseURI = Endpoints.BASE_URL;
        courierClient = new CourierClient();
        courier = new Courier("Courier_qa_test" + System.currentTimeMillis(), "1234", "testName");

        courierClient.create(courier).statusCode(201);
        courierId = courierClient.login(courier).statusCode(200).extract().path("id");
    }

    @After
    public void tearDown() {
        if (courierId != 0) {
            courierClient.delete(courierId).statusCode(200);
        }
    }

    @Test
    @Step("Авторизуемся")
    @Description("Курьер может авторизоваться, получаем ответ 200")
    public void testCourierCanLogin() {
        courierClient.login(courier).statusCode(200).body("id", notNullValue());
    }

    @Test
    @Step("Авторизуемся без логина")
    @Description("Нельзя авторизоваться без логина, получаем ответ 400")
    public void testLoginWithoutLogin() {
        Courier c = new Courier(null, courier.getPassword(), null);
        courierClient.login(c).statusCode(400).body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @Step("Авторизуемся без пароля")
    @Description("Нельзя авторизоваться без пароля. Тест падает т.к. запрос не получает ответа от сервера")
    public void testLoginWithoutPassword() {
        Courier c = new Courier(courier.getLogin(), null, null);
        courierClient.login(c).statusCode(400).body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @Step("Авторизуемся с неверным логином")
    @Description("Ошибка при неверном логине, получаем ответ 404")
    public void testLoginWithWrongLogin() {
        Courier c = new Courier("wrong" + System.currentTimeMillis(), courier.getPassword(), null);
        courierClient.login(c).statusCode(404).body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @Step("Авторизуемся с неверным паролем")
    @Description("Ошибка при неверном пароле, получаем ответ 404")
    public void testLoginWithWrongPassword() {
        Courier c = new Courier(courier.getLogin(), "wrongPass", null);
        courierClient.login(c).statusCode(404).body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @Step("Авторизуемся с несуществующим пользователем")
    @Description("Ошибка при несуществующем пользователе, получаем ответ 404")
    public void testLoginWithNonExistentCourier() {
        Courier c = new Courier("ghost" + System.currentTimeMillis(), "nopass", null);
        courierClient.login(c).statusCode(404).body("message", equalTo("Учетная запись не найдена"));
    }
}