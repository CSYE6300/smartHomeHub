package edu.neu.csye6300.controller;

import edu.neu.csye6300.factory.UserFactory;
import edu.neu.csye6300.hub.SmartHomeHub;
import edu.neu.csye6300.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final SmartHomeHub hub = SmartHomeHub.getInstance();

    // GET /api/users
    @GetMapping
    public Collection<User> listUsers() {
        return hub.getAllUsers();
    }

    // POST /api/users  body: {"name":"Siddharth","role":"ADMIN"}
    @PostMapping
    public ResponseEntity<?> registerUser(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String role = body.get("role");

        if (name == null || role == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "name and role required"));
        }

        User user = switch (role.toUpperCase()) {
            case "ADMIN" -> UserFactory.createAdmin(name);
            case "GUEST" -> UserFactory.createGuest(name);
            default      -> null;
        };

        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "role must be ADMIN or GUEST"));
        }

        hub.addUser(user);
        return ResponseEntity.ok(Map.of(
            "id",   user.getId(),
            "name", user.getName(),
            "role", user.getRole().name()
        ));
    }

    // GET /api/users/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable String id) {
        User user = hub.getUser(id);
        if (user == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Map.of(
            "id",      user.getId(),
            "name",    user.getName(),
            "role",    user.getRole().name(),
            "isAdmin", user.isAdmin()
        ));
    }
}
