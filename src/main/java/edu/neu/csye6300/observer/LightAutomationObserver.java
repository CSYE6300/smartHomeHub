package edu.neu.csye6300.observer;

import edu.neu.csye6300.device.SmartDevice;

public class LightAutomationObserver implements DeviceObserver {
    private final SmartDevice light;

    public LightAutomationObserver(SmartDevice light) {
        this.light = light;
    }

    @Override
    public void onMotionDetected(String sensorId, String location) {
        System.out.println("[LightAutomation] Motion at " + location + " → turning on " + light.getName());
        light.getCurrentState().turnOn(light);
    }
}
