package services;

import io.restassured.response.Response;
import models.User;

import static io.restassured.RestAssured.given;

public class UserService {

    private static final String USER_ENDPOINT = "/v2/user";

    public Response createUser(User user) {
        return given()
                .contentType("application/json")
                .body(user)
                .when()
                .post(USER_ENDPOINT);
    }

    public Response getUserByUsername(String username) {
        return given()
                .when()
                .get(USER_ENDPOINT + "/{username}", username);
    }

    public Response updateUser(String username, User user) {
        return given()
                .contentType("application/json")
                .body(user)
                .when()
                .put(USER_ENDPOINT + "/{username}", username);
    }

    public Response deleteUser(String username) {
        return given()
                .when()
                .delete(USER_ENDPOINT + "/{username}", username);
    }

    public Response loginUser(String username, String password) {
        return given()
                .queryParam("username", username)
                .queryParam("password", password)
                .when()
                .get(USER_ENDPOINT + "/login");
    }

    public Response logoutUser() {
        return given()
                .when()
                .get(USER_ENDPOINT + "/logout");
    }
}
