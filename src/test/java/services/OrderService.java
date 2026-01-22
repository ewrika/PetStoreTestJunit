package services;

import io.restassured.response.Response;
import models.Order;

import static io.restassured.RestAssured.given;

public class OrderService {

    private static final String ORDER_ENDPOINT = "/v2/store/order";

    public Response createOrder(Order order) {
        return given()
                .contentType("application/json")
                .body(order)
                .when()
                .post(ORDER_ENDPOINT);
    }

    public Response getOrderById(long orderId) {
        return given()
                .when()
                .get(ORDER_ENDPOINT + "/{orderId}", orderId);
    }

    public Response deleteOrder(long orderId) {
        return given()
                .when()
                .delete(ORDER_ENDPOINT + "/{orderId}", orderId);
    }

    public Response getInventory() {
        return given()
                .when()
                .get("/v2/store/inventory");
    }
}
