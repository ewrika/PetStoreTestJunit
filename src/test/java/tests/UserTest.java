package tests;

import base.BaseTest;
import models.User;
import org.junit.jupiter.api.*;
import services.UserService;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest extends BaseTest {

    private UserService userService;
    private final Set<String> createdUsernames = new HashSet<>();

    @BeforeEach
    void setUp() {
        userService = new UserService();
        createdUsernames.clear();
    }

    @AfterEach
    void tearDown() {
        for (String username : createdUsernames) {
            var response = userService.deleteUser(username);
            if (response.getStatusCode() == 200) {
                System.out.println("Удален user с username: " + username);
            }
        }
        createdUsernames.clear();
    }

    @Test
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

        String username = user.username;

        var response = userService.createUser(user);

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при создании пользователя");
        createdUsernames.add(username);

        var getResponse = userService.getUserByUsername(username);
        assertEquals(200, getResponse.getStatusCode());
        User createdUser = getResponse.as(User.class);
        assertEquals("Egor", createdUser.firstName);
        assertEquals("Borisov", createdUser.lastName);
        assertEquals(username, createdUser.username);
    }

    @Test
    void testGetUserByUsername() {
        User user = new User();
        user.id = 101L;
        String username = "testuser_" + System.currentTimeMillis();
        user.username = username;
        user.firstName = "Egor";
        user.lastName = "Borisov";
        user.email = "egorkaomsk_2003@mail.ru";
        user.password = "password123";
        user.phone = "+1234567890";
        user.userStatus = 0;
        
        var createResponse = userService.createUser(user);
        if (createResponse.getStatusCode() == 200) {
            createdUsernames.add(username);
        }
        
        var response = userService.getUserByUsername(username);

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при получении пользователя");

        User retrievedUser = response.as(User.class);
        assertEquals(username, retrievedUser.username, "Username должен совпадать");
        assertEquals("Egor", retrievedUser.firstName, "Имя должно быть 'Egor'");
        assertEquals("Borisov", retrievedUser.lastName, "Фамилия должна быть 'Borisov'");
    }

    @Test
    void testLoginUser() {
        User user = new User();
        user.id = 102L;
        String username = "testuser_" + System.currentTimeMillis();
        user.username = username;
        user.firstName = "Egor";
        user.lastName = "Borisov";
        user.email = "egorkaomsk_2003@mail.ru";
        user.password = "password123";
        user.phone = "+1234567890";
        user.userStatus = 0;
        
        var createResponse = userService.createUser(user);
        if (createResponse.getStatusCode() == 200) {
            createdUsernames.add(username);
        }
        
        var response = userService.loginUser(username, "password123");

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при входе пользователя");

        String responseBody = response.getBody().asString();
        assertTrue(responseBody.contains("logged in user session"),
                "Ответ должен содержать информацию о входе");
    }

    @Test
    void testLogoutUser() {
        var response = userService.logoutUser();

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при выходе пользователя");
    }

    @Test
    void testUpdateUser() {
        User user = new User();
        user.id = 103L;
        String username = "testuser_" + System.currentTimeMillis();
        user.username = username;
        user.firstName = "Egor";
        user.lastName = "Borisov";
        user.email = "egorkaomsk_2003@mail.ru";
        user.password = "password123";
        user.phone = "+1234567890";
        user.userStatus = 0;
        
        var createResponse = userService.createUser(user);
        if (createResponse.getStatusCode() == 200) {
            createdUsernames.add(username);
        }
        
        User updatedUser = new User();
        updatedUser.id = 103L;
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
        User retrievedUser = getResponse.as(User.class);
        assertEquals("Egorr", retrievedUser.firstName, "Имя должно обновиться на 'Egorr'");
        assertEquals("Borisovv", retrievedUser.lastName, "Фамилия должна обновиться на 'Borisovv'");
    }

    @Test
    void testDeleteUser() {
        User user = new User();
        user.id = 104L;
        String username = "testuser_" + System.currentTimeMillis();
        user.username = username;
        user.firstName = "Egor";
        user.lastName = "Borisov";
        user.email = "egorkaomsk_2003@mail.ru";
        user.password = "password123";
        user.phone = "+1234567890";
        user.userStatus = 0;
        
        userService.createUser(user);
        
        var response = userService.deleteUser(username);

        assertEquals(200, response.getStatusCode(),
                "Ожидался статус код 200 при удалении пользователя");

        var getResponse = userService.getUserByUsername(username);
        assertEquals(404, getResponse.getStatusCode(),
                "После удаления пользователь не должен существовать (404)");
        createdUsernames.remove(username);
    }

    @Test
    void testGetNonExistentUser() {
        var response = userService.getUserByUsername("nonexistent_user_12345");

        assertEquals(404, response.getStatusCode(),
                "Ожидался статус код 404 для несуществующего пользователя");
    }
}
