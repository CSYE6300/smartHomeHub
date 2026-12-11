package edu.neu.csye6300.controller;

import edu.neu.csye6300.facade.SmartHomeFacade;
import edu.neu.csye6300.hub.SmartHomeHub;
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

    @PostMapping("/{scene}")
    public ResponseEntity<?> runScene(@PathVariable String scene) {
        switch (scene) {
            case "leaveHome"  -> facade.leaveHome();
            case "arriveHome" -> facade.arriveHome();
            case "nightMode"  -> facade.nightMode();
            case "movieMode"  -> facade.movieMode();
            default -> {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "unknown scene: " + scene,
                    "available", AVAILABLE
                ));
            }
        }
        return ResponseEntity.ok(Map.of("scene", scene, "triggered", true));
    }
}
