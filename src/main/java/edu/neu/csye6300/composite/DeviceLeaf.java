package edu.neu.csye6300.composite;

import edu.neu.csye6300.device.SmartDevice;

public class DeviceLeaf implements DeviceComponent {
    private final SmartDevice device;

    public DeviceLeaf(SmartDevice device) {
        this.device = device;
    }

    @Override public String getId()   { return device.getId(); }
    @Override public String getName() { return device.getName(); }

    @Override
    public void turnOn() {
        device.getCurrentState().turnOn(device);
    }

    @Override
    public void turnOff() {
        device.getCurrentState().turnOff(device);
    }

    public SmartDevice getDevice() { return device; }
}
