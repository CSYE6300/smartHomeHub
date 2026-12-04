package edu.neu.csye6300.factory;

import edu.neu.csye6300.user.User;
import edu.neu.csye6300.user.UserRole;
import java.util.UUID;

public class UserFactory {
    public static User create(String name, String role) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        return new User(id, name, UserRole.valueOf(role.toUpperCase()));
    }

    public static User createAdmin(String name) { return create(name, "ADMIN"); }
    public static User createGuest(String name) { return create(name, "GUEST"); }
}
