package edu.neu.csye6300.factory;

import edu.neu.csye6300.device.*;

public class DeviceFactory {
    public static SmartDevice create(String type, String id, String name) {
        return switch (type.toUpperCase()) {
            case "LIGHT"      -> new SmartLight(id, name);
            case "THERMOSTAT" -> new Thermostat(id, name);
            case "LOCK"       -> new SmartLock(id, name);
            default -> throw new IllegalArgumentException("Unknown device type: " + type);
        };
    }
}
