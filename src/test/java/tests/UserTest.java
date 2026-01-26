package tests;

import base.BaseTest;
import models.User;
import org.junit.jupiter.api.*;
import services.UserService;
import java.util.HashSet;
import java.util.Objects;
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

    private User createUser(Long id, String username, String firstName, String lastName,
                            String email, String password, String phone, Integer userStatus) {
        User user = new User();
        user.id = Objects.requireNonNullElse(id, 100L);
        user.username = Objects.requireNonNullElse(username, "testuser_" + System.currentTimeMillis());
        user.firstName = Objects.requireNonNullElse(firstName, "Egor");
        user.lastName = Objects.requireNonNullElse(lastName, "Borisov");
        user.email = Objects.requireNonNullElse(email, "egorkaomsk_2003@mail.ru");
        user.password = Objects.requireNonNullElse(password, "password123");
        user.phone = Objects.requireNonNullElse(phone, "+1234567890");
        user.userStatus = Objects.requireNonNullElse(userStatus, 0);
        return user;
    }

    private String createAndSaveUser(User user) {
        var response = userService.createUser(user);
        assertEquals(200, response.getStatusCode(), "Ожидался статус код 200 при создании пользователя");
        createdUsernames.add(user.username);
        return user.username;
    }

    @Test
    void testCreateUser() {
        User user = createUser(null, null, null, null, null, null, null, null);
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
        String username = "testuser_" + System.currentTimeMillis();
        User user = createUser(101L, username, null, null, null, null, null, null);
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
        String username = "testuser_" + System.currentTimeMillis();
        User user = createUser(102L, username, null, null, null, null, null, null);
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
        String username = "testuser_" + System.currentTimeMillis();
        User user = createUser(103L, username, null, null, null, null, null, null);
        createAndSaveUser(user);
        
        User updatedUser = createUser(103L, username, "Egorr", "Borisovv",
                "egorkaomsk_2003@mail.ruu", "newpassword123", "+9876543210", null);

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
        String username = "testuser_" + System.currentTimeMillis();
        User user = createUser(104L, username, null, null, null, null, null, null);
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
