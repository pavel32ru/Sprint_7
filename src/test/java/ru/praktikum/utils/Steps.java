package ru.praktikum.utils;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import ru.praktikum.models.Courier;
import ru.praktikum.models.Credentials;
import ru.praktikum.models.Order;

import static io.restassured.RestAssured.given;

public class Steps {
    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";

    @Step("Создать курьера")
    public static Response createCourier(String login, String password, String firstName) {
        try {
            Courier courier = new Courier(login, password, firstName);
            return given()
                    .header("Content-type", "application/json")
                    .body(courier)
                    .post(BASE_URL + "/api/v1/courier");
        } catch (Exception e) {
            System.out.println("Ошибка при создании курьера: " + e.getMessage());
            throw e;
        }
    }

    @Step("Залогинить курьера")
    public static int loginCourier(String login, String password) {
        try {
            Credentials creds = new Credentials(login, password);
            return given()
                    .header("Content-type", "application/json")
                    .body(creds)
                    .post(BASE_URL + "/api/v1/courier/login")
                    .then()
                    .extract().path("id");
        } catch (Exception e) {
            System.out.println("Ошибка при логине курьера: " + e.getMessage());
            return 0;
        }
    }

    @Step("Удалить курьера")
    public static void deleteCourier(int id) {
        try {
            given()
                    .header("Content-type", "application/json")
                    .body("{\"id\": \"" + id + "\"}")
                    .delete(BASE_URL + "/api/v1/courier/" + id)
                    .then()
                    .statusCode(200);
        } catch (Exception e) {
            System.out.println("Ошибка при удалении курьера: " + e.getMessage());
        }
    }

    @Step("Создать заказ")
    public static int createOrder(Order order) {
        try {
            return given()
                    .header("Content-type", "application/json")
                    .body(order)
                    .post(BASE_URL + "/api/v1/orders")
                    .then()
                    .extract().path("track");
        } catch (Exception e) {
            System.out.println("Ошибка при создании заказа: " + e.getMessage());
            return 0;
        }
    }

    @Step("Отменить заказ")
    public static void cancelOrder(int track) {
        try {
            given()
                    .header("Content-type", "application/json")
                    .body("{\"track\": " + track + "}")
                    .put(BASE_URL + "/api/v1/orders/cancel")
                    .then()
                    .statusCode(200);
        } catch (Exception e) {
            System.out.println("Ошибка при отмене заказа: " + e.getMessage());
        }
    }
}