package edu.neu.csye6300.controller;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.factory.DeviceFactory;
import edu.neu.csye6300.hub.SmartHomeHub;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final SmartHomeHub hub = SmartHomeHub.getInstance();

    // GET /api/devices
    @GetMapping
    public List<Map<String, String>> listDevices() {
        return hub.getAllDevices().stream().map(this::deviceJson).toList();
    }

    // POST /api/devices  body: {"type":"LIGHT","id":"light-001","name":"Living Room Light"}
    @PostMapping
    public ResponseEntity<?> registerDevice(@RequestBody Map<String, String> body) {
        String type = body.get("type");
        String id   = body.get("id");
        String name = body.get("name");

        if (type == null || id == null || name == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "type, id, name required"));
        }
        if (hub.getDevice(id) != null) {
            return ResponseEntity.badRequest().body(Map.of("error", "device already exists: " + id));
        }
        try {
            SmartDevice device = DeviceFactory.create(type, id, name);
            hub.addDevice(device);
            return ResponseEntity.ok(Map.of(
                "id",    device.getId(),
                "name",  device.getName(),
                "type",  device.getType(),
                "state", device.getState()
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // GET /api/devices/{id}
    @GetMapping("/{id}")
    public ResponseEntity<?> getDevice(@PathVariable String id) {
        SmartDevice device = hub.getDevice(id);
        if (device == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(deviceJson(device));
    }

    // PUT /api/devices/{id}/turnOn
    @PutMapping("/{id}/turnOn")
    public ResponseEntity<?> turnOn(@PathVariable String id) {
        return applyAction(id, "turnOn");
    }

    // PUT /api/devices/{id}/turnOff
    @PutMapping("/{id}/turnOff")
    public ResponseEntity<?> turnOff(@PathVariable String id) {
        return applyAction(id, "turnOff");
    }

    // PUT /api/devices/{id}/lock
    @PutMapping("/{id}/lock")
    public ResponseEntity<?> lock(@PathVariable String id) {
        return applyAction(id, "lock");
    }

    // PUT /api/devices/{id}/unlock
    @PutMapping("/{id}/unlock")
    public ResponseEntity<?> unlock(@PathVariable String id) {
        return applyAction(id, "unlock");
    }

    // PUT /api/devices/{id}/heat
    @PutMapping("/{id}/heat")
    public ResponseEntity<?> heat(@PathVariable String id) {
        return applyAction(id, "heat");
    }

    // PUT /api/devices/{id}/cool
    @PutMapping("/{id}/cool")
    public ResponseEntity<?> cool(@PathVariable String id) {
        return applyAction(id, "cool");
    }

    // PUT /api/devices/{id}/idle
    @PutMapping("/{id}/idle")
    public ResponseEntity<?> idle(@PathVariable String id) {
        return applyAction(id, "idle");
    }

    // PUT /api/devices/{id}/triggerAlarm
    @PutMapping("/{id}/triggerAlarm")
    public ResponseEntity<?> triggerAlarm(@PathVariable String id) {
        return applyAction(id, "triggerAlarm");
    }

    // PUT /api/devices/{id}/clearAlarm
    @PutMapping("/{id}/clearAlarm")
    public ResponseEntity<?> clearAlarm(@PathVariable String id) {
        return applyAction(id, "clearAlarm");
    }

    private ResponseEntity<?> applyAction(String id, String action) {
        SmartDevice device = hub.getDevice(id);
        if (device == null) return ResponseEntity.notFound().build();

        String before = device.getState();
        switch (action) {
            case "turnOn"       -> device.getCurrentState().turnOn(device);
            case "turnOff"      -> device.getCurrentState().turnOff(device);
            case "lock"         -> device.getCurrentState().lock(device);
            case "unlock"       -> device.getCurrentState().unlock(device);
            case "heat"         -> device.getCurrentState().heat(device);
            case "cool"         -> device.getCurrentState().cool(device);
            case "idle"         -> device.getCurrentState().idle(device);
            case "triggerAlarm" -> device.getCurrentState().triggerAlarm(device);
            case "clearAlarm"   -> device.getCurrentState().clearAlarm(device);
        }

        return ResponseEntity.ok(Map.of(
            "id",         device.getId(),
            "name",       device.getName(),
            "action",     action,
            "stateBefore", before,
            "stateAfter",  device.getState()
        ));
    }

    private Map<String, String> deviceJson(SmartDevice d) {
        return Map.of("id", d.getId(), "name", d.getName(), "type", d.getType(), "state", d.getState());
    }
}
