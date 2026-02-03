package ru.praktikum;

import io.qameta.allure.junit4.DisplayName;
import org.junit.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class OrderListTest {
    private final String BASE_URL = "https://qa-scooter.praktikum-services.ru";

    @Test
    @DisplayName("Получение списка заказов")
    public void getOrderList() {
        given()
                .when()
                .get(BASE_URL + "/api/v1/orders")
                .then()
                .statusCode(200)
                .body("orders", notNullValue())
                .body("pageInfo", notNullValue());
    }

    @Test
    @DisplayName("Получение списка заказов с лимитом")
    public void getOrderListWithLimit() {
        given()
                .queryParam("limit", 5)
                .when()
                .get(BASE_URL + "/api/v1/orders")
                .then()
                .statusCode(200)
                .body("orders", notNullValue())
                .body("pageInfo.limit", org.hamcrest.Matchers.is(5));
    }
}