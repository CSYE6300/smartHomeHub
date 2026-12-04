package edu.neu.csye6300.user;

public class User {
    private final String id;
    private final String name;
    private final UserRole role;

    public User(String id, String name, UserRole role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }

    public String getId()      { return id; }
    public String getName()    { return name; }
    public UserRole getRole()  { return role; }
    public boolean isAdmin()   { return role == UserRole.ADMIN; }

    @Override
    public String toString() {
        return String.format("[User] %-15s id=%-10s role=%s", name, id, role);
    }
}
