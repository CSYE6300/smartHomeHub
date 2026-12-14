package edu.neu.csye6300;

import edu.neu.csye6300.controller.DeviceController;
import edu.neu.csye6300.controller.GroupController;
import edu.neu.csye6300.controller.ObserverController;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

// Calls the REST controllers directly to check the input checks they do.
class ControllerTest {
    private final DeviceController devices = new DeviceController();
    private final GroupController groups = new GroupController();
    private final ObserverController sensors = new ObserverController();

    @Test
    void duplicateSensorIdIsRejected() {
        String id = TestData.id("sensor");
        assertEquals(200, sensors.registerSensor(Map.of("id", id, "location", "Hall")).getStatusCode().value());
        assertEquals(400, sensors.registerSensor(Map.of("id", id, "location", "Other")).getStatusCode().value());
    }

    @Test
    void duplicateDeviceIdIsRejected() {
        String id = TestData.id("light");
        assertEquals(200, devices.registerDevice(Map.of("type", "LIGHT", "id", id, "name", "First")).getStatusCode().value());

        ResponseEntity<?> again = devices.registerDevice(Map.of("type", "LIGHT", "id", id, "name", "Second"));
        assertEquals(400, again.getStatusCode().value());
        assertEquals("First", devices.getDevice(id).getBody() instanceof Map<?, ?> m ? m.get("name") : null);
    }

    @Test
    void badDeviceInputIsRejected() {
        assertEquals(400, devices.registerDevice(Map.of("type", "TOASTER", "id", TestData.id("x"), "name", "X")).getStatusCode().value());
        assertEquals(400, devices.registerDevice(Map.of("type", "LIGHT")).getStatusCode().value());
    }

    @Test
    void sameChildCannotBeAddedTwice() {
        String light = TestData.device("LIGHT").getId();
        String room = TestData.id("room");
        String floor = TestData.id("floor");
        groups.createGroup(Map.of("id", room, "name", "Room"));
        groups.createGroup(Map.of("id", floor, "name", "Floor"));

        assertEquals(200, groups.add(room, Map.of("deviceId", light)).getStatusCode().value());
        assertEquals(400, groups.add(room, Map.of("deviceId", light)).getStatusCode().value());

        assertEquals(200, groups.add(floor, Map.of("groupId", room)).getStatusCode().value());
        assertEquals(400, groups.add(floor, Map.of("groupId", room)).getStatusCode().value());
    }

    @Test
    void groupCyclesAreRejected() {
        String a = TestData.id("a");
        String b = TestData.id("b");
        groups.createGroup(Map.of("id", a, "name", "A"));
        groups.createGroup(Map.of("id", b, "name", "B"));
        groups.add(a, Map.of("groupId", b));

        assertEquals(400, groups.add(b, Map.of("groupId", a)).getStatusCode().value());
        assertEquals(400, groups.add(a, Map.of("groupId", a)).getStatusCode().value());
        assertEquals(400, groups.add(a, Map.of("groupId", "missing")).getStatusCode().value());
        assertEquals(404, groups.add("missing", Map.of("deviceId", "x")).getStatusCode().value());
    }
}
