package edu.neu.csye6300.observer;

import edu.neu.csye6300.device.SmartDevice;

public class SecurityAutomationObserver implements DeviceObserver {
    private final SmartDevice lock;

    public SecurityAutomationObserver(SmartDevice lock) {
        this.lock = lock;
    }

    @Override
    public void onMotionDetected(String sensorId, String location) {
        System.out.println("[SecurityAutomation] Motion at " + location + " → triggering alarm on " + lock.getName());
        lock.getCurrentState().triggerAlarm(lock);
    }
}
