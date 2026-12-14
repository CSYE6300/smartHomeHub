package edu.neu.csye6300;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.factory.DeviceFactory;
import edu.neu.csye6300.hub.SmartHomeHub;

import java.util.UUID;

// Shared helper: the hub is a singleton, so every test uses fresh unique ids.
public class TestData {
    public static String id(String prefix) {
        return "test-" + prefix + "-" + UUID.randomUUID().toString().substring(0, 6);
    }

    public static SmartDevice device(String type) {
        SmartDevice d = DeviceFactory.create(type, id(type.toLowerCase()), "Test " + type);
        SmartHomeHub.getInstance().addDevice(d);
        return d;
    }

    // Always read the device back from the hub, so decorators are included.
    public static String state(SmartDevice d) {
        return SmartHomeHub.getInstance().getDevice(d.getId()).getState();
    }
}
