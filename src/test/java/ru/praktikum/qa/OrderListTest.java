package ru.praktikum.qa;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import org.junit.Before;
import org.junit.Test;
import ru.praktikum.qa.helpers.Endpoints;
import ru.praktikum.qa.helpers.OrderClient;

import static org.hamcrest.Matchers.*;

public class OrderListTest {
    private OrderClient orderClient;

    @Before
    public void setUp() {
        RestAssured.baseURI = Endpoints.BASE_URL;
        orderClient = new OrderClient();
    }

    @Test
    @Step("Получаем список заказов")
    @Description("Список заказов возвращается и содержит хотя бы один заказ, получаем ответ 200")
    public void testGetOrders() {
        ValidatableResponse response = orderClient.getOrders();
        response.statusCode(200)
                .body("orders", notNullValue())
                .body("orders.size()", greaterThan(0));
    }
}