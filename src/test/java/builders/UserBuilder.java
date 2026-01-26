package builders;

import models.User;

public class UserBuilder {
    private long id = 100L;
    private String username = "ewrika" + System.currentTimeMillis();
    private String firstName = "Egor";
    private String lastName = "Borisov";
    private String email = "egorkaomsk_2003@mail.ru";
    private String password = "password123";
    private String phone = "+1234567890";
    private int userStatus = 0;

    public UserBuilder withId(long id) {
        this.id = id;
        return this;
    }

    public UserBuilder withUsername(String username) {
        this.username = username;
        return this;
    }

    public UserBuilder withFirstName(String firstName) {
        this.firstName = firstName;
        return this;
    }

    public UserBuilder withLastName(String lastName) {
        this.lastName = lastName;
        return this;
    }

    public UserBuilder withEmail(String email) {
        this.email = email;
        return this;
    }

    public UserBuilder withPassword(String password) {
        this.password = password;
        return this;
    }

    public UserBuilder withPhone(String phone) {
        this.phone = phone;
        return this;
    }

    public UserBuilder withUserStatus(int userStatus) {
        this.userStatus = userStatus;
        return this;
    }

    public User build() {
        User user = new User();
        user.id = id;
        user.username = username;
        user.firstName = firstName;
        user.lastName = lastName;
        user.email = email;
        user.password = password;
        user.phone = phone;
        user.userStatus = userStatus;
        return user;
    }
}
