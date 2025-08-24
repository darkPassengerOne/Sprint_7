package ru.praktikum.qa.helpers;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import ru.praktikum.qa.models.Courier;

import static io.restassured.RestAssured.given;

public class CourierClient {

    @Step("Создание курьера")
    public ValidatableResponse create(Courier courier) {
        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post(Endpoints.CREATE_COURIER)
                .then();
    }

    @Step("Логин курьера")
    public ValidatableResponse login(Courier courier) {
        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .when()
                .post(Endpoints.LOGIN_COURIER)
                .then();
    }

    @Step("Удаление курьера с id = {courierId}")
    public ValidatableResponse delete(int courierId) {
        return given()
                .header("Content-type", "application/json")
                .when()
                .delete(Endpoints.DELETE_COURIER + courierId)
                .then();
    }
}