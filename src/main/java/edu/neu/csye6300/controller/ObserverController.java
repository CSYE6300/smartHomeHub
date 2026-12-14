package edu.neu.csye6300.controller;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.hub.SmartHomeHub;
import edu.neu.csye6300.observer.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sensors")
public class ObserverController {

    private final SmartHomeHub hub = SmartHomeHub.getInstance();

    @GetMapping
    public List<Map<String, String>> listSensors() {
        return hub.getAllSensors().stream()
            .map(s -> Map.of("id", s.getId(), "location", s.getLocation()))
            .toList();
    }

    @PostMapping
    public ResponseEntity<?> registerSensor(@RequestBody Map<String, String> body) {
        String id       = body.get("id");
        String location = body.get("location");
        if (id == null || location == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "id and location required"));
        }
        if (hub.getSensor(id) != null) {
            return ResponseEntity.badRequest().body(Map.of("error", "sensor already exists: " + id));
        }
        MotionSensor sensor = new MotionSensor(id, location);
        hub.addSensor(sensor);
        return ResponseEntity.ok(Map.of("id", id, "location", location));
    }

    @PostMapping("/{id}/subscribe")
    public ResponseEntity<?> subscribe(@PathVariable String id, @RequestBody Map<String, String> body) {
        MotionSensor sensor = hub.getSensor(id);
        if (sensor == null) return ResponseEntity.notFound().build();

        String type = body.get("type") == null ? "" : body.get("type").toUpperCase();

        if (type.equals("AUTOMATION")) {
            sensor.addObserver(hub.getAutomationEngine());
            return ResponseEntity.ok(Map.of("sensorId", id, "observer", "AUTOMATION"));
        }

        String deviceId = body.get("deviceId");
        SmartDevice device = deviceId == null ? null : hub.getDevice(deviceId);
        if (device == null) return ResponseEntity.badRequest().body(Map.of("error", "device not found: " + deviceId));

        DeviceObserver observer = switch (type) {
            case "LIGHT"    -> new LightAutomationObserver(device);
            case "SECURITY" -> new SecurityAutomationObserver(device);
            default         -> null;
        };
        if (observer == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "type must be LIGHT, SECURITY or AUTOMATION"));
        }

        sensor.addObserver(observer);
        return ResponseEntity.ok(Map.of(
            "sensorId",   id,
            "observer",   type,
            "deviceId",   deviceId,
            "deviceName", device.getName()
        ));
    }

    @PostMapping("/{id}/trigger")
    public ResponseEntity<?> trigger(@PathVariable String id) {
        MotionSensor sensor = hub.getSensor(id);
        if (sensor == null) return ResponseEntity.notFound().build();
        sensor.detectMotion();
        return ResponseEntity.ok(Map.of(
            "sensorId", id,
            "location", sensor.getLocation(),
            "triggered", true
        ));
    }
}
