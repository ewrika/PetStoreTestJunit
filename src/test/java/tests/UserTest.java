package tests;

import base.BaseTest;
import builders.UserBuilder;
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

    private String createAndSaveUser(User user) {
        var response = userService.createUser(user);
        assertEquals(200, response.getStatusCode(), "Ожидался статус код 200 при создании пользователя");
        createdUsernames.add(user.username);
        return user.username;
    }

    @Test
    void testCreateUser() {
        User user = new UserBuilder().build();
        String username = createAndSaveUser(user);
        var response = userService.createUser(user);

        var getResponse = userService.getUserByUsername(username);
        assertEquals(200, getResponse.getStatusCode());
        User createdUser = getResponse.as(User.class);
        assertEquals("Egor", createdUser.firstName);
        assertEquals("Borisov", createdUser.lastName);
        assertEquals(username, createdUser.username);
    }

    @Test
    void testGetUserByUsername() {
        String username = "ewrika" + System.currentTimeMillis();
        User user = new UserBuilder()
                .withId(101L)
                .withUsername(username)
                .build();
        createAndSaveUser(user);
        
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
        String username = "ewrika" + System.currentTimeMillis();
        User user = new UserBuilder()
                .withId(102L)
                .withUsername(username)
                .build();
        createAndSaveUser(user);
        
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
        String username = "ewrika" + System.currentTimeMillis();
        User user = new UserBuilder()
                .withId(103L)
                .withUsername(username)
                .build();
        createAndSaveUser(user);
        
        User updatedUser = new UserBuilder()
                .withId(103L)
                .withUsername(username)
                .withFirstName("Egorr")
                .withLastName("Borisovv")
                .withEmail("egorkaomsk_2003@mail.ruu")
                .withPassword("newpassword123")
                .withPhone("+9876543210")
                .build();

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
        String username = "ewrika" + System.currentTimeMillis();
        User user = new UserBuilder()
                .withId(104L)
                .withUsername(username)
                .build();
        createAndSaveUser(user);
        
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
