package ru.praktikum;

import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Test;
import ru.praktikum.models.Order;

import java.util.Arrays;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public class OrderTrackTest {
    private final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    private int track;

    @Test
    @DisplayName("Получить заказ по номеру - успешно")
    public void getOrderByTrackSuccess() {
        // Создаем заказ
        Order order = new Order(
                "Иван",
                "Иванов",
                "Москва, Красная площадь, 1",
                "1",
                "+79998887766",
                3,
                "2025-06-15",
                "Позвонить за час",
                Arrays.asList("BLACK", "GREY")
        );

        track = given()
                .header("Content-type", "application/json")
                .body(order)
                .when()
                .post(BASE_URL + "/api/v1/orders")
                .then()
                .statusCode(201)
                .extract().path("track");

        // Получаем заказ по треку
        given()
                .queryParam("t", track)
                .when()
                .get(BASE_URL + "/api/v1/orders/track")
                .then()
                .statusCode(200)
                .body("order", notNullValue());
    }

    @Test
    @DisplayName("Получить заказ без номера")
    public void getOrderWithoutTrack() {
        given()
                .when()
                .get(BASE_URL + "/api/v1/orders/track")
                .then()
                .statusCode(400);
    }

    @Test
    @DisplayName("Получить заказ с несуществующим номером")
    public void getOrderWithNonExistentTrack() {
        given()
                .queryParam("t", 999999999)
                .when()
                .get(BASE_URL + "/api/v1/orders/track")
                .then()
                .statusCode(404);
    }

    @After
    public void tearDown() {
        // Пытаемся отменить созданный заказ, но не падаем при ошибке
        if (track != 0) {
            try {
                given()
                        .header("Content-type", "application/json")
                        .body("{\"track\": " + track + "}")
                        .when()
                        .put(BASE_URL + "/api/v1/orders/cancel")
                        .then()
                        .statusCode(200);
            } catch (AssertionError e) {
                System.out.println("Заказ с track " + track + " не удалось отменить (возможно, уже обработан)");
            }
        }
    }
}