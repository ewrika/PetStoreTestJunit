package tests;

import base.BaseTest;
import models.User;
import org.junit.jupiter.api.*;
import services.UserService;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class UserTest extends BaseTest {

    private UserService userService;
    private static String username;
    @BeforeEach
    void setUp() {
        userService = new UserService();
    }

    @Test
    @org.junit.jupiter.api.Order(1)
    void testCreateUser() {
        User user = new User();
        user.id = 100L;
        user.username = "testuser_" + System.currentTimeMillis();
        user.firstName = "Egor";
        user.lastName = "Borisov";
        user.email = "egorkaomsk_2003@mail.ru";
        user.password = "password123";
        user.phone = "+1234567890";
        user.userStatus = 0;

        username = user.username;

        var response = userService.createUser(user);

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при создании пользователя");

        var getResponse = userService.getUserByUsername(username);
        assertEquals(200, getResponse.getStatusCode());
        User createdUser = getResponse.as(User.class);
        assertEquals("Egor", createdUser.firstName);
        assertEquals("Borisov", createdUser.lastName);
        assertEquals(username, createdUser.username);
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    void testGetUserByUsername() {
        var response = userService.getUserByUsername(username);

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при получении пользователя");

        User user = response.as(User.class);
        assertEquals(username, user.username, "Username должен совпадать");
        assertEquals("Egor", user.firstName, "Имя должно быть 'Egor'");
        assertEquals("Borisov", user.lastName, "Фамилия должна быть 'Borisov'");
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    void testLoginUser() {
        var response = userService.loginUser(username, "password123");

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при входе пользователя");

        String responseBody = response.getBody().asString();
        assertTrue(responseBody.contains("logged in user session"),
                "Ответ должен содержать информацию о входе");
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    void testLogoutUser() {
        var response = userService.logoutUser();

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при выходе пользователя");
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    void testUpdateUser() {
        User updatedUser = new User();
        updatedUser.id = 100L;
        updatedUser.username = username;
        updatedUser.firstName = "Egorr";
        updatedUser.lastName = "Borisovv";
        updatedUser.email = "egorkaomsk_2003@mail.ruu";
        updatedUser.password = "newpassword123";
        updatedUser.phone = "+9876543210";
        updatedUser.userStatus = 0;

        var response = userService.updateUser(username, updatedUser);

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при обновлении пользователя");

        var getResponse = userService.getUserByUsername(username);
        User user = getResponse.as(User.class);
        assertEquals("Egorr", user.firstName, "Имя должно обновиться на 'Egorr'");
        assertEquals("Borisovv", user.lastName, "Фамилия должна обновиться на 'Borisovv'");
    }

    @Test
    @org.junit.jupiter.api.Order(6)
    void testDeleteUser() {
        var response = userService.deleteUser(username);

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при удалении пользователя");

        var getResponse = userService.getUserByUsername(username);
        assertEquals(404, getResponse.getStatusCode(),
                "После удаления пользователь не должен существовать (404)");
    }

    @Test
    void testGetNonExistentUser() {
        var response = userService.getUserByUsername("nonexistent_user_12345");

        assertEquals(404, response.getStatusCode(),
                "Ожидался статус код 404 для несуществующего пользователя");
    }
}
