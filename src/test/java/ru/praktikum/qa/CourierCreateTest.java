package ru.praktikum.qa;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.AllureJunit4;
import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import ru.praktikum.qa.helpers.CourierClient;
import ru.praktikum.qa.helpers.Endpoints;
import ru.praktikum.qa.models.Courier;

import static org.hamcrest.Matchers.equalTo;

public class CourierCreateTest {
    private CourierClient courierClient;
    private Courier courier;
    private int courierId;

    @Before
    public void setUp() {
        RestAssured.baseURI = Endpoints.BASE_URL;
        courierClient = new CourierClient();
        courier = new Courier("Courier_qa_test" + System.currentTimeMillis(), "1234", "Ivan");
        courierId = 0;
    }

    @After
    public void tearDown() {
        if (courierId != 0) {
            courierClient.delete(courierId)
                    .statusCode(200)
                    .body("ok", equalTo(true));
        }
    }

    @Test
    @Step("Создаем курьера")
    @Description("Успешное создание курьера: код ответа 201 и ok:true")
    public void testCreateCourierSuccess() {
        ValidatableResponse response = courierClient.create(courier);
        response.statusCode(201).body("ok", equalTo(true));

        courierId = courierClient.login(courier)
                .statusCode(200)
                .extract().path("id");
    }

    @Test
    @Step("Создаем сущетсвующего курьера")
    @Description("Нельзя создать двух одинаковых курьеров. Тест падает т.к. не соотвествует ответы из документации и фактический ответ")
    public void testCannotCreateDuplicateCourier() {
        courierClient.create(courier).statusCode(201);
        courierId = courierClient.login(courier).statusCode(200).extract().path("id");

        courierClient.create(courier)
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется"));
    }

    @Test
    @Step("Создаем курьера без пароля")
    @Description("Создание курьера без пароля, получаем ошибку: 400")
    public void testCreateCourierWithoutPassword() {
        Courier c = new Courier("noPass" + System.currentTimeMillis(), null, "name");
        courierClient.create(c)
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @Step("Создаем курьера без логина")
    @Description("Создание курьера без логина, получаем ошибку: 400")
    public void testCreateCourierWithoutLogin() {
        Courier c = new Courier(null, "1234", "noname");
        courierClient.create(c)
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
}