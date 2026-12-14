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
        return hub.getAllGroups().stream().map(this::groupJson).toList();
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
        return ResponseEntity.ok(groupJson(group));
    }

    // POST /api/groups/{id}/add  body: {"deviceId":"..."} or {"groupId":"..."} to nest a group
    @PostMapping("/{id}/add")
    public ResponseEntity<?> add(@PathVariable String id, @RequestBody Map<String, String> body) {
        DeviceGroup group = hub.getGroup(id);
        if (group == null) return ResponseEntity.notFound().build();

        DeviceComponent child;
        if (body.get("groupId") != null) {
            DeviceGroup sub = hub.getGroup(body.get("groupId"));
            if (sub == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "group not found: " + body.get("groupId")));
            }
            if (sub == group || sub.contains(group)) {
                return ResponseEntity.badRequest().body(Map.of("error", "cannot put a group inside itself"));
            }
            child = sub;
        } else {
            SmartDevice device = hub.getDevice(body.get("deviceId"));
            if (device == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "device not found: " + body.get("deviceId")));
            }
            child = new DeviceLeaf(device);
        }

        if (group.contains(child)) {
            return ResponseEntity.badRequest().body(Map.of("error", child.getName() + " is already in " + group.getName()));
        }

        group.add(child);
        return ResponseEntity.ok(Map.of(
            "groupId",      id,
            "groupName",    group.getName(),
            "added",        child.getName(),
            "totalChildren", group.getChildren().size()
        ));
    }

    @PutMapping("/{id}/turnOn")
    public ResponseEntity<?> turnOn(@PathVariable String id) {
        return apply(id, "turnOn");
    }

    @PutMapping("/{id}/turnOff")
    public ResponseEntity<?> turnOff(@PathVariable String id) {
        return apply(id, "turnOff");
    }

    @PutMapping("/{id}/lock")
    public ResponseEntity<?> lock(@PathVariable String id) {
        return apply(id, "lock");
    }

    @PutMapping("/{id}/unlock")
    public ResponseEntity<?> unlock(@PathVariable String id) {
        return apply(id, "unlock");
    }

    private ResponseEntity<?> apply(String id, String action) {
        DeviceGroup group = hub.getGroup(id);
        if (group == null) return ResponseEntity.notFound().build();
        switch (action) {
            case "turnOn"  -> group.turnOn();
            case "turnOff" -> group.turnOff();
            case "lock"    -> group.lock();
            case "unlock"  -> group.unlock();
        }
        return ResponseEntity.ok(Map.of("group", group.getName(), "action", action,
            "devices", group.getChildren().stream().map(DeviceComponent::getName).toList()));
    }

    private Map<String, Object> groupJson(DeviceGroup g) {
        return Map.of(
            "id",      g.getId(),
            "name",    g.getName(),
            "devices", g.getChildren().stream()
                        .map(c -> Map.of("id", c.getId(), "name", c.getName(),
                                         "type", c instanceof DeviceGroup ? "GROUP" : "DEVICE"))
                        .toList()
        );
    }
}
