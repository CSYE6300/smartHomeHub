package edu.neu.csye6300.controller;

import edu.neu.csye6300.composite.DeviceComponent;
import edu.neu.csye6300.composite.DeviceGroup;
import edu.neu.csye6300.composite.DeviceLeaf;
import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.hub.SmartHomeHub;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final SmartHomeHub hub = SmartHomeHub.getInstance();

    @GetMapping
    public List<Map<String, Object>> listGroups() {
        return hub.getAllGroups().stream().map(g -> Map.of(
            "id",      g.getId(),
            "name",    g.getName(),
            "devices", g.getChildren().stream()
                        .map(c -> Map.of("id", c.getId(), "name", c.getName()))
                        .toList()
        )).toList();
    }

    @PostMapping
    public ResponseEntity<?> createGroup(@RequestBody Map<String, String> body) {
        String id   = body.get("id");
        String name = body.get("name");
        if (id == null || name == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "id and name required"));
        }
        if (hub.getGroup(id) != null) {
            return ResponseEntity.badRequest().body(Map.of("error", "group already exists: " + id));
        }
        DeviceGroup group = new DeviceGroup(id, name);
        hub.addGroup(group);
        return ResponseEntity.ok(Map.of("id", id, "name", name));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getGroup(@PathVariable String id) {
        DeviceGroup group = hub.getGroup(id);
        if (group == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(Map.of(
            "id",      group.getId(),
            "name",    group.getName(),
            "devices", group.getChildren().stream()
                        .map(c -> Map.of("id", c.getId(), "name", c.getName()))
                        .toList()
        ));
    }

    @PostMapping("/{id}/add")
    public ResponseEntity<?> addDevice(@PathVariable String id, @RequestBody Map<String, String> body) {
        DeviceGroup group = hub.getGroup(id);
        if (group == null) return ResponseEntity.notFound().build();

        String deviceId = body.get("deviceId");
        SmartDevice device = hub.getDevice(deviceId);
        if (device == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "device not found: " + deviceId));
        }

        group.add(new DeviceLeaf(device));
        return ResponseEntity.ok(Map.of(
            "groupId",    id,
            "groupName",  group.getName(),
            "addedDevice", device.getName(),
            "totalDevices", group.getChildren().size()
        ));
    }

    @PutMapping("/{id}/turnOn")
    public ResponseEntity<?> turnOn(@PathVariable String id) {
        DeviceGroup group = hub.getGroup(id);
        if (group == null) return ResponseEntity.notFound().build();
        group.turnOn();
        return ResponseEntity.ok(Map.of("group", group.getName(), "action", "turnOn",
            "devices", group.getChildren().stream().map(DeviceComponent::getName).toList()));
    }

    @PutMapping("/{id}/turnOff")
    public ResponseEntity<?> turnOff(@PathVariable String id) {
        DeviceGroup group = hub.getGroup(id);
        if (group == null) return ResponseEntity.notFound().build();
        group.turnOff();
        return ResponseEntity.ok(Map.of("group", group.getName(), "action", "turnOff",
            "devices", group.getChildren().stream().map(DeviceComponent::getName).toList()));
    }
}
