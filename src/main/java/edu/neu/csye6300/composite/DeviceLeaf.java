package edu.neu.csye6300.composite;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.hub.SmartHomeHub;

public class DeviceLeaf implements DeviceComponent {
    private final String deviceId;

    public DeviceLeaf(SmartDevice device) {
        this.deviceId = device.getId();
    }

    // Look the device up in the hub each time, so decorators added later are used.
    public SmartDevice getDevice() { return SmartHomeHub.getInstance().getDevice(deviceId); }

    @Override public String getId()   { return deviceId; }
    @Override public String getName() { return getDevice().getName(); }

    @Override
    public void turnOn() {
        SmartDevice device = getDevice();
        device.getCurrentState().turnOn(device);
    }

    @Override
    public void turnOff() {
        SmartDevice device = getDevice();
        device.getCurrentState().turnOff(device);
    }

    @Override
    public void lock() {
        SmartDevice device = getDevice();
        device.getCurrentState().lock(device);
    }

    @Override
    public void unlock() {
        SmartDevice device = getDevice();
        device.getCurrentState().unlock(device);
    }
}
