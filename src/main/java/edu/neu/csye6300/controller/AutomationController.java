package edu.neu.csye6300.controller;

import edu.neu.csye6300.hub.SmartHomeHub;
import edu.neu.csye6300.strategy.AutomationEngine;
import edu.neu.csye6300.strategy.AutomationRule;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/automation")
public class AutomationController {

    private final SmartHomeHub hub = SmartHomeHub.getInstance();
    private final AutomationEngine engine = hub.getAutomationEngine();

    @GetMapping("/rules")
    public List<Map<String, String>> listRules() {
        return engine.getAllRules().values().stream()
            .map(r -> Map.of("name", r.getName(), "description", r.getDescription()))
            .toList();
    }

    @GetMapping("/active")
    public ResponseEntity<?> getActive() {
        AutomationRule active = engine.getActiveRule();
        if (active == null) {
            return ResponseEntity.ok(Map.of("activeRule", "none"));
        }
        return ResponseEntity.ok(Map.of("activeRule", active.getName(), "description", active.getDescription()));
    }

    @PostMapping("/rules/{name}/activate")
    public ResponseEntity<?> activateRule(@PathVariable String name) {
        boolean found = engine.setRule(name);
        if (!found) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "unknown rule: " + name,
                "available", engine.getAllRules().keySet()
            ));
        }
        return ResponseEntity.ok(Map.of("activeRule", name, "activated", true));
    }

    @PostMapping("/run")
    public ResponseEntity<?> run() {
        AutomationRule active = engine.getActiveRule();
        if (active == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "no active rule set — call /activate first"));
        }
        engine.execute(hub);
        return ResponseEntity.ok(Map.of("rule", active.getName(), "executed", true));
    }
}
