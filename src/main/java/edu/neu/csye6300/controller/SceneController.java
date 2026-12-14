package edu.neu.csye6300.controller;

import edu.neu.csye6300.facade.SmartHomeFacade;
import edu.neu.csye6300.hub.SmartHomeHub;
import edu.neu.csye6300.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/scenes")
public class SceneController {

    private final SmartHomeFacade facade = new SmartHomeFacade(SmartHomeHub.getInstance());

    private static final List<String> AVAILABLE = List.of("leaveHome", "arriveHome", "nightMode", "movieMode");

    @GetMapping
    public List<String> listScenes() {
        return AVAILABLE;
    }

    // POST /api/scenes/{scene}  body: {"userId":"..."}
    @PostMapping("/{scene}")
    public ResponseEntity<?> runScene(@PathVariable String scene, @RequestBody(required = false) Map<String, String> body) {
        if (!AVAILABLE.contains(scene)) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "unknown scene: " + scene,
                "available", AVAILABLE
            ));
        }
        String userId = body == null ? null : body.get("userId");
        User user = userId == null ? null : SmartHomeHub.getInstance().getUser(userId);
        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "valid userId required"));
        }
        if (!user.isAdmin()) {
            return ResponseEntity.status(403).body(Map.of("error", user.getName() + " (GUEST) cannot run scenes"));
        }
        facade.runScene(scene, user);
        return ResponseEntity.ok(Map.of("scene", scene, "triggered", true, "undoable", true));
    }
}
