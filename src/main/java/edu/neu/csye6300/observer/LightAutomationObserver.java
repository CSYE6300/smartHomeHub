package edu.neu.csye6300.observer;

import edu.neu.csye6300.device.SmartDevice;
import edu.neu.csye6300.hub.SmartHomeHub;

public class LightAutomationObserver implements DeviceObserver {
    private final String lightId;

    public LightAutomationObserver(SmartDevice light) {
        this.lightId = light.getId();
    }

    @Override
    public void onMotionDetected(String sensorId, String location) {
        // Look the light up now, so a decorator added after subscribing is used.
        SmartDevice light = SmartHomeHub.getInstance().getDevice(lightId);
        System.out.println("[LightAutomation] Motion at " + location + " → turning on " + light.getName());
        light.getCurrentState().turnOn(light);
    }
}
