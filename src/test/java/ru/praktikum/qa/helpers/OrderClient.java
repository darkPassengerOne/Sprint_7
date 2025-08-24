package ru.praktikum.qa.helpers;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import ru.praktikum.qa.models.Order;

import static io.restassured.RestAssured.given;

public class OrderClient {

    /**
     * Создание нового заказа
     * @param order объект заказа
     * @return ответ сервера с результатом создания
     */
    @Step("Создание заказа: {order}")
    public ValidatableResponse create(Order order) {
        return given()
                .header("Content-type", "application/json")
                .body(order)
                .when()
                .post(Endpoints.CREATE_ORDER)
                .then();
    }

    /**
     * Получение списка всех заказов
     * @return ответ сервера с текущими заказами
     */
    @Step("Получение списка заказов")
    public ValidatableResponse getOrders() {
        return given()
                .header("Content-type", "application/json")
                .when()
                .get(Endpoints.GET_ORDERS)
                .then();
    }
}