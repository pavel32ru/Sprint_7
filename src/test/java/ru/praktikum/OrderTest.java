package ru.praktikum;

import io.qameta.allure.junit4.DisplayName;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import ru.praktikum.models.Order;
import ru.praktikum.utils.Steps;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

@RunWith(Parameterized.class)
public class OrderTest {
    private final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    private final List<String> colors;

    public OrderTest(List<String> colors) {
        this.colors = colors;
    }

    @Parameterized.Parameters(name = "Цвета: {0}")
    public static Object[][] getColors() {
        return new Object[][] {
                {Arrays.asList("BLACK")},
                {Arrays.asList("GREY")},
                {Arrays.asList("BLACK", "GREY")},
                {null}
        };
    }

    @Test
    @DisplayName("Создание заказа с разными цветами")
    public void createOrderWithDifferentColors() {
        Order order = new Order(
                "Тест",
                "Тестов",
                "Москва, ул. Тестовая, 1",
                "4",
                "+79999999999",
                2,
                "2025-12-31",
                "Тестовый заказ",
                colors
        );

        int track = Steps.createOrder(order);

        given()
                .header("Content-type", "application/json")
                .body(order)
                .when()
                .post(BASE_URL + "/api/v1/orders")
                .then()
                .statusCode(201)
                .body("track", notNullValue());

        // Пытаемся отменить заказ (не падаем, если не получается)
        try {
            Steps.cancelOrder(track);
        } catch (AssertionError e) {
            System.out.println("Заказ с track " + track + " не удалось отменить (возможно, уже обработан)");
        }
    }
}