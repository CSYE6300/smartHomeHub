package edu.neu.csye6300.controller;

import edu.neu.csye6300.command.*;
import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.hub.SmartHomeHub;
import edu.neu.csye6300.user.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/commands")
public class CommandController {

    private final SmartHomeHub hub = SmartHomeHub.getInstance();

    @PostMapping("/execute")
    public ResponseEntity<?> execute(@RequestBody Map<String, String> body) {
        String userId   = body.get("userId");
        String deviceId = body.get("deviceId");
        String action   = body.get("action");

        if (userId == null || deviceId == null || action == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "userId, deviceId, action required"));
        }

        User user = hub.getUser(userId);
        if (user == null) return ResponseEntity.badRequest().body(Map.of("error", "user not found: " + userId));

        SmartDevice device = hub.getDevice(deviceId);
        if (device == null) return ResponseEntity.badRequest().body(Map.of("error", "device not found: " + deviceId));

        Command command = switch (action.toLowerCase()) {
            case "turnon"  -> new TurnOnCommand(device);
            case "turnoff" -> new TurnOffCommand(device);
            case "lock"    -> new LockCommand(device);
            case "unlock"  -> new UnlockCommand(device);
            default        -> null;
        };
        if (command == null) {
            return ResponseEntity.badRequest().body(Map.of("error",
                "unknown action: " + action + " (valid: turnOn, turnOff, lock, unlock)"));
        }

        String stateBefore = device.getState();
        hub.getCommandInvoker().execute(command, user);

        return ResponseEntity.ok(Map.of(
            "user",        user.getName(),
            "command",     command.getDescription(),
            "stateBefore", stateBefore,
            "stateAfter",  device.getState(),
            "executed",    !stateBefore.equals(device.getState()) || user.isAdmin()
        ));
    }

    @PostMapping("/undo")
    public ResponseEntity<?> undo(@RequestBody Map<String, String> body) {
        String userId = body.get("userId");
        if (userId == null) return ResponseEntity.badRequest().body(Map.of("error", "userId required"));

        User user = hub.getUser(userId);
        if (user == null) return ResponseEntity.badRequest().body(Map.of("error", "user not found: " + userId));

        hub.getCommandInvoker().undoLast(user);
        return ResponseEntity.ok(Map.of("user", user.getName(), "undoRequested", true));
    }

    @GetMapping("/invoker-history")
    public List<String> history() {
        return hub.getCommandInvoker().getHistory();
    }
}
